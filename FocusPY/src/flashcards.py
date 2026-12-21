# --------------------------------------------------
# Flashcard decks: reading and writing the XML files Focus on Android uses,
# plus the deck library and study progress on disk.
#
# Nothing in here uses the user interface, so it can be tested on its own.
#
# A card side is a list of "items":
#     Text(text, bold, italic)     plain or styled text (may contain "\n")
#     ListBlock(ordered, entries)  a bulleted or numbered list (entries are plain text)
#     Image(res_id, width, height) a picture stored in the deck's <resources>
#     Maths(source)                an expression in the app's maths syntax
# Whitespace is handled exactly like the Android app, so a deck that is
# loaded and saved again reads the same on both.
# --------------------------------------------------

import json
import os
import random
import re
import uuid
import xml.etree.ElementTree as ET
from dataclasses import dataclass, field
from datetime import date, timedelta
from html import unescape
from pathlib import Path

from FocusPY.src.constants import FLASHCARD_DIR, FLASHCARD_STATS_FILE


# --------------------------------------------------
# Data
# --------------------------------------------------

@dataclass
class Text:
    text: str
    bold: bool = False
    italic: bool = False


@dataclass
class ListBlock:
    ordered: bool
    entries: list


@dataclass
class Image:
    res_id: str
    width: int = 0
    height: int = 0


@dataclass
class Maths:
    source: str


@dataclass
class Side:
    items: list = field(default_factory=list)
    centred: bool = False

    def plain(self):
        """The side as unstyled text (used for search, list previews and progress keys)."""
        parts = []
        for item in self.items:
            if isinstance(item, Text):
                parts.append(item.text)
            elif isinstance(item, ListBlock):
                parts.append("\n".join(f"• {entry}" for entry in item.entries) + "\n")
            elif isinstance(item, Maths):
                parts.append(item.source.strip())
            elif isinstance(item, Image):
                parts.append("[image]")
        return "".join(parts).strip()

    def is_empty(self):
        return not self.plain()


@dataclass
class Card:
    question: Side = field(default_factory=Side)
    answer: Side = field(default_factory=Side)

    def key(self):
        # Study progress is remembered against the card's wording
        import hashlib
        text = self.question.plain() + "\x00" + self.answer.plain()
        return hashlib.sha1(text.encode("utf-8")).hexdigest()[:12]


@dataclass
class Deck:
    name: str = "New deck"
    description: str = ""
    cards: list = field(default_factory=list)
    resources: dict = field(default_factory=dict)     # id -> raw <svg> text
    deck_id: str = ""                                  # file name without .xml (set when saved)


# --------------------------------------------------
# Reading
# --------------------------------------------------

_NON_NEWLINE_WS = " \t\r\f\v\u00a0"


def _collapse(raw, at_line_start):
    """Android's trim_newlines: line breaks in the XML file are formatting only,
    so each line's outer whitespace is squeezed to at most one space."""
    out = []
    for line in re.split(r"\r\n|\r|\n", raw):
        trimmed = line.lstrip()
        text = (" " + trimmed) if (trimmed != line and not at_line_start) else trimmed
        stripped = text.rstrip()
        out.append(stripped + " " if stripped != text else stripped)
    return "".join(out)


def _rstrip_inline(text):
    # Trailing whitespace other than a newline
    end = len(text)
    while end > 0 and text[end - 1] != "\n" and text[end - 1].isspace():
        end -= 1
    return text[:end]


def _parse_brtext(element, nl):
    """Text with <br/> line breaks (inside <style> and <entry>). Returns (text, nl)."""
    text = ""
    if element.text:
        text += _collapse(element.text, nl)
        nl = False
    for child in element:
        if child.tag == "br":
            text = _rstrip_inline(text) + "\n"
            nl = True
        if child.tail:
            text += _collapse(child.tail, nl)
            nl = False
    return text, nl


def _parse_side(element):
    side = Side(centred=element.get("centred") == "true")
    items = side.items
    nl = True

    def add_text(value, bold=False, italic=False):
        if not value:
            return
        last = items[-1] if items else None
        if isinstance(last, Text) and last.bold == bold and last.italic == italic:
            last.text += value
        else:
            items.append(Text(value, bold, italic))

    def trim_tail():
        if items and isinstance(items[-1], Text):
            items[-1].text = _rstrip_inline(items[-1].text)
            if not items[-1].text:
                items.pop()

    def handle_text(raw):
        nonlocal nl
        if raw:
            add_text(_collapse(raw, nl))
            nl = False

    handle_text(element.text)

    for child in element:
        tag = child.tag

        if tag == "br":
            trim_tail()
            add_text("\n")
            nl = True

        elif tag == "maths":
            items.append(Maths("".join(child.itertext())))

        elif tag == "image":
            def number(name):
                try:
                    return int(child.get(name, "0"))
                except ValueError:
                    return 0
            items.append(Image("".join(child.itertext()).strip(), number("width"), number("height")))

        elif tag == "list":
            entries = []
            for entry in child:
                if entry.tag == "entry":
                    entries.append(_parse_brtext(entry, False)[0].strip())
            if entries:
                if not nl:
                    trim_tail()
                    add_text("\n")
                items.append(ListBlock(child.get("ordered") == "true", entries))
                nl = True

        elif tag == "style":
            value, nl = _parse_brtext(child, nl)
            core = _rstrip_inline(value)
            add_text(core, child.get("bold") == "true", child.get("italic") == "true")
            add_text(value[len(core):])

        handle_text(child.tail)

    trim_tail()
    return side


_RESOURCES_RE = re.compile(r"<resources\b[^>]*?(?:/>|>.*?</resources\s*>)", re.S)
_RESOURCE_RE = re.compile(r"<resource\b([^>]*?)(/>|>(.*?)</resource\s*>)", re.S)
_ATTR_ID_RE = re.compile(r"""\bid\s*=\s*(["'])(.*?)\1""", re.S)


def parse_deck(xml_text):
    """Read a deck from the text of an XML file. Raises ValueError if it isn't one."""
    # Pictures are kept as the raw text of each <resource>, so their SVG
    # namespaces are never rewritten
    resources = {}
    for section in _RESOURCES_RE.findall(xml_text):
        for attrs, _end, inner in _RESOURCE_RE.findall(section):
            match = _ATTR_ID_RE.search(attrs)
            if match and inner and inner.strip():
                resources[unescape(match.group(2))] = inner.strip()
    body = _RESOURCES_RE.sub("", xml_text)

    try:
        root = ET.fromstring(body.lstrip("\ufeff").encode("utf-8"))
    except ET.ParseError as error:
        raise ValueError(f"This isn't a valid deck file ({error})") from None

    if root.tag != "deck":
        raise ValueError("This isn't a FocusFinder flashcard deck")

    deck = Deck(resources=resources)
    name = root.find("name")
    description = root.find("description")
    deck.name = (name.text or "").strip() if name is not None else ""
    deck.description = (description.text or "").strip() if description is not None else ""

    cards = root.find("flashcards")
    if cards is not None:
        for card in cards.findall("flashcard"):
            question = card.find("question")
            answer = card.find("answer")
            deck.cards.append(Card(
                _parse_side(question) if question is not None else Side(),
                _parse_side(answer) if answer is not None else Side(),
            ))

    if not deck.name:
        deck.name = "Imported deck"
    return deck


def read_deck_file(path):
    return parse_deck(Path(path).read_text(encoding="utf-8-sig"))


# --------------------------------------------------
# Writing
# --------------------------------------------------

def _esc(text):
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def _attr(text):
    return _esc(text).replace('"', "&quot;")


def _brtext(text):
    return "<br/>".join(_esc(line) for line in text.split("\n"))


def _write_side(tag, side):
    parts = []
    items = side.items
    for index, item in enumerate(items):
        if isinstance(item, Text):
            text = item.text
            # A list always starts on its own line, so when text comes straight before
            # one, the last line break is implied (and re-added when the deck is read).
            # A blank line before the list needs its breaks written out in full.
            if text.endswith("\n") and index + 1 < len(items) and isinstance(items[index + 1], ListBlock):
                shorter = text[:-1]
                if shorter and not shorter.endswith("\n"):
                    text = shorter
            if not text:
                continue
            if item.bold or item.italic:
                attrs = (' bold="true"' if item.bold else "") + (' italic="true"' if item.italic else "")
                parts.append(f"<style{attrs}>{_brtext(text)}</style>")
            else:
                parts.append(_brtext(text))
        elif isinstance(item, ListBlock):
            entries = "".join(f"<entry>{_brtext(entry)}</entry>" for entry in item.entries)
            parts.append(f'<list ordered="{"true" if item.ordered else "false"}">{entries}</list>')
        elif isinstance(item, Image):
            parts.append(f'<image width="{item.width}" height="{item.height}">{_esc(item.res_id)}</image>')
        elif isinstance(item, Maths):
            parts.append(f"<maths>{_esc(item.source.strip())}</maths>")
    centred = ' centred="true"' if side.centred else ""
    return f"<{tag}{centred}>{''.join(parts)}</{tag}>"


def normalise_side(side):
    """The side exactly as it would read back after being saved (whitespace tidied)."""
    return _parse_side(ET.fromstring(_write_side("side", side)))


def used_resource_ids(deck):
    return {
        item.res_id
        for card in deck.cards for side in (card.question, card.answer)
        for item in side.items if isinstance(item, Image)
    }


def serialise_deck(deck):
    """The deck as the text of an XML file (the same layout Focus on Android writes)."""
    cards = "".join(
        f"<flashcard>{_write_side('question', card.question)}{_write_side('answer', card.answer)}</flashcard>"
        for card in deck.cards
    )

    # Only pictures that a card still uses are kept
    used = used_resource_ids(deck)
    resources = "".join(
        f'<resource id="{_attr(res_id)}">{svg}</resource>'
        for res_id, svg in deck.resources.items() if res_id in used
    )
    return (
        f"<deck><name>{_esc(deck.name)}</name><description>{_esc(deck.description)}</description>"
        f"<flashcards>{cards}</flashcards><resources>{resources}</resources></deck>"
    )


def write_deck_file(deck, path):
    temporary = Path(str(path) + ".tmp")
    temporary.write_text(serialise_deck(deck), encoding="utf-8", newline="")
    os.replace(temporary, path)


def raster_to_svg(mime, base64_data, width, height):
    """Wrap a picture the way the Android app stores it."""
    return (
        '<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" '
        f'width="{width}" height="{height}" viewBox="0 0 {width} {height}">'
        f'<image width="{width}" height="{height}" xlink:href="data:{mime};base64,{base64_data}"/></svg>'
    )


_DATA_URI_RE = re.compile(r"data:image/(png|jpeg|jpg|gif);base64,([A-Za-z0-9+/=\s]+)")


def raster_from_svg(svg):
    """(mime, base64) of the picture inside a wrapped-picture SVG, or None for a real vector drawing."""
    match = _DATA_URI_RE.search(svg)
    if not match:
        return None
    return "image/" + match.group(1), re.sub(r"\s+", "", match.group(2))


def new_resource_id(deck):
    while True:
        res_id = "img_" + uuid.uuid4().hex[:8]
        if res_id not in deck.resources:
            return res_id


# --------------------------------------------------
# The deck library (userdata/flashcards/*.xml)
# --------------------------------------------------

def _slug(name):
    slug = re.sub(r"[^\w\- ]+", "", name, flags=re.UNICODE).strip().replace(" ", "_")
    return (slug or "deck")[:60]


def list_decks():
    """Every readable deck in the library, sorted by name. Unreadable files are skipped."""
    decks = []
    if FLASHCARD_DIR.is_dir():
        for path in sorted(FLASHCARD_DIR.glob("*.xml")):
            try:
                deck = read_deck_file(path)
            except (OSError, ValueError):
                continue
            deck.deck_id = path.stem
            decks.append(deck)
    decks.sort(key=lambda deck: deck.name.lower())
    return decks


def unique_name(name, taken):
    """`name`, or `name (2)`, `name (3)`... when it is already used."""
    lowered = {item.lower() for item in taken}
    if name.lower() not in lowered:
        return name
    number = 2
    while f"{name} ({number})".lower() in lowered:
        number += 1
    return f"{name} ({number})"


def save_deck(deck, old_id=None):
    """Write the deck into the library. Returns its deck_id (file name)."""
    FLASHCARD_DIR.mkdir(parents=True, exist_ok=True)

    wanted = _slug(deck.name)
    deck_id = old_id if old_id and _slug_of_id(old_id) == wanted else None
    if deck_id is None:
        deck_id, number = wanted, 2
        while (FLASHCARD_DIR / f"{deck_id}.xml").exists() and deck_id != old_id:
            deck_id = f"{wanted}_{number}"
            number += 1

    write_deck_file(deck, FLASHCARD_DIR / f"{deck_id}.xml")

    # Renamed: remove the file under the old name and carry the progress over
    if old_id and old_id != deck_id:
        try:
            (FLASHCARD_DIR / f"{old_id}.xml").unlink()
        except OSError:
            pass
        StudyStore().rename(old_id, deck_id)

    deck.deck_id = deck_id
    return deck_id


def _slug_of_id(deck_id):
    return re.sub(r"_\d+$", "", deck_id)


def delete_deck(deck_id):
    try:
        (FLASHCARD_DIR / f"{deck_id}.xml").unlink()
    except FileNotFoundError:
        pass
    StudyStore().forget(deck_id)


# --------------------------------------------------
# Study progress (userdata/flashcard_stats.json)
# --------------------------------------------------
#
# Progress is private to FocusFinder on this computer: decks shared with the
# Android app carry their content only. Cards move between five boxes
# (like Android's five stacks): a low rating sends a card back, a high rating
# moves it up, and the higher the box the longer it waits before it is due again.

BOX_DAYS = (0, 1, 3, 7, 14)
RATING_LABELS = ("Again", "Hard", "Okay", "Good", "Easy")


class StudyStore:
    def __init__(self, path=FLASHCARD_STATS_FILE):
        self.path = Path(path)
        try:
            data = json.loads(self.path.read_text(encoding="utf-8"))
            self.data = data if isinstance(data, dict) else {}
        except (OSError, ValueError):
            self.data = {}

    def _deck(self, deck_id):
        return self.data.setdefault(deck_id, {"cards": {}, "log": {}})

    def save(self):
        self.path.parent.mkdir(parents=True, exist_ok=True)
        temporary = self.path.with_name(self.path.name + ".tmp")
        temporary.write_text(json.dumps(self.data, indent=1), encoding="utf-8")
        os.replace(temporary, self.path)

    def rename(self, old_id, new_id):
        if old_id in self.data:
            self.data[new_id] = self.data.pop(old_id)
            self.save()

    def forget(self, deck_id):
        if self.data.pop(deck_id, None) is not None:
            self.save()

    def card_state(self, deck_id, card):
        return self._deck(deck_id)["cards"].get(card.key(), {"box": 0, "due": "", "seen": 0})

    def is_due(self, deck_id, card, today=None):
        due = self.card_state(deck_id, card)["due"]
        return not due or due <= (today or date.today()).isoformat()

    def due_cards(self, deck_id, cards, today=None):
        return [card for card in cards if self.is_due(deck_id, card, today)]

    def rate(self, deck_id, card, rating, today=None):
        """rating is 1 (Again) to 5 (Easy)."""
        today = today or date.today()
        state = self.card_state(deck_id, card)
        box = state["box"]

        if rating == 1:
            box = 0
        elif rating == 2:
            box = max(0, box - 1)
        elif rating >= 4:
            box = min(len(BOX_DAYS) - 1, box + 1)

        # "Again" stays due, so it comes back in the same session and tomorrow
        days = 0 if rating == 1 else max(1, BOX_DAYS[box]) if rating >= 3 else 0
        self._deck(deck_id)["cards"][card.key()] = {
            "box": box,
            "due": (today + timedelta(days=days)).isoformat(),
            "seen": state["seen"] + 1,
        }

        log = self._deck(deck_id)["log"].setdefault(today.isoformat(), [0, 0, 0, 0, 0])
        log[rating - 1] += 1
        return box

    def summary(self, deck_id, cards, today=None):
        """(cards in the deck, cards due now, cards in the top two boxes)."""
        due = len(self.due_cards(deck_id, cards, today))
        strong = sum(1 for card in cards if self.card_state(deck_id, card)["box"] >= 3)
        return len(cards), due, strong

    def last_studied(self, deck_id):
        log = self._deck(deck_id)["log"]
        return max(log) if log else ""


def build_queue(store, deck, only_due=True):
    cards = list(deck.cards)
    if only_due:
        cards = store.due_cards(deck.deck_id, cards)
    random.shuffle(cards)
    # Weakest cards first
    cards.sort(key=lambda card: store.card_state(deck.deck_id, card)["box"])
    return cards


# --------------------------------------------------
# Typing many cards at once
# --------------------------------------------------

def cards_from_text(text):
    """One card per line: question and answer separated by a tab, ' | ' or ' :: '."""
    cards, skipped = [], 0
    for line in text.splitlines():
        if not line.strip():
            continue
        for separator in ("\t", " | ", " :: "):
            if separator in line:
                question, answer = line.split(separator, 1)
                break
        else:
            skipped += 1
            continue
        question, answer = question.strip(), answer.strip()
        if question and answer:
            cards.append(Card(Side([Text(question)]), Side([Text(answer)])))
        else:
            skipped += 1
    return cards, skipped

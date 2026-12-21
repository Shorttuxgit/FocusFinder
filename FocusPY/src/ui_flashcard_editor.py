# --------------------------------------------------
# The flashcard deck editor
#
# Text is edited in Tk Text widgets: bold and italic are tags, list lines start
# with a marker (• or 1.) that is drawn but not saved, and pictures and maths
# sit in the text as small embedded widgets. RichEditor converts between that
# and the card format in flashcards.py.
# --------------------------------------------------

import base64
import copy
import dataclasses
import io
import tkinter as tk
from tkinter import filedialog

import customtkinter as ctk

from FocusPY.src.constants import (
    BG_DARK, BG_SURFACE, BG_CARD, BG_HOVER, BUTTON_HOVER, FG_TEXT, FG_SUBTEXT, FG_ACCENT,
)
from FocusPY.src.flashcards import (
    Card, Side, Text, ListBlock, Image, Maths, cards_from_text, new_resource_id, normalise_side,
    raster_to_svg, save_deck,
)
from FocusPY.src.friend_manager import get_dialog_start_directory
from FocusPY.src.maths_render import draw_maths
from FocusPY.src.ui_common import make_button
from FocusPY.src.ui_flashcard_render import (
    PILImage, make_fonts, configure_text_tags, render_side, fit_height, make_photo,
    placeholder_for_vector,
)

LIST_TAGS = ("ul", "ol")
MAX_BASE64 = 350_000          # the same size limit the Android app uses for one picture

# Buttons in the maths dialog: (label, text to insert). {  } marks where the cursor goes.
MATHS_TEMPLATES = (
    ("a/b", "%over{  }{  }"), ("√", "%sqrt{  }"), ("xⁿ", "%pow{  }{  }"), ("xₙ", "%subs{  }"),
    ("x̄", "%bar{  }"), ("±", "+-"), ("≤", "%lte"), ("≥", "%gte"),
    ("<", "%lt"), (">", "%gt"), ("×", "%cross"), ("%", "%%"),
    ("σ", "%lsigma"), ("ρ", "%rho"), ("∈", "%belongs"), ("ℝ", "%real"),
    ("∪", "%union"), ("∩", "%intersect"), ("[ ]", "%matrix2x2{  }{  }{  }{  }"), ("| |", "%det2x2{  }{  }{  }{  }"),
)


# --------------------------------------------------
# Pictures
# --------------------------------------------------

def prepare_image(path):
    """Read a picture file and return (mime, base64, width, height), shrunk to fit a deck.
    Raises ValueError with a message for the person if it can't be used."""
    if PILImage is None:
        raw = open(path, "rb").read()
        if not (raw.startswith(b"\x89PNG") or raw.startswith(b"GIF8")):
            raise ValueError("Only PNG and GIF pictures can be used here.\nRun the installer and choose Update to add JPEG support.")
        encoded = base64.b64encode(raw).decode("ascii")
        if len(encoded) > MAX_BASE64:
            raise ValueError("This picture is too big to put in a deck.\nRun the installer and choose Update so pictures can be shrunk automatically.")
        probe = tk.PhotoImage(data=encoded)
        return ("image/png" if raw.startswith(b"\x89PNG") else "image/gif"), encoded, probe.width(), probe.height()

    try:
        original = PILImage.open(path)
        original.load()
    except Exception:
        raise ValueError("That file couldn't be read as a picture.") from None

    max_side = 1024
    while True:
        image = original.copy()
        image.thumbnail((max_side, max_side))
        has_alpha = image.mode in ("RGBA", "LA", "PA") or "transparency" in image.info
        buffer = io.BytesIO()
        if has_alpha:
            image.convert("RGBA").save(buffer, "PNG", optimize=True)
            mime = "image/png"
        else:
            image.convert("RGB").save(buffer, "JPEG", quality=82)
            mime = "image/jpeg"
        encoded = base64.b64encode(buffer.getvalue()).decode("ascii")
        if len(encoded) > MAX_BASE64 and max_side > 256:
            max_side = int(max_side * 0.75)
            continue
        return mime, encoded, image.width, image.height


# --------------------------------------------------
# One rich-text box (a question or an answer)
# --------------------------------------------------

class RichEditor:
    def __init__(self, parent, deck, on_change, on_focus, on_edit_maths, on_toast, height=7):
        self.deck = deck
        self.on_change, self.on_focus = on_change, on_focus
        self.on_edit_maths, self.on_toast = on_edit_maths, on_toast
        self.centred = False
        self.objs = {}              # embedded widget path -> Image / Maths item
        self._photos = []
        self._fixing = False

        self.text = tk.Text(
            parent, wrap="word", undo=True, height=height, bg=BG_SURFACE, fg=FG_TEXT,
            insertbackground=FG_TEXT, bd=0, highlightthickness=1, highlightbackground=BG_HOVER,
            highlightcolor=FG_ACCENT, padx=10, pady=8, selectbackground=FG_ACCENT,
            selectforeground=BG_DARK, inactiveselectbackground=BUTTON_HOVER, spacing1=2, spacing3=2,
        )
        self.fonts = make_fonts(self.text, 13)
        configure_text_tags(self.text, self.fonts, indent=26)
        self.text.tag_configure("mark", foreground=FG_SUBTEXT)

        self.text.bind("<<Modified>>", self._modified)
        self.text.bind("<FocusIn>", lambda _e: on_focus(self))
        self.text.bind("<Return>", self._on_return)
        self.text.bind("<BackSpace>", self._on_backspace)
        self.text.bind("<Control-b>", lambda _e: (self.toggle_style("b"), "break")[1])
        self.text.bind("<Control-i>", lambda _e: (self.toggle_style("i"), "break")[1])

    # ---- loading and saving ----

    def clear(self):
        for path in list(self.objs):
            self.objs.pop(path)
        self.text.delete("1.0", "end")
        self._photos = []

    def load(self, side):
        self.clear()
        t = self.text
        last_was_list = False

        for item in side.items:
            if isinstance(item, Text):
                tag = ("b" if item.bold else "") + ("i" if item.italic else "")
                t.insert("end", item.text, (tag,) if tag else ())
                last_was_list = False
            elif isinstance(item, ListBlock):
                if t.get("end-2c", "end-1c") not in ("", "\n"):
                    t.insert("end", "\n")
                kind = "ol" if item.ordered else "ul"
                for entry in item.entries:
                    # (an entry that spans lines in the deck becomes one line here)
                    t.insert("end", entry.replace("\n", " ") + "\n", (kind,))
                last_was_list = True
            else:
                self.embed(item, "end-1c")
                last_was_list = False

        if last_was_list:
            t.delete("end-2c", "end-1c")

        self.set_centred(side.centred)
        self._fix_lists()
        t.edit_reset()
        t.edit_modified(False)

    def to_side(self):
        t = self.text
        items, active = [], set()
        current_list, entry = None, ""

        def add_text(value, bold, italic):
            if not value:
                return
            last = items[-1] if items else None
            if isinstance(last, Text) and last.bold == bold and last.italic == italic:
                last.text += value
            else:
                items.append(Text(value, bold, italic))

        def close_list():
            nonlocal current_list, entry
            if current_list is not None:
                if entry.strip():
                    current_list.entries.append(entry.strip())
                current_list.entries = [e.strip() for e in current_list.entries if e.strip()]
                if current_list.entries:
                    items.append(current_list)
            current_list, entry = None, ""

        for key, value, _index in t.dump("1.0", "end-1c", text=True, tag=True, window=True):
            if key == "tagon":
                active.add(value)
            elif key == "tagoff":
                active.discard(value)
            elif key == "text":
                kind = "ol" if "ol" in active else "ul" if "ul" in active else None
                if kind is None:
                    close_list()
                    add_text(value, "b" in active or "bi" in active, "i" in active or "bi" in active)
                elif "mark" not in active:
                    if current_list is not None and current_list.ordered != (kind == "ol"):
                        close_list()
                    if current_list is None:
                        current_list = ListBlock(kind == "ol", [])
                    parts = value.split("\n")
                    for number, part in enumerate(parts):
                        entry += part
                        if number < len(parts) - 1:
                            current_list.entries.append(entry)
                            entry = ""
                elif current_list is None or current_list.ordered != (kind == "ol"):
                    close_list()
                    current_list = ListBlock(kind == "ol", [])
            elif key == "window":
                if "ul" in active or "ol" in active:
                    continue            # pictures and maths can't be inside list items
                close_list()
                item = self.objs.get(value)
                if item is not None:
                    items.append(item)

        close_list()
        return normalise_side(Side(items, self.centred))

    def set_centred(self, flag):
        self.centred = bool(flag)
        self.text.tag_remove("centre", "1.0", "end")
        if self.centred:
            self.text.tag_add("centre", "1.0", "end")

    # ---- change tracking ----

    def _modified(self, _event):
        if not self.text.edit_modified():
            return
        self.text.edit_modified(False)
        if self.centred:
            self.text.tag_add("centre", "1.0", "end")
        self._fix_lists()
        self.on_change()

    # ---- bold, italic ----

    def _runs(self, start, end):
        """Split a range into runs of identical formatting: [start, end, (bold, italic, in_list)]."""
        t, runs, index = self.text, [], start
        while t.compare(index, "<", end):
            names = set(t.tag_names(index))
            key = ("b" in names or "bi" in names, "i" in names or "bi" in names, bool(names & set(LIST_TAGS)))
            following = t.index(f"{index}+1c")
            if runs and runs[-1][2] == key:
                runs[-1][1] = following
            else:
                runs.append([index, following, key])
            index = following
        return runs

    def toggle_style(self, which):
        t = self.text
        try:
            start, end = t.index("sel.first"), t.index("sel.last")
        except tk.TclError:
            return
        runs = [run for run in self._runs(start, end) if not run[2][2]]
        if not runs:
            return
        position = 0 if which == "b" else 1
        turn_on = not all(run[2][position] for run in runs)

        for first, last, (bold, italic, _in_list) in runs:
            style = [bold, italic]
            style[position] = turn_on
            for name in ("b", "i", "bi"):
                t.tag_remove(name, first, last)
            name = "bi" if all(style) else "b" if style[0] else "i" if style[1] else None
            if name:
                t.tag_add(name, first, last)
        self.on_change()

    # ---- lists ----

    def _list_kind(self, index):
        names = self.text.tag_names(index)
        return "ol" if "ol" in names else "ul" if "ul" in names else None

    def _marker_end(self, line_start):
        t = self.text
        found = t.tag_nextrange("mark", line_start, f"{line_start} lineend+1c")
        return found[1] if found and t.compare(found[0], "==", line_start) else line_start

    def _selected_lines(self):
        t = self.text
        try:
            first, last = t.index("sel.first"), t.index("sel.last")
            if t.compare(last, ">", first) and t.index(f"{last} linestart") == last:
                last = t.index(f"{last}-1c")
        except tk.TclError:
            first = last = t.index("insert")
        return range(int(first.split(".")[0]), int(last.split(".")[0]) + 1)

    def toggle_list(self, ordered):
        t = self.text
        kind = "ol" if ordered else "ul"
        lines = list(self._selected_lines())

        # A line holding a picture or maths can't be a list item
        usable = [n for n in lines if not t.dump(f"{n}.0", f"{n}.0 lineend", window=True)]
        if not usable:
            self.on_toast("Maths and pictures can't go inside a list item")
            return

        all_already = all(self._list_kind(f"{n}.0") == kind for n in usable)
        for n in usable:
            start = f"{n}.0"
            end = f"{n}.0 lineend+1c"
            mark = t.tag_nextrange("mark", start, end)
            if mark:
                t.delete(*mark)
            for name in ("ul", "ol"):
                t.tag_remove(name, start, end)
            if not all_already:
                for name in ("b", "i", "bi"):
                    t.tag_remove(name, start, end)
                t.tag_add(kind, start, end)

        self._fix_lists()
        self.on_change()

    def _remove_list_line(self, line_start):
        t = self.text
        mark = t.tag_nextrange("mark", line_start, f"{line_start} lineend+1c")
        if mark and t.compare(mark[0], "==", line_start):
            t.delete(*mark)
        for name in LIST_TAGS:
            t.tag_remove(name, line_start, f"{line_start} lineend+1c")
        self._fix_lists()

    def _on_return(self, _event):
        t = self.text
        if t.tag_ranges("sel"):
            return None
        line_start = t.index("insert linestart")
        kind = self._list_kind(line_start)
        if kind is None:
            return None

        marker_end = self._marker_end(line_start)
        if not t.get(marker_end, f"{line_start} lineend").strip():
            self._remove_list_line(line_start)      # Enter on an empty item ends the list
            self.on_change()
            return "break"
        if t.compare("insert", "<=", marker_end):
            return "break"                          # Enter inside the marker does nothing

        t.insert("insert", "\n", (kind,))
        new_line = t.index("insert")
        t.tag_add(kind, new_line, f"{new_line} lineend+1c")
        t.insert(new_line, "• ", (kind, "mark"))      # the right number is set by _fix_lists
        self._fix_lists()
        return "break"

    def _on_backspace(self, _event):
        t = self.text
        if t.tag_ranges("sel"):
            return None
        line_start = t.index("insert linestart")
        if self._list_kind(line_start) and t.compare("insert", "<=", self._marker_end(line_start)):
            self._remove_list_line(line_start)      # Backspace at the start of an item un-lists it
            self.on_change()
            return "break"
        return None

    def _fix_lists(self):
        """Make every list line start with the right marker (• or its number)."""
        if self._fixing:
            return
        self._fixing = True
        t = self.text
        try:
            # Markers that ended up away from the start of a list line are removed
            ranges = [str(r) for r in t.tag_ranges("mark")]
            for k in range(len(ranges) - 2, -1, -2):
                first, last = ranges[k], ranges[k + 1]
                at_start = t.compare(first, "==", f"{first} linestart")
                if not at_start or not self._list_kind(first):
                    t.delete(first, last)

            last_line = int(t.index("end-1c").split(".")[0])
            number, previous = 0, None
            for n in range(1, last_line + 1):
                start = f"{n}.0"
                kind = self._list_kind(start)
                number = (number + 1 if previous == "ol" else 1) if kind == "ol" else 0
                previous = kind
                if kind is None:
                    continue
                wanted = "• " if kind == "ul" else f"{number}. "
                found = t.tag_nextrange("mark", start, f"{start} lineend+1c")
                have = t.get(*found) if found and t.compare(found[0], "==", start) else None
                if have != wanted:
                    if have is not None:
                        t.delete(*found)
                    t.insert(start, wanted, (kind, "mark"))
        finally:
            self._fixing = False

    # ---- pictures and maths ----

    def in_list(self):
        return self._list_kind(self.text.index("insert linestart")) is not None

    def embed(self, item, index="insert"):
        """Put a Maths or Image item into the text as a small widget."""
        t = self.text
        if isinstance(item, Maths):
            widget = tk.Canvas(t, bg=BG_SURFACE, highlightthickness=0, bd=0, cursor="hand2")
            draw_maths(widget, item.source, 14, FG_TEXT, BG_SURFACE)
            widget.bind("<Double-Button-1>", lambda _e, i=item, w=widget: self.on_edit_maths(i, w, self.redraw_maths))
        else:
            svg = self.deck.resources.get(item.res_id, "")
            photo = make_photo(t, svg, 220, 140) if svg else None
            if photo is not None:
                self._photos.append(photo)
                widget = tk.Label(t, image=photo, bg=BG_SURFACE, bd=0)
            else:
                widget = placeholder_for_vector(t, item.res_id, FG_TEXT, BG_SURFACE)
        t.window_create(index, window=widget, align="center", padx=2, pady=2)
        self.objs[str(widget)] = item

    def redraw_maths(self, item, canvas):
        draw_maths(canvas, item.source, 14, FG_TEXT, BG_SURFACE)
        self.on_change()

    def insert_item(self, item):
        if self.in_list():
            self.on_toast("Maths and pictures can't go inside a list item")
            return False
        self.embed(item, "insert")
        self.on_change()
        return True


# --------------------------------------------------
# The editor page
# --------------------------------------------------

class DeckEditor:
    def __init__(self, view, window, deck, is_new):
        self.view, self.window, self.root = view, window, view.root
        self.deck = copy.deepcopy(deck)
        self.old_id = None if is_new else deck.deck_id
        self.index = None
        self.dirty = bool(is_new)
        self._selecting = False
        self.previewing = False

        if not self.deck.cards:
            self.deck.cards.append(Card())

        self.frame = ctk.CTkFrame(view.page, fg_color="transparent", corner_radius=0)
        self.build_top()
        self.build_body()
        self.refresh_list()
        self.select(0)

    # ------------------------------------------------------------------
    # Layout
    # ------------------------------------------------------------------

    def build_top(self):
        top = ctk.CTkFrame(self.frame, fg_color=BG_CARD, corner_radius=16)
        top.pack(fill=tk.X, pady=(0, 10))

        first = ctk.CTkFrame(top, fg_color="transparent")
        first.pack(fill=tk.X, padx=14, pady=(12, 4))
        make_button(first, "<< Back", self.request_close, width=84, height=34).pack(side=tk.LEFT)
        make_button(first, "Save", self.save, "primary", width=84, height=34).pack(side=tk.RIGHT)

        self.name_var = tk.StringVar(value=self.deck.name)
        self.name_var.trace_add("write", lambda *_: self.mark_dirty())
        self.name_entry = ctk.CTkEntry(
            first, textvariable=self.name_var, placeholder_text="Deck name", height=34,
            font=("Arial", 14, "bold"), fg_color=BG_SURFACE, border_color=BG_HOVER, text_color=FG_TEXT,
        )
        self.name_entry.pack(side=tk.LEFT, fill=tk.X, expand=True, padx=10)

        self.description_var = tk.StringVar(value=self.deck.description)
        self.description_var.trace_add("write", lambda *_: self.mark_dirty())
        ctk.CTkEntry(
            top, textvariable=self.description_var, placeholder_text="Description (optional)", height=30,
            font=("Arial", 12), fg_color=BG_SURFACE, border_color=BG_HOVER, text_color=FG_TEXT,
        ).pack(fill=tk.X, padx=14, pady=(0, 12))

        for entry_widget in (self.name_entry,):
            entry_widget.bind("<Control-s>", lambda _e: (self.save(), "break")[1])

    def build_body(self):
        body = ctk.CTkFrame(self.frame, fg_color="transparent")
        body.pack(fill=tk.BOTH, expand=True, pady=(0, 8))

        # ---- card list ----
        left = ctk.CTkFrame(body, fg_color=BG_CARD, corner_radius=16, width=240)
        left.pack(side=tk.LEFT, fill=tk.Y, padx=(0, 10))
        left.pack_propagate(False)

        self.count_label = ctk.CTkLabel(left, text="", font=("Arial", 13, "bold"), text_color=FG_ACCENT)
        self.count_label.pack(anchor="w", padx=14, pady=(12, 6))

        list_holder = tk.Frame(left, bg=BG_SURFACE)
        list_holder.pack(fill=tk.BOTH, expand=True, padx=10)
        scrollbar = ctk.CTkScrollbar(list_holder, button_color=BG_HOVER, button_hover_color=BUTTON_HOVER)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.listbox = tk.Listbox(
            list_holder, bg=BG_SURFACE, fg=FG_TEXT, bd=0, highlightthickness=0, activestyle="none",
            selectbackground=FG_ACCENT, selectforeground=BG_DARK, exportselection=False,
            font=("Arial", 11), yscrollcommand=scrollbar.set,
        )
        self.listbox.pack(side=tk.LEFT, fill=tk.BOTH, expand=True)
        scrollbar.configure(command=self.listbox.yview)
        self.listbox.bind("<<ListboxSelect>>", self.on_list_select)

        actions = ctk.CTkFrame(left, fg_color="transparent")
        actions.pack(fill=tk.X, padx=10, pady=(8, 12))
        actions.grid_columnconfigure((0, 1, 2, 3), weight=1, uniform="actions")
        make_button(actions, "Add card", self.add_card, "primary", height=30).grid(row=0, column=0, columnspan=2, padx=(0, 3), sticky="ew")
        make_button(actions, "Bulk add", self.open_bulk_add, height=30).grid(row=0, column=2, columnspan=2, padx=(3, 0), sticky="ew")
        for column, (text, command, kind) in enumerate((
            ("Copy", self.duplicate_card, "secondary"), ("Up", lambda: self.move_card(-1), "secondary"),
            ("Down", lambda: self.move_card(1), "secondary"), ("Del", self.delete_card, "danger"),
        )):
            make_button(
                actions, text, command, kind, height=28, width=10, font=("Arial", 10, "bold")
            ).grid(row=1, column=column, padx=2, pady=(6, 0), sticky="ew")

        # ---- editing area ----
        right = ctk.CTkFrame(body, fg_color=BG_CARD, corner_radius=16)
        right.pack(side=tk.LEFT, fill=tk.BOTH, expand=True)

        toolbar = ctk.CTkFrame(right, fg_color="transparent")
        toolbar.pack(fill=tk.X, padx=12, pady=(12, 6))
        tool = dict(height=30, font=("Arial", 12, "bold"))
        make_button(toolbar, "B", lambda: self.active.toggle_style("b"), width=34, **tool).pack(side=tk.LEFT, padx=(0, 3))
        make_button(toolbar, "I", lambda: self.active.toggle_style("i"), width=34, **{**tool, "font": ctk.CTkFont(family="Arial", size=12, weight="bold", slant="italic")}).pack(side=tk.LEFT, padx=3)
        make_button(toolbar, "• List", lambda: self.active.toggle_list(False), width=62, **tool).pack(side=tk.LEFT, padx=3)
        make_button(toolbar, "1. List", lambda: self.active.toggle_list(True), width=62, **tool).pack(side=tk.LEFT, padx=3)
        make_button(toolbar, "Picture", self.insert_picture, width=66, **tool).pack(side=tk.LEFT, padx=3)
        make_button(toolbar, "Maths", self.insert_maths, width=62, **tool).pack(side=tk.LEFT, padx=3)
        self.preview_button = make_button(toolbar, "Preview", self.toggle_preview, width=78, **tool)
        self.preview_button.pack(side=tk.RIGHT)

        self.editing = ctk.CTkFrame(right, fg_color="transparent")
        self.editing.pack(fill=tk.BOTH, expand=True, padx=12, pady=(0, 12))
        self.editing.grid_columnconfigure(0, weight=1)
        self.editing.grid_rowconfigure((1, 3), weight=1, uniform="editors")

        self.question = self.make_editor("Question", 0)
        self.answer = self.make_editor("Answer", 2)
        self.active = self.question

        # ---- preview (shown instead of the two editors) ----
        self.preview_frame = ctk.CTkFrame(right, fg_color="transparent")
        self.preview_side = "question"
        tabs = ctk.CTkFrame(self.preview_frame, fg_color="transparent")
        tabs.pack(fill=tk.X, pady=(0, 6))
        self.preview_q = make_button(tabs, "Question", lambda: self.show_preview("question"), width=90, height=28)
        self.preview_q.pack(side=tk.LEFT, padx=(0, 4))
        self.preview_a = make_button(tabs, "Answer", lambda: self.show_preview("answer"), width=90, height=28)
        self.preview_a.pack(side=tk.LEFT)
        holder = tk.Frame(self.preview_frame, bg=BG_SURFACE)
        holder.pack(fill=tk.BOTH, expand=True)
        self.preview_fonts = make_fonts(holder, 16)
        self.preview_text = tk.Text(
            holder, wrap="word", bg=BG_SURFACE, fg=FG_TEXT, bd=0, highlightthickness=0, padx=20, pady=14,
            width=44, height=4, cursor="arrow", spacing1=3, spacing3=3,
        )
        configure_text_tags(self.preview_text, self.preview_fonts)
        self.preview_text.pack(expand=True)

    def make_editor(self, title, row):
        header = ctk.CTkFrame(self.editing, fg_color="transparent")
        header.grid(row=row, column=0, sticky="ew", pady=(4 if row else 0, 3))
        ctk.CTkLabel(header, text=title, font=("Arial", 12, "bold"), text_color=FG_SUBTEXT).pack(side=tk.LEFT)

        editor = RichEditor(
            self.editing, self.deck, self.mark_dirty, self.set_active, self.edit_maths, self.window.show_toast,
        )
        editor.text.grid(row=row + 1, column=0, sticky="nsew")
        for sequence in ("<Control-s>",):
            editor.text.bind(sequence, lambda _e: (self.save(), "break")[1])

        centre_var = tk.BooleanVar(value=False)
        editor.centre_var = centre_var

        def toggled():
            editor.set_centred(centre_var.get())
            self.mark_dirty()

        ctk.CTkCheckBox(
            header, text="Centre text", variable=centre_var, command=toggled, font=("Arial", 12),
            text_color=FG_SUBTEXT, fg_color=FG_ACCENT, hover_color=FG_ACCENT, border_color=BG_HOVER,
            checkbox_width=18, checkbox_height=18,
        ).pack(side=tk.RIGHT)
        return editor

    def set_active(self, editor):
        self.active = editor

    def mark_dirty(self):
        self.dirty = True

    # ------------------------------------------------------------------
    # The card list
    # ------------------------------------------------------------------

    def card_label(self, number, card):
        preview = card.question.plain().replace("\n", " ")
        if len(preview) > 26:
            preview = preview[:25] + "…"
        return f"{number}.  {preview or '(empty)'}"

    def refresh_list(self):
        self.listbox.delete(0, "end")
        for number, card in enumerate(self.deck.cards, 1):
            self.listbox.insert("end", self.card_label(number, card))
        total = len(self.deck.cards)
        self.count_label.configure(text=f"{total} card{'s' if total != 1 else ''}")
        if self.index is not None and self.index < total:
            self._selecting = True
            self.listbox.selection_clear(0, "end")
            self.listbox.selection_set(self.index)
            self.listbox.see(self.index)
            self._selecting = False

    def on_list_select(self, _event):
        if self._selecting:
            return
        chosen = self.listbox.curselection()
        if chosen and chosen[0] != self.index:
            self.select(chosen[0])

    def commit(self):
        """Store what is in the two editors into the current card."""
        if self.index is None or self.index >= len(self.deck.cards):
            return
        card = self.deck.cards[self.index]
        card.question = self.question.to_side()
        card.answer = self.answer.to_side()
        self._selecting = True
        self.listbox.delete(self.index)
        self.listbox.insert(self.index, self.card_label(self.index + 1, card))
        self.listbox.selection_set(self.index)
        self._selecting = False

    def select(self, index):
        if self.index is not None:
            self.commit()
        self.index = max(0, min(index, len(self.deck.cards) - 1))
        card = self.deck.cards[self.index]
        for editor, side in ((self.question, card.question), (self.answer, card.answer)):
            editor.load(side)
            editor.centre_var.set(side.centred)
        self.refresh_list()
        if self.previewing:
            self.show_preview(self.preview_side)

    # ---- card actions ----

    def add_card(self):
        self.commit()
        self.deck.cards.append(Card())
        self.mark_dirty()
        self.index = None
        self.select(len(self.deck.cards) - 1)
        self.question.text.focus_set()

    def duplicate_card(self):
        self.commit()
        self.deck.cards.insert(self.index + 1, copy.deepcopy(self.deck.cards[self.index]))
        self.mark_dirty()
        target = self.index + 1
        self.index = None
        self.select(target)

    def move_card(self, step):
        self.commit()
        target = self.index + step
        if not 0 <= target < len(self.deck.cards):
            return
        cards = self.deck.cards
        cards[self.index], cards[target] = cards[target], cards[self.index]
        self.mark_dirty()
        self.index = target
        self.refresh_list()

    def delete_card(self):
        self.commit()
        card = self.deck.cards[self.index]

        def remove():
            del self.deck.cards[self.index]
            if not self.deck.cards:
                self.deck.cards.append(Card())
            self.mark_dirty()
            target = min(self.index, len(self.deck.cards) - 1)
            self.index = None
            self.select(target)

        if card.question.is_empty() and card.answer.is_empty():
            remove()
        else:
            self.window.show_confirm("Delete card", "Delete this card?", remove, "Delete")

    # ------------------------------------------------------------------
    # Pictures, maths, bulk add
    # ------------------------------------------------------------------

    def insert_picture(self):
        path = filedialog.askopenfilename(
            parent=self.root, title="Insert picture", initialdir=get_dialog_start_directory(),
            filetypes=[("Pictures", "*.png *.jpg *.jpeg *.gif *.bmp *.webp"), ("All files", "*.*")],
        )
        if not path:
            return
        try:
            mime, encoded, width, height = prepare_image(path)
        except (ValueError, OSError) as error:
            self.window.show_message("Picture problem", str(error), is_error=True)
            return

        res_id = new_resource_id(self.deck)
        self.deck.resources[res_id] = raster_to_svg(mime, encoded, width, height)
        if not self.active.insert_item(Image(res_id, width, height)):
            del self.deck.resources[res_id]

    def insert_maths(self):
        if self.active.in_list():
            self.window.show_toast("Maths and pictures can't go inside a list item")
            return
        editor = self.active
        self.open_maths_dialog("", lambda source: editor.insert_item(Maths(source)))

    def edit_maths(self, item, canvas, redraw):
        def done(source):
            item.source = source
            redraw(item, canvas)
        self.open_maths_dialog(item.source, done)

    def open_maths_dialog(self, initial, on_done):
        entry, card = self.window.push_overlay(540)
        ctk.CTkLabel(card, text="Maths", font=("Arial", 17, "bold"), text_color=FG_ACCENT).pack(pady=(16, 2))
        ctk.CTkLabel(
            card, font=("Arial", 12), text_color=FG_SUBTEXT, wraplength=480, justify="center",
            text="Write the expression, using the buttons for templates.\nPut a value inside each pair of braces, like %over{ 1 }{ 2 }.",
        ).pack(padx=20, pady=(0, 8))

        field = ctk.CTkEntry(
            card, height=36, font=("Arial", 14), fg_color=BG_SURFACE, border_color=BG_HOVER, text_color=FG_TEXT,
            placeholder_text="e.g. x = %over{ 1 }{ 2 }",
        )
        field.pack(fill=tk.X, padx=24)
        field.insert(0, initial)

        # Live preview
        holder = tk.Frame(card, bg=BG_SURFACE, height=96)
        holder.pack(fill=tk.X, padx=24, pady=10)
        holder.pack_propagate(False)
        canvas = tk.Canvas(holder, bg=BG_SURFACE, highlightthickness=0, bd=0)
        canvas.place(relx=0.5, rely=0.5, anchor="center")

        def update_preview(_event=None):
            source = field.get().strip()
            if source:
                draw_maths(canvas, source, 20, FG_TEXT, BG_SURFACE)
            else:
                canvas.delete("all")
                canvas.configure(width=1, height=1)

        def add_template(template):
            position = field.index("insert")
            before = field.get()[:position]
            prefix = " " if before and before[-1] not in " {" else ""
            field.insert(position, prefix + template + ("" if "{" in template else " "))
            slot = template.find("{  }")
            field.icursor(position + len(prefix) + (slot + 2 if slot >= 0 else len(template) + 1))
            field.focus_set()
            update_preview()

        grid = ctk.CTkFrame(card, fg_color="transparent")
        grid.pack(padx=24)
        for number, (label, template) in enumerate(MATHS_TEMPLATES):
            make_button(
                grid, label, lambda t=template: add_template(t), width=48, height=30, font=("Arial", 13, "bold"),
            ).grid(row=number // 10, column=number % 10, padx=2, pady=2)

        def accept(_event=None):
            source = field.get().strip()
            if not source:
                return
            self.window.close_overlay(entry)
            on_done(source)

        row = ctk.CTkFrame(card, fg_color="transparent")
        row.pack(fill=tk.X, padx=24, pady=(12, 18))
        make_button(row, "Cancel", lambda: self.window.close_overlay(entry)).pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(0, 4))
        make_button(row, "Update" if initial else "Insert", accept, "primary").pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(4, 0))

        field.bind("<KeyRelease>", update_preview)
        field.bind("<Return>", accept)
        field.focus_set()
        update_preview()

    def open_bulk_add(self):
        entry, card = self.window.push_overlay(560)
        ctk.CTkLabel(card, text="Bulk add cards", font=("Arial", 17, "bold"), text_color=FG_ACCENT).pack(pady=(16, 2))
        ctk.CTkLabel(
            card, font=("Arial", 12), text_color=FG_SUBTEXT, wraplength=500, justify="center",
            text="One card per line: the question, then the answer, separated by a tab,\n \" | \" or \" :: \".  (You can paste straight from a spreadsheet.)",
        ).pack(padx=20, pady=(0, 8))

        box = ctk.CTkTextbox(
            card, height=220, font=("Arial", 12), fg_color=BG_SURFACE, text_color=FG_TEXT,
            border_width=1, border_color=BG_HOVER, wrap="none",
        )
        box.pack(fill=tk.X, padx=24)
        box.focus_set()

        def add():
            cards, skipped = cards_from_text(box.get("1.0", "end"))
            self.window.close_overlay(entry)
            if not cards:
                self.window.show_toast("No cards found. Check the separator on each line.", is_error=True)
                return
            self.commit()
            first_new = len(self.deck.cards)
            # A lone empty card (a fresh deck) is replaced rather than kept
            if len(self.deck.cards) == 1 and self.deck.cards[0].question.is_empty() and self.deck.cards[0].answer.is_empty():
                self.deck.cards.clear()
                first_new = 0
            self.deck.cards.extend(cards)
            self.mark_dirty()
            self.index = None
            self.select(first_new)
            note = f" ({skipped} line{'s' if skipped != 1 else ''} skipped)" if skipped else ""
            self.window.show_toast(f"Added {len(cards)} card{'s' if len(cards) != 1 else ''}{note}")

        row = ctk.CTkFrame(card, fg_color="transparent")
        row.pack(fill=tk.X, padx=24, pady=(12, 18))
        make_button(row, "Cancel", lambda: self.window.close_overlay(entry)).pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(0, 4))
        make_button(row, "Add cards", add, "primary").pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(4, 0))

    # ------------------------------------------------------------------
    # Preview
    # ------------------------------------------------------------------

    def toggle_preview(self):
        if self.previewing:
            self.previewing = False
            self.preview_frame.pack_forget()
            self.editing.pack(fill=tk.BOTH, expand=True, padx=12, pady=(0, 12))
            self.preview_button.configure(text="Preview")
        else:
            self.commit()
            self.previewing = True
            self.editing.pack_forget()
            self.preview_frame.pack(fill=tk.BOTH, expand=True, padx=12, pady=(0, 12))
            self.preview_button.configure(text="Editing")
            self.show_preview("question")

    def show_preview(self, which):
        self.preview_side = which
        card = self.deck.cards[self.index]
        side = card.question if which == "question" else card.answer
        render_side(self.preview_text, side, self.deck, self.preview_fonts, FG_TEXT, BG_SURFACE, maths_size=16)
        fit_height(self.preview_text, max_lines=12)
        for button, name in ((self.preview_q, "question"), (self.preview_a, "answer")):
            active = name == which
            button.configure(fg_color=FG_ACCENT if active else BG_HOVER, text_color=BG_DARK if active else FG_TEXT)

    # ------------------------------------------------------------------
    # Saving and leaving
    # ------------------------------------------------------------------

    def save(self):
        name = self.name_var.get().strip()
        if not name:
            self.window.show_toast("Give the deck a name first", is_error=True)
            self.name_entry.focus_set()
            return False

        self.commit()
        cards = [c for c in self.deck.cards if not (c.question.is_empty() and c.answer.is_empty())]
        to_save = dataclasses.replace(
            self.deck, name=name, description=self.description_var.get().strip(), cards=cards,
        )
        try:
            self.old_id = save_deck(to_save, self.old_id)
        except OSError as error:
            self.window.show_message("Save failed", f"Could not save the deck:\n{error}", is_error=True)
            return False

        self.deck.name = name
        self.dirty = False
        self.window.show_toast(f"Saved {name} ({len(cards)} card{'s' if len(cards) != 1 else ''})")
        return True

    def request_close(self):
        if self.dirty:
            self.window.show_dialog(
                "Unsaved changes", "Save your changes to this deck before leaving?",
                [("Cancel", "secondary", None), ("Discard", "danger", self.leave),
                 ("Save", "primary", lambda: self.save() and self.leave())],
            )
        else:
            self.leave()

    def leave(self):
        self.view.close_editor()

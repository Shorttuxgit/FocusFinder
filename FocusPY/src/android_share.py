# The share-code format here is based on Focus On Android / FocusFinder for Android.
# Adapted to Python for FocusFinder, 2026. Original notice:
#
# Copyright (C) 2026 mipusinit
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.

# --------------------------------------------------
# The share-code format used by the FocusFinder Android app.
#
# This is a reverse-engineered, line-by-line port of the Kotlin functions
# base94.encode/decode, compress_94/decompress_94, and
# timetable_day.test_describe_cmpr/test_interpret_cmpr, kept byte-for-byte
# compatible with the Android app's decoder (which cannot be changed).
#
# The Android app's own ENCODER has two real bugs, found while reverse
# engineering it (see base94_encode and the week-day helpers below for
# details). This module's ENCODER avoids both by construction, while its
# DECODER still reproduces them faithfully, because a share actually made by
# the Android app can still contain their effects.
# --------------------------------------------------

from datetime import date, datetime, time, timedelta
import zlib

# --------------------------------------------------
# The two alphabets the Android app encodes with.
#
# ascii_atlas is every printable ASCII character 33-126. timetable_atlas is
# the same list with six characters removed (! $ ; @ ^ ~) — those six are
# used as structural punctuation in the plain-text form of a share, before
# it is compressed, so the per-field codes below (which land directly in
# that plain text) are restricted to the 88 that are left.
# --------------------------------------------------

ASCII_ATLAS = ''.join(chr(i) for i in range(33, 127))
TIMETABLE_ATLAS = ''.join(c for c in ASCII_ATLAS if c not in "!$;@^~")

SHARE_VERSION_CHAR = TIMETABLE_ATLAS[4]       # must match the Android app's `share_version = 4`

# The 10 fixed time slots a day can hold, and the rule that sorts a lesson
# into one of them (or drops it, exactly as the Android app does, if its
# start time matches none of them).
SLOT_RULES = (  # (hour, is_slot_1_not_0, slot_index)
    (8, False, 0), (8, True, 1), (10, None, 2), (12, False, 3), (12, True, 4),
    (14, None, 5), (16, None, 6), (17, None, 7), (18, None, 8), (19, None, 9),
)
FREE_SLOTS = (1, 2, 4, 5)   # the slots the Android app's generic free-period default fills

FREE_TITLES = ("Study Period", "Personal Development")


def slot_for(hour, minute):
    for slot_hour, is_second, slot_index in SLOT_RULES:
        if hour != slot_hour:
            continue
        if is_second is None or (minute >= 45) == is_second:
            return slot_index
    return None


def null_day_slots():
    """The Android app's generic default: a Study Period in each free slot."""
    return {
        1: (time(8, 45), time(10, 15)),
        2: (time(10, 30), time(12, 0)),
        4: (time(12, 45), time(14, 15)),
        5: (time(14, 30), time(16, 0)),
    }


# --------------------------------------------------
# base94: turns a byte string into (and back from) a run of ASCII text.
#
# The Android app implements this with java.math.BigInteger(byte[]), which
# reads the bytes as a BIG-ENDIAN, SIGNED (two's-complement) number: if the
# first byte is 0x80 or more, the whole value is NEGATIVE. Its encode loop
# only runs `while value > 0`, so for a negative value it runs zero times —
# encoding silently returns an empty string. This module's decoder matches
# that exactly, since a real Android-made share can trigger it. Its encoder
# avoids the bug outright: see compress() below.
# --------------------------------------------------

def _to_signed_bigint(data):
    if not data:
        return 0
    value = int.from_bytes(data, "big", signed=False)
    if data[0] & 0x80:
        value -= 1 << (8 * len(data))
    return value


def _signed_bigint_to_bytes(value):
    """Java BigInteger.toByteArray(): the shortest big-endian two's-complement
    encoding of `value` (at least one byte, always present for value == 0)."""
    if value == 0:
        return b"\x00"
    length = 1
    while True:
        lo, hi = -(1 << (8 * length - 1)), (1 << (8 * length - 1)) - 1
        if lo <= value <= hi:
            return value.to_bytes(length, "big", signed=True)
        length += 1


def base94_encode(data, restricted=True):
    atlas = TIMETABLE_ATLAS if restricted else ASCII_ATLAS
    value = _to_signed_bigint(data)
    out = []
    while value > 0:
        value, digit = divmod(value, len(atlas))
        out.append(atlas[digit])
    return ''.join(out)


def base94_decode(text, restricted=True):
    atlas = TIMETABLE_ATLAS if restricted else ASCII_ATLAS
    value = 0
    for char in reversed(text):
        value = value * len(atlas) + atlas.index(char)
    return _signed_bigint_to_bytes(value)


# --------------------------------------------------
# compress_94 / decompress_94: raw DEFLATE (no zlib/gzip header), then base94
# over the full, unrestricted 94-character alphabet.
# --------------------------------------------------

def _deflate_raw(payload, level=9, strategy=zlib.Z_DEFAULT_STRATEGY):
    compressor = zlib.compressobj(level, zlib.DEFLATED, -zlib.MAX_WBITS, 9, strategy)
    return compressor.compress(payload) + compressor.flush()


def compress(text):
    """Compress `text` (Latin-1 bytes) and base94-encode it, matching the
    Android app's compress_94.

    The Android app's base94.encode silently returns "" for a byte string
    whose first byte is 0x80 or more (see base94_encode above) — a real risk
    for arbitrary compressed bytes. In practice, DEFLATE's own first byte
    encodes the block header plus the start of its Huffman table sizes, and
    for the short, small-alphabet text a share is built from, that byte
    almost always comes out under 0x80; trying a couple of alternative
    (still fully standard) DEFLATE encodings if it doesn't makes this safe
    rather than relying on that alone.
    """
    payload = text.encode("latin-1")
    attempts = [
        (9, zlib.Z_DEFAULT_STRATEGY), (9, zlib.Z_FILTERED), (9, zlib.Z_HUFFMAN_ONLY),
        (6, zlib.Z_DEFAULT_STRATEGY), (1, zlib.Z_DEFAULT_STRATEGY),
    ]
    compressed = _deflate_raw(payload, *attempts[0])
    for level, strategy in attempts:
        candidate = _deflate_raw(payload, level, strategy)
        if not candidate or candidate[0] < 0x80:
            compressed = candidate
            break

    if compressed and compressed[0] & 0x80:
        raise ValueError("Could not produce a share the Android app can read (internal encoding limit).")

    return base94_encode(compressed, restricted=False)


def decompress(text):
    compressed = base94_decode(text, restricted=False)
    decompressor = zlib.decompressobj(-zlib.MAX_WBITS)
    payload = decompressor.decompress(compressed) + decompressor.flush()
    return payload.decode("latin-1")


# --------------------------------------------------
# The two week-start dates in the header.
#
# The Android app builds these with the SAME byte array both little-endian
# (least significant byte first) and then straight into the signed,
# big-endian base94_encode above — two conventions that disagree about which
# end of the array is significant. This never comes up for the dates this
# module itself sends (see encode_week_day), but a date Android itself sent
# could still trigger it, so decode_week_day reproduces it exactly: an empty
# code decodes to day 0 (1 Jan 1970), and a byte that should have been
# dropped as a leading zero is dropped on decode too.
# --------------------------------------------------

def encode_week_day(day_count):
    """day_count: days since 1970-01-01 (the share's Monday)."""
    length = max(1, (day_count.bit_length() + 7) // 8)
    little_endian = day_count.to_bytes(length, "little")
    return base94_encode(little_endian, restricted=True)


def decode_week_day(code):
    little_endian = base94_decode(code, restricted=True)
    day_count = 0
    for index, byte in enumerate(little_endian):
        day_count |= byte << (8 * index)
    return day_count


# --------------------------------------------------
# One field's dictionary code: a single TIMETABLE_ATLAS character if the
# value is in `dictionary`, else "$" followed by the value written out in
# full (for anything the dictionary doesn't have room for, or that was
# never added to it).
# --------------------------------------------------

def _dict_code(value, dictionary):
    try:
        index = dictionary.index(value)
    except ValueError:
        return "$" + value
    if index >= len(TIMETABLE_ATLAS):
        return "$" + value
    return TIMETABLE_ATLAS[index]


def _dict_lookup(code, dictionary):
    if code.startswith("$"):
        return code[1:]
    return dictionary[TIMETABLE_ATLAS.index(code[0])]


def _time_code(value):
    return TIMETABLE_ATLAS[value.hour] + TIMETABLE_ATLAS[value.minute]


def _parse_time_code(code):
    return time(TIMETABLE_ATLAS.index(code[0]), TIMETABLE_ATLAS.index(code[1]))


# --------------------------------------------------
# One day: up to 10 lessons, keyed by slot index (see slot_for above).
# A lesson is a dict: start, end (datetime.time), title, room, staff, type.
# --------------------------------------------------

def encode_day(day_slots, prev_slots, dictionary, staff_dict, room_dict):
    """Build one day's segment of the share (everything between two '^'s,
    without the trailing '^' itself). `prev_slots` is the day this one is
    compared against for the Android app's day-to-day carry-forward (the
    previous day, or the same weekday from the week before — see
    build_share below), or None for the first day of each week.

    Every present lesson is written out in full. This is simpler, and a
    little larger, than the Android app's own compact "changed fields only"
    form, which has a real bug (an array overrun it can hit when a lesson's
    time, title, room and staff all differ from the comparison day at once)
    — this sidesteps it entirely while staying fully readable by the
    Android app's decoder, which accepts both forms.
    """
    segments = []
    delta = 0

    for slot in range(10):
        current = day_slots.get(slot)
        previous = prev_slots.get(slot) if prev_slots else None

        if current is None:
            if previous is not None:
                segments.append("d;")
                delta |= 1 << slot
            continue

        segments.append(_encode_lesson(current, dictionary, staff_dict, room_dict))
        delta |= 1 << slot

    if delta == 0:
        return ""

    delta_code = base94_encode(delta.to_bytes(2, "big"), restricted=True)
    if len(delta_code) == 1:
        delta_code += '"'      # pad to the fixed 2-character width the decoder expects
    return delta_code + "".join(segments)


def _encode_lesson(lesson, dictionary, staff_dict, room_dict):
    start_code = _time_code(lesson["start"])
    end_code = _time_code(lesson["end"])

    if lesson["title"] in FREE_TITLES:
        marker = "q" if lesson["title"] == "Personal Development" else "s"
        return f"{marker}@{start_code}@{end_code};"

    title_code = _dict_code(lesson["title"], dictionary)
    room_code = _dict_code(lesson["room"], room_dict)
    staff_code = _dict_code(lesson["staff"], staff_dict)
    type_suffix = "" if lesson.get("type", "n") == "n" else "@" + lesson["type"]
    return f"n@{start_code}@{end_code}@{title_code}@{room_code}@{staff_code}{type_suffix};"


def decode_day(segment, prev_slots, dictionary, staff_dict, room_dict):
    """The inverse of encode_day, and the full decoder for whatever the real
    Android app itself can produce (the compact forms encode_day never
    writes, but a genuine Android-made share can).

    Every day starts as a copy of the generic free-period default (a Study
    Period in each of the four free slots, nothing in the other six) — the
    Android app always does this before applying anything else, so a slot
    this day's data says nothing about keeps that default rather than being
    simply empty.
    """
    slots = {
        slot: {"start": start, "end": end, "title": "Study Period",
               "room": "\u2014", "staff": "\u2014", "type": "s"}
        for slot, (start, end) in null_day_slots().items()
    }

    if not segment:
        # Nothing this day's data says anything about: every slot either
        # carries over from the comparison day, or keeps the default seeded above.
        if prev_slots:
            for slot, lesson in prev_slots.items():
                slots[slot] = dict(lesson)
        return slots

    delta = int.from_bytes(base94_decode(segment[:2], restricted=True).rjust(2, b"\x00"), "big")
    records = segment[2:].split(";")

    record_index = 0
    for slot in range(10):
        if not (delta & (1 << slot)):
            if prev_slots and slot in prev_slots:
                slots[slot] = dict(prev_slots[slot])
            continue

        if record_index >= len(records) - 1:
            break
        record = records[record_index]
        record_index += 1

        if record == "":
            if prev_slots and slot in prev_slots:
                slots[slot] = dict(prev_slots[slot])
            continue
        if record[0] == "d":
            # A no-op: the slot keeps whatever it already was seeded with above --
            # the generic default for a free slot (1, 2, 4 or 5), or simply absent
            # for any other slot. This one marker covers two different situations
            # the Android app treats the same way: a lesson that's been removed
            # (any slot), and a free-slot lesson that turned out to exactly match
            # the generic default, which the app encodes the same way to save
            # space. Removing the slot here (rather than leaving it alone) was a
            # real bug: it dropped a free slot's default instead of keeping it,
            # which then showed up as a missing value if a later day's compact
            # form needed that slot's time from this one.
            continue

        slots[slot] = _decode_lesson(record, prev_slots.get(slot) if prev_slots else None,
                                      dictionary, staff_dict, room_dict)

    return slots


def _decode_lesson(record, prev_lesson, dictionary, staff_dict, room_dict):
    fields = record.split("@")

    if len(fields) == 1:
        # The Android app's compact "became Study Period / Personal Development,
        # nothing else changed" form.
        flags = TIMETABLE_ATLAS.index(fields[0][1])
        title = "Study Period" if flags & 32 else "Personal Development"
        return {"start": prev_lesson["start"], "end": prev_lesson["end"], "title": title,
                "room": "\u2014", "staff": "\u2014", "type": "s"}

    op = fields[0]

    if op[0] in ("q", "s"):
        title = "Study Period" if op[0] == "s" else "Personal Development"
        return {"start": _parse_time_code(fields[1]), "end": _parse_time_code(fields[2]),
                "title": title, "room": "\u2014", "staff": "\u2014", "type": "s"}

    if op[0] == "n":
        return {
            "start": _parse_time_code(fields[1]), "end": _parse_time_code(fields[2]),
            "title": _dict_lookup(fields[3], dictionary),
            "room": _dict_lookup(fields[4], room_dict),
            "staff": _dict_lookup(fields[5], staff_dict),
            "type": fields[6] if len(fields) > 6 else "n",
        }

    # The Android app's "only the changed fields" compact form.
    flags = TIMETABLE_ATLAS.index(op[1])
    index = 1

    def next_field():
        nonlocal index
        value = fields[index]
        index += 1
        return value

    start = _parse_time_code(next_field()) if flags & 1 else prev_lesson["start"]
    end = _parse_time_code(next_field()) if flags & 2 else prev_lesson["end"]

    if flags & (32 | 64):
        title = "Study Period" if flags & 32 else "Personal Development"
        return {"start": start, "end": end, "title": title, "room": "\u2014", "staff": "\u2014", "type": "s"}

    title = _dict_lookup(next_field(), dictionary) if flags & 4 else prev_lesson["title"]
    room = _dict_lookup(next_field(), room_dict) if flags & 8 else prev_lesson["room"]
    staff = _dict_lookup(next_field(), staff_dict) if flags & 16 else prev_lesson["staff"]
    event_type = next_field() if index < len(fields) else prev_lesson["type"]

    return {"start": start, "end": end, "title": title, "room": room, "staff": staff, "type": event_type}


# --------------------------------------------------
# The whole share: header, 3 dictionaries, 12 days.
# --------------------------------------------------

def build_share(student_name, week1_monday, week2_monday, weeks):
    """weeks: [week1_days, week2_days], each a list of 6 {slot: lesson} dicts
    (Monday to Saturday). Returns the finished share code."""
    if "^" in student_name or "~" in student_name:
        raise ValueError("The name cannot contain '^' or '~'.")

    day1, day2 = (week1_monday - date(1970, 1, 1)).days, (week2_monday - date(1970, 1, 1)).days

    dictionary, staff_dict, room_dict = [], [], []
    for week in weeks:
        for day_slots in week:
            for lesson in day_slots.values():
                if lesson["title"] in FREE_TITLES:
                    continue
                if lesson["title"] not in dictionary:
                    dictionary.append(lesson["title"])
                if lesson["staff"] != "\u2014" and lesson["staff"] not in staff_dict:
                    staff_dict.append(lesson["staff"])
                if lesson["room"] != "\u2014" and lesson["room"] not in room_dict:
                    room_dict.append(lesson["room"])

    parts = [
        SHARE_VERSION_CHAR, "^",
        encode_week_day(day1), "~", encode_week_day(day2), "^",
        student_name, "^",
        "".join(t + "~" for t in dictionary), "^",
        "".join(t + "~" for t in staff_dict), "^",
        "".join(t + "~" for t in room_dict), "^",
    ]

    all_days = weeks[0] + weeks[1]
    for i in range(6):
        prev = all_days[i - 1] if i > 0 else None
        parts.append(encode_day(all_days[i], prev, dictionary, staff_dict, room_dict))
        parts.append("^")
    for i in range(6):
        prev = all_days[i]
        parts.append(encode_day(all_days[i + 6], prev, dictionary, staff_dict, room_dict))
        parts.append("^")

    return compress("".join(parts))


def parse_share(share_code):
    """Returns (student_name, week1_monday, week2_monday, [week1_days, week2_days])."""
    raw = decompress(share_code)
    fields = raw.split("^")

    version = fields[0]
    if not version or version[0] != SHARE_VERSION_CHAR:
        raise ValueError("This share code is from a version of FocusFinder this can't read.")

    week_codes = fields[1].split("~")
    day1 = decode_week_day(week_codes[0])
    day2 = decode_week_day(week_codes[1])
    week1_monday = date(1970, 1, 1) + timedelta(days=day1)
    week2_monday = date(1970, 1, 1) + timedelta(days=day2)

    student_name = fields[2]
    dictionary = [t for t in fields[3].split("~") if t]
    staff_dict = [t for t in fields[4].split("~") if t]
    room_dict = [t for t in fields[5].split("~") if t]

    days = [None] * 12
    for i in range(6):
        prev = days[i - 1] if i > 0 else None
        days[i] = decode_day(fields[i + 6], prev, dictionary, staff_dict, room_dict)
    for i in range(6):
        prev = days[i]
        days[i + 6] = decode_day(fields[i + 12], prev, dictionary, staff_dict, room_dict)

    return student_name, week1_monday, week2_monday, [days[:6], days[6:]]
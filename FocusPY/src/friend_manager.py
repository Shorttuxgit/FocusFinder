# --------------------------------------------------
# Friends: share codes, import / export files and saved friend timetables.
#
# The share code itself (the part that has to match the Android app exactly)
# lives in android_share.py. This file converts between that format and
# FocusPY's own event shape, and handles everything around it: files,
# friends storage, and the older "FF1:" codes from before this rewrite.
# --------------------------------------------------

import os
import json
import re
import shlex

from pathlib import Path
from datetime import date, datetime, time, timedelta

from FocusPY.src.constants import FRIENDS_FILE
from FocusPY.src import android_share


# --------------------------------------------------
# Date handling
# --------------------------------------------------

def parse_datetime(value, fallback_date=None):
    # Accepts a full ISO date-time, or just a time of day plus a fallback date
    value = str(value).strip()

    try:
        dt = datetime.fromisoformat(value.replace("Z", "+00:00"))
        if dt.tzinfo is not None:
            dt = dt.astimezone().replace(tzinfo=None)
        return dt
    except ValueError:
        pass

    try:
        parsed_time = time.fromisoformat(value)
        if fallback_date is None:
            raise ValueError("A reference date is required.")
        return datetime.combine(fallback_date, parsed_time)
    except ValueError:
        raise ValueError(f"Invalid date/time: {value}")


def get_reference_date(events, reference_date=None):
    """Monday of the week to share: the given date's week, else the earliest event's week."""
    if reference_date is not None:
        if isinstance(reference_date, str):
            reference_date = date.fromisoformat(reference_date)
        if isinstance(reference_date, datetime):
            reference_date = reference_date.date()
        if not isinstance(reference_date, date):
            raise ValueError("Invalid reference date.")
        return reference_date - timedelta(days=reference_date.weekday())

    dates = []
    for event in events:
        try:
            dates.append(parse_datetime(event.get("start", "")).date())
        except (ValueError, TypeError, AttributeError):
            continue

    earliest = min(dates) if dates else date.today()
    return earliest - timedelta(days=earliest.weekday())


# --------------------------------------------------
# FocusPY events <-> the Android app's {slot: lesson} days
# --------------------------------------------------

def _events_to_week_days(events, monday):
    """The 6 Monday-Saturday days (Sunday has no slots) starting on `monday`,
    each a {slot_index: lesson} dict, built from whichever of `events` fall
    on those dates.

    A lesson that doesn't start at one of the Android app's 10 fixed times
    (see android_share.SLOT_RULES) has nowhere to go in the share and is left
    out, the same as the Android app's own sharing does.
    """
    days = [{} for _ in range(6)]

    for event in events:
        try:
            start = parse_datetime(event.get("start", ""))
            end = parse_datetime(event.get("end", ""), start.date())
        except (ValueError, TypeError, AttributeError):
            continue

        day_offset = (start.date() - monday).days
        if not 0 <= day_offset < 6:
            continue

        slot = android_share.slot_for(start.hour, start.minute)
        if slot is None:
            continue

        title = str(event.get("title", "N/A") or "N/A").strip()
        room = str(event.get("room", "") or "").strip() or "\u2014"
        staff = str(event.get("staff", "") or "").strip() or "\u2014"

        for value in (title, room, staff):
            if any(char in value for char in "@;^~$"):
                raise ValueError(f"Reserved character in event field: {value}")

        days[day_offset][slot] = {
            "start": start.time(), "end": end.time(),
            "title": title, "room": room, "staff": staff, "type": "n",
        }

    return days


def _week_days_to_events(week_days, monday):
    events = []
    for day_offset, day_slots in enumerate(week_days):
        day_date = monday + timedelta(days=day_offset)
        for lesson in day_slots.values():
            start = datetime.combine(day_date, lesson["start"])
            end = datetime.combine(day_date, lesson["end"])
            if end <= start:
                end += timedelta(days=1)
            events.append({
                "title": lesson["title"],
                "start": start.isoformat(timespec="seconds"),
                "end": end.isoformat(timespec="seconds"),
                "room": lesson["room"],
                "staff": lesson["staff"],
            })
    return events


# --------------------------------------------------
# Share code conversion
# --------------------------------------------------

def encode_timetable_string(student_name, events, reference_date=None):
    student_name = str(student_name).strip()

    week1_monday = get_reference_date(events, reference_date)
    week2_monday = week1_monday + timedelta(days=7)

    week1_days = _events_to_week_days(events, week1_monday)
    week2_days = _events_to_week_days(events, week2_monday)

    return android_share.build_share(student_name, week1_monday, week2_monday, [week1_days, week2_days])


def decode_android_timetable(share_string):
    student_name, week1_monday, week2_monday, (week1_days, week2_days) = android_share.parse_share(share_string)

    events = _week_days_to_events(week1_days, week1_monday)
    events += _week_days_to_events(week2_days, week2_monday)

    return student_name, events


# --------------------------------------------------
# Legacy share support ("FF1:" codes from before this file used the real
# Android format). Kept only so a friend saved under the old scheme can
# still be re-imported; new shares never use it.
# --------------------------------------------------

def decode_legacy_timetable(share_string):
    import base64
    import gzip
    import zlib

    encoded_part = share_string[4:].strip()
    compressed = base64.b85decode(encoded_part.encode("ascii"))

    if compressed.startswith(b"\x1f\x8b"):
        json_bytes = gzip.decompress(compressed)
    else:
        json_bytes = zlib.decompress(compressed)

    payload = json.loads(json_bytes.decode("utf-8"))
    return payload.get("name", "Unknown"), payload.get("events", [])


def decode_timetable_string(share_string):
    # Works out which kind of share code it is and decodes it
    share_string = str(share_string).strip()
    if not share_string:
        raise ValueError("Empty timetable code.")

    if share_string.startswith("FF1:"):
        return decode_legacy_timetable(share_string)

    return decode_android_timetable(share_string)


# --------------------------------------------------
# File import and export
# --------------------------------------------------

def get_desktop_directory():
    # Find the real Desktop folder (it can be moved on Windows, renamed on Linux)
    home = Path.home()

    if os.name == "nt":
        try:
            import winreg
            key_path = r"Software\Microsoft\Windows\CurrentVersion\Explorer\User Shell Folders"
            with winreg.OpenKey(winreg.HKEY_CURRENT_USER, key_path) as key:
                desktop, _ = winreg.QueryValueEx(key, "Desktop")
            return Path(os.path.expandvars(desktop)).expanduser()
        except (ImportError, OSError):
            pass

    config_file = home / ".config" / "user-dirs.dirs"
    if config_file.is_file():
        try:
            for line in config_file.read_text(encoding="utf-8").splitlines():
                match = re.match(r'^\s*XDG_DESKTOP_DIR=(.*)\s*$', line)
                if match:
                    value = shlex.split(match.group(1))[0].replace("$HOME", str(home))
                    return Path(os.path.expandvars(value)).expanduser()
        except (OSError, IndexError, ValueError):
            pass

    return home / "Desktop"


def export_friend_file(student_name, events, reference_date=None):
    # Writes friend.fff to the Desktop and returns its path
    share_string = encode_timetable_string(student_name, events, reference_date)
    desktop = get_desktop_directory()
    desktop.mkdir(parents=True, exist_ok=True)

    output_file = desktop / "friend.fff"
    output_file.write_text(share_string, encoding="utf-8", newline="")
    return output_file


def import_friend_file(file_path):
    # Reads a .fff file, saves the friend and returns (name, events)
    share_string = Path(file_path).read_text(encoding="utf-8-sig").strip()

    name, events = decode_timetable_string(share_string)
    save_friend(name, events)
    return name, events


# --------------------------------------------------
# Friend storage (friends_cache.json)
# --------------------------------------------------

def load_friends():
    # {name: [events]}; an empty dictionary if the file is missing or damaged
    try:
        with open(FRIENDS_FILE, "r", encoding="utf-8") as file:
            data = json.load(file)
    except (OSError, json.JSONDecodeError):
        return {}

    return data if isinstance(data, dict) else {}


def save_friends(friends):
    path = os.fspath(FRIENDS_FILE)
    os.makedirs(os.path.dirname(path) or ".", exist_ok=True)

    # Write to a temporary file first so a crash can't leave half a file
    temporary_path = path + ".tmp"
    with open(temporary_path, "w", encoding="utf-8") as file:
        json.dump(friends, file, indent=2, ensure_ascii=False)

    os.replace(temporary_path, path)


def save_friend(student_name, events):
    friends = load_friends()
    friends[student_name] = events
    save_friends(friends)


def delete_friend(friend_name):
    friends = load_friends()
    if friends.pop(friend_name, None) is not None:
        save_friends(friends)
# --------------------------------------------------
# Where the timetable, friends and flashcards are saved
# --------------------------------------------------

import shutil
import tempfile
from pathlib import Path

from FocusPY.src import constants

# Shown at start-up if the chosen folder could not be used (or None)
_problem = None


def get_data_problem():
    return _problem


def is_writable(folder):
    # A Windows drive can be mounted read-only on Linux, so really try a write
    try:
        with tempfile.TemporaryFile(dir=folder):
            return True
    except OSError:
        return False


def use_saved_folder(folder):
    """Start-up: switch to the folder from config.json, if it can be used.

    A missing folder (drive not mounted) is never created: this computer's own
    data is used for this run and the setting is kept for next time."""
    global _problem

    if not isinstance(folder, str) or not folder.strip():
        return

    path = Path(folder).expanduser()
    if not path.is_dir():
        _problem = "Data folder not found (is the drive mounted?). Using local data."
    elif not is_writable(path):
        _problem = "Data folder is read-only. Using local data."
    else:
        constants.apply_data_dir(path)
        return

    print(f"[!] {_problem} ({path})")


def resolve_folder(chosen):
    # Picking the folder that contains FocusPY works too
    chosen = Path(chosen).resolve()
    inner = chosen / "FocusPY"
    return inner if (inner / "main.py").is_file() else chosen


def copy_missing(target):
    """Copy data that `target` does not have yet. Nothing there is overwritten."""
    target = Path(target)
    sources = [constants.CACHE_FILE, constants.FRIENDS_FILE, constants.FLASHCARD_STATS_FILE]
    if constants.FLASHCARD_DIR.is_dir():
        sources += sorted(constants.FLASHCARD_DIR.glob("*.xml"))

    for source in sources:
        destination = target / source.relative_to(constants.DATA_DIR)
        if source.is_file() and not destination.exists():
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, destination)

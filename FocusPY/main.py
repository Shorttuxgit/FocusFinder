# --------------------------------------------------
# FocusFinder entry point: run this file to start the app
# --------------------------------------------------

import sys
import ctypes
import subprocess
from pathlib import Path

# --------------------------------------------------
# Windows taskbar identity and DPI mode
# --------------------------------------------------

if sys.platform == "win32":
    # Groups the window under its own taskbar icon (must match the installer's shortcut)
    APP_USER_MODEL_ID = "uk.shortclaws.focusfinder"
    ctypes.windll.shell32.SetCurrentProcessExplicitAppUserModelID(APP_USER_MODEL_ID)

    # System-level DPI awareness: the window is scaled once for the main display
    # and never re-laid-out when dragged between monitors. Per-monitor awareness
    # (CustomTkinter's default) rebuilds every widget during the drag, which is
    # what makes the window stutter.
    try:
        ctypes.windll.shcore.SetProcessDpiAwareness(1)
    except (AttributeError, OSError):
        pass

# --------------------------------------------------
# Project setup
# --------------------------------------------------

# Let "from FocusPY.src..." imports work by adding the folder above FocusPY
PROJECT_ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(PROJECT_ROOT))

# Install CustomTkinter automatically if it is missing
try:
    import customtkinter as ctk
except ImportError:
    subprocess.run([sys.executable, "-m", "pip", "install", "customtkinter"], check=False)
    import customtkinter as ctk

# Choose the colour theme BEFORE importing any user-interface module, because
# they copy the colours when they are imported (see constants.py)
from FocusPY.src import constants
from FocusPY.src.config_manager import load_config

# The same goes for the data folder: choose it before anything reads saved data
from FocusPY.src.data_location import use_saved_folder

use_saved_folder(load_config()["data_folder"])

LIGHT_THEME = bool(load_config()["light_theme"])
constants.apply_theme(LIGHT_THEME)

from FocusPY.src.ui_loading import FocusFinderApp  # noqa: E402  (must come after apply_theme)


# --------------------------------------------------
# Application entry point
# --------------------------------------------------

def configure_dpi_scaling():
    """Scale the interface once, at the system DPI, and stop CustomTkinter
    from re-scaling whenever the window crosses between displays."""

    if sys.platform != "win32":
        return

    ctk.deactivate_automatic_dpi_awareness()

    try:
        scale = ctypes.windll.user32.GetDpiForSystem() / 96
    except (AttributeError, OSError):
        scale = 1.0

    ctk.set_widget_scaling(scale)
    ctk.set_window_scaling(scale)


if __name__ == "__main__":
    configure_dpi_scaling()
    # CustomTkinter's own defaults (dropdown lists, switches, title bar) follow the theme too
    ctk.set_appearance_mode("Light" if LIGHT_THEME else "Dark")
    ctk.set_default_color_theme("blue")

    root = ctk.CTk(className="focusfinder")
    app = FocusFinderApp(root)
    root.mainloop()
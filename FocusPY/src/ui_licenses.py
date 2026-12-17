# --------------------------------------------------
# Licences panel: credits and the GNU GPL v3 text
# --------------------------------------------------

import tkinter as tk

import customtkinter as ctk

from FocusPY.src.constants import PACKAGE_DIR, BG_SURFACE, FG_TEXT, FG_ACCENT
from FocusPY.src.ui_common import make_button

# The full GPL text ships with the app, next to main.py
LICENSE_FILE = PACKAGE_DIR / "LICENSE"

CREDITS = (
    "FocusFinder is free software, licensed under the GNU General Public "
    "License version 3. It comes with ABSOLUTELY NO WARRANTY.\n\n"
    "Third-party work\n"
    "Focus On Android and FocusFinder for Android\n"
    "Copyright (C) 2026 mipusinit\n"
    "Licensed under the GNU GPL v3 or any later version. FocusFinder's "
    "API system and share-code format are based on this work and were "
    "adapted to Python (2026)."
)


def read_license():
    try:
        return LICENSE_FILE.read_text(encoding="utf-8")
    except OSError:
        return (
            "The LICENSE file could not be read.\n\n"
            "The GNU GPL v3 is available at https://www.gnu.org/licenses/gpl-3.0.txt"
        )


def show_licenses(window):
    # Drawn over the Options panel, so closing it goes back to Options
    entry, card = window.push_overlay(600, close_on_click=True)

    ctk.CTkLabel(
        card, text="Licences", font=("Arial", 17, "bold"), text_color=FG_ACCENT
    ).pack(anchor="w", padx=24, pady=(18, 4))

    ctk.CTkLabel(
        card, text=CREDITS, font=("Arial", 12), text_color=FG_TEXT,
        wraplength=550, justify="left"
    ).pack(anchor="w", padx=24, pady=(0, 10))

    # Fit the text box to the window (winfo gives real pixels, so undo the scaling)
    window_height = window.root.winfo_height() / ctk.ScalingTracker.get_widget_scaling(window.root)
    box = ctk.CTkTextbox(
        card, height=max(120, int(window_height) - 250), wrap="word",
        font=("Courier", 11), fg_color=BG_SURFACE, text_color=FG_TEXT, corner_radius=12
    )
    box.insert("1.0", read_license())
    box.configure(state="disabled")    # read only, still scrollable
    box.pack(fill=tk.X, padx=20, pady=(0, 10))

    make_button(card, "Back", lambda: window.close_overlay(entry), "primary").pack(
        fill=tk.X, padx=20, pady=(0, 18)
    )

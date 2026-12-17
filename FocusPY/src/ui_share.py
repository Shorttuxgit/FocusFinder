# --------------------------------------------------
# Share panel: the timetable as a QR code, or saved to a file
# --------------------------------------------------

import tkinter as tk
from tkinter import filedialog

import customtkinter as ctk

from FocusPY.src.constants import BG_CARD, FG_TEXT, FG_SUBTEXT, FG_ACCENT
from FocusPY.src.friend_manager import get_dialog_start_directory, save_friend_file
from FocusPY.src.ui_common import make_button


def make_qr_matrix(text):
    # Rows of True (dark) / False (light), including the white border scanners need
    import qrcode      # only loaded when someone actually shares

    code = qrcode.QRCode(error_correction=qrcode.constants.ERROR_CORRECT_L, border=4)
    code.add_data(text)
    code.make(fit=True)
    return code.get_matrix()


def draw_qr(parent, matrix, max_pixels):
    # Each QR square is a whole number of pixels, so the edges stay sharp
    cell = max(1, max_pixels // len(matrix))
    size = cell * len(matrix)

    # Always black on white, whatever the theme, so phones can read it
    canvas = tk.Canvas(parent, width=size, height=size, bg="white", highlightthickness=0, bd=0)

    for row, values in enumerate(matrix):
        start = None
        # Draw each unbroken run of dark squares as one rectangle (much quicker)
        for column, dark in enumerate(list(values) + [False]):
            if dark and start is None:
                start = column
            elif not dark and start is not None:
                canvas.create_rectangle(
                    start * cell, row * cell, column * cell, (row + 1) * cell,
                    fill="black", width=0
                )
                start = None

    return canvas


def save_as(window, share_string):
    # The system's own "Save as" window, starting on the Desktop
    file_path = filedialog.asksaveasfilename(
        parent=window.root,
        title="Save Timetable",
        initialdir=get_dialog_start_directory(),
        initialfile="friend.fff",
        defaultextension=".fff",
        filetypes=[("FocusFinder timetable files", "*.fff"), ("All files", "*.*")]
    )

    if not file_path:
        return      # cancelled

    try:
        save_friend_file(share_string, file_path)
    except OSError as error:
        window.show_message("Save failed", f"Could not save your timetable:\n{error}", is_error=True)
        return

    window.show_toast(f"Saved to {file_path}")


def show_share(window, share_string):
    root = window.root
    scaling = ctk.ScalingTracker.get_widget_scaling(root)

    # As big as fits in the window, leaving room for the text and buttons
    max_pixels = int(min(
        root.winfo_height() - 180 * scaling,
        root.winfo_width() - 80 * scaling,
        560 * scaling,
    ))

    # Drawn over the Options panel, so closing it goes back to Options
    entry, card = window.push_overlay(420, close_on_click=True)

    ctk.CTkLabel(
        card, text="Share timetable", font=("Arial", 17, "bold"), text_color=FG_ACCENT
    ).pack(pady=(14, 2))

    try:
        matrix = make_qr_matrix(share_string)
    except ImportError:
        matrix, problem = None, "QR codes need an extra part. Run the installer and choose Update."
    except Exception:
        matrix, problem = None, "This timetable is too big for a QR code."

    if matrix:
        ctk.CTkLabel(
            card, text="Scan this code, or save it as a file", font=("Arial", 12), text_color=FG_SUBTEXT
        ).pack(pady=(0, 8))
        draw_qr(card, matrix, max_pixels).pack(padx=20)
    else:
        ctk.CTkLabel(
            card, text=problem, font=("Arial", 12), text_color=FG_TEXT, wraplength=340
        ).pack(padx=24, pady=12)

    row = ctk.CTkFrame(card, fg_color="transparent")
    row.pack(fill=tk.X, padx=20, pady=(12, 16))

    make_button(
        row, "Save file", lambda: save_as(window, share_string), "primary"
    ).pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(0, 4))
    make_button(
        row, "Close", lambda: window.close_overlay(entry)
    ).pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(4, 0))

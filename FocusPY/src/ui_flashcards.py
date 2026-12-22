# --------------------------------------------------
# The Flashcards page: your decks, studying, and the deck editor
#
# Nothing in this file runs at start-up. ui_timetable.py creates a
# FlashcardsView the first time the Flashcards tab is opened.
# --------------------------------------------------

import tkinter as tk
from tkinter import filedialog

import customtkinter as ctk

from FocusPY.src.constants import (
    BG_DARK, BG_SURFACE, BG_CARD, BG_HOVER, BUTTON_HOVER, FG_TEXT, FG_SUBTEXT, FG_ACCENT,
    ACCENT_HOVER, FG_GREEN, FG_AMBER, DANGER, DANGER_HOVER,
)
from FocusPY.src.flashcards import (
    Deck, StudyStore, RATING_LABELS, build_queue, delete_deck, list_decks, read_deck_file,
    save_deck, unique_name, write_deck_file, _slug,
)
from FocusPY.src.friend_manager import get_dialog_start_directory
from FocusPY.src.ui_common import make_button
from FocusPY.src.ui_flashcard_render import make_fonts, configure_text_tags, render_side, fit_height

# Colours of the five rating buttons: (background, hover, text)
RATING_STYLES = (
    (DANGER, DANGER_HOVER, BG_DARK),
    (FG_AMBER, FG_AMBER, BG_DARK),
    (BG_HOVER, BUTTON_HOVER, FG_TEXT),
    (FG_ACCENT, ACCENT_HOVER, BG_DARK),
    (FG_GREEN, FG_GREEN, BG_DARK),
)


class FlashcardsView:
    def __init__(self, root, parent, window):
        """`parent` is the main window area the page is shown in; `window` is the
        TimetableWidget (used for dialogs, toasts and overlays)."""
        self.root = root
        self.window = window
        self.visible = False
        self.store = StudyStore()
        self.decks = []

        self.screen = None          # the frame currently shown inside the page
        self.study = None
        self.editor = None

        self.page = ctk.CTkFrame(parent, fg_color="transparent", corner_radius=0)
        self.list_screen = ctk.CTkFrame(self.page, fg_color="transparent", corner_radius=0)
        self.build_list_screen()
        self.switch_screen(self.list_screen)

    # ------------------------------------------------------------------
    # Showing and hiding
    # ------------------------------------------------------------------

    def show(self):
        self.page.pack(fill=tk.BOTH, expand=True)
        self.visible = True
        if self.screen is self.list_screen:
            self.refresh_list()

    def hide(self):
        self.page.pack_forget()
        self.visible = False

    def switch_screen(self, frame):
        if self.screen is not None:
            self.screen.pack_forget()
        self.screen = frame
        frame.pack(fill=tk.BOTH, expand=True)

    def on_escape(self):
        """Go back one step. Returns False when already at the deck list."""
        if self.study is not None:
            self.study.close()
            return True
        if self.editor is not None:
            self.editor.request_close()
            return True
        return False

    def is_busy(self):
        # True while studying or editing, so the rest of the app can warn before leaving
        return self.editor is not None and self.editor.dirty

    # ------------------------------------------------------------------
    # Deck list
    # ------------------------------------------------------------------

    def build_list_screen(self):
        header = ctk.CTkFrame(self.list_screen, fg_color=BG_CARD, corner_radius=16)
        header.pack(fill=tk.X, pady=(0, 10), ipady=6)

        ctk.CTkLabel(
            header, text="Flashcards", font=("Arial", 18, "bold"), text_color=FG_ACCENT
        ).pack(side=tk.LEFT, padx=(18, 0), pady=6)

        make_button(header, "New deck", self.new_deck, "primary", width=100).pack(side=tk.RIGHT, padx=(6, 14))
        make_button(header, "Import", self.import_decks, width=90).pack(side=tk.RIGHT, padx=6)

        self.list_frame = ctk.CTkScrollableFrame(
            self.list_screen, fg_color=BG_SURFACE, corner_radius=16,
            scrollbar_button_color=BG_HOVER, scrollbar_button_hover_color=BUTTON_HOVER,
        )
        self.list_frame.pack(fill=tk.BOTH, expand=True, pady=(0, 10))

    def refresh_list(self):
        self.decks = list_decks()
        self.store = StudyStore()

        for child in self.list_frame.winfo_children():
            child.destroy()

        if not self.decks:
            ctk.CTkLabel(
                self.list_frame, font=("Arial", 13), text_color=FG_SUBTEXT, justify="center",
                text="No decks yet.\n\nImport a deck exported from Focus on Android,\nor press New deck to make one here.",
            ).pack(pady=60)
            return

        for deck in self.decks:
            self.add_deck_row(deck)

    def add_deck_row(self, deck):
        total, due, _strong = self.store.summary(deck.deck_id, deck.cards)

        row = ctk.CTkFrame(self.list_frame, fg_color=BG_CARD, corner_radius=14)
        row.pack(fill=tk.X, padx=8, pady=5)

        buttons = ctk.CTkFrame(row, fg_color="transparent")
        buttons.pack(side=tk.RIGHT, padx=(0, 10), pady=10)

        make_button(
            buttons, "Study", lambda d=deck: self.start_study(d), "primary", width=76, height=32,
            state="normal" if total else "disabled",
        ).pack(side=tk.LEFT, padx=3)
        make_button(buttons, "Edit", lambda d=deck: self.edit_deck(d), width=64, height=32).pack(side=tk.LEFT, padx=3)
        make_button(buttons, "Export", lambda d=deck: self.export_deck(d), width=70, height=32).pack(side=tk.LEFT, padx=3)
        make_button(buttons, "Delete", lambda d=deck: self.confirm_delete(d), "danger", width=70, height=32).pack(side=tk.LEFT, padx=3)

        text = ctk.CTkFrame(row, fg_color="transparent")
        text.pack(side=tk.LEFT, fill=tk.X, expand=True, padx=(16, 8), pady=10)

        ctk.CTkLabel(
            text, text=deck.name, font=("Arial", 15, "bold"), text_color=FG_TEXT, anchor="w"
        ).pack(fill=tk.X)

        if total:
            status = f"{total} card{'s' if total != 1 else ''}  ·  "
            status += f"{due} due" if due else "all caught up"
        else:
            status = "No cards yet"
        ctk.CTkLabel(
            text, text=status, font=("Arial", 12), anchor="w",
            text_color=FG_GREEN if total and due else FG_SUBTEXT,
        ).pack(fill=tk.X)

        if deck.description:
            ctk.CTkLabel(
                text, text=deck.description.replace("\n", " "), font=("Arial", 11),
                text_color=FG_SUBTEXT, anchor="w",
            ).pack(fill=tk.X)

    # ------------------------------------------------------------------
    # Import / export / delete
    # ------------------------------------------------------------------

    def import_decks(self):
        paths = filedialog.askopenfilenames(
            parent=self.root, title="Import flashcard deck", initialdir=get_dialog_start_directory(),
            filetypes=[("Flashcard decks", ("*.xml", "*.bff")), ("All files", "*.*")],
        )
        if not paths:
            return

        taken = [deck.name for deck in list_decks()]
        imported, problems = [], []

        for path in paths:
            try:
                deck = read_deck_file(path)
                deck.name = unique_name(deck.name, taken)
                save_deck(deck)
                taken.append(deck.name)
                imported.append(deck)
            except (OSError, ValueError) as error:
                problems.append(f"{path.replace(chr(92), '/').split('/')[-1]}: {error}")

        self.refresh_list()

        if problems:
            self.window.show_message("Import problem", "\n".join(problems), is_error=True)
        if imported:
            cards = sum(len(deck.cards) for deck in imported)
            names = imported[0].name if len(imported) == 1 else f"{len(imported)} decks"
            self.window.show_toast(f"Imported {names} ({cards} cards)")

    def export_deck(self, deck):
        path = filedialog.asksaveasfilename(
            parent=self.root, title="Export flashcard deck", initialdir=get_dialog_start_directory(),
            initialfile=f"{_slug(deck.name)}.xml", defaultextension=".xml",
            filetypes=[("Flashcard decks", "*.xml"), ("All files", "*.*")],
        )
        if not path:
            return
        try:
            write_deck_file(deck, path)
        except OSError as error:
            self.window.show_message("Export failed", f"Could not save the deck:\n{error}", is_error=True)
            return
        self.window.show_toast(f"Saved to {path}")

    def confirm_delete(self, deck):
        self.window.show_confirm(
            "Delete deck",
            f"Delete \"{deck.name}\" and your progress on it?\nThis can't be undone.",
            lambda: self.delete(deck), "Delete",
        )

    def delete(self, deck):
        delete_deck(deck.deck_id)
        self.refresh_list()
        self.window.show_toast(f"Deleted {deck.name}")

    # ------------------------------------------------------------------
    # Editor and studying
    # ------------------------------------------------------------------

    def new_deck(self):
        names = [deck.name for deck in self.decks] or [deck.name for deck in list_decks()]
        self.open_editor(Deck(name=unique_name("New deck", names)), is_new=True)

    def edit_deck(self, deck):
        self.open_editor(deck, is_new=False)

    def open_editor(self, deck, is_new):
        from FocusPY.src.ui_flashcard_editor import DeckEditor      # loaded only when editing
        self.editor = DeckEditor(self, self.window, deck, is_new)
        self.switch_screen(self.editor.frame)

    def close_editor(self):
        if self.editor is not None:
            self.editor.frame.destroy()
            self.editor = None
        self.screen = None          # the frame that was on screen no longer exists
        self.switch_screen(self.list_screen)
        self.refresh_list()

    def start_study(self, deck, only_due=True):
        queue = build_queue(self.store, deck, only_due)
        self.study = StudyScreen(self, deck, queue, only_due)
        self.switch_screen(self.study.frame)

    def close_study(self):
        if self.study is not None:
            self.study.frame.destroy()
            self.study = None
        self.screen = None
        self.switch_screen(self.list_screen)
        self.refresh_list()


# --------------------------------------------------
# Studying one deck
# --------------------------------------------------

class StudyScreen:
    def __init__(self, view, deck, queue, only_due):
        self.view, self.deck, self.only_due = view, deck, only_due
        self.queue = queue
        self.index = 0
        self.flipped = False
        self.requeued = set()
        self.counts = [0, 0, 0, 0, 0]
        self.finished = False

        window = view.window
        self.frame = ctk.CTkFrame(view.page, fg_color="transparent", corner_radius=0)

        # Top bar: back, deck name, position
        top = ctk.CTkFrame(self.frame, fg_color=BG_CARD, corner_radius=16)
        top.pack(fill=tk.X, pady=(0, 10), ipady=6)
        make_button(top, "<< Decks", self.close, width=100).pack(side=tk.LEFT, padx=(14, 0), pady=4)
        self.counter = ctk.CTkLabel(top, text="", font=("Arial", 13, "bold"), text_color=FG_SUBTEXT, width=100)
        self.counter.pack(side=tk.RIGHT, padx=(0, 14))
        ctk.CTkLabel(
            top, text=deck.name, font=("Arial", 16, "bold"), text_color=FG_ACCENT
        ).pack(side=tk.LEFT, expand=True)

        self.progress = ctk.CTkProgressBar(
            self.frame, height=8, corner_radius=4, fg_color=BG_CARD, progress_color=FG_ACCENT
        )
        self.progress.pack(fill=tk.X, pady=(0, 10), padx=4)
        self.progress.set(0)

        # Footer first, so it keeps its place at the bottom
        self.footer = ctk.CTkFrame(self.frame, fg_color="transparent")
        self.footer.pack(side=tk.BOTTOM, fill=tk.X, pady=(0, 6))

        # The card
        self.card = ctk.CTkFrame(self.frame, fg_color=BG_SURFACE, corner_radius=16)
        self.card.pack(fill=tk.BOTH, expand=True, pady=(0, 10))

        self.side_label = ctk.CTkLabel(self.card, text="", font=("Arial", 11, "bold"), text_color=FG_SUBTEXT)
        self.side_label.pack(anchor="w", padx=20, pady=(14, 0))
        self.hint_label = ctk.CTkLabel(
            self.card, text="", font=("Arial", 12), text_color=FG_SUBTEXT, wraplength=640, justify="center"
        )

        self.body = tk.Frame(self.card, bg=BG_SURFACE)
        self.body.pack(fill=tk.BOTH, expand=True)

        self.fonts = make_fonts(self.card, 17)
        self.text = tk.Text(
            self.body, wrap="word", width=50, height=4, bg=BG_SURFACE, fg=FG_TEXT, bd=0,
            highlightthickness=0, padx=24, pady=12, cursor="arrow", spacing1=3, spacing3=3,
            selectbackground=BG_HOVER, selectforeground=FG_TEXT,
        )
        configure_text_tags(self.text, self.fonts)
        self.text.pack(expand=True)

        self.key_binding = view.root.bind("<Key>", self.on_key, add="+")

        if not queue:
            self.show_nothing_due()
        else:
            self.show_question()

    # ---- leaving ----

    def close(self):
        if self.key_binding:
            self.view.root.unbind("<Key>", self.key_binding)
            self.key_binding = None
        self.view.close_study()

    def on_key(self, event):
        if self.view.window._overlays or self.finished or not self.queue:
            return
        if event.keysym in ("space", "Return"):
            if not self.flipped:
                self.flip()
        elif event.char in "12345" and event.char and self.flipped:
            self.rate(int(event.char))

    # ---- the card ----

    def set_footer(self, *builders):
        for child in self.footer.winfo_children():
            child.destroy()
        for build in builders:
            build(self.footer)

    def show_card(self, side, label):
        self.side_label.configure(text=label)
        render_side(
            self.text, side, self.deck, self.fonts, FG_TEXT, BG_SURFACE, maths_size=17,
            max_image=(480, 230),
        )
        fit_height(self.text, max_lines=12)

    def update_progress(self):
        total = len(self.queue)
        self.counter.configure(text=f"{min(self.index + 1, total)} / {total}")
        self.progress.set(self.index / total if total else 0)

    def show_question(self):
        self.flipped = False
        card = self.queue[self.index]
        self.hint_label.pack_forget()
        self.show_card(card.question, "QUESTION")
        self.update_progress()

        self.set_footer(lambda parent: make_button(
            parent, "Show answer   (Space)", self.flip, "primary", height=44
        ).pack(fill=tk.X, padx=4))

    def flip(self):
        if self.flipped or self.finished or not self.queue:
            return
        self.flipped = True
        card = self.queue[self.index]

        # The question stays visible in small type above the answer
        hint = card.question.plain().replace("\n", " ")
        self.hint_label.configure(text=hint if len(hint) < 140 else hint[:137] + "…")
        self.hint_label.pack(after=self.side_label, pady=(0, 0), padx=20)
        self.show_card(card.answer, "ANSWER")

        def build(parent):
            row = ctk.CTkFrame(parent, fg_color="transparent")
            row.pack(fill=tk.X)
            for number, (label, (background, hover, text_color)) in enumerate(zip(RATING_LABELS, RATING_STYLES), 1):
                row.grid_columnconfigure(number - 1, weight=1, uniform="rating")
                make_button(
                    row, f"{number}  {label}", lambda n=number: self.rate(n), height=44,
                    fg_color=background, hover_color=hover, text_color=text_color,
                ).grid(row=0, column=number - 1, padx=4, sticky="ew")
            ctk.CTkLabel(
                parent, text="How well did you know it?  Press 1 to 5, or click", font=("Arial", 11),
                text_color=FG_SUBTEXT,
            ).pack(pady=(6, 0))

        self.set_footer(build)

    def rate(self, rating):
        if not self.flipped or self.finished:
            return
        card = self.queue[self.index]
        self.view.store.rate(self.deck.deck_id, card, rating)
        self.view.store.save()
        self.counts[rating - 1] += 1

        # "Again" comes back once more before the session ends
        if rating == 1 and card.key() not in self.requeued:
            self.requeued.add(card.key())
            self.queue.append(card)

        self.index += 1
        if self.index >= len(self.queue):
            self.show_results()
        else:
            self.show_question()

    # ---- end screens ----

    def clear_card(self):
        self.finished = True
        self.hint_label.pack_forget()
        self.side_label.configure(text="")
        self.text.pack_forget()
        self.body.pack_forget()
        self.progress.set(1)

    def show_nothing_due(self):
        self.clear_card()
        self.counter.configure(text="")
        self.progress.set(0)
        box = ctk.CTkFrame(self.card, fg_color="transparent")
        box.pack(expand=True)
        ctk.CTkLabel(box, text="All caught up", font=("Arial", 22, "bold"), text_color=FG_GREEN).pack()
        ctk.CTkLabel(
            box, font=("Arial", 13), text_color=FG_SUBTEXT, justify="center",
            text="No cards in this deck are due right now.\nYou can still go through all of them.",
        ).pack(pady=(6, 0))

        self.set_footer(self.end_buttons)

    def show_results(self):
        self.clear_card()
        self.counter.configure(text="Done")

        box = ctk.CTkFrame(self.card, fg_color="transparent")
        box.pack(expand=True)
        answered = sum(self.counts)
        ctk.CTkLabel(box, text="Session complete", font=("Arial", 22, "bold"), text_color=FG_GREEN).pack()
        ctk.CTkLabel(
            box, text=f"{answered} answer{'s' if answered != 1 else ''}", font=("Arial", 13),
            text_color=FG_SUBTEXT,
        ).pack(pady=(2, 14))

        # One bar per rating
        biggest = max(self.counts) or 1
        for label, count, (background, _hover, _text) in zip(RATING_LABELS, self.counts, RATING_STYLES):
            line = ctk.CTkFrame(box, fg_color="transparent")
            line.pack(fill=tk.X, pady=2)
            ctk.CTkLabel(line, text=label, width=60, anchor="w", font=("Arial", 12), text_color=FG_TEXT).pack(side=tk.LEFT)
            bar = ctk.CTkProgressBar(line, width=240, height=10, fg_color=BG_CARD, progress_color=background)
            bar.set(count / biggest)
            bar.pack(side=tk.LEFT, padx=8)
            ctk.CTkLabel(line, text=str(count), width=30, anchor="e", font=("Arial", 12), text_color=FG_TEXT).pack(side=tk.LEFT)

        self.set_footer(self.end_buttons)

    def end_buttons(self, parent):
        row = ctk.CTkFrame(parent, fg_color="transparent")
        row.pack(fill=tk.X)
        row.grid_columnconfigure((0, 1), weight=1, uniform="end")

        def again(only_due):
            if self.key_binding:
                self.view.root.unbind("<Key>", self.key_binding)
                self.key_binding = None
            self.frame.destroy()
            self.view.study = None
            self.view.screen = None
            self.view.store = StudyStore()
            self.view.start_study(self.deck, only_due)

        make_button(row, "Study all cards", lambda: again(False), height=40).grid(row=0, column=0, padx=4, sticky="ew")
        make_button(row, "Back to decks", self.close, "primary", height=40).grid(row=0, column=1, padx=4, sticky="ew")

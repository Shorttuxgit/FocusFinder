# --------------------------------------------------
# Drawing one side of a flashcard (text, lists, pictures and maths) into a Text widget
# --------------------------------------------------

import base64
import io
import tkinter as tk
import tkinter.font as tkfont

from FocusPY.src.flashcards import Text, ListBlock, Image, Maths, raster_from_svg
from FocusPY.src.maths_render import draw_maths

try:
    from PIL import Image as PILImage      # optional: used to shrink pictures and read JPEGs
except ImportError:                          # pragma: no cover
    PILImage = None


def make_fonts(widget, size):
    """The four fonts a card uses: normal, bold, italic and bold italic."""
    def font(**options):
        return tkfont.Font(root=widget, family="Arial", size=size, **options)
    return {
        "": font(), "b": font(weight="bold"), "i": font(slant="italic"),
        "bi": font(weight="bold", slant="italic"),
    }


def configure_text_tags(widget, fonts, indent=36):
    """Tags shared by the study view, the preview and the editor."""
    widget.configure(font=fonts[""])
    widget.tag_configure("b", font=fonts["b"])
    widget.tag_configure("i", font=fonts["i"])
    widget.tag_configure("bi", font=fonts["bi"])
    widget.tag_configure("centre", justify="center")
    for name in ("ul", "ol"):
        widget.tag_configure(name, lmargin1=12, lmargin2=indent, tabs=(indent,))


def make_photo(widget, svg, max_width, max_height):
    """A PhotoImage for a picture stored in a deck, or None for a vector drawing
    (or a picture format this computer can't read)."""
    raster = raster_from_svg(svg)
    if raster is None:
        return None

    try:
        raw = base64.b64decode(raster[1])
    except ValueError:
        return None

    if PILImage is not None:
        try:
            image = PILImage.open(io.BytesIO(raw))
            image.load()
            image.thumbnail((max_width, max_height))
            if image.mode not in ("RGB", "RGBA", "L", "LA"):
                image = image.convert("RGBA")
            buffer = io.BytesIO()
            image.save(buffer, "PNG")
            return tk.PhotoImage(master=widget, data=base64.b64encode(buffer.getvalue()))
        except Exception:
            return None

    # Without Pillow only PNG and GIF can be shown, shrunk by whole-number steps
    try:
        photo = tk.PhotoImage(master=widget, data=base64.b64encode(raw))
    except tk.TclError:
        return None
    step = max(1, -(-photo.width() // max_width), -(-photo.height() // max_height))
    return photo.subsample(step) if step > 1 else photo


def placeholder_for_vector(widget, res_id, fg, bg):
    return tk.Label(widget, text=f"[drawing: {res_id}]", fg=fg, bg=bg, font=("Arial", 10, "italic"),
                    bd=1, relief="solid", padx=8, pady=4)


def render_side(widget, side, deck, fonts, fg, bg, maths_size=14, max_image=(440, 260)):
    """Fill a Text widget with one side of a card. The widget is left read-only."""
    widget.configure(state="normal")
    widget.delete("1.0", "end")
    widget._photos = []

    last_was_list = False
    for item in side.items:
        if isinstance(item, Text):
            tag = ("b" if item.bold else "") + ("i" if item.italic else "")
            widget.insert("end", item.text, (tag,) if tag else ())
            last_was_list = False

        elif isinstance(item, ListBlock):
            # A list always starts on a fresh line
            if widget.get("end-2c", "end-1c") not in ("", "\n"):
                widget.insert("end", "\n")
            for number, entry in enumerate(item.entries, 1):
                marker = f"{number}." if item.ordered else "•"
                widget.insert("end", f"{marker}\t{entry}\n", ("ol" if item.ordered else "ul",))
            last_was_list = True

        elif isinstance(item, Maths):
            canvas = tk.Canvas(widget, bg=bg, highlightthickness=0, bd=0)
            draw_maths(canvas, item.source, maths_size, fg, bg)
            widget.window_create("end", window=canvas, align="center", padx=2)
            last_was_list = False

        elif isinstance(item, Image):
            svg = deck.resources.get(item.res_id, "") if deck else ""
            photo = make_photo(widget, svg, *max_image) if svg else None
            if photo is not None:
                widget._photos.append(photo)
                label = tk.Label(widget, image=photo, bg=bg, bd=0)
            else:
                label = placeholder_for_vector(widget, item.res_id, fg, bg)
            widget.window_create("end", window=label, align="center", padx=2, pady=4)
            last_was_list = False

    # The newline that ends the last list item would leave an empty line
    if last_was_list:
        widget.delete("end-2c", "end-1c")

    if side.centred:
        widget.tag_add("centre", "1.0", "end")

    widget.configure(state="disabled")


def fit_height(widget, max_lines=14):
    """Make a read-only Text widget exactly as tall as its content (up to max_lines)."""
    widget.update_idletasks()
    try:
        pixels = widget.count("1.0", "end", "ypixels")[0]
    except (tk.TclError, TypeError):
        pixels = 0
    line = max(1, tkfont.Font(root=widget, font=widget.cget("font")).metrics("linespace"))
    widget.configure(height=max(1, min(max_lines, -(-pixels // line))))

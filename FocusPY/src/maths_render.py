# --------------------------------------------------
# Maths in flashcards: reads the Android app's maths syntax and draws it on a canvas
#
# Examples of the syntax:   x = %over{ 1 }{ 2 }     %sqrt{ a + b }     %pow{ x }{ 2 }
#                           a %subs{ n }            %bar{ x }          %matrix2x2{ 1 }{ 0 }{ 0 }{ 1 }
# Symbols:  %lt %gt %lte %gte %cross %rho %lsigma %belongs %real %union %intersect  (and %% for a percent sign)
# --------------------------------------------------

import re
import tkinter.font as tkfont

# Keywords that take braces: name -> number of {...} groups
KEYWORDS = {"over": 2, "sqrt": 1, "pow": 2, "subs": 1, "bar": 1}

# Keywords that are a single symbol
SYMBOLS = {
    "cross": "⨯", "rho": "ρ", "lt": "<", "gt": ">", "lte": "≤", "gte": "≥",
    "lsigma": "σ", "belongs": "∈", "real": "ℝ", "union": "∪", "intersect": "∩",
}

# Characters that stand for themselves
CHARS = {"/": "÷", "*": "⋅", "=": "=", ":": ":", "(": "(", ")": ")", ",": ","}

# Drawn with extra space either side
SPACED = set("=+−±∓÷⋅⨯<>≤≥∈∪∩:")

_MATRIX_RE = re.compile(r"^(matrix|det)(\d+)x(\d+)$")


# --------------------------------------------------
# Reading the syntax (same rules as the Android app)
# --------------------------------------------------

def _read_word(text, i, after_percent):
    """Read a name or number starting at i. Returns (next index, node)."""
    word, is_number = "", True
    while i < len(text):
        ch = text[i]
        if ch.isalpha():
            is_number = False
        if not ch.isdigit() and not ch.isalpha() and ch != "_" and (ch not in ".'" or not is_number):
            break
        word += ch
        i += 1

    if after_percent:
        matrix = _MATRIX_RE.match(word)
        if matrix:
            kind, rows, cols = matrix.group(1), int(matrix.group(2)), int(matrix.group(3))
            grid = []
            for _ in range(rows):
                row = []
                for _ in range(cols):
                    while i < len(text) and text[i] != "{":
                        i += 1
                    i, cell = _read_term(text, i + 1)
                    row.append(cell)
                grid.append(row)
            return i, (kind, grid)

        if word in SYMBOLS:
            return i, ("sym", SYMBOLS[word])

        if word in KEYWORDS:
            groups = []
            for _ in range(KEYWORDS[word]):
                while i < len(text) and text[i] != "{":
                    i += 1
                i, group = _read_term(text, i + 1)
                groups.append(group)
            return i, (word, *groups)

    return i, ("ident", word)


def _read_term(text, i):
    """Read up to the closing brace of the group that starts just before i."""
    nodes, pending, depth = [], ".", 1

    def flush(next_char):
        nonlocal pending
        if pending == "+":
            nodes.append(("sym", "+"))
        elif pending == "-":
            nodes.append(("sym", "−"))
        pending = next_char

    while i < len(text):
        ch = text[i]

        if ch.isspace():
            i += 1
            flush(ch)
            continue

        if ch == "}":
            depth -= 1
            if depth <= 0:
                break
            flush(ch)
            nodes.append(("sym", "}"))

        elif ch == "{":
            flush(ch)
            depth += 1
            nodes.append(("sym", "{"))

        elif ch.isalnum() or ch == "_":
            flush(ch)
            i, node = _read_word(text, i, False)
            nodes.append(node)
            continue

        elif ch == "%":
            flush(ch)
            if text[i + 1:i + 2] == "%":
                nodes.append(("sym", "%"))
                i += 2
                continue
            i, node = _read_word(text, i + 1, True)
            nodes.append(node)
            continue

        elif ch in CHARS:
            flush(ch)
            nodes.append(("sym", CHARS[ch]))

        elif ch == "+":
            if pending == "-":
                pending = "."
                nodes.append(("sym", "∓"))
            elif pending == "+":
                nodes.append(("sym", "+"))
            else:
                pending = "+"

        elif ch == "-":
            if pending == "+":
                pending = "."
                nodes.append(("sym", "±"))
            elif pending == "-":
                nodes.append(("sym", "−"))
            else:
                pending = "-"

        i += 1

    return i + 1, nodes


def parse_maths(source):
    """The expression as a list of nodes."""
    return _read_term(source, 0)[1]


# --------------------------------------------------
# Laying out and drawing
# --------------------------------------------------
#
# A Box is something with a width, a height above the text baseline (asc),
# a depth below it (desc) and a function that draws it.

class Box:
    def __init__(self, width, asc, desc, draw):
        self.width, self.asc, self.desc, self.draw = width, asc, desc, draw


class Layout:
    def __init__(self, root, family, size, color):
        self.root, self.family, self.color = root, family, color
        self.base_size = size
        self._fonts = {}
        self.unit = self.font(size).metrics("linespace")

    def font(self, size, italic=False):
        key = (round(size), italic)
        if key not in self._fonts:
            self._fonts[key] = tkfont.Font(
                root=self.root, family=self.family, size=max(6, round(size)),
                slant="italic" if italic else "roman",
            )
        return self._fonts[key]

    # ---- pieces ----

    def text(self, value, size, italic=False):
        font = self.font(size, italic)
        asc, desc = font.metrics("ascent"), font.metrics("descent")
        color = self.color

        def draw(canvas, x, y):
            canvas.create_text(x, y - asc, text=value, anchor="nw", font=font, fill=color)

        return Box(font.measure(value), asc, desc, draw)

    def gap(self, width):
        return Box(width, 0, 0, lambda canvas, x, y: None)

    def row(self, boxes):
        width = sum(box.width for box in boxes)
        asc = max((box.asc for box in boxes), default=0)
        desc = max((box.desc for box in boxes), default=0)

        def draw(canvas, x, y):
            for box in boxes:
                box.draw(canvas, x, y)
                x += box.width

        return Box(width, asc, desc, draw)

    def shifted(self, box, drop):
        """The same box moved down by `drop` pixels (negative = up)."""
        return Box(box.width, box.asc - drop, box.desc + drop,
                   lambda canvas, x, y: box.draw(canvas, x, y + drop))

    # ---- sequences of nodes ----

    def sequence(self, nodes, size):
        unit = self.unit * size / self.base_size
        boxes = []

        for index, node in enumerate(nodes):
            kind = node[0]

            if kind == "subs":
                small = self.sequence(node[1], size * 0.7)
                boxes.append(self.shifted(small, unit * 0.22))
                continue

            box = self.node(node, size)
            if kind == "sym" and node[1] in SPACED:
                pad = self.gap(unit * 0.28)
                # A sign at the start (or straight after another operator) is not spaced: -b, x = -1
                previous = nodes[index - 1] if index else None
                is_sign = node[1] in "+−±∓" and (previous is None or (previous[0] == "sym" and previous[1] in SPACED))
                boxes.extend([box, self.gap(1)] if is_sign else [pad, box, pad])
            elif kind == "sym" and node[1] == ",":
                boxes.extend([box, self.gap(unit * 0.2)])
            else:
                boxes.append(box)
                if kind == "ident":
                    boxes.append(self.gap(1))

        return self.row(boxes)

    def node(self, node, size):
        kind = node[0]
        unit = self.unit * size / self.base_size

        if kind == "ident":
            word = node[1]
            italic = word.isalpha() and len(word) == 1
            return self.text(word, size, italic)

        if kind == "sym":
            return self.text(node[1], size)

        if kind == "over":
            top = self.sequence(node[1], size * 0.92)
            bottom = self.sequence(node[2], size * 0.92)
            width = max(top.width, bottom.width) + unit * 0.3
            axis = unit * 0.3
            line_gap = max(2, unit * 0.12)
            color = self.color

            def draw(canvas, x, y):
                canvas.create_line(x + 1, y - axis, x + width - 1, y - axis, fill=color, width=1)
                top.draw(canvas, x + (width - top.width) / 2, y - axis - line_gap - top.desc)
                bottom.draw(canvas, x + (width - bottom.width) / 2, y - axis + line_gap + bottom.asc)

            return Box(
                width,
                axis + line_gap + top.desc + top.asc,
                bottom.asc + bottom.desc + line_gap - axis,
                draw,
            )

        if kind == "sqrt":
            inner = self.sequence(node[1], size)
            lead = unit * 0.6
            top_pad = max(3, unit * 0.15)
            color = self.color
            asc, desc = inner.asc + top_pad + 1, inner.desc

            def draw(canvas, x, y):
                top, bottom = y - asc + 1, y + desc
                middle = (top + bottom) / 2
                end = x + lead + inner.width + 3
                canvas.create_line(
                    x, middle + 2, x + lead * 0.35, middle, x + lead * 0.65, bottom, x + lead, top, end, top,
                    fill=color, width=1,
                )
                inner.draw(canvas, x + lead + 1, y)

            return Box(lead + inner.width + 4, asc, desc, draw)

        if kind == "pow":
            base = self.sequence(node[1], size)
            power = self.sequence(node[2], size * 0.7)
            lift = max(unit * 0.38, base.asc - power.desc - unit * 0.1)
            raised = self.shifted(power, -lift)
            return self.row([base, self.gap(1), raised])

        if kind == "bar":
            inner = self.sequence(node[1], size)
            color = self.color
            rise = inner.asc + 2

            def draw(canvas, x, y):
                canvas.create_line(x, y - rise, x + inner.width, y - rise, fill=color, width=1)
                inner.draw(canvas, x, y)

            return Box(inner.width, rise + 2, inner.desc, draw)

        if kind in ("matrix", "det"):
            return self.grid(node[1], kind, size, unit)

        return self.text("", size)

    def grid(self, rows, kind, size, unit):
        cells = [[self.sequence(cell, size) for cell in row] for row in rows]
        if not cells or not cells[0]:
            return self.text("", size)

        col_widths = [max(row[c].width for row in cells) for c in range(len(cells[0]))]
        row_asc = [max(box.asc for box in row) for row in cells]
        row_desc = [max(box.desc for box in row) for row in cells]
        gap_x, gap_y, pad = unit * 0.7, unit * 0.25, unit * 0.35

        total_h = sum(row_asc) + sum(row_desc) + gap_y * (len(cells) - 1)
        inner_w = sum(col_widths) + gap_x * (len(col_widths) - 1)
        axis = unit * 0.3
        asc, desc = total_h / 2 + axis, total_h / 2 - axis
        width = inner_w + 2 * pad + unit * 0.5
        color = self.color

        def draw(canvas, x, y):
            top, bottom = y - asc, y + desc
            left, right = x + 2, x + width - 2

            if kind == "matrix":
                arm = unit * 0.25
                for edge, direction in ((left, 1), (right, -1)):
                    canvas.create_line(edge + direction * arm, top, edge, top, edge, bottom,
                                       edge + direction * arm, bottom, fill=color, width=1)
            else:
                canvas.create_line(left, top, left, bottom, fill=color, width=1)
                canvas.create_line(right, top, right, bottom, fill=color, width=1)

            cursor_y = top
            for r, row in enumerate(cells):
                baseline = cursor_y + row_asc[r]
                cursor_x = x + unit * 0.25 + pad
                for c, box in enumerate(row):
                    box.draw(canvas, cursor_x + (col_widths[c] - box.width) / 2, baseline)
                    cursor_x += col_widths[c] + gap_x
                cursor_y += row_asc[r] + row_desc[r] + gap_y

        return Box(width, asc, desc, draw)


def draw_maths(canvas, source, size=14, color="black", background=None, family="Arial"):
    """Draw the expression on the canvas and shrink the canvas to fit it.
    Returns False (and shows the plain text instead) if it can't be drawn."""
    canvas.delete("all")
    if background is not None:
        canvas.configure(bg=background)

    try:
        layout = Layout(canvas, family, size, color)
        box = layout.sequence(parse_maths(source), size)
        pad = 3
        canvas.configure(
            width=int(box.width) + 2 * pad,
            height=int(box.asc + box.desc) + 2 * pad,
            highlightthickness=0, bd=0,
        )
        box.draw(canvas, pad, pad + box.asc)
        return True
    except Exception:
        font = tkfont.Font(root=canvas, family=family, size=size)
        canvas.configure(width=font.measure(source) + 8, height=font.metrics("linespace") + 6)
        canvas.create_text(4, 3, text=source, anchor="nw", font=font, fill=color)
        return False

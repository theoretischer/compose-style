"""Erzeugt Symbols.kt aus den Lucide-Symbolen. Aufruf: python tools/symbols.py <Ordner mit SVGs>"""
import re, sys, xml.etree.ElementTree as ET
from pathlib import Path

NAMES = """menu square-pen search book-open calendar-1 calendar-clock settings folder folder-open plus chevron-right
chevron-down chevron-left mic image arrow-up arrow-down arrow-left square x check copy refresh-cw pencil trash
ellipsis-vertical server user download external-link file-text play folder-input shield-check smartphone lock
message-square camera paperclip
arrow-right panel-left send folder-plus quote file-plus bell minus repeat clock chart-line alarm-clock circle-check cloud-off bold italic list list-ordered underline history link circle save upload key-round log-out notebook-text""".split()

def num(e, k): return float(e.get(k, 0))
def f(v): return f"{v:g}"

def path(e):
    tag = e.tag.split("}")[-1]
    if tag == "path": return e.get("d")
    if tag == "circle":
        x, y, r = num(e, "cx"), num(e, "cy"), f(num(e, "r"))
        d = f(2 * num(e, "r"))
        return f"M{f(x - num(e, 'r'))} {f(y)}a{r} {r} 0 1 0 {d} 0a{r} {r} 0 1 0 -{d} 0z"
    if tag == "line": return f"M{e.get('x1')} {e.get('y1')}L{e.get('x2')} {e.get('y2')}"
    if tag == "rect":
        x, y, w, h = (num(e, k) for k in ("x", "y", "width", "height"))
        r = num(e, "rx") or num(e, "ry")
        a = lambda dx, dy: f"a{f(r)} {f(r)} 0 0 1 {f(dx)} {f(dy)}" if r else ""
        return (f"M{f(x + r)} {f(y)}h{f(w - 2*r)}{a(r, r)}v{f(h - 2*r)}{a(-r, r)}"
                f"h{f(-(w - 2*r))}{a(-r, -r)}v{f(-(h - 2*r))}{a(r, -r)}z")
    raise SystemExit(f"unbekannt: {tag}")

out = ["package dev.theoretischer.style", "", "import androidx.compose.ui.graphics.Color",
       "import androidx.compose.ui.graphics.SolidColor", "import androidx.compose.ui.graphics.StrokeCap",
       "import androidx.compose.ui.graphics.StrokeJoin", "import androidx.compose.ui.graphics.vector.ImageVector",
       "import androidx.compose.ui.graphics.vector.PathParser", "import androidx.compose.ui.unit.dp", "",
       "private fun symbol(name: String, vararg paths: String, filled: Boolean = false) = lazy {",
       "    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {",
       "        paths.forEach {", "            addPath(",
       "                PathParser().parsePathString(it).toNodes(),",
       "                fill = if (filled) SolidColor(Color.Black) else null,",
       "                stroke = SolidColor(Color.Black),", "                strokeLineWidth = 2f,",
       "                strokeLineCap = StrokeCap.Round,", "                strokeLineJoin = StrokeJoin.Round,",
       "            )", "        }", "    }.build()", "}", "",
       "/** Linien-Symbole von Lucide (ISC). Erzeugt mit tools/symbols.py, nicht von Hand ändern. */", "object Symbols {"]
for n in NAMES:
    name = "".join(p.capitalize() for p in n.split("-"))
    name = {"X": "Close", "EllipsisVertical": "More", "Calendar1": "Calendar"}.get(name, name)
    paths = [path(e) for e in ET.parse(Path(sys.argv[1]) / f"{n}.svg").getroot()]
    args = "".join(f'        "{p}",\n' for p in paths)
    out.append(f'    val {name}: ImageVector by symbol(\n        "{name}",\n{args}    )')
# Der Stopp-Knopf braucht eine gefüllte, kleinere Fläche.
out.append('    val Stop: ImageVector by symbol("Stop", "M8 7h8a1 1 0 0 1 1 1v8a1 1 0 0 1 -1 1h-8a1 1 0 0 1 -1 -1v-8a1 1 0 0 1 1 -1z", filled = true)')
out.append("}\n")
Path("src/commonMain/kotlin/dev/theoretischer/style/Symbols.kt").write_text("\n".join(out))

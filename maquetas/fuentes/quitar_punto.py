"""Genera tarjetas-800.woff2: Dosis ExtraBold con el cero sin punto (licencia OFL, por eso cambia de nombre)."""
from fontTools.pens.recordingPen import DecomposingRecordingPen
from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

f = TTFont("dosis-latin-800-normal.woff2")
gs = f.getGlyphSet()
rec = DecomposingRecordingPen(gs)
gs["zero"].draw(rec)
contours, cur = [], []
for op in rec.value:
    cur.append(op)
    if op[0] in ("closePath", "endPath"):
        contours.append(cur)
        cur = []

def area(c):
    p = BoundsPen(gs)
    for name, args in c:
        getattr(p, name)(*args)
    x0, y0, x1, y1 = p.bounds
    return (x1 - x0) * (y1 - y0)

assert len(contours) == 3
contours.remove(min(contours, key=area))
pen = TTGlyphPen(gs)
for c in contours:
    for name, args in c:
        getattr(pen, name)(*args)
f["glyf"]["zero"] = pen.glyph()
for n in f["name"].names:
    if n.nameID in (1, 3, 4, 6, 16):
        n.string = "KarooTarjetas-ExtraBold" if n.nameID in (3, 6) else "Karoo Tarjetas"
f.save("tarjetas-800.woff2")

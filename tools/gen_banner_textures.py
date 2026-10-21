"""
Genera las texturas del carlino estilo banner (pug_banner.png y
pug_banner_black.png) para PugBannerModel.

Uso:  python tools/gen_banner_textures.py

La disposición UV coincide con los texOffs de PugBannerModel. Para retocar
colores, cambia las paletas FAWN / BLACK y vuelve a ejecutar el script.
"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/minepug/textures/entity"

FAWN = {
    "F": (222, 184, 128),  # leonado
    "D": (188, 148, 98),   # leonado oscuro (arrugas, raya del lomo)
    "C": (240, 216, 172),  # crema (pecho, panza, patas)
    "K": (36, 31, 31),     # negro de la máscara y orejas
    "G": (66, 56, 52),     # gris oscuro (bordes de la máscara)
    "N": (18, 16, 16),     # trufa
    "W": (244, 242, 236),  # brillo de los ojos
    "P": (226, 110, 122),  # lengua
    "Q": (190, 80, 96),    # lengua oscura
    "S": (130, 104, 76),   # almohadillas
}
BLACK = dict(FAWN)
BLACK.update({
    "F": (48, 45, 50),
    "D": (36, 34, 38),
    "C": (66, 63, 68),
    "K": (24, 23, 25),
    "G": (34, 33, 36),
    "N": (14, 13, 14),
    "S": (30, 29, 31),
})


def faces(u, v, w, h, d):
    """Rectángulos (x, y, ancho, alto) de las caras de un cubo de Minecraft."""
    return {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "side1": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "side2": (u + d + w, v + d, d, h),
        "back": (u + d + w + d, v + d, w, h),
    }


class Painter:
    def __init__(self, palette, seed):
        self.img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
        self.pal = palette
        self.rng = random.Random(seed)

    def px(self, x, y, key, jitter=7):
        r, g, b = self.pal[key]
        j = self.rng.randint(-jitter, jitter) if jitter else 0
        self.img.putpixel((x, y), (max(0, min(255, r + j)), max(0, min(255, g + j)), max(0, min(255, b + j)), 255))

    def fill(self, rect, key, jitter=7):
        x0, y0, w, h = rect
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                self.px(x, y, key, jitter)

    def pattern(self, rect, rows, jitter=7):
        x0, y0, w, h = rect
        assert len(rows) == h and all(len(r) == w for r in rows), (rect, rows)
        for dy, row in enumerate(rows):
            for dx, key in enumerate(row):
                self.px(x0 + dx, y0 + dy, key, 0 if key in "WN" else jitter)


def paint(palette, seed):
    p = Painter(palette, seed)

    # Pecho 7x8x5 en (0, 40): cara delantera plana, un panel crema.
    c = faces(0, 40, 7, 8, 5)
    p.fill(c["top"], "F")
    p.fill(c["bottom"], "C")
    for side in ("side1", "side2"):
        x, y, w, h = c[side]
        p.fill((x, y, w, h - 1), "F")
        p.fill((x, y + h - 1, w, 1), "C")
    p.pattern(c["front"], [
        "FFFFFFF",
        "FCCCCCF",
        "FCCCCCF",
        "FCCCCCF",
        "FCCCCCF",
        "FCCCCCF",
        "FCCCCCF",
        "FCCCCCF",
    ], jitter=4)
    p.fill(c["back"], "F")

    # Lomo 6x6x7 en (26, 40): leonado con la raya oscura del lomo.
    b = faces(26, 40, 6, 6, 7)
    p.fill(b["top"], "F")
    x, y, w, h = b["top"]
    for yy in range(y, y + h):
        p.px(x + 2, yy, "D")
        p.px(x + 3, yy, "D")
    p.fill(b["bottom"], "C")
    for side in ("side1", "side2"):
        x, y, w, h = b[side]
        p.fill((x, y, w, h - 1), "F")
        p.fill((x, y + h - 1, w, 1), "C")
    p.fill(b["front"], "F")
    p.fill(b["back"], "F")

    # Muslos 3x5x5 en (28, 19): leonados.
    for name, rect in faces(28, 19, 3, 5, 5).items():
        p.fill(rect, "C" if name == "bottom" else "F")

    # Cuartos traseros (sentado): bloque trasero 6x7x5 en (64, 0) y losa
    # del lomo 6x4x8.14 en (0, 0) (se pinta 6x4x9 para cubrir el pico),
    # cuya cara de arriba es la pendiente de la espalda, con la raya oscura.
    for name, rect in faces(64, 0, 6, 7, 5).items():
        p.fill(rect, "C" if name == "bottom" else "F")
    s = faces(0, 0, 6, 4, 9)
    for name, rect in s.items():
        p.fill(rect, "F")
    x, y, w, h = s["top"]
    for yy in range(y, y + h):
        p.px(x + 2, yy, "D")
        p.px(x + 3, yy, "D")

    # Cabeza 8x7x6 en (0, 19).
    hd = faces(0, 19, 8, 7, 6)
    p.pattern(hd["top"], [
        "FFFFFFFF",
        "FFFDDFFF",
        "FFDFFDFF",
        "FFFFFFFF",
        "FFFFFFFF",
        "FFFFFFFF",
    ])
    p.fill(hd["bottom"], "C")
    for side in ("side1", "side2"):
        p.fill(hd[side], "F")
    p.pattern(hd["front"], [
        "FFDFFDFF",
        "FFDDDDFF",
        "FWKGGKWF",
        "FKKGGKKF",
        "FGKKKKGF",
        "FGKKKKGF",
        "FFKKKKFF",
    ])
    p.fill(hd["back"], "F")

    # Hocico negro 4x3x2 en (40, 0).
    m = faces(40, 0, 4, 3, 2)
    p.fill(m["top"], "K")
    p.fill(m["bottom"], "K")
    p.fill(m["side1"], "K")
    p.fill(m["side2"], "K")
    p.pattern(m["front"], [
        "KNNK",
        "KKKK",
        "GKKG",
    ])
    p.fill(m["back"], "K")

    # Lengua 2x1x1 en (40, 6).
    for name, rect in faces(40, 6, 2, 1, 1).items():
        p.fill(rect, "Q" if name in ("bottom", "back") else "P", 5)

    # Orejas 2x3x3 en (40, 9): negras, algo más claras por arriba.
    for name, rect in faces(40, 9, 2, 3, 3).items():
        p.fill(rect, "G" if name == "top" else "K")

    # Patas 3x5x3 en (0, 32): leonadas con las patitas crema.
    lg = faces(0, 32, 3, 5, 3)
    p.fill(lg["top"], "F")
    p.fill(lg["bottom"], "S")
    for side in ("side1", "front", "side2", "back"):
        x, y, w, h = lg[side]
        p.fill((x, y, w, h - 1), "F")
        p.fill((x, y + h - 1, w, 1), "C")

    # Cola rizada: tres tramos.
    for (u, v, w, h, d) in ((12, 32, 2, 3, 2), (20, 32, 2, 2, 3), (30, 32, 2, 2, 1)):
        for name, rect in faces(u, v, w, h, d).items():
            p.fill(rect, "C" if name == "bottom" else "F")
        p.fill(faces(u, v, w, h, d)["top"], "D")

    return p.img


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    paint(FAWN, 1).save(OUT / "pug_banner.png")
    paint(BLACK, 2).save(OUT / "pug_banner_black.png")
    print("OK ->", OUT)


if __name__ == "__main__":
    main()

"""
Genera las texturas del carlino estilo banner (pug_banner.png y
pug_banner_black.png) para PugBannerModel.

Uso:  python tools/gen_banner_textures.py

La disposición UV coincide con los texOffs de PugBannerModel. Para retocar
colores, cambia las paletas FAWN / BLACK y vuelve a ejecutar el script.

La cara (ojos grandes con brillo que doblan la esquina de la cabeza, máscara
y morro con brillos) está adaptada de la textura clásica pug.png de MorePugMod
(MIT): usa sus mismos colores y su mismo dibujo, fila a fila, pero ensanchado
de 7 a 8 píxeles (duplicando la columna central), con los ojos una fila más
abajo, una fila de la máscara menos y el morro reducido de 5 a 4 de ancho.
"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/minepug/textures/entity"

FAWN = {
    "F": (222, 184, 128),  # leonado
    "D": (188, 148, 98),   # leonado oscuro (arrugas, raya del lomo)
    "C": (240, 216, 172),  # crema (pecho, panza, patas)
    "K": (28, 31, 36),     # negro de las orejas (el de la máscara clásica)
    "G": (38, 42, 51),     # gris oscuro (parte de arriba de las orejas)
    "N": (18, 16, 16),     # trufa
    "W": (244, 242, 236),  # brillo de los ojos
    "P": (226, 110, 122),  # lengua
    "Q": (190, 80, 96),    # lengua oscura
    "S": (130, 104, 76),   # almohadillas
    # Cara copiada de la textura clásica (pug.png), sin ruido:
    "1": (18, 19, 24),     # máscara, lo más oscuro
    "2": (28, 31, 36),     # máscara
    "3": (38, 42, 51),     # brillo suave del morro
    "4": (54, 59, 71),     # brillo de los lados del morro
    "5": (63, 69, 83),     # brillo de la trufa
    "E": (0, 0, 0),        # pupila
    "L": (229, 229, 229),  # brillo del ojo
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
# Colores que se pintan tal cual, sin ruido (los de la cara clásica).
EXACT = "WNEL12345"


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
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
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
                self.px(x0 + dx, y0 + dy, key, 0 if key in EXACT else jitter)


def paint(palette, seed):
    p = Painter(palette, seed)

    # Cuerpo 8x7x11 en (0, 0).
    b = faces(0, 0, 8, 7, 11)
    p.fill(b["top"], "F")
    x, y, w, h = b["top"]
    for yy in range(y, y + h):  # raya del lomo, más oscura
        p.px(x + 3, yy, "D")
        p.px(x + 4, yy, "D")
    p.fill(b["bottom"], "C")
    for side in ("side1", "side2"):
        x, y, w, h = b[side]
        p.fill((x, y, w, h - 2), "F")
        p.fill((x, y + h - 2, w, 1), "F", 12)
        p.fill((x, y + h - 1, w, 1), "C")
    p.pattern(b["front"], [  # pecho crema
        "FFFFFFFF",
        "FFCCCCFF",
        "FCCCCCCF",
        "FCCCCCCF",
        "FCCCCCCF",
        "FFCCCCFF",
        "FFCCCCFF",
    ])
    p.fill(b["back"], "F")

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
    # Los ojos doblan la esquina: una columna de ojo en cada lado, pegada a
    # la cara (la última de side1 y la primera de side2), como en el clásico.
    x, y, w, h = hd["side1"]
    p.pattern((x + w - 1, y + 2, 1, 2), ["1", "2"])
    x, y, w, h = hd["side2"]
    p.pattern((x, y + 2, 1, 2), ["1", "2"])
    # Cara del clásico (7 de ancho) con la columna central duplicada:
    # ojos grandes de 2x2 en las esquinas con el brillo por fuera, la
    # arruga entre los ojos y la máscara oscura debajo. Los ojos van una
    # fila más abajo que en el clásico (a la altura de la parte de arriba
    # del hocico) para que no se junten con las orejas dobladas.
    p.pattern(hd["front"], [
        "FFFFFFFF",
        "FFDFFDFF",
        "11DFFD11",
        "LE2DD2EL",
        "21122112",
        "D121121D",
        "D111111D",
    ])
    p.fill(hd["back"], "F")

    # Hocico negro 4x3x2 en (40, 0), con los brillos del morro clásico.
    m = faces(40, 0, 4, 3, 2)
    p.pattern(m["top"], [
        "1221",
        "2332",
    ])
    p.fill(m["bottom"], "1")
    p.pattern(m["side1"], ["22", "12", "11"])
    p.pattern(m["side2"], ["22", "21", "11"])
    p.pattern(m["front"], [
        "2552",
        "4334",
        "1221",
    ])
    p.fill(m["back"], "1")

    # Lengua 2x1x1 en (40, 6).
    for name, rect in faces(40, 6, 2, 1, 1).items():
        p.fill(rect, "Q" if name in ("bottom", "back") else "P", 5)

    # Orejas 2x3x3 en (40, 9): negras, algo más claras por arriba.
    for name, rect in faces(40, 9, 2, 3, 3).items():
        p.fill(rect, "G" if name == "top" else "K")

    # Patas traseras 3x4x3 en (0, 32): leonadas con las patitas crema.
    lg = faces(0, 32, 3, 4, 3)
    p.fill(lg["top"], "F")
    # Planta crema con almohadillas: se ve de frente al sentarse con las
    # patas estiradas (dos deditos arriba y la almohadilla abajo; la última
    # fila es la de arriba).
    p.pattern(lg["bottom"], ["CSC", "CCC", "SCS"])
    for side in ("side1", "front", "side2", "back"):
        x, y, w, h = lg[side]
        p.fill((x, y, w, h - 1), "F")
        p.fill((x, y + h - 1, w, 1), "C")

    # Cola rizada: tres tramos.
    for (u, v, w, h, d) in ((12, 32, 2, 3, 2), (20, 32, 2, 2, 3), (30, 32, 2, 2, 1)):
        for name, rect in faces(u, v, w, h, d).items():
            p.fill(rect, "C" if name == "bottom" else "F")
        p.fill(faces(u, v, w, h, d)["top"], "D")

    # Pecho plano de sentado 8x7x5 en (0, 40): panel crema delante.
    c = faces(0, 40, 8, 7, 5)
    p.fill(c["top"], "F")
    p.fill(c["bottom"], "C")
    for side in ("side1", "side2", "back"):
        p.fill(c[side], "F")
    p.pattern(c["front"], [
        "FFFFFFFF",
        "FCCCCCCF",
        "FCCCCCCF",
        "FCCCCCCF",
        "FCCCCCCF",
        "FCCCCCCF",
        "FCCCCCCF",
    ], jitter=4)

    # Patas delanteras 3.25x6x3 en (28, 40) (se pinta 4 de ancho).
    fl = faces(28, 40, 4, 6, 3)
    p.fill(fl["top"], "F")
    p.fill(fl["bottom"], "S")
    for side in ("side1", "front", "side2", "back"):
        x, y, w, h = fl[side]
        p.fill((x, y, w, h - 1), "F")
        p.fill((x, y + h - 1, w, 1), "C")

    # Culo plano de sentado 9x5x8 en (28, 18): los muslos leonados a los
    # lados, la grupa arriba y crema por delante (entre las patas).
    hc = faces(28, 18, 9, 5, 8)
    p.fill(hc["top"], "F")
    p.fill(hc["bottom"], "C")
    for side in ("side1", "side2", "back"):
        x, y, w, h = hc[side]
        p.fill((x, y, w, h - 1), "F")
        p.fill((x, y + h - 1, w, 1), "F", 12)
    p.pattern(hc["front"], [
        "FFFFFFFFF",
        "FFCCCCCFF",
        "FCCCCCCCF",
        "FCCCCCCCF",
        "FCCCCCCCF",
    ])

    # Cuello ancho e inclinado 8x5x7 en (0, 52) (se dibuja 7.6 de ancho):
    # leonado, con un pliegue en la nuca justo detrás de la cabeza (las
    # filas y columnas del lado de la cara quedan dentro de la cabeza), y
    # crema por debajo.
    nk = faces(0, 52, 8, 5, 7)
    p.pattern(nk["top"], [
        "FFFFFFFF",
        "FFFFFFFF",
        "FFFFFFFF",
        "FFFFFFFF",
        "FDDDDDDF",
        "FFFFFFFF",
        "FFFFFFFF",
    ])
    p.fill(nk["bottom"], "C")
    p.pattern(nk["side1"], ["FFFFDFF", "FFFFDFF", "FFFFFFF", "FFFFFFF", "FFFFFFF"])
    p.pattern(nk["side2"], ["FFDFFFF", "FFDFFFF", "FFFFFFF", "FFFFFFF", "FFFFFFF"])
    p.fill(nk["front"], "C")
    p.fill(nk["back"], "F")

    return p.img


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    paint(FAWN, 1).save(OUT / "pug_banner.png")
    paint(BLACK, 2).save(OUT / "pug_banner_black.png")
    print("OK ->", OUT)


if __name__ == "__main__":
    main()

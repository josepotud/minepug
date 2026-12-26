"""
Genera los iconos del mod: el huevo generador (pug_spawn_egg.png), la pelota
(pug_ball.png) y el icono de la lista de mods (icon.png).

Uso:  python tools/gen_icons.py

Cada dibujo es una rejilla de letras; cada letra es un color de su paleta y el
punto es transparente. Para retocarlos, cambia una letra o un color y vuelve a
ejecutar el script.
"""
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/minepug"

EGG_COLORS = {
    "o": (140, 98, 54),    # contorno
    "O": (108, 73, 40),    # contorno en sombra
    "L": (248, 220, 168),  # brillo
    "F": (226, 188, 130),  # leonado
    "S": (196, 152, 96),   # leonado en sombra
    "D": (172, 126, 76),   # arrugas de la frente
    "K": (30, 27, 30),     # máscara y orejas
    "G": (62, 57, 62),     # brillo de las orejas y del hocico
    "N": (12, 11, 13),     # trufa y boca
    "W": (246, 244, 238),  # brillo de los ojos
    "P": (232, 116, 128),  # lengua
    "Q": (196, 82, 98),    # lengua en sombra
}
EGG = [
    "................",
    "......oooo......",
    ".KKKooLFFFooKKK.",
    ".KGKLLFFFFFSKGK.",
    ".KGKLLDFFDFSKKK.",
    ".KKKLFFDDFFSKKK.",
    "..KoLFFFFFFSOK..",
    "..oLKKKFFKKKSO..",
    "..oLKWKKKKWKSO..",
    "..oLKKGNNGKKSO..",
    "..oFFKGGGKKSSO..",
    "..oFFKNNNNKSSO..",
    "..oFFSKPPKSSSO..",
    "...oFSSPQSSSO...",
    "....oOSSSSOO....",
    "......OOOO......",
]

BALL_COLORS = {
    "o": (112, 26, 28),    # contorno
    "O": (84, 18, 24),     # contorno en sombra
    "h": (255, 226, 218),  # brillo
    "l": (240, 122, 106),  # rojo claro
    "r": (208, 62, 54),    # rojo
    "d": (164, 42, 42),    # rojo en sombra
    "w": (250, 246, 238),  # franja
    "v": (214, 202, 192),  # franja en sombra
    "u": (150, 130, 122),  # contorno de la franja
}
BALL = [
    "................",
    "................",
    "......oooo......",
    "....oollrruu....",
    "...ollllrwwvu...",
    "...olhllrwwvu...",
    "..ollhlrwwvrdO..",
    "..olllrrwwvrdO..",
    "..olrrrwwvrrdO..",
    "..orrrwwwvrddO..",
    "...uwwwwvrrdO...",
    "...uvwvvrrddO...",
    "....uuddddOO....",
    "......OOOO......",
    "................",
    "................",
]

ICON_COLORS = {
    "F": (226, 188, 130),
    "L": (244, 214, 162),
    "S": (200, 157, 101),
    "D": (178, 133, 82),
    "K": (30, 27, 30),
    "G": (56, 51, 57),
    "H": (82, 76, 84),
    "B": (96, 58, 34),     # iris
    "N": (12, 11, 13),
    "W": (246, 244, 238),
    "P": (232, 116, 128),
    "Q": (196, 82, 98),
}
ICON_SIZE = 32
ICON_SCALE = 4


def draw(rows, colors):
    assert len({len(r) for r in rows}) == 1, [len(r) for r in rows]
    img = Image.new("RGBA", (len(rows[0]), len(rows)), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != ".":
                img.putpixel((x, y), (*colors[key], 255))
    return img


def draw_icon():
    """Cabeza del carlino de frente sobre un fondo de cielo y hierba."""
    img = Image.new("RGBA", (ICON_SIZE, ICON_SIZE), (0, 0, 0, 0))

    def rect(x, y, w, h, color):
        rgb = ICON_COLORS[color] if isinstance(color, str) else color
        img.paste((*rgb, 255), (x, y, x + w, y + h))

    # Fondo: cielo en franjas y una tira de hierba.
    for y, sky in ((0, (96, 164, 214)), (8, (122, 184, 226)), (16, (154, 206, 236))):
        rect(0, y, 32, 32 - y, sky)
    rect(0, 24, 32, 8, (110, 156, 62))
    rect(0, 24, 32, 1, (142, 186, 82))
    for x, y in ((1, 27), (3, 29), (28, 28), (30, 26), (2, 25), (29, 30)):
        rect(x, y, 1, 1, (84, 126, 48))

    # Cuello y pecho, por debajo de la cabeza.
    rect(8, 27, 16, 5, "S")
    rect(11, 28, 10, 4, "L")

    # Cabeza de 22x21 con luz desde arriba a la izquierda.
    rect(5, 6, 22, 22, "F")
    rect(5, 6, 22, 2, "L")
    rect(5, 8, 1, 18, "L")
    rect(25, 8, 2, 20, "S")
    rect(5, 27, 22, 1, "S")
    for x in (5, 26):  # contorno y esquinas de abajo recortadas
        rect(x, 8, 1, 19, "D")
        rect(x, 27, 1, 1, (110, 156, 62))
    rect(6, 27, 20, 1, "D")

    # Arrugas de la frente.
    rect(12, 9, 2, 3, "D")
    rect(18, 9, 2, 3, "D")
    rect(14, 11, 4, 1, "D")

    # Orejas dobladas: anchas arriba y en punta hacia abajo.
    for x, tip in ((3, 3), (23, 25)):
        rect(x, 4, 6, 5, "K")
        rect(tip, 9, 4, 2, "K")
        rect(tip + (0 if x == 3 else 2), 11, 2, 1, "K")
        rect(x, 4, 6, 1, "G")
        rect(x + 1, 6, 2, 2, "G")

    # Ojos grandes y redondos: mancha, iris marrón y brillo.
    for x, iris, shine in ((7, 8, 8), (19, 20, 20)):
        rect(x + 1, 13, 4, 7, "K")
        rect(x, 14, 6, 5, "K")
        rect(iris, 14, 4, 4, "B")
        rect(iris + 1, 15, 3, 3, "N")
        rect(shine, 14, 2, 2, "W")

    # Hocico ancho con trufa y boca.
    rect(10, 18, 12, 8, "K")
    rect(9, 20, 14, 5, "K")
    rect(11, 20, 10, 3, "G")
    rect(13, 17, 6, 3, "N")
    rect(14, 17, 3, 1, "H")
    rect(15, 20, 2, 3, "N")
    rect(11, 23, 10, 1, "N")

    # Lengua.
    rect(14, 24, 4, 3, "P")
    rect(16, 24, 2, 3, "Q")

    # Esquinas redondeadas.
    for x, y in ((0, 0), (1, 0), (0, 1)):
        for px, py in ((x, y), (31 - x, y), (x, 31 - y), (31 - x, 31 - y)):
            img.putpixel((px, py), (0, 0, 0, 0))
    return img.resize((ICON_SIZE * ICON_SCALE,) * 2, Image.NEAREST)


def main():
    draw(EGG, EGG_COLORS).save(ASSETS / "textures/item/pug_spawn_egg.png")
    draw(BALL, BALL_COLORS).save(ASSETS / "textures/item/pug_ball.png")
    draw_icon().save(ASSETS / "icon.png")
    print("OK ->", ASSETS)


if __name__ == "__main__":
    main()

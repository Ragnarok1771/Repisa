from lib import *
from d50a import row, case_front
import math, random
ICONS = []
def add(name, body): ICONS.append((name, svg(body)))

# 26 Papel recortado por capas
b = rect(0, 0, 108, 108, "#F6E7CF")
for i, (c, y) in enumerate([("#F2C38A", 30), ("#E8A262", 44), ("#D27A3E", 58), ("#A8542A", 72)]):
    b += path(f"M0,{y+6} Q27,{y-4} 54,{y+4} T108,{y} V108 H0 Z", c, 'opacity="1"') + path(f"M0,{y+6} Q27,{y-4} 54,{y+4} T108,{y}", "none", 'stroke="#000" stroke-width="2" opacity=".08"')
b += rect(28, 60, 52, 4, "#6A3418", 1)
for i, (w, h, c) in enumerate([(7, 24, "#FFF4E0"), (6, 20, "#2FB6A6"), (8, 28, "#FFF4E0"), (6, 22, "#E0567A"), (7, 26, "#FFF4E0")]):
    x = 32 + sum(ww + 2 for ww, _, _ in [(7, 0, 0), (6, 0, 0), (8, 0, 0), (6, 0, 0), (7, 0, 0)][:i])
    b += rect(x + 1, 60 - h + 1.5, w, h, "#000", 1, 'opacity=".12"') + rect(x, 60 - h, w, h, c, 1)
add("Papel recortado", b)
# 27 Línea dorada (dibujo de líneas finas)
b = rect(0, 0, 108, 108, rad([(0, "#1E2A2A"), (1, "#0A1010")], .5, .4, .8)); st = f'stroke="{GOLD()}" stroke-width="1.8" stroke-linejoin="round" stroke-linecap="round"'
b += path("M26,22 H82 V88 H26 Z M26,50 H82 M26,70 H82", "none", st)
for x, h in [(30, 22), (36, 18), (41, 24), (47, 20), (53, 22), (60, 16), (65, 21), (71, 19)]:
    b += path(f"M{x},50 V{50-h} H{x+4} V50", "none", st.replace('1.8', '1.3'))
for x, h in [(31, 14), (37, 16), (43, 12), (49, 15)]:
    b += path(f"M{x},70 V{70-h} H{x+4} V70", "none", st.replace('1.8', '1.3'))
b += path("M60,70 l8,-14 l8,14", "none", st.replace('1.8', '1.3')) + path("M22,88 H86", "none", st)
add("Línea dorada", b)
# 28 Logotipo: R cuya pata es una balda
b = rect(0, 0, 108, 108, lin([(0, "#2A1C14"), (1, "#140C08")]))
b += path("M36,82 V26 H58 A14,14 0 0 1 58,54 H36", "none", f'stroke="{GOLD()}" stroke-width="9" stroke-linejoin="round"')
b += path("M50,54 L66,74", "none", f'stroke="{GOLD()}" stroke-width="9" stroke-linecap="round"') + rect(28, 80, 54, 6, GOLDH(), 2)
b += spine(68, 80, 5, 14, "#2FB6A6") + spine(74, 80, 5, 18, "#E0567A")
add("R con balda (logotipo)", b)
# 29 R con una caja de juego en el hueco
b = rect(0, 0, 108, 108, lin([(0, "#E8662A"), (1, "#B8401A")], 0, 0, 1, 1))
b += path("M34,86 V22 H58 A16,16 0 0 1 58,54 H34 M54,54 L72,86", "none", 'stroke="#FFF4E0" stroke-width="10" stroke-linejoin="round" stroke-linecap="round"')
b += rect(51, 31, 10, 15, "#2B1A0C", 1.5) + rect(51, 31, 10, 3, "#FFC15E", 1)
add("R con caja dentro", b)
# 30 Escudo heráldico con lomos y corona
b = wall("#3A2A2A", "#1E1414", "#0C0808") + shadow(54, 94, 24, 3)
shield = "M28,26 H80 V56 Q80,80 54,92 Q28,80 28,56 Z"
b += path(shield, GOLD()) + path("M32,30 H76 V56 Q76,76 54,87 Q32,76 32,56 Z", lin([(0, "#7A1E2A"), (1, "#3A0E14")]))
b += spines_row(39, 66, [(6, 22, "#FFC15E"), (7, 28, "#F3E6D3"), (6, 24, "#FFC15E"), (7, 26, "#F3E6D3")]) + rect(36, 66, 36, 3, GOLD(), 1)
b += path("M40,24 L43,12 L48,19 L54,9 L60,19 L65,12 L68,24 Z", GOLD())
add("Escudo de la colección", b + vignette())
# 31 Botón Play formado por lomos
b = rect(0, 0, 108, 108, rad([(0, "#3A2A5A"), (1, "#120A20")], .5, .4, .8))
cid = uid("t"); tri = "M38,24 L82,54 L38,84 Z"; D.append(f'<clipPath id="{cid}"><path d="{tri}"/></clipPath>')
b += f'<g clip-path="url(#{cid})">' + ''.join(spine(36 + i * 5.2, 86, 5, 64, COLORS[i % 10]) for i in range(9)) + '</g>'
b += path(tri, "none", 'stroke="#fff" stroke-width="2" stroke-linejoin="round" opacity=".5"')
add("Play de lomos", b)
# 32 Caja con el triángulo Play en la portada
b = wall("#2A3A4A", "#141E28", "#080C10") + case_front(34, 22, 40, 62, "#2FB6A6", "") + circ(56, 52, 13, "#fff", 'opacity=".9"') + path("M52,45 L63,52 L52,59 Z", "#1F7A6E")
add("Caja con Play", b + vignette())
# 33 Estrella dorada sobre la balda (favoritos)
b = wall() + glow(54, 42, 30, "#FFE9A8", .4)
star = ' '.join(f'{54 + (22 if k % 2 == 0 else 9) * math.sin(k * math.pi / 5):.2f},{44 - (22 if k % 2 == 0 else 9) * math.cos(k * math.pi / 5):.2f}' for k in range(10))
b += f'<polygon points="{star}" fill="{GOLD()}"/>' + f'<polygon points="{star}" fill="none" stroke="#FFF1C1" stroke-width=".8" opacity=".7"/>'
b += plank(24, 72, 60, 6) + row(28, 72, 3, 8, 10, 30, 4, 5) + row(66, 72, 3, 8, 11, 31, 4, 5)
add("Estrella favorita", b + vignette())
# 34 Lupa sobre los lomos
b = wall("#2E3A2E", "#161E16", "#080C08") + plank(16, 74, 76, 5) + row(18, 74, 13, 20, 30, 32, 4, 5.2)
cid = uid("l"); D.append(f'<clipPath id="{cid}"><circle cx="48" cy="52" r="17"/></clipPath>')
b += f'<g clip-path="url(#{cid})"><g transform="translate(-24,-26) scale(1.5)">' + row(18, 74, 13, 20, 30, 32, 4, 5.2) + '</g></g>'
b += circ(48, 52, 17, "#BFE6F2", 'opacity=".12"') + circ(48, 52, 17, "none", f'stroke="{GOLD()}" stroke-width="4"') + path("M60,64 L76,82", "none", 'stroke="#5A3420" stroke-width="7" stroke-linecap="round"') + path("M38,42 Q42,38 48,37", "none", 'stroke="#fff" stroke-width="2" stroke-linecap="round" opacity=".6"')
add("Lupa del coleccionista", b + vignette())
# 35 Etiqueta colgante de madera con R
b = rect(0, 0, 108, 108, lin([(0, "#2E4A3A"), (1, "#14261C")])) + path("M54,8 Q60,20 54,30", "none", 'stroke="#D9C9AE" stroke-width="1.6"')
tag = "M38,30 H70 L80,42 V86 H28 V42 Z"
b += shadow(56, 92, 24, 3) + path(tag, lin([(0, "#D9A066"), (1, "#9A6034")], 0, 0, 1, 1)) + path(tag, "none", 'stroke="#6A3A1E" stroke-width="1.5"')
b += circ(54, 38, 3.2, "#14261C") + circ(54, 38, 4.4, "none", f'stroke="{GOLD()}" stroke-width="1.4"')
b += R(46, 50, 1.2, "#5A3010", 4.8) + rect(36, 80, 36, 2, "#6A3A1E", 1, 'opacity=".4"')
add("Etiqueta de madera", b)
# 36 Rack de cartuchos inclinado
b = wall("#3A2A4A", "#1C1428", "#0C0912") + shadow(54, 92, 30, 4)
b += poly([(22, 84), (86, 84), (82, 90), (26, 90)], "#3A2A2A") + rect(22, 78, 64, 6, lin([(0, "#5A4A5A"), (1, "#2A222A")]), 1)
for i in range(6):
    x = 25 + i * 10; c = COLORS[i]
    b += f'<g transform="rotate(-10 {x+4} 80)">' + rect(x, 40 + (i % 2) * 4, 9, 40, lin([(0, "#7A7A88"), (1, "#4A4A58")], 0, 0, 1, 0), 1.5) + rect(x + 1.2, 44 + (i % 2) * 4, 6.6, 18, lin([(0, light(c, .25)), (1, dark(c, .25))]), 1) + '</g>'
add("Estante de cartuchos", b + vignette())
# 37 Monocromo elegante
b = rect(0, 0, 108, 108, "#F4F4F2") + rect(24, 72, 60, 4, "#111", 1)
for x, w, h in [(28, 8, 34), (38, 6, 28), (46, 10, 42), (58, 6, 30), (66, 8, 36), (76, 4, 24)]:
    b += rect(x, 72 - h, w, h, "#111", 1) + rect(x + 1.2, 72 - h + 3, w - 2.4, 1.2, "#F4F4F2")
b += rect(46, 52, 10, 1.4, "#F4F4F2")
add("Blanco y negro", b)
# 38 Anillo arcoíris de lomos
b = rect(0, 0, 108, 108, rad([(0, "#24242E"), (1, "#0A0A10")], .5, .5, .8))
for i in range(28):
    a = i / 28 * 360; c = '#%02X%02X%02X' % tuple(int(v * 255) for v in __import__('colorsys').hsv_to_rgb(i / 28, .65, .95))
    b += f'<g transform="rotate({a} 54 54)">' + rect(51.5, 18, 5, 16, lin([(0, light(c, .2)), (1, dark(c, .25))], 0, 0, 1, 0), 1) + '</g>'
b += circ(54, 54, 16, "#14141C") + R(48.5, 44, .95, "#fff", 3.4)
add("Anillo arcoíris", b)
# 39 Cristal esmerilado con lomos detrás
b = rect(0, 0, 108, 108, lin([(0, "#5B8DEF"), (1, "#8E5BD6")], 0, 0, 1, 1)) + row(24, 70, 10, 26, 44, 33, 5, 6.5, 1.4)
b += rect(22, 30, 64, 50, "#fff", 10, 'opacity=".22"') + rect(22, 30, 64, 50, "none", 10, 'stroke="#fff" stroke-width="1.2" opacity=".6"')
b += R(47, 44, 1.05, "#fff", 4) + path("M28,34 H60", "none", 'stroke="#fff" stroke-width="1.5" stroke-linecap="round" opacity=".6"')
add("Cristal esmerilado", b)
# 40 Casa con la estantería como fachada
b = rect(0, 0, 108, 108, lin([(0, "#7FC4E8"), (1, "#CFEAF5")])) + ell(54, 96, 50, 10, "#7FBF6A") + shadow(54, 90, 32, 3)
b += poly([(22, 46), (54, 18), (86, 46)], lin([(0, "#D64545"), (1, "#8A1E2A")])) + rect(28, 44, 52, 46, lin([(0, "#9A6034"), (1, "#6A3A1E")]))
b += rect(32, 48, 44, 38, "#2A1A0E") + row(34, 62, 8, 9, 13, 34, 4, 4.8, .8) + plank(32, 62, 44, 2.5) + row(34, 85, 8, 10, 14, 35, 4, 4.8, .8)
b += rect(62, 22, 7, 14, "#8A3A2A")
add("Casa de los juegos", b)
# 41 Caja abierta con luz saliendo
b = rect(0, 0, 108, 108, rad([(0, "#2A1E3A"), (1, "#0C0814")], .5, .5, .8))
b += poly([(36, 50), (72, 50), (96, 4), (12, 4)], lin([(0, "#FFF1C1", .8), (1, "#FFF1C1", 0)]))
b += poly([(30, 52), (78, 52), (82, 88), (26, 88)], lin([(0, "#E8662A"), (1, "#8A3010")]))
b += poly([(30, 52), (78, 52), (70, 40), (38, 40)], lin([(0, "#FF9A5A"), (1, "#C25020")])) + rect(30, 50, 48, 3, "#5A2008")
b += ''.join(path(f"M{x},{y} l1.2,3 3,1.2 -3,1.2 -1.2,3 -1.2,-3 -3,-1.2 3,-1.2z", "#FFF8D8") for x, y in [(40, 24), (66, 18), (54, 10), (30, 34), (76, 32)])
add("Caja que brilla", b)
# 42 Campana de cristal con una caja (vitrina de coleccionista)
b = wall("#3A2A3A", "#1C141C", "#0C080C") + shadow(54, 92, 28, 3)
b += rect(26, 82, 56, 8, lin([(0, "#9A6034"), (1, "#5A3420")]), 2) + rect(30, 78, 48, 5, GOLDH(), 1)
b += case_front(42, 40, 24, 36, "#E0567A")
bell = "M32,78 V40 A22,22 0 0 1 76,40 V78"
b += path(bell + " Z", "#BFE6F2", 'opacity=".12"') + path(bell, "none", 'stroke="#DDF3FA" stroke-width="1.5" opacity=".8"') + path("M37,72 V42 A17,17 0 0 1 46,26", "none", 'stroke="#fff" stroke-width="2.5" stroke-linecap="round" opacity=".5"')
b += circ(54, 16, 3, GOLD())
add("Campana de coleccionista", b + vignette())
# 43 Pedestal de museo con foco y cordones
b = rect(0, 0, 108, 108, lin([(0, "#2A2A30"), (1, "#121216")])) + poly([(46, 0), (62, 0), (80, 70), (28, 70)], "#FFF1C1", 'opacity=".12"')
b += rect(38, 64, 32, 28, lin([(0, "#F3F0EA"), (1, "#BDB6AA")], 0, 0, 1, 0), 1) + rect(35, 62, 38, 4, "#FFFFFF", 1)
b += case_front(44, 30, 20, 32, "#5B8DEF")
b += rect(14, 72, 3, 22, GOLD()) + rect(91, 72, 3, 22, GOLD()) + path("M16,76 Q35,90 54,84 Q73,90 92,76", "none", 'stroke="#B8243A" stroke-width="2.4"')
add("Pieza de museo", b)
# 44 Balda decorada de frente
b = wall("#5A4A3A", "#2E241A", "#14100A", .25) + plank(14, 70, 80, 6)
b += rect(20, 60, 10, 10, "#C96A3A", 1.5) + circ(22, 56, 4, "#3FA45B") + circ(28, 54, 4.4, "#4FBF6A") + circ(25, 49, 4, "#3FA45B")
b += row(34, 70, 6, 22, 30, 36, 4.6, 5.6)
b += rect(76, 56, 10, 14, lin([(0, "#E0567A"), (1, "#8A1E4A")]), 4) + circ(81, 52, 5, "#F3D0B0") + rect(78, 49, 6, 2.5, "#2B1A0C", 1)
add("Balda decorada", b + vignette())
# 45 Estantería esquinera
b = wall("#4A3A2A", "#241C14", "#100C08")
for k, y in enumerate([40, 60, 80]):
    b += poly([(54, y + 6), (24, y - 8), (24, y - 5), (54, y + 9), (84, y - 5), (84, y - 8)], lin([(0, "#C98A5A"), (1, "#8A5530")]))
    for i in range(4):
        x0 = 28 + i * 6; b += spine(x0, y - 7 + i * 3 * (30 / 30) * .48 * 6 / 3, 4.4, 12 - (i % 2) * 2, COLORS[(i + k * 3) % 10])
        x1 = 58 + i * 6; b += spine(x1, y + 5 - i * 3 * .96, 4.4, 12 - ((i + 1) % 2) * 2, COLORS[(i + k * 3 + 5) % 10])
b += path("M54,16 V96", "none", 'stroke="#000" stroke-width="1" opacity=".35"')
add("Estantería esquinera", b + vignette())
# 46 Diorama: habitación en una caja (vista 3D)
P = iso(54, 62, 1.0)
b = rect(0, 0, 108, 108, lin([(0, "#1E2A3A"), (1, "#0C121A")]))
b += poly([P(0, 0, 0), P(40, 0, 0), P(40, 0, 40), P(0, 0, 40)], lin([(0, "#B9773E"), (1, "#7A4A26")]))
b += poly([P(0, 0, 0), P(0, 34, 0), P(0, 34, 40), P(0, 0, 40)], "#4A3A5A") + poly([P(0, 0, 0), P(40, 0, 0), P(40, 34, 0), P(0, 34, 0)], "#5A4A6A")
for y in (12, 24):
    b += poly([P(6, y, 0), P(34, y, 0), P(34, y, 5), P(6, y, 5)], "#C98A5A")
    x = 7
    for i in range(7):
        c = COLORS[(i + y) % 10]; h = 7 + (i % 3)
        b += poly([P(x, y, 2), P(x + 3.2, y, 2), P(x + 3.2, y + h, 2), P(x, y + h, 2)], c); x += 3.8
b += poly([P(16, 0, 22), P(30, 0, 22), P(30, 4, 22), P(16, 4, 22)], "#D2664A") + poly([P(16, 4, 22), P(30, 4, 22), P(30, 4, 32), P(16, 4, 32)], "#E07A5A")
lx, ly = P(36, 30, 34); b += glow(lx, ly, 18, "#FFE9A8", .4)
add("Diorama de habitación", b)
# 47 Estuche portátil abierto con tarjetas de juego
b = wall("#2A3A4A", "#141E28", "#080C10") + shadow(54, 92, 32, 3)
b += rect(18, 26, 72, 30, lin([(0, "#3A3A46"), (1, "#22222C")]), 6) + rect(18, 58, 72, 32, lin([(0, "#2A2A34"), (1, "#16161E")]), 6)
for i in range(6):
    x = 24 + i * 11; c = COLORS[i + 2]
    b += rect(x, 62, 9, 22, "#0E0E14", 1.5) + rect(x + 1, 64, 7, 14, lin([(0, light(c, .2)), (1, dark(c, .3))]), 1) + rect(x + 2, 66, 5, 3, "#fff", .5, 'opacity=".6"')
b += rect(24, 32, 60, 18, "#16161E", 3) + rect(26, 34, 56, 14, lin([(0, "#E8662A"), (1, "#8E5BD6")], 0, 0, 1, 0), 2) + R(50, 35.5, .5, "#fff", 2)
add("Estuche de cartuchos", b + vignette())
# 48 Edición coleccionista con lazo dorado
b = wall("#3A1E2A", "#1E0F16", "#0C060A") + case_front(32, 26, 44, 60, "#2A1E5A", "")
b += rect(32, 52, 44, 6, GOLDH()) + rect(51, 26, 6, 60, GOLD())
b += path("M54,52 C44,40 38,46 44,52 C38,58 46,62 54,55 C62,62 70,58 64,52 C70,46 64,40 54,52 Z", GOLD()) + circ(54, 54, 3, "#B97A22")
add("Edición coleccionista", b + vignette())
# 49 Panal de baldas hexagonales
b = rect(0, 0, 108, 108, lin([(0, "#EAD8BE"), (1, "#C9B08E")]))
def hexagon(cx, cy, r): return ' '.join(f'{cx + r * math.cos(math.radians(60 * k + 30)):.2f},{cy + r * math.sin(math.radians(60 * k + 30)):.2f}' for k in range(6))
for j, (cx, cy) in enumerate([(40, 38), (68, 38), (26, 62), (54, 62), (82, 62), (40, 86), (68, 86)]):
    b += f'<polygon points="{hexagon(cx, cy, 15)}" fill="#8A5530"/><polygon points="{hexagon(cx, cy, 12.5)}" fill="#2E1D12"/>'
    if j in (0, 3, 5, 4):
        b += spines_row(cx - 8, cy + 7, [(3.6, 12, COLORS[j % 10]), (3.6, 10, COLORS[(j + 3) % 10]), (3.6, 13, COLORS[(j + 5) % 10]), (3.6, 9, COLORS[(j + 1) % 10])])
    elif j == 1: b += circ(cx, cy + 2, 6, "#3FA45B") + rect(cx - 4, cy + 4, 8, 6, "#C96A3A", 1)
    else: b += rect(cx - 6, cy - 4, 12, 13, lin([(0, "#FFC15E"), (1, "#E8662A")]), 1.5)
add("Panal de baldas", b)
# 50 Gato dormido en la repisa
b = wall("#4A3A5A", "#241C2E", "#100C14", .25) + plank(14, 66, 80, 6) + row(18, 66, 5, 22, 30, 37, 4.6, 5.6)
b += ell(70, 60, 16, 8, lin([(0, "#F2A65A"), (1, "#C26A2A")])) + circ(60, 56, 7, "#F2A65A") + poly([(55, 51), (56, 44), (60, 49)], "#E8904A") + poly([(61, 49), (65, 44), (66, 51)], "#E8904A")
b += path("M56.5,56 q1.5,1.2 3,0 M61,56 q1.5,1.2 3,0", "none", 'stroke="#3A1E0E" stroke-width=".9" stroke-linecap="round"') + path("M84,62 q8,2 6,-8", "none", 'stroke="#C26A2A" stroke-width="3.2" stroke-linecap="round"')
b += ''.join(path(f"M{72 + k * 4},50 v-1", "none", 'stroke="#fff"') for k in range(0)) + path("M73,40 h4 l-4,5 h4", "none", 'stroke="#FFF1C1" stroke-width="1.2" stroke-linejoin="round" opacity=".8"') + path("M79,31 h6 l-6,7 h6", "none", 'stroke="#FFF1C1" stroke-width="1.4" stroke-linejoin="round" opacity=".6"')
add("Gato en la repisa", b + vignette())

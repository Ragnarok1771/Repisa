import sys; sys.path.insert(0, '.')
from lib2 import *
import math, random
ICONS = []
def add(name, f): ICONS.append((name, svg(f())))

def cover_art(x, y, w, h, c, kind, seed=0):
    """Portada con dibujo: paisaje, espada, planeta, nave, castillo... (formas simples pero con luz)."""
    o = rect(x, y, w, h, lin([(0, light(c, .25)), (1, dark(c, .35))], 0, 0, .5, 1), 1.2)
    if kind == 0:   # montañas y sol
        o += circ(x + w * .7, y + h * .3, w * .12, "#FFF1C1", 'opacity=".9"') + poly([(x, y + h * .75), (x + w * .35, y + h * .42), (x + w * .6, y + h * .7), (x + w * .8, y + h * .5), (x + w, y + h * .72), (x + w, y + h), (x, y + h)], dark(c, .45))
    elif kind == 1:  # espada
        o += path(f"M{x+w*.5},{y+h*.18} L{x+w*.56},{y+h*.62} L{x+w*.44},{y+h*.62} Z", "#E6E9EE") + rect(x + w * .34, y + h * .62, w * .32, h * .05, GOLD(), .5) + rect(x + w * .47, y + h * .67, w * .06, h * .14, "#5A3420")
    elif kind == 2:  # planeta
        o += circ(x + w * .5, y + h * .45, w * .22, "#FFC15E") + ell(x + w * .5, y + h * .47, w * .38, h * .06, "none", 'stroke="#fff" stroke-width=".8" opacity=".8"')
    else:            # castillo
        o += rect(x + w * .25, y + h * .45, w * .5, h * .35, dark(c, .5)) + ''.join(rect(x + w * (.25 + k * .125), y + h * .4, w * .08, h * .06, dark(c, .5)) for k in range(4)) + rect(x + w * .44, y + h * .6, w * .12, h * .2, "#FFD27A")
    o += rect(x, y, w, h * .14, "#000", 1.2, 'opacity=".35"') + rect(x + w * .1, y + h * .84, w * .5, h * .05, "#fff", .5, 'opacity=".7"')
    o += path(f"M{x+1},{y+1} L{x+w*.5},{y+1} L{x+1},{y+h*.55} Z", "#fff", 'opacity=".12"')
    return o

# 19 Abanico de juegos (mejorado): carátulas con dibujo y canto
def fan():
    b = wall("#1E4A3A", "#0F261E", "#06120E") + shadow(54, 94, 30, 3)
    for i, (c, k) in enumerate([("#5B8DEF", 2), ("#2FB6A6", 0), ("#8E5BD6", 3), ("#E0567A", 1), ("#E8662A", 0)]):
        a = (i - 2) * 15
        b += f'<g transform="rotate({a} 54 94)">' + rect(42.5, 30.5, 27, 40, "#000", 2, 'opacity=".3"') + rect(40, 28, 28, 42, dark(c, .55), 2) + cover_art(42, 28, 26, 42, c, k) + '</g>'
    return b
add("19 Abanico de juegos", lambda: fan() + vignette())

# 20 Lomo gigante (mejorado): caja de pie con lateral, tapa, banda, logotipo y código de barras
def big_spine():
    b = wall("#3A2616", "#1A0F08", "#080402") + shadow(56, 95, 26, 3.5)
    c = "#E8662A"
    b += box(36, 94, 30, 80, c, 9, label=False)
    b += rect(36, 14, 30, 12, "#2B1A0C", .6) + rect(40, 17, 22, 3, GOLD(), 1) + rect(44, 21.5, 14, 1.2, "#FFD27A", .5, 'opacity=".7"')
    b += R(43.5, 38, 1.12, "#fff", 4.4)
    b += rect(41, 72, 20, 2.4, "#fff", 1, 'opacity=".7"') + rect(41, 76, 14, 1.6, "#fff", 1, 'opacity=".45"')
    b += rect(41, 82, 12, 7, "#fff", .5) + ''.join(rect(42 + i * 1.05, 83, .5 if i % 3 else .8, 5, "#222") for i in range(10))
    return b
add("20 Lomo gigante", lambda: big_spine() + vignette())

# 21 Pila de cartuchos (mejorada): carcasa con relieve, etiqueta con dibujo, muescas y conector
def carts():
    b = wall("#2A3A5A", "#141E30", "#080C16") + shadow(54, 92, 30, 4)
    arts = [0, 2, 3, 1]
    for i, c in enumerate(["#5B8DEF", "#D64545", "#3FA45B", "#FFC15E"]):
        y = 74 - i * 15.5; x = 28 + (i % 2) * 3; w = 50; h = 15
        b += poly([(x + w, y), (x + w + 3, y - 2.2), (x + w + 3, y + h - 2.2), (x + w, y + h)], "#3A3A46") + poly([(x, y), (x + 3, y - 2.2), (x + w + 3, y - 2.2), (x + w, y)], "#9A9AAA")
        b += rect(x, y, w, h, lin([(0, "#8A8A98"), (1, "#55556A")]), 2) + ''.join(rect(x + 2, y + 2.5 + k * 3, 4, 1.2, "#3A3A46", .5) for k in range(3))
        b += cover_art(x + 9, y + 1.8, 32, 11.4, c, arts[i]) + rect(x + 44, y + 3, 4, 9, "#3A3A46", 1) + rect(x + 45, y + 4, 2, 7, "#C9A15A", .5)
    return b
add("21 Pila de cartuchos", lambda: carts() + vignette())

# 24 Tienda retro (mejorada): toldo con volumen, cartel, escaparate con cajas 3D, puerta y farol
def shop():
    b = rect(0, 0, 108, 108, lin([(0, "#2A4A6A"), (1, "#16283C")])) + rect(0, 92, 108, 16, "#3A3A46") + rect(0, 92, 108, 1.2, "#6A6A78")
    b += rect(14, 30, 80, 62, lin([(0, "#D9C4A0"), (1, "#B8A07A")])) + ''.join(rect(14, 34 + k * 7, 80, .5, "#9A8462", 0, 'opacity=".5"') for k in range(8))
    b += rect(30, 16, 48, 11, lin([(0, "#3A2414"), (1, "#22140A")]), 2) + rect(30, 16, 48, 11, "none", 2, f'stroke="{GOLD()}" stroke-width="1.2"') + R(50.5, 17.5, .38, "#FFD27A", 1.8) + rect(36, 21, 10, 1.4, "#FFD27A", .5) + rect(62, 21, 10, 1.4, "#FFD27A", .5)
    for i in range(8):
        x0 = 14 + i * 10
        b += path(f"M{x0},30 h10 v8 q-5,5 -10,0 z", lin([(0, "#E84A4A"), (1, "#A82A2A")]) if i % 2 == 0 else lin([(0, "#FFF6E8"), (1, "#D9CBB4")]))
    b += rect(12, 27, 84, 4, "#7A1E2A", 1)
    b += rect(20, 46, 44, 38, "#24160C", 1.5) + glow(42, 62, 24, "#FFD27A", .35)
    b += plank(20, 64, 44, 2.5, 4) + rnd_boxes(22, 64, 38, 11, 15, 24, 3.6, 4.4) + rnd_boxes(22, 83, 38, 11, 15, 25, 3.6, 4.4)
    b += path("M22,48 L34,48 L24,83 L21,83 Z", "#fff", 'opacity=".12"') + rect(20, 46, 44, 38, "none", 1.5, 'stroke="#6A3A1E" stroke-width="2"')
    b += rect(68, 50, 20, 42, lin([(0, "#7A4A26"), (1, "#4A2C16")]), 1) + rect(71, 53, 14, 16, "#FFE2A0", 1, 'opacity=".75"') + circ(84, 74, 1.4, GOLD())
    return b
add("24 Tienda retro", shop)

# 34 Lupa del coleccionista (mejorada): cajas con volumen, lente que agranda de verdad, mango de madera con virola dorada
def magnifier():
    b = wall("#2E3A2E", "#161E16", "#080C08")
    shelf = plank(12, 78, 84, 5, 7) + rnd_boxes(15, 78, 76, 22, 32, 32, 4.2, 5.4)
    b += shelf
    cid = uid("l"); D.append(f'<clipPath id="{cid}"><circle cx="46" cy="54" r="17"/></clipPath>')
    b += f'<g clip-path="url(#{cid})">' + rect(20, 30, 60, 60, "#161E16") + f'<g transform="translate(46 54) scale(1.6) translate(-46 -54)">' + shelf + '</g></g>'
    b += circ(46, 54, 17, rad([(0, "#BFE6F2", 0), (1, "#BFE6F2", .25)])) + circ(46, 54, 17, "none", f'stroke="{GOLD()}" stroke-width="4"') + circ(46, 54, 19, "none", 'stroke="#7A4A12" stroke-width=".8"')
    b += path("M34,46 Q38,39 46,38", "none", 'stroke="#fff" stroke-width="2.2" stroke-linecap="round" opacity=".7"')
    b += path("M58.5,66.5 L63,71", "none", f'stroke="{GOLD()}" stroke-width="6" stroke-linecap="round"') + path("M63,71 L76,85", "none", 'stroke="#7A4A26" stroke-width="7" stroke-linecap="round"') + path("M64,71 L75,83", "none", 'stroke="#A86A3A" stroke-width="2" stroke-linecap="round" opacity=".7"')
    return b
add("34 Lupa del coleccionista", lambda: magnifier() + vignette())

# 36 Estante de cartuchos (mejorado): soporte de madera en escalones con cartuchos detallados
def cart_rack():
    b = wall("#3A2A4A", "#1C1428", "#0C0912") + shadow(54, 92, 34, 4)
    b += poly([(18, 86), (90, 86), (94, 82), (22, 82)], "#B97A48") + rect(18, 86, 72, 5, lin([(0, "#9A6034"), (1, "#5A3420")]), 1)
    for i in range(6):
        x = 22 + i * 11; c = COLORS[i]; y = 34 + (i % 2) * 5
        b += f'<g transform="rotate(-8 {x+5} 84)">'
        b += poly([(x + 10, y), (x + 12, y - 1.6), (x + 12, y + 48), (x + 10, y + 50)], "#3A3A46") + rect(x, y, 10, 50, lin([(0, "#9A9AAA"), (1, "#5A5A6A")], 0, 0, 1, 0), 1.5)
        b += cover_art(x + 1.2, y + 3, 7.6, 22, c, i % 4) + ''.join(rect(x + 2, y + 30 + k * 3, 6, 1, "#3A3A46", .4) for k in range(5)) + rect(x + 2, y + 46, 6, 3, "#C9A15A", .5)
        b += '</g>'
    return b
add("36 Estante de cartuchos", lambda: cart_rack() + vignette())

# 37 Blanco y negro (retocada): lomos con lateral gris y una balda con grosor
def mono():
    b = rect(0, 0, 108, 108, "#F4F4F2")
    b += poly([(22, 74), (24.5, 72), (86.5, 72), (84, 74)], "#9A9A9A") + rect(22, 74, 62, 4, "#111", .6)
    for x, w, h in [(26, 8, 34), (36, 6, 28), (44, 10, 42), (56, 6, 30), (64, 8, 36), (74, 5, 24)]:
        b += poly([(x + w, 74 - h), (x + w + 2.2, 72.4 - h), (x + w + 2.2, 72.4), (x + w, 74)], "#555") + poly([(x, 74 - h), (x + 2.2, 72.4 - h), (x + w + 2.2, 72.4 - h), (x + w, 74 - h)], "#888")
        b += rect(x, 74 - h, w, h, "#111", .5) + rect(x + 1.2, 74 - h + 3, w - 2.4, 1.2, "#F4F4F2") + rect(x + 1.2, 74 - h * .45, w - 2.4, .8, "#F4F4F2", 0, 'opacity=".6"')
    return b
add("37 Blanco y negro", mono)

# 39 Cristal esmerilado (mejorado): cajas de pie con volumen detrás de un cristal con brillo y borde
def glassy():
    b = rect(0, 0, 108, 108, lin([(0, "#5B8DEF"), (1, "#8E5BD6")], 0, 0, 1, 1)) + glow(30, 26, 40, "#fff", .25)
    b += plank(14, 80, 80, 4, 6, "#C9A0E8") + rnd_boxes(18, 80, 70, 30, 46, 33, 5, 6.5, 1.2)
    b += rect(20, 30, 68, 46, "#fff", 12, 'opacity=".26"') + rect(20, 30, 68, 46, lin([(0, "#fff", .35), (1, "#fff", .05)], 0, 0, 1, 1), 12)
    b += rect(20, 30, 68, 46, "none", 12, 'stroke="#fff" stroke-width="1.2" opacity=".7"') + path("M28,34 H62", "none", 'stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity=".7"')
    b += R(46, 42, 1.05, "#fff", 4.2)
    return b
add("39 Cristal esmerilado", glassy)

# 41 Caja que brilla (en 3D): estuche de juego abierto con el disco brillando y destellos
def glowing_case():
    b = rect(0, 0, 108, 108, rad([(0, "#2A1E3A"), (1, "#0C0814")], .5, .5, .8)) + shadow(54, 88, 32, 4)
    # tapa abierta (portada por dentro) en perspectiva
    b += poly([(26, 30), (52, 22), (52, 74), (26, 80)], lin([(0, "#3A3A46"), (1, "#22222C")])) + poly([(28, 32), (50, 25), (50, 72), (28, 78)], "#E8E2D6")
    b += poly([(30, 36), (48, 30), (48, 40), (30, 45)], "#C9C0B0", 'opacity=".8"') + poly([(30, 50), (46, 45), (46, 47), (30, 52)], "#B0A898") + poly([(30, 55), (44, 51), (44, 53), (30, 57)], "#B0A898")
    # base con el disco
    b += poly([(52, 22), (82, 30), (82, 82), (52, 74)], lin([(0, "#2A2A34"), (1, "#16161E")]))
    b += glow(67, 52, 30, "#FFF1C1", .6)
    b += ell(67, 52, 12, 14, lin([(0, "#F8F8FF"), (.5, "#C8D2F0"), (1, "#F0D8FF")], 0, 0, 1, 1)) + ell(67, 52, 12, 14, "none", 'stroke="#fff" stroke-width=".6"')
    b += path("M60,42 A12,14 0 0 1 74,44", "none", 'stroke="#FFC15E" stroke-width="2.4" opacity=".6"') + path("M58,58 A12,14 0 0 0 70,64", "none", 'stroke="#4DB8E8" stroke-width="2.4" opacity=".5"')
    b += ell(67, 52, 3.4, 4, "#2A2A34") + ell(67, 52, 1.6, 1.9, "#C8D2F0")
    b += poly([(52, 22), (52, 74), (54, 75), (54, 23)], "#4A4A56")
    b += ''.join(path(f"M{x},{y} l{s_},{s_*2.5} {s_*2.5},{s_} -{s_*2.5},{s_} -{s_},{s_*2.5} -{s_},-{s_*2.5} -{s_*2.5},-{s_} {s_*2.5},-{s_}z", "#FFF8D8") for x, y, s_ in [(80, 22, 1.2), (88, 40, .8), (40, 16, 1), (20, 50, .7), (86, 66, .9)])
    return b
add("41 Caja que brilla", glowing_case)

# 46 Diorama de habitación (centrado y con detalle)
def diorama():
    P = iso(54, 47, 1.12)
    b = rect(0, 0, 108, 108, lin([(0, "#1E2A3A"), (1, "#0C121A")])) + shadow(54, 90, 36, 5)
    b += poly([P(0, -3, 0), P(36, -3, 0), P(36, -3, 36), P(0, -3, 36), P(0, 0, 36), P(36, 0, 36), P(36, 0, 0)], "#3A2414")
    b += poly([P(0, 0, 0), P(36, 0, 0), P(36, 0, 36), P(0, 0, 36)], lin([(0, "#C98A5A"), (1, "#8A5530")]))
    for k in range(1, 6): b += path("M%.2f,%.2f L%.2f,%.2f" % (*P(k * 6, 0, 0), *P(k * 6, 0, 36)), "none", 'stroke="#7A4A26" stroke-width=".4" opacity=".6"')
    b += poly([P(0, 0, 0), P(0, 30, 0), P(0, 30, 36), P(0, 0, 36)], lin([(0, "#6A5A7A"), (1, "#4A3A5A")])) + poly([P(0, 0, 0), P(36, 0, 0), P(36, 30, 0), P(0, 30, 0)], lin([(0, "#7A6A8A"), (1, "#5A4A6A")]))
    # ventana en la pared izquierda
    b += poly([P(0, 12, 8), P(0, 24, 8), P(0, 24, 20), P(0, 12, 20)], "#BFE6F2") + poly([P(0, 12, 14), P(0, 24, 14), P(0, 24, 14.6), P(0, 12, 14.6)], "#E8E2D6")
    # alfombra
    b += poly([P(10, .1, 14), P(28, .1, 14), P(28, .1, 30), P(10, .1, 30)], "#B8406A") + poly([P(12, .2, 16), P(26, .2, 16), P(26, .2, 28), P(12, .2, 28)], "#D8607A")
    # estantería contra la pared del fondo con cajas
    for y in (8, 16, 24):
        b += poly([P(6, y, 0), P(30, y, 0), P(30, y, 4), P(6, y, 4)], "#B97A48") + poly([P(6, y - .8, 4), P(30, y - .8, 4), P(30, y, 4), P(6, y, 4)], "#7A4A26")
        x = 7.2
        for i in range(6):
            c = COLORS[(i + y) % 10]; h = 5.2 + (i % 3) * .8
            b += poly([P(x, y, 2), P(x + 3, y, 2), P(x + 3, y + h, 2), P(x, y + h, 2)], c) + poly([P(x, y + h, 2), P(x + 3, y + h, 2), P(x + 3, y + h, .5), P(x, y + h, .5)], light(c, .35)); x += 3.7
    # sillón y lámpara
    sx, sy = P(20, 0, 26)
    b += armchair(sx, sy, .5, "#C2563A")
    lx, ly = P(32, 0, 8); b += lamp(lx, ly, .5)
    return b
add("46 Diorama de habitación", diorama)

# 49 Panal de baldas (mejorado): huecos con profundidad, cajas con volumen, planta y figura
def honey():
    b = rect(0, 0, 108, 108, lin([(0, "#EAD8BE"), (1, "#C9B08E")]))
    def hexp(cx, cy, r): return [(cx + r * math.cos(math.radians(60 * k + 30)), cy + r * math.sin(math.radians(60 * k + 30))) for k in range(6)]
    for j, (cx, cy) in enumerate([(40, 36), (68, 36), (26, 60), (54, 60), (82, 60), (40, 84), (68, 84)]):
        b += poly([(x + 1.5, y + 2) for x, y in hexp(cx, cy, 15)], "#000", 'opacity=".18"') + poly(hexp(cx, cy, 15), lin([(0, "#B97A48"), (1, "#7A4A26")], 0, 0, 1, 1))
        b += poly(hexp(cx, cy, 12.5), "#2E1D12") + poly(hexp(cx + 1.2, cy - .9, 11), lin([(0, "#3A2414"), (1, "#22140A")]))
        cid = uid("h"); D.append(f'<clipPath id="{cid}">' + poly(hexp(cx, cy, 12.5), "#000") + '</clipPath>')
        inner = ""
        if j in (0, 3, 6):
            inner += boxes(cx - 8.5, cy + 8, [(3.4, 13, COLORS[j % 10]), (3.4, 11, COLORS[(j + 3) % 10]), (3.4, 14, COLORS[(j + 5) % 10]), (3.4, 10, COLORS[(j + 1) % 10])], .5)
        elif j == 1: inner += plant(cx, cy + 9, .72)
        elif j == 4: inner += boxes(cx - 7, cy + 8, [(3.4, 12, COLORS[2]), (3.4, 14, COLORS[7]), (3.4, 11, COLORS[4])], .5) + poly([(cx + 4, cy + 8), (cx + 9, cy + 8), (cx + 9, cy + 6), (cx + 4, cy + 6)], "#E0567A")
        elif j == 2: inner += circ(cx, cy - 1, 4.2, lin([(0, "#FFE9A8"), (1, "#C98A2E")])) + rect(cx - 1, cy + 3, 2, 3, GOLD()) + rect(cx - 3.5, cy + 6, 7, 2, GOLD(), .5)
        else: inner += box(cx - 5, cy + 8, 10, 15, "#FFC15E", 3)
        b += f'<g clip-path="url(#{cid})">' + inner + '</g>'
    return b
add("49 Panal de baldas", honey)

# 50 Gato en la repisa (con detalle)
def catshelf():
    b = wall("#4A3A5A", "#241C2E", "#100C14", .25)
    b += plank(10, 70, 88, 5, 8) + rnd_boxes(14, 70, 30, 22, 30, 37, 4.2, 5.2)
    b += cat(66, 70, 1.25)
    b += path("M80,40 h4 l-4,5 h4", "none", 'stroke="#FFF1C1" stroke-width="1.2" stroke-linejoin="round" opacity=".8"') + path("M86,31 h6 l-6,7 h6", "none", 'stroke="#FFF1C1" stroke-width="1.4" stroke-linejoin="round" opacity=".6"')
    return b
add("50 Gato en la repisa", lambda: catshelf() + vignette())

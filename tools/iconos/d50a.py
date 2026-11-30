from lib import *
import math, random
ICONS = []
def add(name, body): ICONS.append((name, svg(body)))
def row(x, yb, n, hmin, hmax, seed, wmin=4.2, wmax=5.6, gap=1.1):
    r = random.Random(seed); o = ""
    for i in range(n):
        w = r.uniform(wmin, wmax); h = r.uniform(hmin, hmax); o += spine(x, yb, w, h, COLORS[(i + seed) % len(COLORS)]); x += w + gap
    return o
def case_front(x, y, w, h, c, art="R"):
    """Caja de juego de frente: lomo oscuro a la izquierda, portada con degradado, brillo y dibujo."""
    o = shadow(x + w / 2, y + h + 1.5, w * .62, 2.6, .5)
    o += rect(x, y, w, h, lin([(0, light(c, .2)), (1, dark(c, .35))], 0, 0, .6, 1), 2)
    o += rect(x, y, w * .12, h, dark(c, .5), 1.5)
    o += rect(x + w * .12, y, w * .88, h * .14, dark(c, .45), 1)
    o += path(f"M{x+w*.14},{y+1} L{x+w*.55},{y+1} L{x+w*.14},{y+h*.6} Z", "#fff", 'opacity=".14"')
    if art == "R": o += R(x + w * .38, y + h * .32, h / 48, "#fff", max(2.2, h / 14))
    return o

# 1 Puerta de vitrina cerrada: cristal con reflejo, cajas detrás, tirador dorado
b = wall() + shadow(54, 92, 34, 5)
b += rect(24, 16, 60, 76, lin([(0, "#8A5530"), (1, "#4A2C16")], 0, 0, 1, 1), 4)
b += rect(28, 20, 52, 68, "#22150C", 2)
b += row(30, 50, 8, 18, 26, 1) + plank(28, 50, 52, 3, led=False) + row(30, 84, 8, 20, 28, 2) + plank(28, 84, 52, 3, led=False)
b += rect(28, 20, 52, 68, lin([(0, "#BFE6F2", .22), (1, "#BFE6F2", .05)], 0, 0, 1, 1), 2)
b += path("M32,22 L48,22 L34,86 L30,86 Z", "#fff", 'opacity=".16"') + path("M52,22 L57,22 L43,86 L38,86 Z", "#fff", 'opacity=".08"')
b += rect(53, 20, 2, 68, lin([(0, "#FFE9A8"), (1, "#B97A22")]), 1) + rect(48, 48, 3, 12, GOLD(), 1.5) + rect(57, 48, 3, 12, GOLD(), 1.5)
add("Vitrina cerrada", b + vignette())
# 2 Ventana de noche: casa con ventana iluminada y estantería dentro
b = rect(0, 0, 108, 108, lin([(0, "#0E1A3A"), (1, "#1E2C5A")])) + ''.join(circ(x, y, r, "#fff", f'opacity="{a}"') for x, y, r, a in [(18, 16, .8, .8), (88, 22, 1, .9), (70, 12, .6, .6), (30, 30, .5, .5), (94, 44, .6, .7)])
b += circ(84, 18, 6, "#FFF4C8") + circ(81.5, 16.5, 6, "#1A2850")
b += poly([(20, 52), (54, 26), (88, 52)], "#6A2E22") + rect(26, 50, 56, 46, lin([(0, "#C98A5A"), (1, "#8A5530")]))
b += glow(54, 72, 30, "#FFD27A", .45) + rect(36, 58, 36, 30, "#FFE2A0", 2) + row(38, 72, 6, 9, 12, 3, 3.6, 4.6) + rect(36, 72, 36, 2, "#8A5530") + row(38, 86, 6, 9, 12, 4, 3.6, 4.6)
b += rect(53.2, 58, 1.6, 30, "#6A3A1E") + rect(36, 72.2, 36, 1, "#6A3A1E") + rect(34, 56, 40, 34, "none", 2, 'stroke="#6A3A1E" stroke-width="3"')
add("Ventana de noche", b)
# 3 Ojo de cerradura dorado mostrando la repisa iluminada
b = wall("#3A2616", "#1E130A", "#0A0603") + circ(54, 54, 34, GOLD()) + circ(54, 54, 30, lin([(0, "#7A4A12"), (1, "#3A2208")]))
cid = uid("k"); D.append(f'<clipPath id="{cid}"><circle cx="54" cy="44" r="11"/><path d="M47,48 L61,48 L65,78 L43,78 Z"/></clipPath>')
b += f'<g clip-path="url(#{cid})">' + rect(30, 30, 50, 50, rad([(0, "#FFE9A8"), (1, "#C98A2E")], .5, .3, .8)) + row(40, 58, 6, 14, 20, 5, 3.4, 4.4) + rect(38, 58, 34, 3, "#6A3A1E") + row(40, 78, 6, 13, 18, 6, 3.4, 4.4) + '</g>'
b += circ(54, 54, 34, "none", 'stroke="#FFF1C1" stroke-width=".8" opacity=".6"')
add("Ojo de cerradura", b + vignette())
# 4 Ojo de buey (ventana redonda) con la repisa
b = rect(0, 0, 108, 108, lin([(0, "#1F4E6E"), (1, "#0D2235")])) + circ(54, 54, 33, lin([(0, "#E6E9EE"), (1, "#8C96A6")], 0, 0, 1, 1)) + circ(54, 54, 27, "#2A1A0E")
cid = uid("p"); D.append(f'<clipPath id="{cid}"><circle cx="54" cy="54" r="27"/></clipPath>')
b += f'<g clip-path="url(#{cid})">' + rect(20, 20, 70, 70, rad([(0, "#5A3A22"), (1, "#1E120A")], .5, .3, .7)) + row(32, 52, 9, 14, 20, 7) + plank(28, 52, 54, 4) + row(32, 78, 9, 14, 20, 8) + plank(28, 78, 54, 4) + path("M36,30 L50,30 L30,80 L24,80 Z", "#fff", 'opacity=".12"') + '</g>'
b += ''.join(circ(54 + 30 * math.cos(a), 54 + 30 * math.sin(a), 1.6, "#5A6472") for a in [i * math.pi / 4 for i in range(8)])
add("Ojo de buey", b + vignette())
# 5 Cofre del tesoro con cajas de juego y brillo
b = wall("#2E4A5A", "#162630", "#0A1218") + glow(54, 50, 34, "#FFE9A8", .55)
b += poly([(26, 48), (82, 48), (78, 30), (30, 30)], lin([(0, "#8A5530"), (1, "#5A3420")])) + rect(26, 48, 56, 4, "#3A2010")
b += case_front(34, 32, 12, 18, "#2FB6A6", "") + case_front(47, 28, 14, 22, "#E8662A", "") + case_front(62, 33, 11, 17, "#E0567A", "")
b += rect(24, 52, 60, 30, lin([(0, "#9A6034"), (1, "#5A3420")]), 3) + rect(24, 52, 60, 5, GOLD()) + rect(24, 76, 60, 4, GOLD(), 1)
b += rect(30, 52, 4, 30, GOLD()) + rect(74, 52, 4, 30, GOLD()) + rect(49, 58, 10, 12, GOLD(), 2) + circ(54, 63, 1.6, "#3A2010") + rect(53.3, 63, 1.4, 4, "#3A2010")
b += ''.join(path(f"M{x},{y} l1.2,3 3,1.2 -3,1.2 -1.2,3 -1.2,-3 -3,-1.2 3,-1.2z", "#FFF8D8") for x, y in [(30, 26), (78, 24), (66, 20)])
add("Cofre del tesoro", b + shadow(54, 86, 32, 4) + vignette())
# 6 Corona sobre una caja
b = wall() + case_front(38, 40, 32, 44, "#E8662A")
b += path("M36,38 L40,20 L48,30 L54,16 L60,30 L68,20 L72,38 Z", GOLD()) + rect(36, 34, 36, 5, GOLDH(), 1)
b += circ(54, 16, 2.2, "#E0567A") + circ(40, 20, 1.8, "#5B8DEF") + circ(68, 20, 1.8, "#2FB6A6")
add("Corona", b + vignette())
# 7 Reloj de arena con lomos (el tiempo jugado)
b = wall("#3A2A4A", "#1C1428", "#0C0912")
b += rect(32, 18, 44, 5, GOLD(), 2) + rect(32, 85, 44, 5, GOLD(), 2) + rect(34, 23, 2.5, 62, GOLD()) + rect(71.5, 23, 2.5, 62, GOLD())
glass = "M38,23 L70,23 Q70,44 56,54 Q70,64 70,85 L38,85 Q38,64 52,54 Q38,44 38,23 Z"
cid = uid("h"); D.append(f'<clipPath id="{cid}"><path d="{glass}"/></clipPath>')
b += f'<g clip-path="url(#{cid})">' + rect(30, 20, 50, 70, "#BFE6F2", 0, 'opacity=".10"') + row(41, 42, 6, 8, 12, 9, 3.6, 4.4, .6) + row(40, 85, 7, 9, 15, 10, 3.6, 4.2, .6) + '</g>'
b += path(glass, "none", 'stroke="#DDF3FA" stroke-width="1.4" opacity=".7"') + rect(53.3, 50, 1.4, 22, "#FFC15E", .5, 'opacity=".8"')
add("Reloj de arena", b + vignette())
# 8 Bombilla con la repisa dentro
b = rect(0, 0, 108, 108, rad([(0, "#3A3220"), (1, "#0E0B06")], .5, .4, .8)) + glow(54, 46, 40, "#FFE9A8", .4)
bulb = "M54,14 C72,14 82,28 82,42 C82,54 72,60 68,68 L68,74 L40,74 L40,68 C36,60 26,54 26,42 C26,28 36,14 54,14 Z"
cid = uid("b"); D.append(f'<clipPath id="{cid}"><path d="{bulb}"/></clipPath>')
b += path(bulb, rad([(0, "#FFF8E0"), (1, "#FFD27A")], .45, .35, .7))
b += f'<g clip-path="url(#{cid})">' + row(34, 46, 8, 12, 18, 11, 4, 5) + plank(32, 46, 44, 3, led=False) + row(40, 64, 5, 10, 14, 12, 4, 5) + plank(38, 64, 32, 3, led=False) + '</g>'
b += path(bulb, "none", 'stroke="#fff" stroke-width="1" opacity=".6"') + path("M36,30 Q38,20 48,18", "none", 'stroke="#fff" stroke-width="2.5" stroke-linecap="round" opacity=".7"')
b += rect(40, 74, 28, 5, "#B8BCC6", 1) + rect(41, 79, 26, 4, "#9AA0AC", 1) + rect(42, 83, 24, 4, "#B8BCC6", 1) + rect(47, 87, 14, 4, "#6A707C", 2)
add("Bombilla de ideas", b)
# 9 Planeta con anillo de cajas
stars = ''.join(circ(x, y, r, "#fff", f'opacity="{a}"') for x, y, r, a in [(14, 20, .7, .8), (92, 16, .9, .9), (20, 86, .6, .6), (88, 80, .7, .7), (40, 12, .5, .5)])
back = front = ""
for i in range(26):
    a = i / 26 * 2 * math.pi; x = 54 + 38 * math.cos(a); y = 56 + 13 * math.sin(a)
    if math.sin(a) < 0: back += rect(x - 1.8, y - 3.2, 3.6, 6.4, dark(COLORS[i % 10], .35), 1)
    else: front += rect(x - 2.3, y - 4.2, 4.6, 8.4, lin([(0, light(COLORS[i % 10], .25)), (1, dark(COLORS[i % 10], .25))], 0, 0, 1, 0), 1)
planet = circ(54, 54, 22, lin([(0, "#FFC15E"), (1, "#C2185B")], 0, 0, 1, 1)) + path("M34,48 Q54,42 74,50", "none", 'stroke="#fff" stroke-width="2" opacity=".18"') + path("M33,60 Q54,56 75,62", "none", 'stroke="#000" stroke-width="2.5" opacity=".12"')
add("Planeta de juegos", rect(0, 0, 108, 108, rad([(0, "#2A1E5A"), (1, "#07051A")], .5, .5, .8)) + stars + back + planet + front)
# 10 Skyline de lomos al atardecer
b = rect(0, 0, 108, 108, lin([(0, "#2A1A4A"), (.55, "#E0567A"), (1, "#FFC15E")])) + circ(54, 66, 18, lin([(0, "#FFE9A8"), (1, "#FF8A3C")]))
r = random.Random(13); x = 16; sky = ""
while x < 92:
    w = r.uniform(6, 9); h = r.uniform(22, 50); c = dark(r.choice(["#3A2A5A", "#2A1E44", "#4A2E5A"]), .2)
    sky += rect(x, 84 - h, w, h, c, 1) + rect(x, 84 - h, w, 3, dark(c, .4)) + ''.join(rect(x + 1.5, 84 - h + 6 + k * 5, w - 3, 1.6, "#FFD27A", .5, 'opacity=".7"') for k in range(int(h // 10)))
    x += w + .8
b += sky + rect(12, 84, 84, 4, "#1A1028") + rect(12, 88, 84, 20, "#120A1E")
add("Ciudad de lomos", b)
# 11 Synthwave: sol retro, rejilla y silueta de repisa
b = rect(0, 0, 108, 108, lin([(0, "#14062A"), (.6, "#3A0E4A"), (1, "#14062A")]))
sun = lin([(0, "#FFE46A"), (1, "#FF3A8C")])
cid = uid("s"); D.append(f'<clipPath id="{cid}"><circle cx="54" cy="52" r="24"/></clipPath>')
b += f'<g clip-path="url(#{cid})">' + rect(30, 28, 48, 48, sun) + ''.join(rect(30, 54 + i * 5, 48, 1.2 + i * .5, "#3A0E4A") for i in range(5)) + '</g>'
b += ''.join(path(f"M54,66 L{54 + (i - 6) * 14},108", "none", 'stroke="#FF4FD8" stroke-width=".8" opacity=".6"') for i in range(13))
b += ''.join(rect(0, 66 + i * i * 1.6, 108, .8, "#FF4FD8", 0, 'opacity=".6"') for i in range(1, 7))
r = random.Random(14); x = 26
while x < 80:
    w = r.uniform(3.6, 4.8); h = r.uniform(10, 20); b += rect(x, 62 - h, w, h, "#0A0418", .6); x += w + 1
b += rect(22, 62, 64, 3, "#0A0418") + rect(22, 65, 64, 1, "#FF4FD8")
add("Atardecer retro", b)
# 12 Estantería en arco
b = wall("#4A3A5A", "#221A2E", "#0E0A14") + shadow(54, 92, 32, 4)
arch = "M26,90 L26,44 A28,28 0 0 1 82,44 L82,90 Z"
b += path(arch, lin([(0, "#9A6034"), (1, "#5A3420")]))
inner = "M31,88 L31,45 A23,23 0 0 1 77,45 L77,88 Z"
cid = uid("a"); D.append(f'<clipPath id="{cid}"><path d="{inner}"/></clipPath>')
b += f'<g clip-path="url(#{cid})">' + path(inner, rad([(0, "#6A4428"), (1, "#24160C")], .5, .2, .8)) + row(36, 52, 8, 12, 20, 15, 3.8, 4.8) + plank(31, 52, 46, 3) + row(33, 70, 9, 12, 16, 16, 3.8, 4.8) + plank(31, 70, 46, 3) + row(33, 88, 9, 12, 16, 17, 3.8, 4.8) + '</g>'
b += path(arch, "none", f'stroke="{GOLD()}" stroke-width="1.6"')
add("Estantería en arco", b + vignette())
# 13 Rincón acogedor: sillón, lámpara de pie y repisa
b = wall("#6A4428", "#3A2414", "#1A0F08", .25) + rect(0, 84, 108, 24, lin([(0, "#4A2C16"), (1, "#24140A")]))
b += plank(46, 36, 40, 3) + row(48, 36, 7, 12, 17, 18, 3.8, 4.6)
b += rect(16, 60, 38, 20, "#C2563A", 6) + rect(14, 66, 8, 18, "#A8442C", 3) + rect(48, 66, 8, 18, "#A8442C", 3) + rect(20, 52, 30, 16, "#D2664A", 6) + rect(18, 80, 3, 6, "#3A2010") + rect(50, 80, 3, 6, "#3A2010")
b += rect(76, 50, 1.6, 34, "#C9A15A") + poly([(70, 50), (84, 50), (81, 40), (73, 40)], "#FFE9A8") + glow(77, 52, 22, "#FFE9A8", .45) + ell(77, 85, 6, 1.5, "#C9A15A")
add("Rincón acogedor", b + vignette())
# 14 Taza humeante junto a una pila de cajas
b = wall("#5A3A22", "#2E1D12", "#160D07")
b += plank(14, 80, 80, 6)
for i, c in enumerate(["#2FB6A6", "#E0567A", "#FFC15E", "#5B8DEF"]):
    b += rect(22 + (i % 2) * 1.5, 80 - (i + 1) * 9, 34, 8.4, lin([(0, light(c, .2)), (1, dark(c, .3))]), 1.5) + rect(22 + (i % 2) * 1.5, 80 - (i + 1) * 9, 4, 8.4, dark(c, .5), 1)
b += rect(62, 58, 20, 22, lin([(0, "#F3E6D3"), (1, "#C9B79A")], 0, 0, 1, 0), 3) + path("M82,63 q8,0 8,7 q0,7 -8,7", "none", 'stroke="#D9C9AE" stroke-width="3"') + ell(72, 58, 10, 2, "#6A3A1E")
b += ''.join(path(f"M{x},52 q-3,-5 0,-10 q3,-5 0,-10", "none", 'stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity=".45"') for x in (67, 72, 77))
add("Café y juegos", b + vignette())
# 15 Escalera de biblioteca apoyada en la estantería
b = wall() + rect(22, 14, 64, 80, lin([(0, "#6A4428"), (1, "#3A2414")]), 2)
for k, y in enumerate([38, 62, 86]):
    b += row(25, y, 11, 14, 20, 20 + k, 3.8, 4.8) + plank(22, y, 64, 3, led=k < 2)
b += path("M66,92 L80,14", "none", 'stroke="#C98A5A" stroke-width="3" stroke-linecap="round"') + path("M76,94 L88,18", "none", 'stroke="#C98A5A" stroke-width="3" stroke-linecap="round"')
b += ''.join(path(f"M{66 + (92 - y) * 14 / 78},{y} L{76 + (94 - y) * 12 / 76},{y + 1}", "none", 'stroke="#E0A86A" stroke-width="2.4"') for y in range(24, 90, 11))
add("Escalera de biblioteca", b + vignette())
# 16 Fichero de biblioteca con un cajón abierto lleno de carátulas
b = wall("#3A4A3A", "#1C261C", "#0A100A")
b += rect(22, 22, 64, 66, lin([(0, "#9A6034"), (1, "#5A3420")]), 3)
for r_ in range(3):
    for c_ in range(3):
        if (r_, c_) == (1, 1): continue
        x = 26 + c_ * 20; y = 26 + r_ * 20
        b += rect(x, y, 16, 16, lin([(0, "#B97A48"), (1, "#7A4A26")]), 1.5) + rect(x + 4, y + 4, 8, 3, GOLD(), .6) + circ(x + 8, y + 11, 1.4, GOLD())
b += rect(40, 46, 28, 22, "#3A2010", 1) + poly([(36, 64), (72, 64), (76, 78), (32, 78)], lin([(0, "#C98A5A"), (1, "#8A5530")]))
for i, c in enumerate(["#E8662A", "#2FB6A6", "#FFC15E", "#E0567A", "#5B8DEF"]):
    b += rect(38 + i * 6.4, 54 - (i % 2) * 2, 5.6, 14, lin([(0, light(c, .2)), (1, dark(c, .3))]), .8)
b += rect(48, 70, 12, 3, GOLD(), 1)
add("Fichero de juegos", b + shadow(54, 92, 32, 4) + vignette())
# 17 Corcho con carátulas y chinchetas
b = rect(0, 0, 108, 108, lin([(0, "#3A2616"), (1, "#1A0F08")])) + rect(18, 18, 72, 72, lin([(0, "#D9A86A"), (1, "#B9804A")]), 3) + rect(18, 18, 72, 72, "none", 3, 'stroke="#7A4A26" stroke-width="4"')
r = random.Random(3)
for i, (x, y, a) in enumerate([(26, 26, -8), (52, 24, 6), (28, 54, 5), (54, 52, -6)]):
    c = COLORS[i * 2]; b += f'<g transform="rotate({a} {x+12} {y+14})">' + rect(x + 1, y + 2, 24, 28, "#000", 1.5, 'opacity=".25"') + rect(x, y, 24, 28, lin([(0, light(c, .25)), (1, dark(c, .3))], 0, 0, 1, 1), 1.5) + rect(x + 3, y + 5, 18, 12, "#fff", 1, 'opacity=".25"') + rect(x + 3, y + 20, 12, 2.4, "#fff", 1, 'opacity=".6"') + '</g>'
    b += circ(x + 12, y + 2, 2.4, ["#D64545", "#FFC15E", "#3FA45B", "#5B8DEF"][i]) + circ(x + 11.3, y + 1.3, .8, "#fff", 'opacity=".7"')
add("Corcho de carátulas", b)
# 18 Marco de galería dorado con mosaico 2x2 de carátulas
b = wall("#3A2A3A", "#1C141C", "#0C080C") + shadow(54, 90, 30, 4) + rect(20, 18, 68, 70, GOLD(), 3) + rect(24, 22, 60, 62, lin([(0, "#7A4A12"), (1, "#C98A2E")], 0, 0, 1, 1), 2) + rect(27, 25, 54, 56, "#1A0F08")
for i, (x, y) in enumerate([(29, 27), (55, 27), (29, 54), (55, 54)]):
    c = ["#E8662A", "#2FB6A6", "#8E5BD6", "#FFC15E"][i]
    b += rect(x, y, 24, 25, lin([(0, light(c, .25)), (1, dark(c, .35))], 0, 0, 1, 1), 1) + circ(x + 12, y + 11, 5, "#fff", 'opacity=".28"') + rect(x + 4, y + 19, 16, 2.4, "#fff", 1, 'opacity=".55"')
b += path("M30,28 L46,28 L30,60 Z", "#fff", 'opacity=".08"')
add("Galería de carátulas", b + vignette())
# 19 Abanico de carátulas como cartas
b = wall("#1E4A3A", "#0F261E", "#06120E")
for i, c in enumerate(["#5B8DEF", "#2FB6A6", "#FFC15E", "#E0567A", "#E8662A"]):
    a = (i - 2) * 14
    b += f'<g transform="rotate({a} 54 92)">' + rect(41, 34, 26, 38, "#000", 2, 'opacity=".25" transform="translate(1.5,1.5)"') + rect(41, 34, 26, 38, lin([(0, light(c, .25)), (1, dark(c, .35))], 0, 0, 1, 1), 2) + rect(41, 34, 3.5, 38, dark(c, .5), 1.5) + rect(46, 42, 17, 14, "#fff", 1, 'opacity=".25"') + rect(46, 61, 12, 2.4, "#fff", 1, 'opacity=".6"') + '</g>'
add("Abanico de juegos", b + vignette())
# 20 Lomo gigante en primer plano con banda de consola y R
b = wall("#3A2616", "#1A0F08", "#080402") + shadow(54, 94, 22, 3)
b += rect(38, 12, 32, 82, lin([(0, "#FF9A5A"), (.35, "#E8662A"), (1, "#8A3010")], 0, 0, 1, 0), 3) + rect(38, 12, 32, 12, "#2B1A0C", 3) + rect(42, 16, 24, 4, GOLD(), 1)
b += R(46, 40, 1.15, "#fff", 4.4) + rect(44, 76, 20, 3, "#fff", 1, 'opacity=".6"') + rect(44, 81, 14, 2, "#fff", 1, 'opacity=".4"') + rect(40, 14, 2, 78, "#fff", 0, 'opacity=".3"')
add("Lomo gigante", b + vignette())
# 21 Pila de cartuchos
b = wall("#2A3A5A", "#141E30", "#080C16") + shadow(54, 90, 28, 4)
for i, c in enumerate(["#5B8DEF", "#D64545", "#3FA45B", "#FFC15E"]):
    y = 76 - i * 15; x = 30 + (i % 2) * 3
    b += rect(x, y, 46, 14, lin([(0, light("#6A6A78", .2)), (1, "#4A4A58")]), 2) + rect(x + 6, y + 2, 34, 9, lin([(0, light(c, .25)), (1, dark(c, .2))]), 1.2) + rect(x + 9, y + 4, 14, 2, "#fff", 1, 'opacity=".6"') + rect(x + 2, y + 10, 4, 4, "#3A3A46")
add("Pila de cartuchos", b + vignette())
# 22 Torre de discos
b = wall("#2E2E3A", "#16161E", "#08080C") + shadow(54, 94, 20, 3) + rect(40, 14, 28, 80, lin([(0, "#3A3A46"), (1, "#22222C")], 0, 0, 1, 0), 3)
for i in range(9):
    y = 18 + i * 8.4; c = COLORS[i]
    b += rect(43, y, 22, 7, lin([(0, light(c, .3)), (1, dark(c, .3))]), 1) + ell(54, y + 3.5, 3, 2.4, "#E6E9EE", 'opacity=".85"') + circ(54, y + 3.5, .8, "#22222C")
b += rect(41, 15, 2, 78, "#fff", 0, 'opacity=".15"')
add("Torre de discos", b + vignette())
# 23 Recreativa con la repisa en la pantalla
b = rect(0, 0, 108, 108, rad([(0, "#3A1E5A"), (1, "#0E0618")], .5, .3, .8)) + shadow(54, 96, 24, 3)
b += path("M34,14 L74,14 L76,40 L70,58 L74,96 L34,96 L38,58 L32,40 Z", lin([(0, "#E0567A"), (1, "#8A1E4A")], 0, 0, 1, 0))
b += rect(36, 14, 36, 8, "#FFC15E", 1) + rect(40, 16, 28, 4, "#E8662A", 1)
b += rect(38, 24, 32, 26, "#120A1E", 2) + row(40, 36, 6, 8, 10, 22, 3.6, 4.4, .8) + rect(39, 36, 30, 1.6, "#C98A5A") + row(40, 48, 6, 8, 10, 23, 3.6, 4.4, .8)
b += rect(36, 58, 36, 10, "#2A1238", 1) + circ(46, 60, 2.6, "#D64545") + rect(45.4, 60, 1.2, 6, "#ccc") + circ(58, 63, 2, "#FFC15E") + circ(64, 63, 2, "#2FB6A6")
b += rect(44, 78, 20, 6, "#2A1238", 1) + rect(52, 79, 4, 4, "#FFC15E", .5)
add("Máquina recreativa", b)
# 24 Escaparate de tienda retro con toldo
b = rect(0, 0, 108, 108, lin([(0, "#2A4A6A"), (1, "#14263A")])) + rect(16, 34, 76, 62, "#C9B79A") + rect(16, 92, 76, 4, "#8A7A62")
for i in range(8):
    b += path(f"M{16 + i * 9.5},24 h9.5 v10 q-4.75,5 -9.5,0 z", "#D64545" if i % 2 == 0 else "#FFF1E0")
b += rect(14, 20, 80, 5, "#8A1E2A", 1) + rect(24, 42, 60, 42, "#24160C", 2) + glow(54, 60, 30, "#FFD27A", .4)
b += row(27, 62, 10, 12, 18, 24, 4, 5) + plank(24, 62, 60, 3) + row(27, 82, 10, 12, 18, 25, 4, 5)
b += path("M28,44 L44,44 L30,82 L26,82 Z", "#fff", 'opacity=".12"') + rect(24, 42, 60, 42, "none", 2, 'stroke="#6A3A1E" stroke-width="2.5"')
add("Tienda retro", b)
# 25 Taquilla abierta con juegos dentro
b = wall("#3A4A5A", "#1E2630", "#0C1016") + shadow(54, 94, 26, 3)
b += rect(32, 14, 38, 80, lin([(0, "#5B8DEF"), (1, "#2A4A8A")], 0, 0, 1, 0), 2) + rect(35, 17, 32, 74, "#16202E", 1)
b += row(37, 44, 5, 16, 22, 26, 4, 5) + rect(35, 44, 32, 2, "#8A96A6") + row(37, 72, 5, 14, 20, 27, 4, 5) + rect(35, 72, 32, 2, "#8A96A6")
b += poly([(70, 14), (84, 20), (84, 88), (70, 94)], lin([(0, "#6A9BF5"), (1, "#3A5AA0")], 0, 0, 1, 0)) + ''.join(rect(75, 26 + i * 4, 6, 1.4, "#2A4A8A", .5) for i in range(4)) + rect(78, 52, 2, 8, "#C9D2E0", 1)
add("Taquilla de juegos", b + vignette())

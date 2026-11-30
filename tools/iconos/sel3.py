# Selección final con arreglos. Reglas: un solo punto de vista por icono (todo de frente, o todo en 3D con la misma
# inclinación), todo apoyado (sin huecos debajo), luz solo con fuente, de atrás hacia delante y centrado.
import sys; sys.path.insert(0, '.')
from lib2 import *
from lib import spine as fspine          # caja de frente (sin lateral): para muebles vistos de frente
import math, random
ICONS = []
def add(name, f): ICONS.append((name, svg(f())))

def fplank(x, y, w, t=4, c="#B9773E", d=2.2):
    """Balda vista de frente: canto con veta y un filo de su superficie arriba (igual a ambos lados: de frente)."""
    o = poly([(x + d, y - d), (x + w - d, y - d), (x + w, y), (x, y)], light(c, .35))
    o += rect(x, y, w, t, lin([(0, light(c, .12)), (1, dark(c, .35))]), .6)
    o += path(f"M{x+1.5},{y+1.4} q{w/4},-.6 {w/2},0 t{w/2-3},0", "none", f'stroke="{dark(c,.45)}" stroke-width=".3" opacity=".55"')
    o += rect(x, y, w, .5, light(c, .5), .2)
    return o

def frow(x, yb, width, hmin, hmax, seed, wmin=3.8, wmax=5.0, gap=.9, centered=True):
    """Fila de cajas de frente, apoyadas en yb y centradas en el ancho dado."""
    r = random.Random(seed); items = []; used = 0
    while True:
        w = r.uniform(wmin, wmax)
        if used + w > width: break
        items.append((w, r.uniform(hmin, hmax), r.choice(COLORS))); used += w + gap
    used -= gap
    x0 = x + (width - used) / 2 if centered else x
    o = ""
    for w, h, c in items:
        o += fspine(x0, yb, w, h, c); x0 += w + gap
    return o

# ---------------------------------------------------------------- Actual (arreglada)
def actual_fixed():
    s = open("actual.svg").read()
    inner = s[s.index('>', s.index('<svg')) + 1: s.rindex('</svg>')]
    # quitar la franja negra bajo la balda (hacía que pareciera flotar)
    inner = inner.replace('<path d="M22,82h64v3h-64z" fill="#000000" fill-opacity="0.302"/>', '')
    # tapas de las cajas de los lados (la del centro ya la tenía) para que las tres tengan el mismo volumen
    inner = inner.replace('<path d="M47,40l2.5,-1.5v33l-2.5,1.5z"', '<path d="M33,40l2.5,-1.5h14l-2.5,1.5z" fill="#7FE8DA"/><path d="M47,40l2.5,-1.5v33l-2.5,1.5z"')
    inner = inner.replace('<path d="M75,42l2.5,-1.5v31l-2.5,1.5z"', '<path d="M61,42l2.5,-1.5h14l-2.5,1.5z" fill="#FFA8B4"/><path d="M75,42l2.5,-1.5v31l-2.5,1.5z"')
    # balda: superficie con fondo (las cajas se apoyan en ella), sombra suave en la pared y dos escuadras que la sujetan
    extra_back = poly([(22, 73), (24.5, 70.5), (88.5, 70.5), (86, 73)], lin([(0, "#E8B47A"), (1, "#C98A52")]))
    inner = inner.replace('<g transform="translate(0,-4)">', '<g transform="translate(0,-4)">' + extra_back, 1)
    under = rect(22, 82, 64, 9, lin([(0, "#000", .35), (1, "#000", 0)]))
    brackets = ''.join(poly([(bx, 82), (bx + 2.4, 82), (bx + 2.4, 90), (bx + 1.2, 90)], lin([(0, "#8A5A30"), (1, "#5A3418")])) + poly([(bx + 2.4, 82), (bx + 9, 82), (bx + 2.4, 88)], "#7A4A26") for bx in (30, 74))
    inner = inner.replace('<g transform="translate(0,-4)">', '<g transform="translate(0,-4)">' + under + brackets, 1)
    full = s.replace(s[s.index('>', s.index('<svg')) + 1: s.rindex('</svg>')], inner)
    extra = "".join(D); D.clear()
    return full.replace('<defs>', '<defs>' + extra, 1)
open("s/actual_fixed.svg", "w").write(actual_fixed())

# ---------------------------------------------------------------- 9 Planeta (anillo ordenado: lo de atrás antes, lo de delante después)
def planet():
    b = rect(0, 0, 108, 108, rad([(0, "#2A1E5A"), (1, "#07051A")], .5, .5, .8))
    b += ''.join(circ(x, y, r_, "#fff", f'opacity="{a}"') for x, y, r_, a in [(14, 20, .7, .8), (92, 16, .9, .9), (20, 86, .6, .6), (88, 80, .7, .7), (40, 12, .5, .5)])
    back, front = [], []
    for i in range(26):
        a = i / 26 * 2 * math.pi; x = 54 + 38 * math.cos(a); y = 56 + 13 * math.sin(a); c = COLORS[i % 10]
        if math.sin(a) < 0: back.append((y, fspine(x - 1.8, y + 3.2, 3.6, 6.4, dark(c, .35))))
        else: front.append((y, fspine(x - 2.3, y + 4.2, 4.6, 8.4, c)))
    b += ''.join(t[1] for t in sorted(back))
    b += circ(54, 54, 22, lin([(0, "#FFC15E"), (1, "#C2185B")], 0, 0, 1, 1)) + path("M34,48 Q54,42 74,50", "none", 'stroke="#fff" stroke-width="2" opacity=".18"') + path("M33,60 Q54,56 75,62", "none", 'stroke="#000" stroke-width="2.5" opacity=".12"')
    b += ''.join(t[1] for t in sorted(front))
    return b
add("9 Planeta de juegos", planet)

# ---------------------------------------------------------------- 10 Ciudad de lomos (rehecha): cajas de juego de verdad, en 3D, sobre una balda, al atardecer
def city():
    b = rect(0, 0, 108, 108, lin([(0, "#2A1A4A"), (.55, "#E0567A"), (1, "#FFC15E")])) + circ(54, 60, 18, lin([(0, "#FFE9A8"), (1, "#FF8A3C")]))
    b += ''.join(circ(x, y, .6, "#fff", 'opacity=".8"') for x, y in [(16, 14), (30, 22), (84, 12), (94, 26), (66, 16)])
    yb = 78
    b += plank(16, yb, 72, 5, 8, "#5A3A4A")
    hs = [26, 34, 22, 40, 30, 44, 28, 36, 24, 32]; cols = ["#3A2A5A", "#2E2050", "#46305E", "#2A2448"]
    r = random.Random(13); x = 19
    for i, h in enumerate(hs):
        w = 5.6; c = cols[i % 4]
        b += box(x, yb, w, h, c, 3, label=False)
        for k in range(int((h - 6) // 5)):
            for jx in range(2):
                if r.random() < .72: b += rect(x + .9 + jx * 2.4, yb - h + 5.5 + k * 5, 1.7, 2.2, "#FFD27A", .2, f'opacity="{r.uniform(.55, .95):.2f}"')
        x += w + .9
    return b
add("10 Ciudad de cajas", city)

# ---------------------------------------------------------------- 11 Atardecer retro (siluetas centradas)
def synth():
    b = rect(0, 0, 108, 108, lin([(0, "#0E0424"), (.62, "#3A0E4A"), (1, "#120420")]))
    b += ''.join(circ(x, y, r_, "#fff", f'opacity="{a}"') for x, y, r_, a in [(14, 12, .7, .9), (30, 20, .5, .6), (80, 10, .8, .9), (94, 24, .5, .7), (62, 16, .4, .6), (46, 8, .5, .7)])
    cid = uid("s"); D.append(f'<clipPath id="{cid}"><circle cx="54" cy="50" r="23"/></clipPath>')
    b += glow(54, 50, 36, "#FF4FD8", .35) + f'<g clip-path="url(#{cid})">' + rect(30, 26, 48, 48, lin([(0, "#FFE46A"), (.6, "#FF7A5A"), (1, "#FF3A8C")])) + ''.join(rect(30, 52 + i * 4.5, 48, 1.1 + i * .55, "#3A0E4A") for i in range(5)) + '</g>'
    b += rect(0, 66, 108, 42, lin([(0, "#2A0838"), (1, "#0A0214")]))
    b += ''.join(path(f"M54,66 L{54 + (i - 6) * 15},108", "none", 'stroke="#FF4FD8" stroke-width=".7" opacity=".55"') for i in range(13))
    b += ''.join(rect(0, 66 + i * i * 1.5, 108, .7, "#FF4FD8", 0, 'opacity=".55"') for i in range(1, 7))
    b += ell(54, 72, 16, 2.2, "#FF7A5A", 'opacity=".35"')
    r = random.Random(14); items = []
    for _ in range(11): items.append((r.uniform(3.8, 5), r.uniform(10, 21)))
    total = sum(w for w, _ in items) + .9 * (len(items) - 1); x = 54 - total / 2
    for w, h in items:
        b += rect(x, 63 - h, w, h, "#0A0418", .6) + rect(x, 63 - h, w, .8, "#FF7AC8", .3, 'opacity=".9"') + rect(x + w - .7, 63 - h, .7, h, "#FF4FD8", 0, 'opacity=".5"'); x += w + .9
    b += rect(54 - total / 2 - 4, 63, total + 8, 3, "#0A0418") + rect(54 - total / 2 - 4, 63, total + 8, .7, "#FF7AC8")
    return b
add("11 Atardecer retro", synth)

# ---------------------------------------------------------------- 12 Estantería en arco (todo de frente)
def arch():
    b = wall("#4A3A5A", "#221A2E", "#0E0A14") + ell(54, 92, 32, 2.4, "#000", 'opacity=".45"')
    outer = "M24,90 L24,44 A30,30 0 0 1 84,44 L84,90 Z"; inner = "M30,86 L30,45 A24,24 0 0 1 78,45 L78,86 Z"
    b += path(outer, lin([(0, "#A86A3A"), (1, "#5A3420")], 0, 0, 1, 1)) + path(outer, "none", f'stroke="{GOLD()}" stroke-width="1.6"')
    cid = uid("a"); D.append(f'<clipPath id="{cid}"><path d="{inner}"/></clipPath>')
    g = f'<g clip-path="url(#{cid})">' + path(inner, rad([(0, "#6A4428"), (1, "#22140A")], .5, .15, .85))
    for y, seed, x0, wd in [(48, 15, 38, 32), (67, 16, 32, 44), (86, 17, 32, 44)]:
        g += frow(x0, y, wd, 12, 16.5, seed, 3.6, 4.6)
        g += rect(30, y, 48, 3.2, lin([(0, "#C08A58"), (1, "#7A4A26")])) + rect(30, y, 48, .5, "#E0B080")
    g += '</g>'
    b += g + path("M48,14.5 L60,14.5 L58,21 L50,21 Z", GOLD()) + rect(22, 88, 64, 4, lin([(0, "#9A6034"), (1, "#5A3420")]), 1)
    return b
add("12 Estantería en arco", lambda: arch() + vignette())

# ---------------------------------------------------------------- 13 Rincón acogedor (todo de frente)
def cozy():
    b = wall("#6A4428", "#3A2414", "#1A0F08", .3) + rect(0, 86, 108, 22, lin([(0, "#5A3420"), (1, "#24140A")])) + rect(0, 86, 108, 1, "#7A4A26")
    b += rug(46, 94, 30, 5)
    b += fplank(8, 38, 44, 3.5) + frow(10, 38, 40, 12, 16, 18, 3.6, 4.4)
    b += armchair(42, 92, 1.05, "#B8503A")
    lx = 82
    b += poly([(lx - 8, 30), (lx + 8, 30), (lx + 20, 92), (lx - 20, 92)], lin([(0, "#FFE9A8", .22), (1, "#FFE9A8", 0)])) + glow(lx, 30, 18, "#FFE9A8", .5)
    b += ell(lx, 92, 6, 1.5, lin([(0, "#E0B060"), (1, "#8A5A20")])) + rect(lx - .8, 30, 1.6, 62, lin([(0, "#F2D08A"), (1, "#9A6A2A")], 0, 0, 1, 0))
    b += poly([(lx - 5, 18), (lx + 5, 18), (lx + 9, 30), (lx - 9, 30)], lin([(0, "#FFF4D6"), (.5, "#F3E0B8"), (1, "#C9B080")], 0, 0, 1, 0)) + ell(lx, 30, 9, 1.4, "#FFF4D6") + rect(lx - 5, 17.5, 10, 1, "#C9B080", .4)
    # mesita con la taza encima (la taza apoyada en su plato sobre la mesa)
    b += rect(62, 74, 14, 2.6, lin([(0, "#9A6034"), (1, "#6A3A1E")]), .8) + rect(63.5, 76.6, 1.6, 15.4, "#5A3420") + rect(72.9, 76.6, 1.6, 15.4, "#5A3420") + ell(69, 92, 7, 1, "#000", 'opacity=".3"')
    b += cup(69, 74, .32)
    return b
add("13 Rincón acogedor", lambda: cozy() + vignette())

# ---------------------------------------------------------------- 14 Café y juegos (taza redondeada sobre su plato)
def coffee():
    b = wall("#5A3A22", "#2E1D12", "#160D07")
    b += plank(10, 82, 88, 5, 8, "#9A6034")
    y = 82
    for i, c in enumerate(["#2FB6A6", "#E0567A", "#FFC15E", "#5B8DEF"]):
        x = 16 + (1.5 if i % 2 else 0); h = 8.5; w = 36
        b += poly([(x + w, y - h), (x + w + 2.5, y - h - 1.9), (x + w + 2.5, y - 1.9), (x + w, y)], dark(c, .5))
        b += poly([(x, y - h), (x + 2.5, y - h - 1.9), (x + w + 2.5, y - h - 1.9), (x + w, y - h)], light(c, .35))
        b += rect(x, y - h, w, h, lin([(0, light(c, .2)), (1, dark(c, .3))]), .8) + rect(x, y - h, 4.5, h, dark(c, .55), .6) + rect(x + 8, y - h * .62, 16, 2, "#fff", .5, 'opacity=".6"')
        y -= h
    b += cup(75, 79.6, 1.0)
    return b
add("14 Café y juegos", lambda: coffee() + vignette())



# ---------------------------------------------------------------- 16 A-D (suelo en todos los huecos y planta bien apoyada)
from sel1 import bookcase, obl
W, H, Dp = 44, 52, 14
add("Antigua 16 A · clásica", lambda: wall() + bookcase(obl(26, 86, Dp), W, H, Dp, 2, seed=3) + vignette())
add("Antigua 16 B · cristal", lambda: wall("#3D2A4A", "#1E1428", "#0D0912") + bookcase(obl(26, 88, Dp), W, 56, Dp, 3, wood="#5A3420", glass=True, seed=5) + vignette())
add("Antigua 16 C · con planta", lambda: wall("#6A4428", "#33200F", "#160D07", .25) + bookcase(obl(26, 90, Dp), W, 48, Dp, 2, wood="#8A5530", seed=8, top="plant") + vignette())
add("Antigua 16 D · con lámpara", lambda: rect(0, 0, 108, 108, rad([(0, "#2E5A4A"), (.6, "#173029"), (1, "#0A1612")], .5, .35, .85)) + bookcase(obl(26, 90, Dp), W, 48, Dp, 2, wood="#7A4A26", seed=11, top="lamp") + vignette())

# ---------------------------------------------------------------- 21 Pila de cartuchos (cada dibujo dentro de su etiqueta)
from sel2 import cover_art
def carts():
    b = wall("#2A3A5A", "#141E30", "#080C16") + ell(56, 91, 30, 2.4, "#000", 'opacity=".45"')
    arts = [0, 2, 3, 1]
    for i, c in enumerate(["#5B8DEF", "#D64545", "#3FA45B", "#FFC15E"]):
        y = 74 - i * 15.5; x = 28 + (i % 2) * 3; w = 50; h = 15
        b += poly([(x + w, y), (x + w + 3, y - 2.2), (x + w + 3, y + h - 2.2), (x + w, y + h)], "#3A3A46") + poly([(x, y), (x + 3, y - 2.2), (x + w + 3, y - 2.2), (x + w, y)], "#9A9AAA")
        b += rect(x, y, w, h, lin([(0, "#8A8A98"), (1, "#55556A")]), 2) + ''.join(rect(x + 2, y + 2.5 + k * 3, 4, 1.2, "#3A3A46", .5) for k in range(3))
        cid = uid("e"); D.append(f'<clipPath id="{cid}"><rect x="{x+9}" y="{y+1.8}" width="32" height="11.4" rx="1.2"/></clipPath>')
        b += f'<g clip-path="url(#{cid})">' + cover_art(x + 9, y + 1.8, 32, 11.4, c, arts[i]) + '</g>'
        b += rect(x + 44, y + 3, 4, 9, "#3A3A46", 1) + rect(x + 45, y + 4, 2, 7, "#C9A15A", .5)
    return b
add("21 Pila de cartuchos", lambda: carts() + vignette())

# ---------------------------------------------------------------- 24 Tienda retro (fachada de frente, cajas de frente y cartel centrado)
LET = {"R": "M0,6 V0 H3 Q4,0 4,1.5 Q4,3 3,3 H0 M2,3 L4,6", "E": "M4,0 H0 V6 H4 M0,3 H3", "P": "M0,6 V0 H3 Q4,0 4,1.5 Q4,3 3,3 H0",
       "I": "M2,0 V6 M1,0 H3 M1,6 H3", "S": "M4,.7 Q3.4,0 2,0 Q0,0 0,1.5 Q0,3 2,3 Q4,3 4,4.5 Q4,6 2,6 Q.6,6 0,5.3", "A": "M0,6 L2,0 L4,6 M.8,4 H3.2"}
def word(text, cx, y, size, color, sw):
    k = size / 6; adv = 5.4 * k; x = cx - (len(text) * adv - 1.4 * k) / 2; o = ""
    for ch in text:
        o += f'<path d="{LET[ch]}" transform="translate({x:.2f},{y:.2f}) scale({k:.3f})" fill="none" stroke="{color}" stroke-width="{sw/k:.2f}" stroke-linecap="round" stroke-linejoin="round"/>'; x += adv
    return o
def shop():
    b = rect(0, 0, 108, 108, lin([(0, "#2A4A6A"), (1, "#16283C")])) + rect(0, 92, 108, 16, "#3A3A46") + rect(0, 92, 108, 1.2, "#6A6A78")
    b += rect(14, 30, 80, 62, lin([(0, "#D9C4A0"), (1, "#B8A07A")])) + ''.join(rect(14, 34 + k * 7, 80, .5, "#9A8462", 0, 'opacity=".5"') for k in range(8))
    b += rect(29, 14, 50, 12, lin([(0, "#3A2414"), (1, "#22140A")]), 2) + rect(29, 14, 50, 12, "none", 2, f'stroke="{GOLD()}" stroke-width="1.2"')
    from repisa_word import GLYPHS, WIDTH
    k = 30 / WIDTH; x0 = 54 - WIDTH * k / 2
    b += ''.join(f'<path d="{d}" transform="translate({x0 + gx * k:.2f},22.6) scale({k:.4f},{-k:.4f})" fill="{GOLD()}"/>' for gx, d in GLYPHS)
    for i in range(8):
        x0 = 14 + i * 10
        b += path(f"M{x0},30 h10 v8 q-5,5 -10,0 z", lin([(0, "#E84A4A"), (1, "#A82A2A")]) if i % 2 == 0 else lin([(0, "#FFF6E8"), (1, "#D9CBB4")]))
    b += rect(12, 27, 84, 4, "#7A1E2A", 1)
    b += rect(20, 46, 44, 38, "#24160C", 1.5) + glow(42, 62, 24, "#FFD27A", .3)
    b += frow(21, 64, 42, 11, 15, 24, 3.6, 4.4) + rect(20, 64, 44, 2.6, lin([(0, "#C08A58"), (1, "#7A4A26")])) + frow(21, 84, 42, 12, 16, 25, 3.6, 4.4)
    b += path("M22,48 L34,48 L24,83 L21,83 Z", "#fff", 'opacity=".12"') + rect(20, 46, 44, 38, "none", 1.5, 'stroke="#6A3A1E" stroke-width="2"')
    b += rect(68, 50, 20, 42, lin([(0, "#7A4A26"), (1, "#4A2C16")]), 1) + rect(71, 53, 14, 16, "#FFE2A0", 1, 'opacity=".75"') + rect(71, 72, 14, 16, "none", 1, 'stroke="#3A2010" stroke-width=".8"') + circ(84, 74, 1.4, GOLD())
    return b
add("24 Tienda retro", shop)

# ---------------------------------------------------------------- 37 Blanco y negro (la balda con su lado derecho)
def mono():
    b = rect(0, 0, 108, 108, "#F4F4F2")
    b += poly([(22, 74), (24.5, 72), (86.5, 72), (84, 74)], "#9A9A9A") + rect(22, 74, 62, 4, "#111", .6) + poly([(84, 74), (86.5, 72), (86.5, 76), (84, 78)], "#3A3A3A")
    for x, w, h in [(26, 8, 34), (36, 6, 28), (44, 10, 42), (56, 6, 30), (64, 8, 36), (74, 5, 24)]:
        b += poly([(x + w, 74 - h), (x + w + 2.2, 72.4 - h), (x + w + 2.2, 72.4), (x + w, 74)], "#555") + poly([(x, 74 - h), (x + 2.2, 72.4 - h), (x + w + 2.2, 72.4 - h), (x + w, 74 - h)], "#888")
        b += rect(x, 74 - h, w, h, "#111", .5) + rect(x + 1.2, 74 - h + 3, w - 2.4, 1.2, "#F4F4F2") + rect(x + 1.2, 74 - h * .45, w - 2.4, .8, "#F4F4F2", 0, 'opacity=".6"')
    return b
add("37 Blanco y negro", mono)

# ---------------------------------------------------------------- 49 Panal de baldas (de frente, con una balda dentro de cada hueco)
def honey():
    b = rect(0, 0, 108, 108, lin([(0, "#EAD8BE"), (1, "#C9B08E")]))
    def hexp(cx, cy, r): return [(cx + r * math.cos(math.radians(60 * k + 30)), cy + r * math.sin(math.radians(60 * k + 30))) for k in range(6)]
    for j, (cx, cy) in enumerate([(40, 36), (68, 36), (26, 60), (54, 60), (82, 60), (40, 84), (68, 84)]):
        b += poly([(x + 1.2, y + 1.8) for x, y in hexp(cx, cy, 15)], "#000", 'opacity=".16"') + poly(hexp(cx, cy, 15), lin([(0, "#B97A48"), (1, "#7A4A26")], 0, 0, 1, 1))
        b += poly(hexp(cx, cy, 12.4), lin([(0, "#3A2414"), (1, "#22140A")]))
        cid = uid("h"); D.append(f'<clipPath id="{cid}">' + poly(hexp(cx, cy, 12.4), "#000") + '</clipPath>')
        fy = cy + 6.5   # balda dentro del hueco
        inner = rect(cx - 14, cy - 13, 28, 4, "#000", 0, 'opacity=".2"')
        if j in (0, 3, 6):
            inner += frow(cx - 9, fy, 18, 9, 12.5, 40 + j, 3.2, 3.8, .5)
        elif j == 1:
            inner += plant(cx, fy, .62)
        elif j == 4:
            inner += frow(cx - 9, fy, 12, 9, 12, 50 + j, 3.2, 3.8, .5) + rect(cx + 3.6, fy - 2.4, 6, 2.4, lin([(0, "#E0567A"), (1, "#8A1E4A")]), .4)
        elif j == 2:
            inner += circ(cx, fy - 9, 3.6, lin([(0, "#FFE9A8"), (1, "#C98A2E")])) + rect(cx - .9, fy - 5.6, 1.8, 3, GOLD()) + rect(cx - 3.2, fy - 2.6, 6.4, 2.6, GOLD(), .5)
        else:
            inner += fspine(cx - 5, fy, 10, 12.5, "#FFC15E")
        inner += rect(cx - 13, fy, 26, 2.2, lin([(0, "#C08A58"), (1, "#7A4A26")])) + rect(cx - 13, fy, 26, .4, "#E0B080")
        b += f'<g clip-path="url(#{cid})">' + inner + '</g>'
    return b
add("49 Panal de baldas", honey)

# ---------------------------------------------------------------- 50 Gato en la repisa (gato nuevo, con detalle)
def catshelf():
    b = wall("#4A3A5A", "#241C2E", "#100C14", .25)
    b += plank(8, 72, 92, 5, 8) + rnd_boxes(12, 72, 26, 22, 30, 37, 4.2, 5.2)
    b += cat4(66, 72, 1.0)
    b += path("M86,34 h4 l-4,5 h4", "none", 'stroke="#FFF1C1" stroke-width="1.2" stroke-linejoin="round" opacity=".8"') + path("M92,25 h6 l-6,7 h6", "none", 'stroke="#FFF1C1" stroke-width="1.4" stroke-linejoin="round" opacity=".6"')
    return b
add("50 Gato en la repisa", lambda: catshelf() + vignette())

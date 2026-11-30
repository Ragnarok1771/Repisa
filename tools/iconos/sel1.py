import sys; sys.path.insert(0, '.')
from lib2 import *
import math, random
ICONS = []
def add(name, f): ICONS.append((name, svg(f())))

def obl(ox, oy, Dp, kx=.55, ky=.42):
    return lambda x, y, z: (ox + x + (Dp - z) * kx, oy - y - (Dp - z) * ky)

def bookcase(P, W, H, Dp, n=2, wood="#7A4A26", seed=0, top=None, glass=False):
    """Estantería: primero el fondo y cada balda, luego sus cajas (con lateral y tapa), y al final el marco."""
    t = 2.4; o = ""
    cx, cy = P(W / 2, 0, Dp / 2); o += shadow(cx, cy + 4, W * .75, 4.5, .55)
    o += poly([P(W, 0, 0), P(W, 0, Dp), P(W, H, Dp), P(W, H, 0)], lin([(0, dark(wood, .3)), (1, dark(wood, .55))]))
    o += poly([P(0, 0, Dp), P(W, 0, Dp), P(W, H, Dp), P(0, H, Dp)], lin([(0, light(wood, .18)), (1, dark(wood, .15))], 0, 0, 1, 1))
    cid = uid("c"); hole = [P(t, t, Dp), P(W - t, t, Dp), P(W - t, H - t, Dp), P(t, H - t, Dp)]
    D.append(f'<clipPath id="{cid}">' + poly(hole, "#000") + '</clipPath>')
    g = f'<g clip-path="url(#{cid})">' + poly(hole, "#1A0F08")
    g += poly([P(t, t, 0), P(W - t, t, 0), P(W - t, H - t, 0), P(t, H - t, 0)], lin([(0, "#4A2E1A"), (1, "#22140A")]))
    g += poly([P(t, t, 0), P(t, t, Dp), P(t, H - t, Dp), P(t, H - t, 0)], "#000", 'opacity=".3"')
    r = random.Random(seed)
    lv = [t + (H - 2 * t) * k / n for k in range(n)] + [H - t]
    for k in range(n):
        y0, y1 = lv[k], lv[k + 1]
        # el suelo de cada hueco (también el de abajo, así las cajas no parecen flotar), antes que sus cajas
        if True:
            g += poly([P(t, y0, 0), P(W - t, y0, 0), P(W - t, y0, Dp), P(t, y0, Dp)], lin([(0, light(wood, .1)), (1, light(wood, .3))]))
        # sombra bajo la balda de encima
        g += poly([P(t, y1, 0), P(W - t, y1, 0), P(W - t, y1 - 4, Dp), P(t, y1 - 4, Dp)], "#000", 'opacity=".25"')
        x = t + 1; z = Dp - 3
        while True:
            w = r.choice([3.4, 3.9, 4.4]); h = (y1 - y0 - 1.5) * r.uniform(.6, .88); c = r.choice(COLORS); dd = 6
            if x + w > W - t - .5: break
            g += poly([P(x + w, y0, z), P(x + w, y0, z - dd), P(x + w, y0 + h, z - dd), P(x + w, y0 + h, z)], dark(c, .5))
            g += poly([P(x, y0 + h, z), P(x + w, y0 + h, z), P(x + w, y0 + h, z - dd), P(x, y0 + h, z - dd)], light(c, .35))
            g += poly([P(x, y0, z), P(x + w, y0, z), P(x + w, y0 + h, z), P(x, y0 + h, z)], lin([(0, light(c, .2)), (1, dark(c, .3))], 0, 0, 1, 0))
            g += poly([P(x, y0 + h * .86, z), P(x + w, y0 + h * .86, z), P(x + w, y0 + h, z), P(x, y0 + h, z)], dark(c, .55))
            g += poly([P(x + w * .22, y0 + h * .35, z), P(x + w * .78, y0 + h * .35, z), P(x + w * .78, y0 + h * .48, z), P(x + w * .22, y0 + h * .48, z)], "#fff", 'opacity=".6"')
            x += w + .5
            if r.random() < .1 and x < W - 12:   # una caja tumbada de vez en cuando
                c2 = r.choice(COLORS); lw = 8; lh = 2.6
                g += poly([P(x, y0 + lh, z), P(x + lw, y0 + lh, z), P(x + lw, y0 + lh, z - 6), P(x, y0 + lh, z - 6)], light(c2, .3))
                g += poly([P(x, y0, z), P(x + lw, y0, z), P(x + lw, y0 + lh, z), P(x, y0 + lh, z)], c2); x += lw + .8
        if k > 0:  # canto de la balda, por delante de las cajas de abajo
            pass
    for k in range(1, n):
        y0 = lv[k]; g += poly([P(t, y0 - 2, Dp), P(W - t, y0 - 2, Dp), P(W - t, y0, Dp), P(t, y0, Dp)], lin([(0, light(wood, .1)), (1, dark(wood, .25))]))
    if glass:
        g += poly(hole, "#BFE6F2", 'opacity=".10"') + poly([P(t + 3, H - t, Dp), P(t + 9, H - t, Dp), P(t + 2, t, Dp), P(t - 4, t, Dp)], "#fff", 'opacity=".14"')
    o += g + '</g>'
    o += poly([P(0, H, 0), P(W, H, 0), P(W, H, Dp), P(0, H, Dp)], lin([(0, light(wood, .35)), (1, light(wood, .12))]))
    gd = GOLD()
    o += poly([P(0, H, Dp), P(W, H, Dp), P(W, H - 1.1, Dp), P(0, H - 1.1, Dp)], gd) + poly([P(0, 0, Dp), P(W, 0, Dp), P(W, 1.3, Dp), P(0, 1.3, Dp)], gd)
    o += poly([P(W, H, 0), P(W, H, Dp), P(W, H - 1.1, Dp), P(W, H - 1.1, 0)], dark("#C98A2E", .15))
    if top == "plant":
        px, py = P(W * .74, H, Dp * .5); o += plant(px, py, .9)
    if top == "lamp":
        px, py = P(W * .28, H, Dp * .5); o += lamp(px, py, .62)
    return o

W, H, Dp = 44, 52, 14
add("16 A · clásica", lambda: wall() + bookcase(obl(26, 86, Dp), W, H, Dp, 2, seed=3) + vignette())
add("16 B · tres baldas y cristal", lambda: wall("#3D2A4A", "#1E1428", "#0D0912") + bookcase(obl(26, 88, Dp), W, 56, Dp, 3, wood="#5A3420", glass=True, seed=5) + vignette())
add("16 C · con planta", lambda: wall("#6A4428", "#33200F", "#160D07", .25) + bookcase(obl(26, 90, Dp), W, 48, Dp, 2, wood="#8A5530", seed=8, top="plant") + vignette())
add("16 D · con lámpara", lambda: rect(0, 0, 108, 108, rad([(0, "#2E5A4A"), (.6, "#173029"), (1, "#0A1612")], .5, .35, .85)) + bookcase(obl(26, 90, Dp), W, 48, Dp, 2, wood="#7A4A26", seed=11, top="lamp") + vignette())

# 10 Ciudad de lomos (mejorada): edificios-caja con volumen, ventanas encendidas y una balda-calle con detalle
def city():
    b = rect(0, 0, 108, 108, lin([(0, "#1E1238"), (.5, "#B8406A"), (1, "#FFB35A")]))
    b += circ(54, 64, 17, lin([(0, "#FFF0B0"), (1, "#FF8A3C")])) + ''.join(rect(37, 62 + i * 4, 34, 1.2 + i * .4, "#B8406A", 0, 'opacity=".9"') for i in range(4))
    b += ''.join(circ(x, y, .6, "#fff", 'opacity=".8"') for x, y in [(16, 14), (30, 22), (84, 12), (94, 26), (66, 18)])
    r = random.Random(13); x = 20
    while x < 82:
        w = r.uniform(6, 8.5); h = r.uniform(24, 46); c = r.choice(["#3A2A5A", "#2E2050", "#46305E", "#2A2448"])
        b += box(x, 78, w, h, c, 3, label=False)
        for k in range(int(h // 7) - 1):
            for j in range(2):
                if r.random() < .7: b += rect(x + 1.2 + j * (w / 2 - .6), 78 - h + 6 + k * 6, w / 2 - 2, 2.2, "#FFD27A", .3, f'opacity="{r.uniform(.5, .95):.2f}"')
        x += w + 1
    b += plank(16, 78, 76, 5, 7, "#6A4A3A")
    b += rect(16, 83, 76, 25, lin([(0, "#2A1A3A"), (1, "#140A20")]))
    return b
add("10 Ciudad de lomos", city)

# 11 Atardecer retro (mejorado): cajas en silueta con borde de luz, estrellas y reflejo del sol
def synth():
    b = rect(0, 0, 108, 108, lin([(0, "#0E0424"), (.62, "#3A0E4A"), (1, "#120420")]))
    b += ''.join(circ(x, y, r_, "#fff", f'opacity="{a}"') for x, y, r_, a in [(14, 12, .7, .9), (30, 20, .5, .6), (80, 10, .8, .9), (94, 24, .5, .7), (62, 16, .4, .6), (46, 8, .5, .7)])
    cid = uid("s"); D.append(f'<clipPath id="{cid}"><circle cx="54" cy="50" r="23"/></clipPath>')
    b += glow(54, 50, 36, "#FF4FD8", .35) + f'<g clip-path="url(#{cid})">' + rect(30, 26, 48, 48, lin([(0, "#FFE46A"), (.6, "#FF7A5A"), (1, "#FF3A8C")])) + ''.join(rect(30, 52 + i * 4.5, 48, 1.1 + i * .55, "#3A0E4A") for i in range(5)) + '</g>'
    b += rect(0, 66, 108, 42, lin([(0, "#2A0838"), (1, "#0A0214")]))
    b += ''.join(path(f"M54,66 L{54 + (i - 6) * 15},108", "none", 'stroke="#FF4FD8" stroke-width=".7" opacity=".55"') for i in range(13))
    b += ''.join(rect(0, 66 + i * i * 1.5, 108, .7, "#FF4FD8", 0, 'opacity=".55"') for i in range(1, 7))
    b += ell(54, 72, 16, 2.2, "#FF7A5A", 'opacity=".35"')
    r = random.Random(14); x = 25
    while x < 80:
        w = r.uniform(3.8, 5); h = r.uniform(10, 21)
        b += rect(x, 63 - h, w, h, "#0A0418", .6) + rect(x, 63 - h, w, .8, "#FF7AC8", .3, 'opacity=".9"') + rect(x + w - .7, 63 - h, .7, h, "#FF4FD8", 0, 'opacity=".5"')
        x += w + .9
    b += rect(22, 63, 64, 3, "#0A0418") + rect(22, 63, 64, .7, "#FF7AC8")
    return b
add("11 Atardecer retro", synth)

# 12 Estantería en arco (mejorada)
def arch():
    b = wall("#4A3A5A", "#221A2E", "#0E0A14") + shadow(54, 93, 30, 4)
    outer = "M24,92 L24,44 A30,30 0 0 1 84,44 L84,92 Z"; inner = "M30,88 L30,45 A24,24 0 0 1 78,45 L78,88 Z"
    b += path(outer, lin([(0, "#A86A3A"), (1, "#5A3420")], 0, 0, 1, 1)) + path(outer, "none", f'stroke="{GOLD()}" stroke-width="1.6"')
    cid = uid("a"); D.append(f'<clipPath id="{cid}"><path d="{inner}"/></clipPath>')
    g = f'<g clip-path="url(#{cid})">' + path(inner, rad([(0, "#6A4428"), (1, "#22140A")], .5, .15, .85))
    for k, (y, seed, x0, wd) in enumerate([(50, 15, 36, 36), (69, 16, 32, 44), (88, 17, 32, 44)]):
        if k: g += plank(30, y - 19, 48, 3, 4)
        g += rect(30, y - 19, 48, 4, "#000", 0, 'opacity=".25"') if k else ""
        g += rnd_boxes(x0, y, wd, 12, 16.5, seed, 3.6, 4.6)
    g += '</g>'
    b += g + path("M48,16 L60,16 L58,22 L50,22 Z", GOLD()) + plank(22, 90, 64, 4, 5, "#8A5530")
    return b
add("12 Estantería en arco", lambda: arch() + vignette())

# 13 Rincón acogedor (arreglado): sillón detallado, lámpara de pie con su luz, repisa a la izquierda y sin luz debajo
def cozy():
    b = wall("#6A4428", "#3A2414", "#1A0F08", .3) + rect(0, 86, 108, 22, lin([(0, "#5A3420"), (1, "#24140A")]))
    b += rect(0, 86, 108, 1.2, "#7A4A26") + ell(54, 96, 40, 6, "#8A2E2E", 'opacity=".55"')
    b += plank(10, 40, 44, 3, 5) + rnd_boxes(13, 40, 36, 12, 16, 18, 3.6, 4.4)
    b += armchair(42, 86, 1.05, "#B8503A")
    # lámpara de pie
    lx = 80
    b += poly([(lx - 8, 34), (lx + 8, 34), (lx + 22, 88), (lx - 22, 88)], lin([(0, "#FFE9A8", .25), (1, "#FFE9A8", 0)])) + glow(lx, 34, 20, "#FFE9A8", .5)
    b += ell(lx, 86, 6, 1.6, lin([(0, "#E0B060"), (1, "#8A5A20")])) + rect(lx - .8, 34, 1.6, 52, lin([(0, "#F2D08A"), (1, "#9A6A2A")], 0, 0, 1, 0))
    b += poly([(lx - 5, 22), (lx + 5, 22), (lx + 9, 34), (lx - 9, 34)], lin([(0, "#FFF4D6"), (.5, "#F3E0B8"), (1, "#C9B080")], 0, 0, 1, 0)) + ell(lx, 34, 9, 1.4, "#FFF4D6")
    b += rect(66, 74, 8, 12, lin([(0, "#8A5530"), (1, "#5A3420")]), 1) + mug(70, 74, .32)
    return b
add("13 Rincón acogedor", lambda: cozy() + vignette())

# 14 Café y juegos (arreglado): pila de cajas con volumen y taza con detalle; sin luz bajo la balda
def coffee():
    b = wall("#5A3A22", "#2E1D12", "#160D07") + glow(66, 40, 26, "#FFE9A8", .18)
    b += plank(10, 82, 88, 5, 8, "#9A6034")
    y = 82
    for i, c in enumerate(["#2FB6A6", "#E0567A", "#FFC15E", "#5B8DEF"]):
        x = 18 + (1.5 if i % 2 else 0); h = 8.5; w = 36
        b += poly([(x + w, y - h), (x + w + 2.5, y - h - 1.9), (x + w + 2.5, y - 1.9), (x + w, y)], dark(c, .5))
        b += poly([(x, y - h), (x + 2.5, y - h - 1.9), (x + w + 2.5, y - h - 1.9), (x + w, y - h)], light(c, .35))
        b += rect(x, y - h, w, h, lin([(0, light(c, .2)), (1, dark(c, .3))]), .8) + rect(x, y - h, 4.5, h, dark(c, .55), .6) + rect(x + 8, y - h * .62, 16, 2, "#fff", .5, 'opacity=".6"')
        y -= h
    b += mug(74, 82, .95)
    return b
add("14 Café y juegos", lambda: coffee() + vignette())

# 16 Fichero de juegos (mejorado)
def drawers():
    b = wall("#3A4A3A", "#1C261C", "#0A100A") + shadow(54, 94, 32, 4)
    b += poly([(84, 22), (90, 18), (90, 86), (84, 90)], "#4A2C16") + poly([(22, 22), (28, 18), (90, 18), (84, 22)], "#B97A48")
    b += rect(22, 22, 62, 68, lin([(0, "#A86A3A"), (1, "#6A3A1E")], 0, 0, 1, 1), 2)
    for r_ in range(3):
        for c_ in range(3):
            x = 25 + c_ * 19.7; y = 25 + r_ * 21.3
            if (r_, c_) == (1, 1): continue
            b += rect(x, y, 17.7, 19.3, lin([(0, "#C08A58"), (1, "#8A5530")]), 1.2) + rect(x, y, 17.7, 19.3, "none", 1.2, 'stroke="#5A3420" stroke-width=".8"')
            b += rect(x + 4.5, y + 4, 8.7, 4.4, "#F3E6D3", .5) + rect(x + 4.5, y + 4, 8.7, 4.4, "none", .5, f'stroke="{GOLD()}" stroke-width=".9"') + rect(x + 6, y + 5.6, 5.7, .8, "#8A6A4A")
            b += path(f"M{x+5.5},{y+13.5} q3.35,3 6.7,0", "none", f'stroke="{GOLD()}" stroke-width="1.6" stroke-linecap="round"')
    # cajón abierto hacia delante, con cajas de pie dentro
    b += rect(44.7, 46.3, 17.7, 19.3, "#1A0F08")
    b += poly([(40, 66), (67, 66), (72, 82), (35, 82)], lin([(0, "#7A4A26"), (1, "#C08A58")]))
    cid = uid("d"); D.append(f'<clipPath id="{cid}"><rect x="36" y="40" width="36" height="27"/></clipPath>')
    b += f'<g clip-path="url(#{cid})">' + boxes(41.5, 67, [(4, 15, "#E8662A"), (4, 17, "#2FB6A6"), (4, 14, "#FFC15E"), (4, 16, "#E0567A"), (4, 15, "#5B8DEF")], .6) + '</g>'
    b += rect(35, 82, 37, 3, "#5A3420", .5) + rect(48, 76, 11, 3, GOLD(), 1)
    return b
add("16 Fichero de juegos", lambda: drawers() + vignette())

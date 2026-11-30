from lib import *
def P(pts): return pts
def bookcase(P, W, H, Dp, n_shelves=2, wood="#7A4A26", trim=True, glass=False, lit=True, seed=0, plant=False, lamp=False):
    o = ""
    t = 2.2   # grosor del marco
    # sombra en el suelo
    cx, cy = P(W / 2, 0, Dp / 2)
    o += shadow(cx, cy + 3, W * .95, W * .32, .6)
    # lateral derecho (x=W)
    o += poly([P(W, 0, 0), P(W, 0, Dp), P(W, H, Dp), P(W, H, 0)], lin([(0, dark(wood, .25)), (1, dark(wood, .55))]))
    # frente (z=Dp): marco
    o += poly([P(0, 0, Dp), P(W, 0, Dp), P(W, H, Dp), P(0, H, Dp)], lin([(0, light(wood, .15)), (1, dark(wood, .2))], 0, 0, 1, 1))
    # hueco interior (recorte para que lo de dentro no se salga)
    cid = uid("c")
    hole = [P(t, t, Dp), P(W - t, t, Dp), P(W - t, H - t, Dp), P(t, H - t, Dp)]
    D.append(f'<clipPath id="{cid}">' + poly(hole, "#000") + '</clipPath>')
    inner = f'<g clip-path="url(#{cid})">'
    inner += poly(hole, lin([(0, "#3A2414"), (1, "#1A0F08")]))
    # pared del fondo vista a través (z=0), con luz cálida arriba
    inner += poly([P(t, t, 0), P(W - t, t, 0), P(W - t, H - t, 0), P(t, H - t, 0)], lin([(0, "#5A3A22"), (1, "#24160C")]))
    if lit: inner += poly([P(t, H - t, 0), P(W - t, H - t, 0), P(W - t, H - t - 10, Dp), P(t, H - t - 10, Dp)], "#FFD9A0", 'opacity=".10"')
    # lateral izquierdo interior (x=t), en sombra
    inner += poly([P(t, t, 0), P(t, t, Dp), P(t, H - t, Dp), P(t, H - t, 0)], "#000", 'opacity=".35"')
    levels = [t + (H - 2 * t) * k / (n_shelves) for k in range(n_shelves)]
    import random
    rnd = random.Random(seed)
    for k, y0 in enumerate(levels):
        y1 = levels[k + 1] if k + 1 < len(levels) else H - t
        # cajas apoyadas en esta balda, hacia el fondo
        x = t + .8; z = Dp - 2.2
        while x < W - t - 3:
            w = rnd.choice([3.6, 4.2, 4.8]); h = (y1 - y0) * rnd.uniform(.62, .86); c = rnd.choice(COLORS)
            if x + w > W - t - .5: break
            # tapa superior de la caja (se ve desde arriba)
            inner += poly([P(x, y0 + h, z), P(x + w, y0 + h, z), P(x + w, y0 + h, z - 4), P(x, y0 + h, z - 4)], light(c, .35))
            inner += poly([P(x, y0, z), P(x + w, y0, z), P(x + w, y0 + h, z), P(x, y0 + h, z)], lin([(0, light(c, .2)), (1, dark(c, .3))], 0, 0, 1, 0))
            inner += poly([P(x, y0 + h * .86, z), P(x + w, y0 + h * .86, z), P(x + w, y0 + h, z), P(x, y0 + h, z)], dark(c, .5))
            inner += poly([P(x + w * .25, y0 + h * .3, z), P(x + w * .75, y0 + h * .3, z), P(x + w * .75, y0 + h * .45, z), P(x + w * .25, y0 + h * .45, z)], "#fff", 'opacity=".55"')
            x += w + .6
            if rnd.random() < .12: x += 2.5
        # tabla de la balda (superficie y canto) y su luz LED
        if k > 0:
            inner += poly([P(t, y0, 0), P(W - t, y0, 0), P(W - t, y0, Dp), P(t, y0, Dp)], light(wood, .2))
            inner += poly([P(t, y0 - 1.6, Dp), P(W - t, y0 - 1.6, Dp), P(W - t, y0, Dp), P(t, y0, Dp)], wood)
            if lit: inner += poly([P(t, y0 - 1.6, Dp), P(W - t, y0 - 1.6, Dp), P(W - t, y0 - 2.4, Dp), P(t, y0 - 2.4, Dp)], "#FFF1C1", 'opacity=".9"')
        if lit:  # luz que cae sobre las cajas desde la tira de arriba
            inner += poly([P(t, y1, Dp), P(W - t, y1, Dp), P(W - t, y1 - 8, Dp), P(t, y1 - 8, Dp)], "#FFD9A0", 'opacity=".16"')
    if glass:
        inner += poly(hole, "#BFE6F2", 'opacity=".12"')
        inner += poly([P(t + 2, H - t, Dp), P(t + 7, H - t, Dp), P(t + 2, t + 8, Dp), P(t - 3, t + 8, Dp)], "#fff", 'opacity=".18"')
    inner += '</g>'
    o += inner
    # tapa de arriba
    o += poly([P(0, H, 0), P(W, H, 0), P(W, H, Dp), P(0, H, Dp)], lin([(0, light(wood, .35)), (1, light(wood, .1))]))
    if trim:
        g = GOLD()
        o += poly([P(0, H, Dp), P(W, H, Dp), P(W, H - 1, Dp), P(0, H - 1, Dp)], g)
        o += poly([P(0, 0, Dp), P(W, 0, Dp), P(W, 1.2, Dp), P(0, 1.2, Dp)], g)
        o += poly([P(W, H, 0), P(W, H, Dp), P(W, H - 1, Dp), P(W, H - 1, 0)], dark("#C98A2E", .1))
    if plant:
        px, py = P(W * .78, H, Dp * .45)
        o += rect(px - 2.5, py - 5, 5, 5, "#C96A3A", .8) + circ(px - 2, py - 7.5, 2.6, "#3FA45B") + circ(px + 1.6, py - 8.5, 2.8, "#4FBF6A") + circ(px, py - 11, 2.4, "#3FA45B")
    if lamp:
        px, py = P(W * .25, H, Dp * .4)
        o += rect(px - .5, py - 8, 1, 8, "#C9A15A") + poly([(px - 4, py - 8), (px + 4, py - 8), (px + 2.5, py - 13), (px - 2.5, py - 13)], "#FFE9A8")
        o += glow(px, py - 9, 10, "#FFE9A8", .45)
    return o

def obl(ox, oy, Dp, kx=.55, ky=.42):
    """Vista de frente con profundidad: el frente (z=Dp) de cara; el fondo, arriba a la derecha."""
    return lambda x, y, z: (ox + x + (Dp - z) * kx, oy - y - (Dp - z) * ky)
out = {}
W, H, Dp = 44, 52, 14
P1 = obl(26, 84, Dp)
out["16a"] = svg(wall() + bookcase(P1, W, H, Dp, 2, seed=3) + vignette())
P2 = obl(26, 86, Dp)
out["16b"] = svg(wall("#3D2A4A", "#1E1428", "#0D0912") + bookcase(P2, W, 56, Dp, 3, wood="#5A3420", glass=True, seed=5) + vignette())
P3 = obl(26, 86, Dp)
out["16c"] = svg(wall("#6A4428", "#33200F", "#160D07", .25) + bookcase(P3, W, 50, Dp, 2, wood="#8A5530", plant=True, seed=8) + vignette())
P4 = obl(26, 86, Dp)
out["16d"] = svg(rect(0, 0, 108, 108, rad([(0, "#2E5A4A"), (.6, "#173029"), (1, "#0A1612")], .5, .35, .85)) + bookcase(P4, W, 50, Dp, 2, wood="#7A4A26", lamp=True, seed=11) + vignette())
for k, v in out.items(): open(f"{k}.svg", "w").write(v)
print(list(out))

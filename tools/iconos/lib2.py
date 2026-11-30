# Piezas con más detalle (segunda versión): cajas con frente, lateral y tapa; baldas con canto y superficie;
# planta, lámpara, gato, taza y sillón dibujados con detalle. Mismo sistema de degradados que lib.py.
from lib import *
import math, random
KX, KY = .55, .42   # dirección del fondo: arriba a la derecha

def box(x, yb, w, h, c, d=3.5, label=True, band=True, art=None):
    """Caja de juego de pie, de frente con su lateral derecho y su tapa (volumen de verdad)."""
    dx, dy = d * KX, -d * KY
    o = poly([(x + w, yb - h), (x + w + dx, yb - h + dy), (x + w + dx, yb + dy), (x + w, yb)], lin([(0, dark(c, .45)), (1, dark(c, .6))]))   # lateral
    o += poly([(x, yb - h), (x + dx, yb - h + dy), (x + w + dx, yb - h + dy), (x + w, yb - h)], light(c, .35))   # tapa
    o += rect(x, yb - h, w, h, lin([(0, light(c, .22)), (.4, c), (1, dark(c, .3))], 0, 0, 1, 0), .6)   # frente
    if band: o += rect(x, yb - h, w, max(1.2, h * .12), dark(c, .55), .5)
    if label: o += rect(x + w * .2, yb - h * .6, w * .6, max(1, h * .1), "#FFFFFF", .4, 'opacity=".6"') + rect(x + w * .3, yb - h * .45, w * .4, max(.6, h * .05), "#FFFFFF", .3, 'opacity=".35"')
    o += rect(x + .4, yb - h + h * .14, .7, h * .82, "#FFFFFF", 0, 'opacity=".28"')
    return o

def boxes(x, yb, specs, gap=.9):
    """specs: (ancho, alto, color[, inclinación]). Las de detrás primero."""
    o = ""
    for s in specs:
        w, h, c = s[:3]
        o += box(x, yb, w, h, c); x += w + gap
    return o

def rnd_boxes(x, yb, width, hmin, hmax, seed, wmin=3.8, wmax=5.0, gap=.8):
    r = random.Random(seed); out = []; used = 0
    while True:
        w = r.uniform(wmin, wmax)
        if used + w > width: break
        out.append((w, r.uniform(hmin, hmax), r.choice(COLORS))); used += w + gap
    return boxes(x, yb, out, gap)

def plank(x, y, w, t=4, d=6, c="#B9773E", led=False):
    """Balda con su superficie (hacia el fondo) y su canto con veta. Luz solo si hay de dónde venga (led=True)."""
    dx, dy = d * KX, -d * KY
    o = poly([(x, y), (x + dx, y + dy), (x + w + dx, y + dy), (x + w, y)], lin([(0, light(c, .25)), (1, light(c, .45))]))
    o += poly([(x + w, y), (x + w + dx, y + dy), (x + w + dx, y + dy + t), (x + w, y + t)], dark(c, .45))
    o += rect(x, y, w, t, lin([(0, light(c, .1)), (1, dark(c, .35))]), .5)
    for i in range(2): o += path(f"M{x+1.5},{y+1.2+i*1.5} q{w/4},{-.6+i*.4} {w/2},0 t{w/2-3},0", "none", f'stroke="{dark(c,.45)}" stroke-width=".3" opacity=".55"')
    o += rect(x, y, w, .6, light(c, .5), .3, 'opacity=".8"')
    if led:
        o += rect(x + 1, y + t, w - 2, 1.1, "#FFF1C1", .5) + rect(x - 3, y + t + .6, w + 6, 12, lin([(0, "#FFD27A", .3), (1, "#FFD27A", 0)]))
    return o

def plant(x, yb, s=1.0, pot="#C96A3A"):
    """Maceta con borde y tierra, y hojas con dos tonos y nervio central."""
    o = ell(x, yb, 4.6 * s, .9 * s, "#000", 'opacity=".28"')
    o += poly([(x - 5 * s, yb - 8 * s), (x + 5 * s, yb - 8 * s), (x + 3.8 * s, yb), (x - 3.8 * s, yb)], lin([(0, light(pot, .15)), (1, dark(pot, .3))], 0, 0, 1, 0))
    o += rect(x - 5.6 * s, yb - 9.6 * s, 11.2 * s, 2.4 * s, lin([(0, light(pot, .3)), (1, dark(pot, .15))]), .8)
    o += ell(x, yb - 9.4 * s, 4.6 * s, .9 * s, "#3A2414")
    leaves = [(-38, 11, "#2F8A48"), (-12, 13, "#3FA45B"), (14, 12.5, "#36985A"), (40, 10, "#2F8A48"), (-62, 8, "#287A3E"), (64, 8.5, "#287A3E"), (0, 9, "#4FBF6A")]
    for a, L, c in leaves:
        L *= s; bx, by = x, yb - 9.5 * s
        tx = bx + L * math.sin(math.radians(a)); ty = by - L * math.cos(math.radians(a))
        nx, ny = math.cos(math.radians(a)) * L * .28, math.sin(math.radians(a)) * L * .28
        mx, my = (bx + tx) / 2, (by + ty) / 2
        o += path(f"M{bx:.2f},{by:.2f} Q{mx+nx:.2f},{my+ny:.2f} {tx:.2f},{ty:.2f} Q{mx-nx:.2f},{my-ny:.2f} {bx:.2f},{by:.2f}Z", lin([(0, light(c, .2)), (1, dark(c, .15))], 0, 0, 1, 1))
        o += path(f"M{bx:.2f},{by:.2f} L{tx:.2f},{ty:.2f}", "none", f'stroke="{light(c,.45)}" stroke-width="{.35*s:.2f}" opacity=".8"')
    return o

def lamp(x, yb, s=1.0, shade="#F3E0B8"):
    """Lámpara de mesa: base, columna, pantalla con borde y forro, bombilla y cono de luz."""
    o = poly([(x - 9 * s, yb - 22 * s), (x + 9 * s, yb - 22 * s), (x + 24 * s, yb + 2 * s), (x - 24 * s, yb + 2 * s)], lin([(0, "#FFE9A8", .28), (1, "#FFE9A8", 0)]))
    o += glow(x, yb - 23 * s, 16 * s, "#FFE9A8", .45)
    o += ell(x, yb, 6 * s, 1.6 * s, lin([(0, "#E0B060"), (1, "#8A5A20")])) + rect(x - 1 * s, yb - 20 * s, 2 * s, 20 * s, lin([(0, "#F2D08A"), (1, "#9A6A2A")], 0, 0, 1, 0), .5)
    o += ell(x, yb - 9 * s, 2.4 * s, 1.6 * s, lin([(0, "#F2D08A"), (1, "#9A6A2A")]))
    o += circ(x, yb - 21 * s, 2.4 * s, "#FFF8E0")
    o += poly([(x - 6 * s, yb - 32 * s), (x + 6 * s, yb - 32 * s), (x + 10 * s, yb - 21 * s), (x - 10 * s, yb - 21 * s)], lin([(0, light(shade, .3)), (.5, shade), (1, dark(shade, .2))], 0, 0, 1, 0))
    o += ell(x, yb - 21 * s, 10 * s, 1.6 * s, "#FFF4D6") + rect(x - 6 * s, yb - 32.5 * s, 12 * s, 1.2 * s, dark(shade, .25), .5)
    o += path(f"M{x-7*s},{yb-28*s} L{x+7*s},{yb-28*s}", "none", f'stroke="{dark(shade,.15)}" stroke-width="{.5*s}" opacity=".6"')
    return o

def mug(x, yb, s=1.0, c="#F3E6D3"):
    """Taza con asa, café con espuma, platito, brillos y vapor."""
    o = ell(x, yb + .5 * s, 13 * s, 2.6 * s, lin([(0, "#FFFFFF"), (1, "#C9BBA4")])) + ell(x, yb - .2 * s, 9 * s, 1.6 * s, "#D9CBB4")
    o += path(f"M{x+8*s},{yb-15*s} c{7*s},0 {7*s},{10*s} 0,{10*s}", "none", f'stroke="{dark(c,.12)}" stroke-width="{2.6*s}" stroke-linecap="round"')
    o += path(f"M{x-9*s},{yb-19*s} L{x+9*s},{yb-19*s} L{x+8*s},{yb-2*s} Q{x},{yb+1*s} {x-8*s},{yb-2*s} Z", lin([(0, light(c, .4)), (.35, c), (1, dark(c, .25))], 0, 0, 1, 0))
    o += ell(x, yb - 19 * s, 9 * s, 2 * s, dark(c, .1)) + ell(x, yb - 18.8 * s, 7.8 * s, 1.5 * s, "#5A3018") + ell(x - 1 * s, yb - 19 * s, 4.6 * s, .8 * s, "#B9814E")
    o += rect(x - 7 * s, yb - 16 * s, 1.4 * s, 11 * s, "#FFFFFF", .7, 'opacity=".5"')
    for i, dx in enumerate((-4, 0, 4)):
        o += path(f"M{x+dx*s},{yb-23*s} q{-2.5*s},{-3*s} 0,{-6*s} q{2.5*s},{-3*s} 0,{-6*s}", "none", f'stroke="#FFFFFF" stroke-width="{1.2*s}" stroke-linecap="round" opacity="{.5-i*.08}"')
    return o

def armchair(x, yb, s=1.0, c="#B8503A"):
    """Sillón: respaldo capitoné, cojín, brazos enrollados con su voluta y patas torneadas que tocan el suelo."""
    o = ell(x, yb, 21 * s, 2 * s, "#000", 'opacity=".35"')
    for lx in (-16, 14):   # patas
        o += poly([(x + lx * s, yb - 5 * s), (x + (lx + 2.4) * s, yb - 5 * s), (x + (lx + 1.8) * s, yb), (x + (lx + .6) * s, yb)], lin([(0, "#6A3A1E"), (1, "#3A2010")]))
    o += rect(x - 15 * s, yb - 31 * s, 30 * s, 21 * s, lin([(0, light(c, .18)), (1, dark(c, .18))]), 7 * s)
    for i in (-7, 0, 7):
        for j in (-25, -18): o += circ(x + i * s, yb + j * s, .9 * s, dark(c, .4))
    for i in (-3.5, 3.5): o += path(f"M{x+i*s},{yb-27*s} v{8*s}", "none", f'stroke="{dark(c,.3)}" stroke-width="{.4*s}" opacity=".6"')
    o += rect(x - 15 * s, yb - 14 * s, 30 * s, 8 * s, lin([(0, light(c, .28)), (1, dark(c, .12))]), 3.5 * s)
    o += path(f"M{x-13*s},{yb-13*s} h{26*s}", "none", f'stroke="{light(c,.4)}" stroke-width="{.6*s}" opacity=".7"')
    for sx in (-1, 1):
        ax = x + sx * 16 * s
        o += rect(ax - 4 * s, yb - 20 * s, 8 * s, 15 * s, lin([(0, light(c, .15)), (1, dark(c, .3))], 0, 0, 1, 0), 2.5 * s)
        o += ell(ax, yb - 20 * s, 5.2 * s, 3.4 * s, lin([(0, light(c, .35)), (1, dark(c, .05))]))
        o += circ(ax, yb - 20 * s, 1.8 * s, dark(c, .25)) + circ(ax, yb - 20 * s, .9 * s, dark(c, .45))
    o += rect(x - 20 * s, yb - 6.5 * s, 40 * s, 2.2 * s, dark(c, .4), 1 * s)
    return o

def cup(x, yb, s=1.0, c="#F3E6D3"):
    """Taza redondeada sobre su plato (el plato justo debajo), con café y espuma, brillo y vapor."""
    o = ell(x, yb, 13 * s, 2.4 * s, lin([(0, "#FFFFFF"), (1, "#C9BBA4")])) + ell(x, yb - .4 * s, 8 * s, 1.3 * s, "#D2C3AA")
    o += path(f"M{x+9.4*s},{yb-13*s} C{x+16*s},{yb-14*s} {x+16.5*s},{yb-5*s} {x+7.6*s},{yb-5.2*s}", "none", f'stroke="{dark(c,.12)}" stroke-width="{2.4*s}" stroke-linecap="round"')
    o += path(f"M{x+10.2*s},{yb-11.6*s} C{x+14*s},{yb-12*s} {x+14.2*s},{yb-6.8*s} {x+8.8*s},{yb-6.8*s}", "none", f'stroke="{light(c,.3)}" stroke-width="{.6*s}" stroke-linecap="round" opacity=".7"')
    o += path(f"M{x-10*s},{yb-15*s} C{x-10*s},{yb-4*s} {x-6*s},{yb-.6*s} {x},{yb-.6*s} C{x+6*s},{yb-.6*s} {x+10*s},{yb-4*s} {x+10*s},{yb-15*s} Z",
              lin([(0, light(c, .45)), (.4, c), (1, dark(c, .22))], 0, 0, 1, 0))
    o += ell(x, yb - 15 * s, 10 * s, 2.2 * s, dark(c, .08)) + ell(x, yb - 14.8 * s, 8.6 * s, 1.6 * s, "#5A3018") + ell(x - 1 * s, yb - 15 * s, 5 * s, .9 * s, "#C08A58")
    o += path(f"M{x-7.5*s},{yb-12*s} C{x-7.5*s},{yb-6*s} {x-5.5*s},{yb-3.5*s} {x-3*s},{yb-2.6*s}", "none", f'stroke="#fff" stroke-width="{1.2*s}" stroke-linecap="round" opacity=".55"')
    for i, dx in enumerate((-3.5, 0, 3.5)):
        o += path(f"M{x+dx*s},{yb-19*s} q{-2.2*s},{-3*s} 0,{-6*s} q{2.2*s},{-3*s} 0,{-6*s}", "none", f'stroke="#FFFFFF" stroke-width="{1.1*s}" stroke-linecap="round" opacity="{.5-i*.08}"')
    return o

def rug(cx, cy, rx, ry, c="#8A2E3A"):
    """Alfombra ovalada con ribete, dibujo y flecos."""
    o = ell(cx, cy, rx + 1.5, ry + .6, "#000", 'opacity=".25"')
    o += ''.join(path(f"M{cx-rx-1.2},{cy+k*.8} h-1.6", "none", f'stroke="#E8D8B8" stroke-width=".5"') + path(f"M{cx+rx+1.2},{cy+k*.8} h1.6", "none", f'stroke="#E8D8B8" stroke-width=".5"') for k in range(-3, 4))
    o += ell(cx, cy, rx, ry, c) + ell(cx, cy, rx - 2, ry - .9, "none", 'stroke="#E8C070" stroke-width=".8"') + ell(cx, cy, rx * .55, ry * .5, dark(c, .2))
    o += ell(cx, cy, rx * .55, ry * .5, "none", 'stroke="#E8C070" stroke-width=".6"') + ell(cx, cy, rx * .2, ry * .2, "#E8C070")
    return o

def cat2(x, yb, s=1.0, fur="#E8944A"):
    """Gato atigrado dormido en forma de pan: cuerpo con pelo y rayas, cabeza apoyada sobre las patas, cola rodeándolo."""
    d = dark(fur, .32); l = light(fur, .4); cream = "#FBE3C2"
    def P(px, py): return f"{x + (px - 30) * s:.2f},{yb - (26 - py) * s:.2f}"
    o = ell(x, yb + .2, 30 * s, 2 * s, "#000", 'opacity=".3"')
    body = f"M{P(10,26)} C{P(3,26)} {P(2,16)} {P(8,10)} C{P(15,3)} {P(30,0)} {P(42,2)} C{P(55,4)} {P(61,12)} {P(60,20)} C{P(59,25)} {P(55,26)} {P(50,26)} Z"
    o += path(body, lin([(0, l), (.45, fur), (1, d)]))
    for k, (a, b2) in enumerate([(30, 1.5), (37, 2.2), (44, 3.8), (50, 6.5)]):
        o += path(f"M{P(a, b2)} q{-2*s},{5*s} {-1*s},{10*s}", "none", f'stroke="{d}" stroke-width="{1.5*s}" stroke-linecap="round" opacity=".75"')
    o += path(f"M{P(56,10)} q{-4*s},{3*s} {-4*s},{8*s}", "none", f'stroke="{d}" stroke-width="{1.4*s}" stroke-linecap="round" opacity=".6"')
    # cola delante del cuerpo, de derecha a izquierda, con la punta oscura
    o += path(f"M{P(56,24)} C{P(62,28)} {P(44,29)} {P(30,27.5)}", "none", f'stroke="{fur}" stroke-width="{4.6*s}" stroke-linecap="round"')
    o += path(f"M{P(36,28)} L{P(30,27.5)}", "none", f'stroke="{d}" stroke-width="{4.6*s}" stroke-linecap="round"')
    o += path(f"M{P(52,26.4)} C{P(46,27.6)} {P(42,27.6)} {P(38,27.6)}", "none", f'stroke="{l}" stroke-width="{1*s}" stroke-linecap="round" opacity=".6"')
    # patas delanteras
    o += ell(x + (11 - 30) * s, yb - .6 * s, 4.2 * s, 2 * s, cream) + ell(x + (19 - 30) * s, yb - .6 * s, 4.2 * s, 2 * s, cream)
    # cabeza
    hx, hy = 15, 13
    for sx, (e1, e2, e3) in ((-1, ((5, 7), (5.5, -3), (12, 3))), (1, ((18, 3), (25, -3), (25.5, 7)))):
        o += path(f"M{P(*e1)} L{P(*e2)} L{P(*e3)} Z", fur)
        ix = (e1[0] + e2[0] + e3[0]) / 3; iy = (e1[1] + e2[1] + e3[1]) / 3
        o += path(f"M{P(e1[0]*.6+ix*.4, e1[1]*.6+iy*.4)} L{P(e2[0]*.7+ix*.3, e2[1]*.7+iy*.3+1)} L{P(e3[0]*.6+ix*.4, e3[1]*.6+iy*.4)} Z", "#F2A8A8")
    head = f"M{P(3,15)} C{P(3,6)} {P(9,3)} {P(15,3)} C{P(21,3)} {P(27,6)} {P(27,14)} C{P(27,21)} {P(22,25)} {P(15,25)} C{P(8,25)} {P(3,21)} {P(3,15)} Z"
    o += path(head, lin([(0, l), (1, fur)]))
    o += path(f"M{P(12,5)} l{.5*s},{3*s} M{P(15,4.6)} l0,{3.4*s} M{P(18,5)} l{-.5*s},{3*s}", "none", f'stroke="{d}" stroke-width="{1.1*s}" stroke-linecap="round"')
    o += ell(x + (15 - 30) * s, yb - (26 - 19.5) * s, 6.5 * s, 4.4 * s, cream)
    for ex in (9.5, 20.5):
        o += path(f"M{P(ex-2.6,14)} q{2.6*s},{2.2*s} {5.2*s},0", "none", f'stroke="#3A1E0E" stroke-width="{.8*s}" stroke-linecap="round"')
        o += path(f"M{P(ex-1.6,15.4)} l{-.5*s},{.9*s} M{P(ex+1.6,15.4)} l{.5*s},{.9*s}", "none", f'stroke="#3A1E0E" stroke-width="{.45*s}" stroke-linecap="round"')
    o += path(f"M{P(13.8,17.4)} L{P(16.2,17.4)} L{P(15,18.8)} Z", "#E07C8C")
    o += path(f"M{P(15,18.8)} q{-1*s},{1.4*s} {-2.2*s},{.6*s} M{P(15,18.8)} q{1*s},{1.4*s} {2.2*s},{.6*s}", "none", f'stroke="#6A3A2A" stroke-width="{.45*s}" stroke-linecap="round"')
    for sx in (-1, 1):
        for k in (-1, 0, 1):
            o += path(f"M{P(15 + sx*5, 19 + k*.6)} l{sx*7*s},{k*1.4*s - .4*s}", "none", f'stroke="#FFFFFF" stroke-width="{.3*s}" opacity=".75"')
    o += circ(x + (8 - 30) * s, yb - (26 - 18) * s, 1.6 * s, "#F2A8A8", 'opacity=".35"') + circ(x + (22 - 30) * s, yb - (26 - 18) * s, 1.6 * s, "#F2A8A8", 'opacity=".35"')
    return o
def cat(x, yb, s=1.0, fur="#E9964A"):
    """Gato dormido hecho una bola: pelo con degradado y rayas, orejas con su interior, ojos cerrados, nariz, bigotes y cola."""
    d = dark(fur, .3); l = light(fur, .35)
    o = shadow(x, yb + .3, 16 * s, 1.8 * s, .45)
    o += path(f"M{x+12*s},{yb-2*s} q{9*s},{1*s} {7*s},{-8*s} q{-1*s},{-4*s} {-4*s},{-3*s}", "none", f'stroke="{fur}" stroke-width="{3.4*s}" stroke-linecap="round"')
    o += path(f"M{x+15*s},{yb-11*s} q{-1*s},{-4*s} {-4*s},{-3*s}", "none", f'stroke="{d}" stroke-width="{1.2*s}" stroke-linecap="round" opacity=".6"')
    o += ell(x + 2 * s, yb - 6 * s, 14 * s, 7 * s, lin([(0, l), (.5, fur), (1, d)]))
    for i in range(4): o += path(f"M{x-3*s+i*5*s},{yb-12.5*s} q{1.5*s},{3*s} {.5*s},{6*s}", "none", f'stroke="{d}" stroke-width="{1.1*s}" stroke-linecap="round" opacity=".7"')
    hx, hy = x - 10 * s, yb - 8 * s
    for sx in (-1, 1):
        o += poly([(hx + sx * 2 * s, hy - 4 * s), (hx + sx * 5.2 * s, hy - 10.5 * s), (hx + sx * 6.6 * s, hy - 2.5 * s)], fur)
        o += poly([(hx + sx * 3 * s, hy - 4.2 * s), (hx + sx * 5 * s, hy - 8.2 * s), (hx + sx * 5.8 * s, hy - 3.4 * s)], "#F2A8A0")
    o += ell(hx, hy, 7.2 * s, 6 * s, lin([(0, l), (1, fur)]))
    o += ell(hx, hy + 2.4 * s, 4.2 * s, 2.6 * s, light(fur, .6))
    for sx in (-1, 1):
        o += path(f"M{hx+sx*1.2*s},{hy-.8*s} q{sx*1.6*s},{1.4*s} {sx*3.2*s},0", "none", f'stroke="#3A1E0E" stroke-width="{.7*s}" stroke-linecap="round"')
        for k in (-1, 0, 1): o += path(f"M{hx+sx*2.8*s},{hy+2*s+k*.7*s} l{sx*5*s},{k*1.2*s}", "none", f'stroke="#FFFFFF" stroke-width="{.3*s}" opacity=".7"')
    o += poly([(hx - .8 * s, hy + 1.2 * s), (hx + .8 * s, hy + 1.2 * s), (hx, hy + 2.2 * s)], "#D9707A")
    o += ell(hx + 4 * s, yb - 1.4 * s, 3.4 * s, 1.6 * s, light(fur, .5))
    return o


def cat3(x, yb, s=1.0, fur="#E8944A"):
    """Gato dormido hecho un ovillo: cuerpo redondo, cabeza metida a un lado con las orejas asomando,
    la cola rodeándole por delante hasta la cara, una pata bajo la barbilla. Pelo con luz, rayas y bigotes."""
    d = dark(fur, .32); l = light(fur, .42); cream = "#FBE3C2"
    X = lambda u: x + u * s; Y = lambda v: yb - v * s
    o = ell(x, yb + .3, 25 * s, 2.2 * s, "#000", 'opacity=".32"')
    # cuerpo (ovillo)
    o += path(f"M{X(-20)},{Y(0)} C{X(-24)},{Y(10)} {X(-16)},{Y(25)} {X(2)},{Y(25)} C{X(20)},{Y(25)} {X(26)},{Y(12)} {X(22)},{Y(3)} C{X(20)},{Y(0)} {X(14)},{Y(0)} {X(10)},{Y(0)} Z",
              lin([(0, l), (.45, fur), (1, d)], 0, 0, .3, 1))
    for u, v in [(-6, 24), (0, 24.8), (6, 24.3), (12, 22.5), (17, 19)]:
        o += path(f"M{X(u)},{Y(v)} q{1.5*s},{4*s} {.8*s},{8*s}", "none", f'stroke="{d}" stroke-width="{1.5*s}" stroke-linecap="round" opacity=".7"')
    o += path(f"M{X(21)},{Y(12)} q{-4*s},{1*s} {-6*s},{5*s}", "none", f'stroke="{d}" stroke-width="{1.3*s}" stroke-linecap="round" opacity=".6"')
    # cola: sale de atrás a la derecha y le rodea por delante hasta la cara
    o += path(f"M{X(22)},{Y(4)} C{X(20)},{Y(-1.5)} {X(-2)},{Y(-1.8)} {X(-12)},{Y(1.8)}", "none", f'stroke="{fur}" stroke-width="{5.2*s}" stroke-linecap="round"')
    o += path(f"M{X(-7)},{Y(.6)} L{X(-12)},{Y(1.8)}", "none", f'stroke="{d}" stroke-width="{5.2*s}" stroke-linecap="round"')
    o += path(f"M{X(18)},{Y(1.4)} C{X(12)},{Y(-.4)} {X(4)},{Y(-.4)} {X(-2)},{Y(.2)}", "none", f'stroke="{l}" stroke-width="{1.2*s}" stroke-linecap="round" opacity=".55"')
    # cabeza metida a la izquierda, algo girada, con orejas
    hx, hy = -12, 9.5
    def ear(px, py, tx, ty, qx, qy):
        o_ = path(f"M{X(px)},{Y(py)} L{X(tx)},{Y(ty)} L{X(qx)},{Y(qy)} Z", fur)
        cx_, cy_ = (px + tx + qx) / 3, (py + ty + qy) / 3
        o_ += path(f"M{X(px*.55+cx_*.45)},{Y(py*.55+cy_*.45)} L{X(tx*.75+cx_*.25)},{Y(ty*.75+cy_*.25)} L{X(qx*.55+cx_*.45)},{Y(qy*.55+cy_*.45)} Z", "#F2A8A8")
        return o_
    o += ear(hx - 9, hy + 6, hx - 10.5, hy + 15.5, hx - 3, hy + 9.5) + ear(hx + 1.5, hy + 9.5, hx + 7.5, hy + 16, hx + 8.5, hy + 5.5)
    o += path(f"M{X(hx-10.5)},{Y(hy+1)} C{X(hx-10.5)},{Y(hy+10)} {X(hx-4)},{Y(hy+11)} {X(hx)},{Y(hy+11)} C{X(hx+6)},{Y(hy+11)} {X(hx+10)},{Y(hy+7)} {X(hx+9.5)},{Y(hy)} C{X(hx+9)},{Y(hy-6)} {X(hx+3)},{Y(hy-8)} {X(hx-1)},{Y(hy-8)} C{X(hx-7)},{Y(hy-8)} {X(hx-10.5)},{Y(hy-5)} {X(hx-10.5)},{Y(hy+1)} Z",
              lin([(0, l), (1, fur)]))
    o += path(f"M{X(hx-3)},{Y(hy+10)} l{.4*s},{3*s} M{X(hx)},{Y(hy+10.6)} l0,{3.2*s} M{X(hx+3)},{Y(hy+10)} l{-.4*s},{3*s}", "none", f'stroke="{d}" stroke-width="{1.1*s}" stroke-linecap="round"')
    o += ell(X(hx), Y(hy - 3.2), 6 * s, 4.2 * s, cream)
    for ex in (-4.4, 4.4):
        o += path(f"M{X(hx+ex-2.4)},{Y(hy+1.6)} q{2.4*s},{2*s} {4.8*s},0", "none", f'stroke="#3A1E0E" stroke-width="{.85*s}" stroke-linecap="round"')
        o += path(f"M{X(hx+ex-1.6)},{Y(hy+.2)} l{-.6*s},{1*s} M{X(hx+ex+1.6)},{Y(hy+.2)} l{.6*s},{1*s}", "none", f'stroke="#3A1E0E" stroke-width="{.45*s}" stroke-linecap="round"')
    o += path(f"M{X(hx-1.2)},{Y(hy-1.6)} L{X(hx+1.2)},{Y(hy-1.6)} L{X(hx)},{Y(hy-3)} Z", "#E07C8C")
    o += path(f"M{X(hx)},{Y(hy-3)} q{-1*s},{-1.4*s} {-2.2*s},{-.6*s} M{X(hx)},{Y(hy-3)} q{1*s},{-1.4*s} {2.2*s},{-.6*s}", "none", f'stroke="#6A3A2A" stroke-width="{.45*s}" stroke-linecap="round"')
    for sx in (-1, 1):
        for k in (-1, 0, 1):
            o += path(f"M{X(hx+sx*4.5)},{Y(hy-3.4+k*.6)} l{sx*7.5*s},{-k*1.3*s+.3*s}", "none", f'stroke="#FFFFFF" stroke-width="{.3*s}" opacity=".75"')
    o += circ(X(hx - 6.5), Y(hy - 2.4), 1.5 * s, "#F2A8A8", 'opacity=".35"') + circ(X(hx + 6.5), Y(hy - 2.4), 1.5 * s, "#F2A8A8", 'opacity=".35"')
    # pata delantera bajo la barbilla, sobre la cola
    o += ell(X(hx + 6), Y(1.6), 4.4 * s, 2 * s, cream) + path(f"M{X(hx+4.6)},{Y(.8)} v{-1.4*s} M{X(hx+7.2)},{Y(.8)} v{-1.4*s}", "none", f'stroke="#D9B890" stroke-width="{.4*s}"')
    return o

def cat4(x, yb, s=1.0, fur="#E8944A"):
    """Gato atigrado dormido, tumbado de frente-lado (como el de referencia): cuerpo en forma de pan con el muslo marcado,
    cabeza ancha con mofletes apoyada y algo ladeada, orejas separadas, ojos cerrados, almohadillas de los bigotes,
    una pata estirada con los dedos y la cola por delante."""
    d = dark(fur, .32); l = light(fur, .42); cream = "#FBE3C2"; pink = "#F2A8A8"
    def P(px, py): return f"{x + (px - 30) * s:.2f},{yb - (26 - py) * s:.2f}"
    def PX(px): return x + (px - 30) * s
    def PY(py): return yb - (26 - py) * s
    o = ell(x + 2 * s, yb + .2, 31 * s, 2 * s, "#000", 'opacity=".3"')
    # cuerpo
    body = f"M{P(12,26)} C{P(6,26)} {P(7,15)} {P(14,9)} C{P(21,3)} {P(33,1)} {P(44,3)} C{P(56,5)} {P(62,13)} {P(61,20)} C{P(60,25)} {P(56,26)} {P(50,26)} Z"
    o += path(body, lin([(0, l), (.45, fur), (1, d)]))
    # muslo de la pata de atrás
    o += path(f"M{P(44,25.6)} C{P(42,17)} {P(48,12)} {P(54,13)} C{P(60,14)} {P(61,22)} {P(58,25.6)} Z", lin([(0, light(fur, .2)), (1, dark(fur, .15))], 0, 0, 1, 1))
    o += path(f"M{P(45,24)} C{P(44,17)} {P(49,13.5)} {P(54,14)}", "none", f'stroke="{d}" stroke-width="{.7*s}" opacity=".6"')
    for a, b2 in [(30, 2.2), (36, 2.6), (41, 3.6)]:
        o += path(f"M{P(a, b2)} q{-1.8*s},{4.5*s} {-.8*s},{9*s}", "none", f'stroke="{d}" stroke-width="{1.5*s}" stroke-linecap="round" opacity=".72"')
    for a, b2 in [(51, 15), (55, 15.5)]:
        o += path(f"M{P(a, b2)} q{1.2*s},{3*s} {.2*s},{6*s}", "none", f'stroke="{d}" stroke-width="{1.3*s}" stroke-linecap="round" opacity=".6"')
    # cola apoyada sobre la balda, rodeando el cuerpo por delante, con la punta oscura
    o += path(f"M{P(58.5,22.6)} C{P(62.5,25.6)} {P(50,24.6)} {P(31,24.3)}", "none", f'stroke="{dark(fur,.06)}" stroke-width="{3.5*s}" stroke-linecap="round"')
    o += path(f"M{P(58.5,22.2)} C{P(62,25)} {P(50,24.1)} {P(31,23.8)}", "none", f'stroke="{light(fur,.08)}" stroke-width="{1.4*s}" stroke-linecap="round" opacity=".55"')
    o += path(f"M{P(36,24.35)} L{P(31,24.3)}", "none", f'stroke="{d}" stroke-width="{3.5*s}" stroke-linecap="round"')
    for k in (52, 45, 40): o += path(f"M{P(k,23)} l{-.5*s},{2.4*s}", "none", f'stroke="{d}" stroke-width="{1*s}" stroke-linecap="round" opacity=".6"')
    # pata estirada hacia delante, con los dedos
    o += path(f"M{P(4,26)} C{P(1,26)} {P(1,22.6)} {P(4,22.6)} L{P(16,22.4)} L{P(16,26)} Z", lin([(0, cream), (1, "#E8C9A0")]))
    o += path(f"M{P(3.2,26)} v{-1.6*s} M{P(5.2,26)} v{-1.8*s} M{P(7.2,26)} v{-1.6*s}", "none", f'stroke="#C9A07A" stroke-width="{.45*s}" stroke-linecap="round"')
    # cabeza (algo ladeada), apoyada sobre la otra pata
    hx, hy = PX(17), PY(15)
    head = f'<g transform="rotate(-7 {hx:.2f} {hy:.2f})">'
    def ear(b1, apex, b2):
        e = path(f"M{P(*b1)} L{P(*apex)} L{P(*b2)} Z", fur)
        cx_, cy_ = (b1[0] + apex[0] + b2[0]) / 3, (b1[1] + apex[1] + b2[1]) / 3
        e += path(f"M{P(b1[0]*.5+cx_*.5, b1[1]*.5+cy_*.5)} L{P(apex[0]*.72+cx_*.28, apex[1]*.72+cy_*.28+.6)} L{P(b2[0]*.5+cx_*.5, b2[1]*.5+cy_*.5)} Z", pink)
        e += path(f"M{P(cx_, cy_+1.4)} l{-.6*s},{-2.4*s} M{P(cx_+.8, cy_+1.4)} l{.2*s},{-2.6*s}", "none", f'stroke="#FFF4E6" stroke-width="{.35*s}" opacity=".8"')
        return e
    head += ear((5.5, 9.4), (3.2, -1.8), (12, 5)) + ear((22, 5), (30.6, -1.6), (28.6, 9.6))
    shape = f"M{P(3,16)} C{P(3,7.5)} {P(9.5,3.5)} {P(17,3.5)} C{P(24.5,3.5)} {P(31,7.5)} {P(31,16)} C{P(31,20)} {P(29,22)} {P(27,23)} C{P(24,25)} {P(10,25)} {P(7,23)} C{P(5,22)} {P(3,20)} {P(3,16)} Z"
    head += path(shape, lin([(0, l), (.7, fur), (1, dark(fur, .1))]))
    # rayas de la frente (la «M»)
    head += path(f"M{P(14.6,4.2)} l{.5*s},{3.6*s} M{P(17,3.8)} l0,{4*s} M{P(19.4,4.2)} l{-.5*s},{3.6*s} M{P(11.4,5.6)} l{1.4*s},{2.4*s} M{P(22.6,5.6)} l{-1.4*s},{2.4*s}", "none", f'stroke="{d}" stroke-width="{1.05*s}" stroke-linecap="round" opacity=".85"')
    head += path(f"M{P(4,13)} l{3*s},{.6*s} M{P(30,13)} l{-3*s},{.6*s}", "none", f'stroke="{d}" stroke-width="{.9*s}" stroke-linecap="round" opacity=".6"')
    # zona clara del hocico y la barbilla
    head += ell(PX(17), PY(20.2), 7.4 * s, 4.6 * s, cream)
    # ojos cerrados, inclinados hacia la nariz, con pestañas
    head += path(f"M{P(8.4,12.6)} Q{P(11,14.8)} {P(13.6,13.8)}", "none", f'stroke="#3A1E0E" stroke-width="{.9*s}" stroke-linecap="round"')
    head += path(f"M{P(20.4,13.8)} Q{P(23,14.8)} {P(25.6,12.6)}", "none", f'stroke="#3A1E0E" stroke-width="{.9*s}" stroke-linecap="round"')
    head += path(f"M{P(9.4,13.6)} l{-.8*s},{.9*s} M{P(24.6,13.6)} l{.8*s},{.9*s}", "none", f'stroke="#3A1E0E" stroke-width="{.5*s}" stroke-linecap="round"')
    # almohadillas de los bigotes, nariz y boca
    head += circ(PX(15.1), PY(19.6), 2.5 * s, "#FFF1DD") + circ(PX(18.9), PY(19.6), 2.5 * s, "#FFF1DD")
    head += ''.join(circ(PX(cx_), PY(cy_), .28 * s, "#C9A07A") for cx_, cy_ in [(14, 19.2), (15.2, 20.2), (16, 19), (18, 19), (18.8, 20.2), (20, 19.2)])
    head += path(f"M{P(15.6,17)} L{P(18.4,17)} Q{P(17,19)} {P(17,19)} Q{P(17,19)} {P(15.6,17)} Z", "#E07C8C")
    head += path(f"M{P(17,19)} v{.9*s} q{-1*s},{1.2*s} {-2*s},{.5*s} M{P(17,19.9)} q{1*s},{1.2*s} {2*s},{.5*s}", "none", f'stroke="#7A4A3A" stroke-width="{.45*s}" stroke-linecap="round"')
    for sx in (-1, 1):
        for k in (-1, 0, 1):
            head += path(f"M{P(17 + sx*3.6, 19.6 + k*.7)} q{sx*4*s},{(k*.8-.6)*s} {sx*8.5*s},{(k*1.6-.2)*s}", "none", f'stroke="#FFFFFF" stroke-width="{.32*s}" opacity=".8"')
    head += circ(PX(9), PY(17.6), 1.8 * s, pink, 'opacity=".3"') + circ(PX(25), PY(17.6), 1.8 * s, pink, 'opacity=".3"')
    head += '</g>'
    o += head
    # la otra pata bajo la barbilla
    o += path(f"M{P(18,26)} C{P(16,26)} {P(16,23.4)} {P(18.6,23.4)} L{P(25,23.4)} C{P(27,23.4)} {P(27,26)} {P(25,26)} Z", lin([(0, cream), (1, "#E8C9A0")]))
    o += path(f"M{P(19.2,26)} v{-1.4*s} M{P(21.2,26)} v{-1.6*s} M{P(23.2,26)} v{-1.4*s}", "none", f'stroke="#C9A07A" stroke-width="{.45*s}" stroke-linecap="round"')
    return o

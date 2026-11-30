# Piezas de dibujo para los iconos de Repisa (SVG 108x108, solo formas y degradados: se pueden pasar al icono de Android).
import colorsys
_n = [0]
def uid(p="g"):
    _n[0] += 1; return f"{p}{_n[0]}"
def hx(c):
    c = c.lstrip('#'); return tuple(int(c[i:i+2], 16) / 255 for i in (0, 2, 4))
def mix(c, t, k):
    a, b = hx(c), hx(t); return '#%02X%02X%02X' % tuple(round((x + (y - x) * k) * 255) for x, y in zip(a, b))
light = lambda c, k=.3: mix(c, "#FFFFFF", k)
dark = lambda c, k=.3: mix(c, "#000000", k)
D = []   # degradados del icono que se está dibujando
def lin(stops, x1=0, y1=0, x2=0, y2=1, user=None):
    i = uid(); u = f' gradientUnits="userSpaceOnUse"' if user else ''
    if user: x1, y1, x2, y2 = user
    s = ''.join(f'<stop offset="{o}" stop-color="{c}" stop-opacity="{a}"/>' for o, c, a in [(t + (1,) if len(t) == 2 else t) for t in stops])
    D.append(f'<linearGradient id="{i}"{u} x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}">{s}</linearGradient>'); return f"url(#{i})"
def rad(stops, cx=.5, cy=.5, r=.5, user=None):
    i = uid(); u = f' gradientUnits="userSpaceOnUse"' if user else ''
    if user: cx, cy, r = user
    s = ''.join(f'<stop offset="{o}" stop-color="{c}" stop-opacity="{a}"/>' for o, c, a in [(t + (1,) if len(t) == 2 else t) for t in stops])
    D.append(f'<radialGradient id="{i}"{u} cx="{cx}" cy="{cy}" r="{r}">{s}</radialGradient>'); return f"url(#{i})"
GOLD = lambda: lin([(0, "#FFF1C1"), (.45, "#FFC94D"), (1, "#B97A22")])
GOLDH = lambda: lin([(0, "#B97A22"), (.5, "#FFE9A8"), (1, "#B97A22")], 0, 0, 1, 0)
def rect(x, y, w, h, f, rx=0, extra=""): return f'<rect x="{x:.2f}" y="{y:.2f}" width="{w:.2f}" height="{h:.2f}" rx="{rx}" fill="{f}" {extra}/>'
def poly(pts, f, extra=""): return f'<path d="M' + ' L'.join(f'{x:.2f},{y:.2f}' for x, y in pts) + f' Z" fill="{f}" {extra}/>'
def circ(cx, cy, r, f, extra=""): return f'<circle cx="{cx:.2f}" cy="{cy:.2f}" r="{r:.2f}" fill="{f}" {extra}/>'
def ell(cx, cy, rx, ry, f, extra=""): return f'<ellipse cx="{cx:.2f}" cy="{cy:.2f}" rx="{rx:.2f}" ry="{ry:.2f}" fill="{f}" {extra}/>'
def path(d, f="none", extra=""): return f'<path d="{d}" fill="{f}" {extra}/>'
def shadow(cx, cy, rx, ry, a=.55): return ell(cx, cy, rx, ry, rad([(0, "#000", a), (1, "#000", 0)]))
def glow(cx, cy, r, c="#FFD9A0", a=.5): return circ(cx, cy, r, rad([(0, c, a), (1, c, 0)]))
def wall(top="#5A3A22", mid="#2E1D12", bot="#160D07", cy=.3):
    return rect(0, 0, 108, 108, rad([(0, top), (.55, mid), (1, bot)], .5, cy, .85))
def vignette(): return rect(0, 0, 108, 108, rad([(.6, "#000", 0), (1, "#000", .45)], .5, .5, .75))
def spine(x, yb, w, h, c, band=True):
    """Caja de juego vista de frente: cara plana (degradado suave de arriba abajo), canto claro a la izquierda y
    oscuro a la derecha, franja de la consola arriba de borde a borde y etiqueta centrada."""
    o = rect(x, yb - h, w, h, lin([(0, light(c, .1)), (1, dark(c, .2))]), .25)
    if band: o += rect(x, yb - h, w, max(1.1, h * .13), dark(c, .5), .25)
    o += rect(x, yb - h, max(.45, w * .1), h, light(c, .35)) + rect(x + w - max(.45, w * .1), yb - h, max(.45, w * .1), h, dark(c, .4))
    o += rect(x + w * .24, yb - h * .6, w * .52, max(.9, h * .12), "#FFFFFF", .2, 'opacity=".62"')
    o += rect(x + w * .3, yb - h * .43, w * .4, max(.5, h * .05), "#FFFFFF", .2, 'opacity=".35"')
    return o
def plank(x, y, w, t=7, c="#B9773E", led=True):
    """Balda: canto de madera con veta, superficie y tira de luz con su resplandor."""
    o = poly([(x + 2, y - 2.5), (x + w - 2, y - 2.5), (x + w, y), (x, y)], light(c, .35))
    o += rect(x, y, w, t, lin([(0, light(c, .15)), (1, dark(c, .35))]), 1.2)
    for i in range(3): o += path(f"M{x+2},{y+2+i*1.8} q{w/4},{-.8+i*.4} {w/2},0 t{w/2-4},0", "none", f'stroke="{dark(c,.45)}" stroke-width=".35" opacity=".6"')
    if led:
        o += rect(x + 1, y + t, w - 2, 1.4, "#FFF1C1", .7)
        o += rect(x - 4, y + t + 1, w + 8, 16, lin([(0, "#FFD27A", .35), (1, "#FFD27A", 0)]))
    return o
COLORS = ["#E8662A", "#2FB6A6", "#FFC15E", "#E0567A", "#5B8DEF", "#8E5BD6", "#3FA45B", "#F08A3C", "#D64545", "#4DB8E8"]
def spines_row(x, yb, items):
    """items: lista de (ancho, alto, color); los dibuja juntos desde x."""
    o = ""
    for w, h, c in items:
        o += spine(x, yb, w, h, c); x += w + 1.2
    return o
def R(x, y, s=1, c="#fff", w=3.4):
    return f'<path d="M{x},{y+21*s}V{y}h{6.5*s}a{5*s},{5*s} 0 0 1 0,{10*s}h-{6.5*s}M{x+5.5*s},{y+10*s}l{5*s},{11*s}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
def svg(body):
    s = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432"><defs>{"".join(D)}</defs>{body}</svg>'
    D.clear(); return s
# Isométrico: (x ancho, y alto, z fondo) -> punto en el icono
def iso(cx, cy, s=1.0):
    import math
    c30 = math.cos(math.radians(30))
    return lambda x, y, z: (cx + (x - z) * c30 * s, cy + (x + z) * .5 * s - y * s)

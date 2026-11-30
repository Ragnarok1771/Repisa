# Convierte un VectorDrawable de Android (con degradados aapt) a SVG, para ver el icono tal cual está en la app.
import re, sys, xml.etree.ElementTree as ET
A = '{http://schemas.android.com/apk/res/android}'
def col(c):
    if not c: return None, 1
    c = c.lstrip('#')
    if len(c) == 8: return '#' + c[2:], int(c[:2], 16) / 255
    return '#' + c[-6:], 1
gid = [0]
def convert(path):
    root = ET.parse(path).getroot()
    defs, body = [], []
    def grad(el):
        g = None
        for attr in el.findall('{http://schemas.android.com/aapt}attr'):
            g = attr.find('gradient')
        if g is None: return None
        gid[0] += 1; i = f"vd{gid[0]}"
        stops = ''.join(f'<stop offset="{it.get(A+"offset")}" stop-color="{col(it.get(A+"color"))[0]}" stop-opacity="{col(it.get(A+"color"))[1]:.3f}"/>' for it in g.findall('item'))
        if g.get(A+'type') == 'radial':
            defs.append(f'<radialGradient id="{i}" gradientUnits="userSpaceOnUse" cx="{g.get(A+"centerX")}" cy="{g.get(A+"centerY")}" r="{g.get(A+"gradientRadius")}">{stops}</radialGradient>')
        else:
            defs.append(f'<linearGradient id="{i}" gradientUnits="userSpaceOnUse" x1="{g.get(A+"startX")}" y1="{g.get(A+"startY")}" x2="{g.get(A+"endX")}" y2="{g.get(A+"endY")}">{stops}</linearGradient>')
        return f"url(#{i})"
    def walk(el):
        out = []
        for ch in el:
            tag = ch.tag
            if tag == 'group':
                t = f'translate({ch.get(A+"translateX","0")},{ch.get(A+"translateY","0")})'
                out.append(f'<g transform="{t}">' + ''.join(walk(ch)) + '</g>')
            elif tag == 'path':
                fill = grad(ch) or None
                fc, fo = col(ch.get(A+'fillColor'))
                sc, so = col(ch.get(A+'strokeColor'))
                attrs = f'd="{ch.get(A+"pathData")}"'
                attrs += f' fill="{fill}"' if fill else (f' fill="{fc}" fill-opacity="{fo:.3f}"' if fc else ' fill="none"')
                if sc: attrs += f' stroke="{sc}" stroke-opacity="{so:.3f}" stroke-width="{ch.get(A+"strokeWidth","1")}" stroke-linecap="{ch.get(A+"strokeLineCap","butt")}" stroke-linejoin="{ch.get(A+"strokeLineJoin","miter")}"'
                out.append(f'<path {attrs}/>')
        return out
    body = walk(root)
    return ''.join(defs), ''.join(body)
res = sys.argv[1]
d1, b1 = convert(res + '/drawable/ic_launcher_background.xml')
d2, b2 = convert(res + '/drawable/ic_launcher_foreground.xml')
open(sys.argv[2], 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432"><defs>{d1}{d2}</defs>{b1}{b2}</svg>')

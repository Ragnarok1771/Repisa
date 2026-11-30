import sys; sys.path.insert(0, '.')
from lib2 import *
tests = [
 ("p_cajas", lambda: wall() + plank(16, 70, 76, 4, 7) + rnd_boxes(20, 70, 66, 22, 32, 4)),
 ("p_planta", lambda: wall() + plank(16, 76, 76, 4, 7) + plant(54, 76, 2.4)),
 ("p_lampara", lambda: wall("#2E5A4A", "#173029", "#0A1612") + plank(16, 84, 76, 4, 7) + lamp(54, 84, 1.9)),
 ("p_gato", lambda: wall("#4A3A5A", "#241C2E", "#100C14") + plank(10, 72, 88, 4, 7) + cat(56, 72, 2.0)),
 ("p_taza", lambda: wall() + plank(16, 80, 76, 4, 7) + mug(54, 80, 2.0)),
 ("p_sillon", lambda: wall() + rect(0, 86, 108, 22, "#2A1A0E") + armchair(54, 86, 1.5)),
]
for k, f in tests: open(k + ".svg", "w").write(svg(f()))
cells = "".join(f'<img src="{k}.svg" style="width:300px;height:300px;border-radius:70px;margin:10px">' for k, _ in tests)
open("piezas.html", "w").write(f'<!doctype html><html><body style="margin:0;background:#2a2a2e;display:flex;flex-wrap:wrap;width:1000px">{cells}</body></html>')

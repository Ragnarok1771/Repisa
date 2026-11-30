import sys, importlib
sys.path.insert(0, '.')
mods = sys.argv[1].split(',')
start = int(sys.argv[2]) if len(sys.argv) > 2 else 1
icons = []
for m in mods: icons += importlib.import_module(m).ICONS
import os; os.makedirs("n", exist_ok=True)
for i, (name, s) in enumerate(icons, start):
    open(f"n/{i:02d}.svg", "w").write(s)
def page(a, b, fname):
    cells = "".join(f'''<div class="c"><div class="num">{i}</div><img class="b" src="n/{i:02d}.svg"><div class="r"><img class="s" src="n/{i:02d}.svg"><img class="t" src="n/{i:02d}.svg"></div><div class="n">{icons[i-start][0]}</div></div>''' for i in range(a, b + 1) if i - start < len(icons))
    open(fname, "w").write(f'''<!doctype html><html><head><meta charset="utf-8"><style>
body{{margin:0;background:#2a2a2e;font-family:sans-serif}}.g{{display:grid;grid-template-columns:repeat(5,290px);gap:16px;padding:22px}}
.c{{background:#1b1b1f;border-radius:16px;padding:14px;display:flex;flex-direction:column;align-items:center;position:relative}}
.num{{position:absolute;left:12px;top:8px;color:#FFD27A;font-weight:bold;font-size:24px}}
.b{{width:200px;height:200px;border-radius:46px;margin-top:20px}}.r{{display:flex;gap:14px;margin-top:12px;background:#0e0e10;padding:10px 16px;border-radius:12px}}
.s{{width:64px;height:64px;border-radius:15px}}.t{{width:48px;height:48px;border-radius:50%}}.n{{color:#eee;font-size:17px;margin-top:8px;text-align:center}}
</style></head><body><div class="g">{cells}</div></body></html>''')
n = len(icons)
for k in range(0, n, 10):
    page(start + k, start + min(k + 9, n - 1), f"nueva{(start + k - 1) // 10 + 1}.html")
print(n)

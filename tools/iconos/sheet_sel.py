import sys, importlib, os
sys.path.insert(0, '.')
mods = sys.argv[1].split(','); out = sys.argv[2]
icons = []
for m in mods: icons += importlib.import_module(m).ICONS
os.makedirs("s", exist_ok=True)
cells = ""
for i, (name, s) in enumerate(icons):
    fn = f"s/{out}_{i:02d}.svg"; open(fn, "w").write(s)
    cells += f'<div class="c"><img class="b" src="{fn}"><div class="r"><img class="s" src="{fn}"><img class="t" src="{fn}"></div><div class="n">{name}</div></div>'
open(out + ".html", "w").write(f'''<!doctype html><html><head><meta charset="utf-8"><style>
body{{margin:0;background:#2a2a2e;font-family:sans-serif}}.g{{display:grid;grid-template-columns:repeat(5,290px);gap:16px;padding:22px}}
.c{{background:#1b1b1f;border-radius:16px;padding:14px;display:flex;flex-direction:column;align-items:center}}
.b{{width:220px;height:220px;border-radius:50px}}.r{{display:flex;gap:14px;margin-top:12px;background:#0e0e10;padding:10px 16px;border-radius:12px}}
.s{{width:64px;height:64px;border-radius:15px}}.t{{width:48px;height:48px;border-radius:50%}}.n{{color:#eee;font-size:17px;margin-top:8px;text-align:center}}
</style></head><body><div class="g">{cells}</div></body></html>''')
print(len(icons))

import sys, glob
files = sys.argv[2:]; out = sys.argv[1]
cells = "".join(f'<div style="display:inline-block;margin:8px;text-align:center;color:#eee;font:16px sans-serif"><img src="{f}" style="width:380px;height:380px;border-radius:80px"><br>{f.split("/")[-1]}</div>' for f in files)
open(out + ".html", "w").write(f'<!doctype html><html><body style="margin:0;background:#2a2a2e;width:1600px">{cells}</body></html>')

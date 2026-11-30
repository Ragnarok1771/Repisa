import sys, os, numpy as np
from PIL import Image
src, dst = sys.argv[1], sys.argv[2]
os.makedirs(dst, exist_ok=True); tot = 0
for f in sorted(os.listdir(src)):
    if not f.endswith('.png'): continue
    a = np.array(Image.open(os.path.join(src, f)).convert('RGBA'))
    if a.shape[0] == 288:  # el dibujo ocupa el recuadro visible; el margen de 36 px repite el borde
        a = np.pad(a, ((72, 72), (72, 72), (0, 0)), mode='edge')
    a[..., 3] = 255
    out = os.path.join(dst, f.replace('.png', '.webp'))
    Image.fromarray(a).convert('RGB').save(out, 'WEBP', quality=92, method=6)
    tot += os.path.getsize(out)
print('total', tot)

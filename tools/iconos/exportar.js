// Pasa cada SVG de finales/ a PNG: el 00 (el actual) a la capa completa de 108 (432 px), los demás al
// recuadro visible de 72 (288 px); exportar.py luego los extiende hasta la capa entera.
const { chromium } = require('playwright'); const fs = require('fs');
(async () => {
  const b = await chromium.launch(); const p = await b.newPage({ viewport: { width: 600, height: 600 }, deviceScaleFactor: 1 });
  for (const f of fs.readdirSync('finales').filter(f => f.endsWith('.svg')).sort()) {
    const px = f === 'icono_00.svg' ? 432 : 288;
    fs.writeFileSync('finales/_tmp.html', `<html><body style="margin:0;background:transparent"><img src="${f}" style="width:${px}px;height:${px}px;display:block"></body></html>`);
    await p.goto('file://' + process.cwd() + '/finales/_tmp.html');
    await p.waitForTimeout(150);
    await p.screenshot({ path: 'finales/' + f.replace('.svg', '.png'), clip: { x: 0, y: 0, width: px, height: px }, omitBackground: true });
  }
  await b.close();
})();

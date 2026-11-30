# Propuestas de icono para Repisa: cada una es un SVG de 108x108 (formato de icono adaptable de Android).
GOLD = '<linearGradient id="gold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFE9A8"/><stop offset=".5" stop-color="#FFC94D"/><stop offset="1" stop-color="#C98A2E"/></linearGradient>'
WOOD = '<linearGradient id="wood" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#D9A066"/><stop offset="1" stop-color="#8A5328"/></linearGradient>'
WALL = '<radialGradient id="wall" cx=".5" cy=".3" r=".8"><stop offset="0" stop-color="#5A3A22"/><stop offset=".55" stop-color="#2E1D12"/><stop offset="1" stop-color="#170E08"/></radialGradient>'
GLOW = '<radialGradient id="glow" cx=".5" cy=".5" r=".5"><stop offset="0" stop-color="#FFD9A0" stop-opacity=".45"/><stop offset="1" stop-color="#FFD9A0" stop-opacity="0"/></radialGradient>'
DEFS = GOLD + WOOD + WALL + GLOW

def bg(c): return f'<rect width="108" height="108" fill="{c}"/>'
WALLBG = '<rect width="108" height="108" fill="url(#wall)"/><circle cx="54" cy="26" r="36" fill="url(#glow)"/>'
SHELF = lambda y=73, x=22, w=64: f'<rect x="{x}" y="{y}" width="{w}" height="8" rx="1.5" fill="url(#wood)"/><rect x="{x}" y="{y+8}" width="{w}" height="2" fill="#FFD27A" opacity=".85"/><rect x="{x}" y="{y+10}" width="{w}" height="10" fill="#FFD27A" opacity=".10"/>'
R_PATH = lambda x, y, s=1, c="#fff", w=3.4: f'<path d="M{x},{y+21*s}V{y}h{6.5*s}a{5*s},{5*s} 0 0 1 0,{10*s}h-{6.5*s}M{x+5.5*s},{y+10*s}l{5*s},{11*s}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
def box(x, y, w, h, c1, c2, top="#2B1A0C"):
    return (f'<linearGradient id="b{x}{y}" x1="0" y1="0" x2=".4" y2="1"><stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/></linearGradient>'
            f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="1.4" fill="url(#b{x}{y})"/><rect x="{x}" y="{y}" width="{w}" height="{h*0.13:.1f}" rx="1.2" fill="{top}"/>')

icons = []
def add(name, body): icons.append((name, body))

# 1 La actual (para comparar)
add("Actual (para comparar)", WALLBG + box(33,40,14,33,"#3FD8C6","#147A83","#0E3E45") + box(61,42,14,31,"#FF7A8A","#9B2C5C","#4A1230") + box(45,33,19,42,"#FFC15E","#E8662A") + R_PATH(50,46) + SHELF())
# 2 Vitrina con cristal: marco dorado, dos baldas con cajas
def spines(y, cols):
    out=""; x=26
    for (w,h,c) in cols:
        out += f'<rect x="{x}" y="{y-h}" width="{w}" height="{h}" rx="1" fill="{c}"/><rect x="{x}" y="{y-h+2}" width="{w}" height="1.6" fill="#fff" opacity=".35"/>'; x += w + 1.6
    return out
add("Vitrina de cristal", bg("#1B120C") + '<rect x="18" y="16" width="72" height="78" rx="6" fill="#2E1D12" stroke="url(#gold)" stroke-width="3"/>'
    + spines(52, [(7,26,"#E8662A"),(6,22,"#3FD8C6"),(8,28,"#FFC15E"),(6,20,"#9B59B6"),(7,25,"#E74C3C"),(6,23,"#2E8B57"),(7,27,"#5DADE2")])
    + '<rect x="22" y="52" width="64" height="4" fill="url(#wood)"/>'
    + spines(82, [(8,24,"#5DADE2"),(6,20,"#F4C430"),(7,26,"#E74C3C"),(8,22,"#3FD8C6"),(6,25,"#FF7A8A"),(7,21,"#FFC15E"),(6,24,"#9B59B6")])
    + '<rect x="22" y="82" width="64" height="4" fill="url(#wood)"/><path d="M24,20 L46,20 L26,88 L22,88 Z" fill="#fff" opacity=".07"/>')
# 3 R dorada de monograma sobre madera
add("Monograma R dorada", WALLBG + '<circle cx="54" cy="54" r="30" fill="none" stroke="url(#gold)" stroke-width="2.5"/>' + R_PATH(43,38,1.45,"url(#gold)",6.2))
# 4 Placa dorada con la R grabada (como las placas de las baldas)
add("Placa dorada", WALLBG + box(30,30,12,30,"#3FD8C6","#147A83","#0E3E45") + box(44,24,14,36,"#FFC15E","#E8662A") + box(60,32,12,28,"#FF7A8A","#9B2C5C","#4A1230")
    + '<rect x="22" y="60" width="64" height="6" rx="1.5" fill="url(#wood)"/>'
    + '<rect x="32" y="68" width="44" height="22" rx="4" fill="url(#gold)" stroke="#7A4A12" stroke-width="1.5"/>' + R_PATH(49,71,0.78,"#5A3410",3.2))
# 5 Mando sobre la balda
add("Mando en la balda", WALLBG + '<path d="M30,48 q-6,0 -7,8 l-3,14 q-1,6 5,7 q4,0 7,-5 l3,-4 h30 l3,4 q3,5 7,5 q6,-1 5,-7 l-3,-14 q-1,-8 -7,-8z" fill="url(#gold)"/>'
    + '<rect x="33" y="54" width="10" height="3" rx="1" fill="#2B1A0C"/><rect x="36.5" y="50.5" width="3" height="10" rx="1" fill="#2B1A0C"/>'
    + '<circle cx="70" cy="52" r="2.2" fill="#E74C3C"/><circle cx="75" cy="56" r="2.2" fill="#3FD8C6"/><circle cx="65" cy="56" r="2.2" fill="#5DADE2"/><circle cx="70" cy="60" r="2.2" fill="#2E8B57"/>' + SHELF(78))
# 6 Consola de doble pantalla con baldas dentro
add("Consola de dos pantallas", bg("#1E140D") + '<rect x="26" y="18" width="56" height="38" rx="5" fill="#3A3A40"/><rect x="30" y="22" width="48" height="30" rx="2" fill="#2E1D12"/>'
    + spines(38, [(4,12,"#E8662A"),(4,10,"#3FD8C6"),(5,13,"#FFC15E"),(4,11,"#FF7A8A"),(4,12,"#5DADE2"),(5,10,"#9B59B6"),(4,13,"#F4C430")]).replace('x="26"','x="31"')
    + '<rect x="30" y="38" width="48" height="2.5" fill="url(#wood)"/>' + spines(50, [(4,9,"#5DADE2"),(5,11,"#E74C3C"),(4,10,"#FFC15E"),(4,9,"#2E8B57")]).replace('x="26"','x="31"')
    + '<rect x="30" y="50" width="48" height="2" fill="url(#wood)"/>'
    + '<rect x="26" y="58" width="56" height="34" rx="5" fill="#3A3A40"/><rect x="34" y="62" width="40" height="26" rx="2" fill="#16100C"/>' + R_PATH(49,66,0.9,"url(#gold)",3))
# 7 Neón
add("Letrero de neón", bg("#120A14") + '<rect x="20" y="24" width="68" height="60" rx="10" fill="none" stroke="#FF4FD8" stroke-width="2.5" opacity=".9"/>'
    + '<g filter="url(#blur)">' + R_PATH(43,36,1.6,"#3FF0FF",7) + '</g>' + R_PATH(43,36,1.6,"#CFFFFF",3.2) + '<rect x="30" y="76" width="48" height="2.5" rx="1.2" fill="#FF4FD8"/>')
# 8 Pixel art
def px(cells, size=4, ox=22, oy=24):
    pal={"g":"#FFC94D","o":"#E8662A","c":"#3FD8C6","p":"#FF7A8A","w":"#8A5328","l":"#D9A066","y":"#FFE9A8"}
    out=""
    for r,row in enumerate(cells):
        for c,ch in enumerate(row):
            if ch in pal: out+=f'<rect x="{ox+c*size}" y="{oy+r*size}" width="{size}" height="{size}" fill="{pal[ch]}"/>'
    return out
add("Retro de píxeles", bg("#1A1020") + px([
 "................",
 "......gggg......",
 "..cc..gyyg..pp..",
 "..cc..gyyg..pp..",
 "..cc..gggg..pp..",
 "..cc..gggg..pp..",
 "..cc..gggg..pp..",
 "..cc..gggg..pp..",
 "..cc..gggg..pp..",
 "..cc..gggg..pp..",
 "llllllllllllllll",
 "wwwwwwwwwwwwwwww",
 "................",
 "....o.o.o.o.o...",
]))
# 9 Minimal: tres lomos dorados
add("Minimal: tres lomos", bg("#14100D") + '<rect x="34" y="34" width="10" height="38" rx="2" fill="url(#gold)"/><rect x="48" y="26" width="12" height="46" rx="2" fill="url(#gold)"/><rect x="64" y="38" width="10" height="34" rx="2" fill="url(#gold)"/><rect x="28" y="75" width="52" height="4" rx="2" fill="url(#gold)"/>')
# 10 Minimal claro
add("Minimal claro", bg("#F3E6D3") + '<rect x="34" y="34" width="10" height="38" rx="2" fill="#E8662A"/><rect x="48" y="26" width="12" height="46" rx="2" fill="#2E1D12"/><rect x="64" y="38" width="10" height="34" rx="2" fill="#3FA89A"/><rect x="28" y="75" width="52" height="4" rx="2" fill="#8A5328"/>')
# 11 Balda flotante con luz LED
add("Balda con luz", bg("#100B08") + '<radialGradient id="led" cx=".5" cy=".5" r=".5"><stop offset="0" stop-color="#FFD27A" stop-opacity=".5"/><stop offset=".6" stop-color="#FFD27A" stop-opacity=".15"/><stop offset="1" stop-color="#FFD27A" stop-opacity="0"/></radialGradient><ellipse cx="54" cy="84" rx="42" ry="16" fill="url(#led)"/>' + box(46,38,16,34,"#FFC15E","#E8662A") + R_PATH(50.5,47,0.8,"#fff",2.8)
    + '<rect x="20" y="72" width="68" height="7" rx="2" fill="url(#wood)"/><rect x="22" y="79" width="64" height="2.2" rx="1" fill="#FFF0C2"/>')
# 12 Trofeo
add("Trofeo de la colección", WALLBG + '<path d="M38,30h32v10a16,16 0 0 1 -32,0z" fill="url(#gold)"/><path d="M38,33h-7a6,6 0 0 0 7,10" fill="none" stroke="url(#gold)" stroke-width="3"/><path d="M70,33h7a6,6 0 0 1 -7,10" fill="none" stroke="url(#gold)" stroke-width="3"/>'
    + '<rect x="51" y="55" width="6" height="8" fill="url(#gold)"/><rect x="42" y="63" width="24" height="6" rx="1.5" fill="url(#gold)"/>' + R_PATH(50,32,0.75,"#7A4A12",3) + SHELF(70))
# 13 Disco con R
add("Disco", bg("#1C1430") + '<circle cx="54" cy="54" r="32" fill="#D8DCE6"/><circle cx="54" cy="54" r="32" fill="none" stroke="#fff" stroke-width="1"/>'
    + '<path d="M54,22 A32,32 0 0 1 86,54 L54,54Z" fill="#FFC94D" opacity=".55"/><path d="M22,54 A32,32 0 0 1 54,22 L54,54Z" fill="#3FD8C6" opacity=".35"/>'
    + '<circle cx="54" cy="54" r="10" fill="#1C1430"/><circle cx="54" cy="54" r="4" fill="#D8DCE6"/>')
# 14 Cartucho
add("Cartucho", bg("#2B1A0C") + '<path d="M30,26h48v50l-4,6h-40l-4,-6z" fill="#5A5A66"/><rect x="34" y="30" width="40" height="30" rx="2" fill="url(#gold)"/>' + R_PATH(48,34,1.05,"#2B1A0C",3.6)
    + ''.join(f'<rect x="{38+i*5}" y="72" width="3" height="8" fill="#C9A15A"/>' for i in range(7)))
# 15 Caja abierta mostrando el disco
add("Caja abierta", WALLBG + '<rect x="22" y="30" width="30" height="46" rx="2" fill="#2E8B57"/><rect x="24" y="33" width="26" height="40" rx="1" fill="#E8F5EC"/>'
    + '<rect x="54" y="30" width="32" height="46" rx="2" fill="#2B2B33"/><circle cx="70" cy="53" r="14" fill="#D8DCE6"/><circle cx="70" cy="53" r="14" fill="url(#gold)" opacity=".45"/><circle cx="70" cy="53" r="3.5" fill="#2B2B33"/>'
    + R_PATH(32,41,1.0,"#2E8B57",3.2))
# 16 Estantería isométrica
add("Estantería en 3D", bg("#1A120C") + '<path d="M24,36 L54,22 L84,36 L84,80 L54,94 L24,80Z" fill="#3A2616"/><path d="M24,36 L54,50 L84,36 L54,22Z" fill="#5A3A22"/>'
    + '<path d="M54,50 L84,36 L84,80 L54,94Z" fill="#2B1C10"/><path d="M24,58 L54,72 L84,58" fill="none" stroke="url(#gold)" stroke-width="2"/>'
    + ''.join(f'<path d="M{28+i*6},{40+i*2.8} l0,14 l4,1.9 l0,-14z" fill="{c}"/>' for i,c in enumerate(["#E8662A","#3FD8C6","#FFC15E","#FF7A8A"]))
    + ''.join(f'<path d="M{28+i*6},{62+i*2.8} l0,13 l4,1.9 l0,-13z" fill="{c}"/>' for i,c in enumerate(["#5DADE2","#F4C430","#9B59B6","#E74C3C"])))
# 17 Sello vintage
add("Sello antiguo", bg("#F1E3C8") + '<circle cx="54" cy="54" r="34" fill="none" stroke="#7A3B1A" stroke-width="3"/><circle cx="54" cy="54" r="28" fill="none" stroke="#7A3B1A" stroke-width="1.2" stroke-dasharray="2 2"/>'
    + R_PATH(45,40,1.25,"#7A3B1A",5) + '<rect x="34" y="72" width="40" height="3" fill="#7A3B1A"/>')
# 18 Foco sobre una caja
add("Foco sobre la caja", bg("#0C0806") + '<path d="M50,8 L58,8 L80,80 L28,80Z" fill="#FFE9A8" opacity=".16"/><rect x="47" y="4" width="14" height="8" rx="2" fill="#555"/>'
    + box(44,40,20,38,"#FFC15E","#E8662A") + R_PATH(49.5,50,0.95,"#fff",3) + '<ellipse cx="54" cy="82" rx="26" ry="4" fill="#FFE9A8" opacity=".25"/>')
# 19 Cajas apiladas en diagonal
add("Cajas apiladas", WALLBG + '<g transform="rotate(-12 54 60)">' + box(30,58,48,10,"#3FD8C6","#147A83") + box(33,46,44,11,"#FF7A8A","#9B2C5C") + box(36,34,40,11,"#FFC15E","#E8662A") + '</g>' + SHELF(76))
# 20 Pared de ladrillo con balda y luz
add("Ladrillo y balda", bg("#3B1F17") + ''.join(f'<rect x="{(-6 if r%2 else 0)+c*14}" y="{r*9}" width="13" height="8" fill="#5A2E22"/>' for r in range(12) for c in range(9))
    + box(32,40,12,32,"#3FD8C6","#147A83") + box(46,34,16,38,"#FFC15E","#E8662A") + box(64,44,12,28,"#FF7A8A","#9B2C5C") + R_PATH(50,44,0.8,"#fff",2.6) + SHELF(72,24,60))
# 21 Insignia redonda
add("Insignia redonda", bg("#2A1C14") + '<circle cx="54" cy="54" r="34" fill="#3A2616" stroke="url(#gold)" stroke-width="3"/>' + box(38,40,9,24,"#3FD8C6","#147A83") + box(49,34,11,30,"#FFC15E","#E8662A") + box(62,42,9,22,"#FF7A8A","#9B2C5C")
    + '<rect x="32" y="64" width="44" height="4" rx="1" fill="url(#wood)"/><path d="M30,74 q24,10 48,0" fill="none" stroke="url(#gold)" stroke-width="2"/>')
# 22 Joystick arcade
add("Palanca arcade", bg("#151021") + '<rect x="26" y="62" width="56" height="20" rx="4" fill="#3A2A5A"/><rect x="26" y="62" width="56" height="5" rx="2" fill="#5A4A8A"/>'
    + '<rect x="40" y="38" width="4" height="26" fill="#BBB"/><circle cx="42" cy="36" r="9" fill="#E74C3C"/><circle cx="39" cy="33" r="3" fill="#fff" opacity=".5"/>'
    + '<circle cx="62" cy="66" r="4" fill="#FFC94D"/><circle cx="72" cy="66" r="4" fill="#3FD8C6"/>')
# 23 Carátula con esquina doblada
add("Carátula", bg("#20160F") + '<path d="M32,22h36l10,10v54h-46z" fill="url(#gold)"/><path d="M68,22v10h10z" fill="#C98A2E"/><path d="M68,22l10,10h-10z" fill="#FFE9A8"/>'
    + R_PATH(45,40,1.2,"#2B1A0C",4.6) + '<rect x="38" y="74" width="30" height="3" rx="1.5" fill="#2B1A0C" opacity=".6"/>')
# 24 Mueble con puertas de cristal abiertas
add("Mueble abierto", bg("#1A120C") + '<rect x="32" y="20" width="44" height="70" rx="3" fill="#4A3020" stroke="#2B1A0C" stroke-width="2"/>'
    + '<path d="M32,20 L18,26 L18,84 L32,90Z" fill="#9FD8E8" opacity=".25" stroke="#FFD27A" stroke-width="1.5"/><path d="M76,20 L90,26 L90,84 L76,90Z" fill="#9FD8E8" opacity=".25" stroke="#FFD27A" stroke-width="1.5"/>'
    + spines(50, [(5,18,"#E8662A"),(4,15,"#3FD8C6"),(5,19,"#FFC15E"),(4,14,"#FF7A8A"),(5,17,"#5DADE2")]).replace('x="26"','x="38"') + '<rect x="34" y="50" width="40" height="3" fill="url(#wood)"/>'
    + spines(80, [(5,16,"#9B59B6"),(4,18,"#F4C430"),(5,15,"#E74C3C"),(4,17,"#2E8B57"),(5,16,"#3FD8C6")]).replace('x="26"','x="38"') + '<rect x="34" y="80" width="40" height="3" fill="url(#wood)"/>')
# 25 Degradado moderno (estilo app actual)
add("Moderno degradado", '<linearGradient id="mg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FF9A3C"/><stop offset="1" stop-color="#C2185B"/></linearGradient><rect width="108" height="108" fill="url(#mg)"/>'
    + '<rect x="34" y="34" width="10" height="38" rx="3" fill="#fff" opacity=".75"/><rect x="48" y="26" width="12" height="46" rx="3" fill="#fff"/><rect x="64" y="38" width="10" height="34" rx="3" fill="#fff" opacity=".75"/><rect x="28" y="76" width="52" height="4" rx="2" fill="#fff"/>')
# 26 Moderno azul
add("Moderno azul", '<linearGradient id="mb" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#3FD8C6"/><stop offset="1" stop-color="#1F3C88"/></linearGradient><rect width="108" height="108" fill="url(#mb)"/>'
    + box(46,32,18,40,"#FFFFFF","#DDE6F5","#1F3C88") + R_PATH(51,43,0.95,"#1F3C88",3.2) + '<rect x="26" y="74" width="56" height="4" rx="2" fill="#fff"/>')
# 27 Caja en perspectiva grande (protagonista)
add("Caja protagonista", WALLBG + '<path d="M66,22 l8,-5 v62 l-8,5z" fill="#8A3A12"/><path d="M36,22 l8,-5 h30 l-8,5z" fill="#FFE2A8"/>' + box(36,22,30,62,"#FFC15E","#E8662A") + R_PATH(43,40,1.4,"#fff",4.6))
# 28 Dos pantallas abstractas (rectángulos) + R
add("Dos pantallas (abstracto)", bg("#16100C") + '<rect x="24" y="18" width="60" height="34" rx="6" fill="url(#gold)"/><rect x="30" y="58" width="48" height="32" rx="6" fill="#3A2616" stroke="url(#gold)" stroke-width="2"/>'
    + R_PATH(48,24,1.05,"#2B1A0C",4) + '<circle cx="42" cy="74" r="4" fill="url(#gold)"/><circle cx="66" cy="74" r="4" fill="url(#gold)"/>')
# 29 Hexágono
add("Gema hexagonal", bg("#1A1210") + '<path d="M54,16 L87,35 L87,73 L54,92 L21,73 L21,35Z" fill="#2E1D12" stroke="url(#gold)" stroke-width="3"/>'
    + box(40,42,9,24,"#3FD8C6","#147A83") + box(50,36,10,30,"#FFC15E","#E8662A") + box(61,44,8,22,"#FF7A8A","#9B2C5C") + '<rect x="36" y="66" width="36" height="4" rx="1" fill="url(#wood)"/>')
# 30 Silueta de casa/estante (bracket) en R
add("Escuadra de repisa", bg("#24170F") + '<path d="M32,24 h8 v52 h40 v8 h-48z" fill="url(#gold)"/><path d="M40,60 q16,0 24,16 h-10 q-6,-9 -14,-9z" fill="url(#gold)"/>'
    + box(48,40,10,20,"#3FD8C6","#147A83") + box(60,34,12,26,"#FF7A8A","#9B2C5C"))

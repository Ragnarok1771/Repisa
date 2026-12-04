<p align="center">
  <img src="docs/logo/repisa-logo-512-redondeado.png" width="120" alt="Logo de Repisa">
</p>

<h1 align="center">Repisa</h1>

<p align="center">
  Tu colección de videojuegos como cajas físicas sobre una repisa de madera.<br>
  Steam, Epic Games y emuladores en un solo lugar, con su tiempo de juego, sus notas y su carátula.
</p>

<p align="center">
  <a href="../../releases/latest"><b>⬇ Descargar la última versión (APK)</b></a> ·
  <a href="CHANGELOG.md">Novedades</a> ·
  <a href="#english">English</a>
</p>

![La repisa](docs/capturas/repisa.png)

## ¿Qué es y por qué existe?

En una consola portátil Android como la **AYN Thor** conviven juegos de muchos sitios: tu biblioteca de **Steam**,
la de **Epic Games** y cientos de juegos de **emuladores** (Switch, 3DS, PS2, GameCube, Super Nintendo…). Cada uno
vive en su propia app, con su propia lista y su propio contador de horas.

Repisa los reúne en un solo lugar y los muestra como lo que siempre fueron: **cajas en una estantería**. Cada juego
tiene su carátula real, la caja tiene la forma y el tamaño de la de su consola (una de Switch es más baja que una de
PS2, una de N64 es apaisada…) y puedes ordenar tu colección como quieras: por nombre, por horas, por género, por
consola, por estudio o por la nota que tú le hayas puesto.

Está inspirada en la idea de *Box Room* (ver tu biblioteca como cajas), pero pensada para el mundo de la emulación y
para las consolas portátiles Android con doble pantalla.

## Qué hace

### Tu biblioteca, junta
- **Steam**: juegos propios **y del grupo familiar**, horas jugadas y última partida. Se vincula iniciando sesión en
  la web oficial de Steam (también con el QR de la app de Steam) y **la sesión se renueva sola**: no hay que volver a
  vincular.
- **Epic Games**: juegos y horas jugadas, iniciando sesión en la web oficial de Epic.
- **Juegos de PC instalados en la consola**: los de Steam instalados con **GameNative** (accesos `.steamappid` de
  Steam Shortcut Generator) se abren directamente desde Repisa.
- **Juegos de Android** instalados en la consola (Genshin Impact, ports de Recompa…): los que se declaran juego solos y
  los demás marcándolos; sus horas cuentan aunque los abras fuera de Repisa, y los que solo existen en el móvil
  llevan como carátula el arte oficial de su ficha de Google Play.
- **Emuladores**: carpetas de ROMs ordenadas por sistema, **ES-DE**, **RetroArch** (playlists y tiempo de juego) y
  **Cocoon** / Batocera (`gamelist.xml` exportados y copias de seguridad de Cocoon, con su tiempo de juego).
  Más de 70 sistemas: de la Atari 2600 y la NES a la **Switch 2 (Banana Native)**, PS5 y Xbox 360, pasando por
  recreativas, ordenadores antiguos (Amstrad, Commodore, Amiga, MSX, Spectrum…) y motores de juego (ScummVM, Doom…).
  Ajustes → Emuladores explica los pasos y muestra qué encontró Repisa.
- **Lo tuyo no se pierde**: si desvinculas una cuenta o un juego desaparece de su tienda, su estado, tu nota, tus
  notas, colecciones y favoritos quedan guardados y vuelven solos cuando el juego regresa.
- **Copias unidas**: el mismo juego en varias ediciones o tiendas (GTA V normal, Enhanced y Legacy, en Steam y en
  Epic), **o con el título en otro idioma** («Pokémon Mundo Megamisterioso» y «Pokémon Super Mystery Dungeon»), aparece
  como **una sola caja** con el tiempo sumado. Tú eliges la copia preferente (por defecto, la de Steam).
- **Géneros precisos**: de las etiquetas de la comunidad de Steam (JRPG, FPS, Souls-like, Metroidvania…) para Steam y
  Epic, y de GameTDB y Wikidata para los emulados.
- **Sin herramientas**: editores, kits de mods, servidores dedicados o paquetes de contenido no aparecen.

### Cajas de verdad
- **Carátula real** en el frontal de cada caja, y la caja toma su forma exacta.
- **Tamaño real** de cada sistema, a escala respecto a una caja de DVD.
- **Buscador de carátulas** en cada ficha y búsqueda automática de las que faltan: **GameTDB** (Switch, 3DS, DS, Wii,
  GameCube, Wii U), **libretro-thumbnails**, **SteamGridDB** y la tienda de Steam. Encuentra la carátula aunque el
  archivo se llame `4262 - Kingdom Hearts 358-2 Days (Europe)` o `Bravely Default 2 NSP eShop`.
- Fondo de **vitrina de nogal** con luz bajo cada balda.

### Tiempo de juego siempre al día
- Steam, Epic y emuladores se vuelven a leer solos cada vez que abres Repisa.
- Con el permiso **Acceso a datos de uso** de Android (el mismo que usa Cocoon), Repisa mide solo el tiempo que el
  emulador está realmente en pantalla en los juegos que abres desde ella.

### Ficha de cada juego

![Ficha del juego](docs/capturas/ficha.png)

- **Mi nota**, **Metacritic** (prensa y usuarios) y **HowLongToBeat** (historia, + extras y completista).
- Tiempo de juego, última partida, estudio, año, géneros y descripción.
- Botones para jugar (emuladores: Repisa detecta los que tienes instalados y abre el juego directamente), ver en la tienda, marcar favorito, buscar carátula, ver las **copias** y editar datos.

| Copias del mismo juego | Pantalla inferior de la AYN Thor |
|---|---|
| ![Copias](docs/capturas/copias.png) | ![Pantalla inferior](docs/capturas/pantalla-inferior.png) |

### Tu colección, al día
- **Estado de cada juego**: ⏳ Pendiente, ▶ Jugando, ⏸ Pausado, ✓ Terminado, ★ 100 %, ✕ Abandonado y ∅ No aplica (para
  juegos sin final como Counter-Strike o Fortnite), con una cinta de color en la caja (colores a elegir) y «te faltan
  ~X h» según HowLongToBeat.
- **🚫 Dejar fuera de…**: un juego puede no contar en Estadísticas, Tiempo jugado, Tu año en Repisa o El dado (los
  terminados quedan fuera del dado de serie; se puede desmarcar).
- **Estado automático**: sin horas = Pendiente, con horas = Jugando; un Pendiente que juegas pasa solo a Jugando.
- **Repisas por estado** en el orden que tú elijas (por defecto Jugando, Pendiente, Terminado, 100 %, Abandonado,
  No aplica).
- **Selección múltiple**: mantén pulsada una carátula, toca las demás y cambia el estado o la colección de todas a la vez.
- **Colecciones propias** (como las de Steam: «Probar», «Prioridad», «Con amigos»…): repisas tuyas arriba del todo,
  y una página en Ajustes para ver sus juegos, añadir con casillas y buscador, quitar, renombrar y borrar.
- **🧠 Colecciones inteligentes**: se llenan solas con reglas (género, estado, plataforma, duración, Metacritic, tiempo
  sin jugarlo).
- **🏷 Géneros propios** («Relajantes», «Para jugar con amigos»…), también para varios juegos a la vez.
- **Repisas plegables**: toca la placa dorada de una repisa para plegarla o desplegarla; se recuerda.
- **Seguir jugando**: los últimos que jugaste, arriba del todo, en una sola balda; mantén pulsado uno para quitarlo
  (vuelve si lo juegas otra vez).
- **¿A qué juego? 🎲**: una ruleta de carátulas da de 2 a 4 vueltas y elige por ti (filtros: según tus gustos,
  solo pendientes, plataforma y duración), con botón para jugar directamente. **Tengo tiempo para jugar**: dices
  cuánto tiempo tienes y qué te apetece y te propone juegos con el porqué.
- **Estadísticas 📊** en pestañas: resumen, hábitos (mapa de actividad, tus partidas, mes a mes), gustos (por género,
  por estudio, tú contra la crítica), biblioteca (sin estrenar, coste por hora) y un año contra otro.
- **🎯 Mis objetivos**: metas por año, mes o semana (terminar, 100 %, platinos, estrenar…) o propias con tus juegos.
- **📤 Compartir ficha**: imagen con la carátula, tu nota y tu reseña.
- **Logros 🏆**: los tuyos de Steam con su fecha, la lista de Steam para juegos de Epic (marcándolos a mano),
  RetroAchievements para juegos emulados y 53 logros de Repisa por juego (bronce, plata y oro). Al volver de jugar,
  una pastilla dorada te enseña los logros que conseguiste en esa partida.
- **💎 Platinos**: 100 % y todos sus logros; con su fecha y tu colección de platinos.
- **🎮 Mis consolas**: tus consolas dibujadas en baldas, con sus juegos y horas; toca una para ver solo sus juegos.
- **Panel en la pantalla de abajo mientras juegas** (AYN Thor y similares): tiempo de la sesión, hora, batería,
  temperatura, estado, favorito y logros; un botón para hacerlo **flotante** (y usar otra app abajo sin dejar de
  contar el tiempo) y otro para **cerrar el juego del todo** (cualquier emulador, RetroArch o GameNative), con una
  pantalla «Cerrando…» con la carátula y las dos pantallas desvaneciéndose a la vez al volver.
- **📸 «La última vez en…»**: al volver a un juego, la pantalla de abajo te enseña capturas de tu partida anterior
  a la par de la animación de insertar el juego (fundidas, en blanco y negro, sepia o foto antigua, con su fecha y hora
  estampadas) y luego se borran.
- **Carátula desde la galería**, encuadrada a la forma de la caja de cada sistema.

### Tus calificaciones

![Mis calificaciones](docs/capturas/calificaciones.png)

- Calificas lo que tú quieras («Historia», «Música», «El cielo»…), con un **peso en %** y una **nota** cada cosa.
- **Plantillas con nombre** («General», «RPG», «Plataformas»…), sin límite: eliges una al calificar o guardas la de un
  juego como plantilla. En Ajustes de Mis calificaciones, el peso de cada aspecto se pone con **barritas** que nunca
  pasan del 100 % (y «Repartir por igual»).
- Escala de 0 a 5, de 0 a 10 o de 0 a 100, y **estrellas que se llenan en proporción** (95/100 = 4¾ estrellas).
- *Mis calificaciones*: ordenadas de mayor a menor (o al revés) y filtrables por estrellas.

### ▶ Animación al jugar
- Al pulsar «Jugar», la caja se abre y el cartucho, el disco o el disquete **entra en su consola**: cada sistema con
  su forma y su manera de cargar (cartuchos que se quedan asomando, tapas que se levantan, bandejas, ranuras, portátiles
  que se abren, la moneda de las recreativas…). La pantalla se enciende y la cámara se acerca hasta abrir el juego.
- Dibujadas a partir de fotos de referencia, con sonidos propios. Se saltan tocando la pantalla o con cualquier botón,
  y se pueden ver todas en Ajustes → Pantalla (siempre, la primera vez del día o nunca).

### 🎨 Temas
- Nogal, madera clara, madera oscura, metal cepillado, cristal, tienda retro… o **tu propio tema**: la textura o
  **una foto de tu galería** de fondo (oscurecida y teñida a tu gusto) y cualquier color, con rueda de colores, para la
  pared, las baldas, la luz y las placas (Ajustes → Temas).
- **Los juegos que borras no se olvidan**: si borras una ROM para hacer sitio, el juego pasa a la repisa «📦 Ya no están»
  (caja apagada, ficha completa) y sigue contando en calificaciones, estadísticas, logros, calendario y tu año. Si lo
  vuelves a descargar, aunque sea con otro nombre de archivo, recupera todo.
- **Icono de la app a elegir**: el de siempre o cualquiera de otros 22 (vitrinas, estanterías, tienda retro, atardecer
  retro, panal de baldas, un gato durmiendo en la repisa…), en Ajustes → Icono de la app.

### 📅 Calendario y tu año en Repisa
- **Calendario de partidas**: cada día, qué jugaste y cuánto (y, de antes, el último día que jugaste cada juego).
- **Tu año en Repisa**: el resumen del año animado y con música (horas, top 5, mes a mes, rachas…), con una tarjeta
  final para guardar o compartir.

### ⭐ Lista de deseos de Steam
- Su propia repisa, con el **precio en tu moneda** sobre cada carátula y las ofertas marcadas; se ordena por precio,
  nombre o descuento, y **avisa cuando un juego baja de precio** (también con Repisa cerrada, cada 6 horas).
- **Ficha de precios**: el precio en cada país pasado a tu moneda, el más barato, el mínimo histórico, el historial de
  rebajas y Epic y otras tiendas.

### Hecha para consolas portátiles
- **Doble pantalla**: en la AYN Thor, la pantalla de abajo muestra la ficha del juego seleccionado (con su consola
  dibujada), el reloj, la cobertura, la batería y la sugerencia «Hoy juego…».
- **Salvapantallas**: tras el tiempo que elijas, las carátulas flotan por la vitrina en las dos pantallas, y abajo,
  tu semana de juego.
- **Barra de desplazamiento rápido** en las repisas, con el nombre de la repisa a la que llegas.
- **Mando**: cruceta para moverte, A ficha, X jugar, Y favorito, B atrás, L1/R1 filtrar por plataforma,
  Select cambiar el tipo de repisa, Start ajustes; el **joystick derecho desplaza** como una rueda (más rápido cuanto
  más se inclina) y en cualquier campo de texto A abre el **teclado de Repisa** para escribir con el mando.
- **🗄 Almacenamiento** (Ajustes): qué ocupa cada sistema, PC y emuladores, y qué juegos podrías archivar.
- **🩺 Diagnóstico** (Ajustes): cómo responde cada servicio, con el error concreto si falla.
- **📃 Lista compacta** opcional (Ajustes → Pantalla): la biblioteca en filas.
- **Tutorial**: al empezar (y con el «?» de Ajustes), Repisa señala cada botón y explica para qué sirve.
- **9 idiomas**: español (España y Latinoamérica), English (US y UK), français, Deutsch, italiano y português
  (Brasil y Portugal). Se elige tocando la bandera la primera vez.

| Ajustes | Idiomas |
|---|---|
| ![Ajustes](docs/capturas/ajustes.png) | ![Idiomas](docs/capturas/idiomas.png) |

## Instalación

1. Descarga `Repisa-X.Y.Z.apk` de la [última versión](../../releases/latest).
2. Ábrelo en tu consola o móvil Android 11 o superior (permite instalar apps de origen desconocido si te lo pide).
3. Elige tu idioma y entra en **Ajustes** para vincular Steam, Epic y tus carpetas de emuladores.

Las versiones nuevas se instalan encima de la anterior sin perder tu biblioteca ni tus notas.

### Recomendado
- **SteamGridDB**: crea una cuenta gratuita, copia tu clave de API (Preferences → API) y pégala en
  Ajustes → Carátulas y datos. Da carátulas para casi cualquier juego.
- **Acceso a datos de uso**: Ajustes → Tiempo de juego → Conceder, para medir bien las horas en emuladores.
- **RetroArch**: activa *Ajustes → Guardado → Guardar registros de tiempo de juego*.

## Fuentes de datos

| Fuente | Para qué | Necesita |
|---|---|---|
| Steam | Juegos, grupo familiar, horas, carátulas, géneros (etiquetas de la comunidad), estudio | Iniciar sesión (o clave de API) |
| Epic Games | Juegos, horas, carátulas, estudio | Iniciar sesión |
| Carpetas de ROMs | Un juego por ROM, agrupando discos | Elegir la carpeta |
| ES-DE / Cocoon / Batocera | Carátulas, géneros, estudio, año, descripción, tiempo de juego | Elegir la carpeta |
| RetroArch | Playlists y tiempo de juego | Elegir la carpeta |
| GameTDB | Carátulas de Nintendo | Nada |
| libretro-thumbnails | Carátulas de consolas clásicas | Nada |
| SteamGridDB | Carátulas de cualquier juego | Clave gratuita |
| Wikipedia | Carátulas de juegos muy recientes | Nada |
| Wikidata | Géneros, estudio, año y títulos en otros idiomas | Nada |
| Metacritic | Nota de prensa y de usuarios | Nada |
| HowLongToBeat | Duración del juego | Nada |

## Copia de seguridad y versiones nuevas

- **Ajustes → Copia de seguridad y versión → Exportar mis datos** guarda un archivo con tus calificaciones, tiempo
  a mano, favoritos, juegos quitados, copias preferentes, carátulas elegidas y ajustes. **Importar una copia** lo
  recupera (por ejemplo, al cambiar de consola). Las sesiones de Steam/Epic, las claves y las carpetas no se
  guardan en la copia.
- **Copias automáticas**: al terminar de jugar, tras cambios y una al día, con cuántas guardar y, si quieres, también
  en una carpeta tuya (sobreviven aunque desinstales Repisa).
- Cada vez que abres Repisa (o vuelves a ella) busca versiones nuevas en las releases de este repositorio. Si hay
  una, muestra sus notas del parche con **Actualizar ahora**, **Más tarde** (vuelve a avisar al abrir Repisa) u
  **Omitir esta versión**; las obligatorias no se pueden omitir. Antes de instalar, comprueba que la descarga está
  **firmada con la misma clave** que tu Repisa (si no, la borra) y abre el instalador de Android, que la instala
  encima sin perder nada.

## Privacidad

- Todo se guarda **en tu dispositivo**. Repisa no tiene servidores ni cuentas propias.
- Tus contraseñas de Steam y Epic se escriben en sus **páginas oficiales**; Repisa solo recibe el permiso para leer tu
  biblioteca y tus horas.
- Las sesiones de Steam y Epic y las claves (SteamGridDB, Steam API) se guardan **cifradas** con el almacén seguro de
  Android y no entran en las copias de seguridad de Google ni en la de Repisa.

## Compilar

Requisitos: JDK 17+ y Android SDK 35.

```bash
./gradlew assembleRelease          # app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest        # pruebas
python3 tools/i18n/strings.py      # regenerar los textos de todos los idiomas
```

- Cada cambio se compila en GitHub Actions (*Compilar APK*).
- Para publicar una versión: sube `versionName`, añade su sección a `CHANGELOG.md` y su entrada a
  `releases/versions.json`; el workflow *Publicar versiones* la compila y crea la release con su APK.
- Las traducciones están en `tools/i18n/strings.py` (una columna por idioma).

### Estructura

```
app/src/main/java/com/repisa/app/
  model/      juegos, consolas, géneros, calificaciones, copias
  sources/    Steam, Epic, emuladores, carátulas (GameTDB, libretro, SteamGridDB), Metacritic, HowLongToBeat
  data/       almacenamiento, ajustes, HTTP, carpetas (SAF)
  launch/     abrir emuladores y medir el tiempo de juego
  ui/         repisa, ficha, calificaciones, ajustes, segunda pantalla
  i18n/       idiomas
tools/i18n/   textos de todos los idiomas
docs/         capturas y logo
```

## Licencia

Repisa es software libre bajo la [GNU GPL v3](LICENSE): puedes usarla, estudiarla, compartirla y modificarla, y
las versiones modificadas deben compartirse con la misma licencia.

## Créditos

- [Legendary](https://github.com/derrod/legendary) y [Heroic](https://github.com/Heroic-Games-Launcher): referencia
  para conectar con Epic Games.
- [GameTDB](https://www.gametdb.com), [libretro-thumbnails](https://github.com/libretro-thumbnails) y
  [SteamGridDB](https://www.steamgriddb.com): carátulas.
- Tipografías [Fredoka](https://fonts.google.com/specimen/Fredoka) y
  [Nunito](https://fonts.google.com/specimen/Nunito) (SIL Open Font License, ver `docs/licencias`).

Repisa no está afiliada a Valve, Epic Games, Nintendo, Sony, Sega, AYN, Metacritic ni HowLongToBeat. Las carátulas y
marcas pertenecen a sus dueños.

---

## English

**Repisa** shows your video game collection as physical boxes on a wooden shelf. It brings together your **Steam**
(including Family Sharing), **Epic Games** and **emulator** libraries (ROM folders, ES-DE, RetroArch, Cocoon) with real
cover art, real box sizes per console, up-to-date playtime, Metacritic and HowLongToBeat data, and your own weighted
ratings with stars. Track each game's status (backlog, playing, finished, 100 %, abandoned, not applicable), make your
own collections, let the 🎲 roulette pick your next game, watch each console load its cartridge or disc when you press
Play (70+ systems, from the Atari 2600 to Switch 2 and PS5), see stats and achievements (Steam, RetroAchievements and
Repisa's own, with platinums), a play calendar and your animated *year in Repisa*, your Steam wishlist with prices in your currency and
price-drop alerts, display-cabinet themes (or your own) and a screensaver. Built for Android handhelds such as the dual-screen **AYN Thor** (bottom screen shows the selected
game) and fully playable with a controller. Available in 9 languages.

[Download the latest APK](../../releases/latest) · [Changelog](CHANGELOG.md)

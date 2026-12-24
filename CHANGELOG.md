# Novedades de Repisa

Cada versión se publica en la pestaña **Releases** con su APK listo para instalar.

## [0.15.12]

**🎮 PlayStation 3 con ARMSX3**
- **ARMSX3 se detecta solo** (la versión de GitHub/Obtainium y la de Google Play) y queda elegido para PS3 si no
  elegiste otro emulador. Lo que tuvieras elegido a mano se respeta.
- **«Jugar» abre el juego directamente**, sin volver a elegirlo dentro de ARMSX3: las ISO y los accesos `.ps3` por su
  archivo, los juegos en carpeta por su ruta y los instalados desde PKG por su código de juego (BLES01234, NPEB00567...).
- **Los juegos instalados desde PKG salen en la repisa** si en ARMSX3 activas Settings > App > Share installed games
  with other apps (si está apagado, Ajustes → Emuladores te explica cómo activarlo y no se quita nada).
- **Más formatos de PS3 en tus carpetas**: ISO, juegos en carpeta (copia del disco o de disco duro, con su EBOOT.BIN) y
  accesos `.ps3`. El nombre y el código salen del propio juego (PARAM.SFO), y cada juego sale una sola vez aunque esté
  en dos formatos. Los .pkg (instaladores), las actualizaciones y los datos de juegos ya no aparecen como juegos.

## [0.15.11]

**Arreglo**
- **Al cerrar la ficha de un juego, el cursor del mando vuelve a su caja** (en las repisas y en la lista compacta), en vez
  de irse arriba a la izquierda. Si al editarlo cambió de repisa, la repisa se desplaza hasta él; y si el juego sale dos
  veces (en «Seguir jugando» y en su repisa), vuelve a la caja desde la que abriste la ficha.

## [0.15.10]

**Arreglos al abrir un juego**
- **El recuerdo de la pantalla de abajo ya no sigue si el juego se cierra al empezar.** Si el emulador se cerraba justo
  después de la animación de insertar el juego, «La última vez en…» seguía en la pantalla de abajo con el juego cerrado.
- **Si el juego no llega a abrirse**, Repisa lo nota a los 10 segundos: quita el panel y el recuerdo de abajo, no anota
  una partida que no hubo (ni horas de más), no guarda capturas de la propia Repisa como recuerdo y te avisa.
- **El recuerdo de tu partida anterior ya no se pierde si el juego se cuelga al empezar**: solo se sustituye cuando juegas
  de verdad (con capturas nuevas o más de 2 minutos); si no, lo vuelves a ver la próxima vez.

## [0.15.9]

**📱 Juegos de Android** — los juegos instalados en la consola (Genshin Impact, Honkai, Zenless Zone Zero, los ports de
Recompa…) van a la repisa, con su propio filtro «Android» y su caja con la franja verde.
- Los que se declaran juego entran solos; los demás (los ports no suelen declararlo) se marcan en **Ajustes → Juegos de
  Android**, una lista con todas tus apps (también las que solo están en el cajón de aplicaciones), con buscador.
- **Sus horas cuentan aunque los abras fuera de Repisa** (desde el escritorio, Recompa o donde sea): las da «Acceso a
  datos de uso» de Android, el mismo permiso del tiempo de juego. Y sus partidas salen en el calendario con su hora real
  (Android guarda el detalle de unos días hacia atrás).
- Abiertos desde Repisa, con todo lo de siempre: panel de la partida abajo, «La última vez en…» y la ✕ para cerrarlos.
- **Carátulas también para los que solo existen en el móvil** (Dragon Ball Z Dokkan Battle y compañía). Repisa lee la
  ficha de Google Play del juego (por su paquete exacto, así que nunca se confunde): con su nombre oficial busca la
  carátula de caja en SteamGridDB y Steam, y si no la hay usa el **arte oficial del juego en Google Play** (el banner
  con su logo, recortado a la caja). Y si el mismo juego está en tu biblioteca de **Epic o Steam** (Genshin Impact, por
  ejemplo), se queda con la carátula de caja de esa tienda. En «Buscar carátula» salen también el banner y los iconos.
- **Animación nueva**: un teléfono apoyado en la mesa; la caja vuela hacia él, se convierte en el icono de la app, se
  toca (con el icono de verdad de la app) y el juego se abre con su arte de Google Play en la pantalla.

**Arreglos**
- Avisos que salían pegados: «Carátulas encontradas: 2 de 3.Para el resto…» y «45 min(aprox.)», en todos los idiomas.
- Si pones una carátula a mano mientras Repisa busca carátulas en segundo plano, ya no se la pisa.

## [0.15.8]

**🔔 Aviso de versión nueva, con tres botones**
- **Actualizar ahora** descarga e instala la nueva versión.
- **Más tarde** cierra el aviso y vuelve a salir la próxima vez que abras Repisa.
- **Omitir esta versión** no vuelve a avisar de esa versión (sí de las siguientes). En Ajustes se puede deshacer con
  «Volver a avisarme», y «Buscar ahora» la sigue ofreciendo.
- Antes de instalar, Repisa comprueba que el APK descargado está **firmado con la misma clave** que la Repisa que tienes;
  si no, lo borra y no lo instala.

**📸 «La última vez en…»: recuerdos al volver a jugar** — como al cargar una partida de Pokémon Rojo Fuego.
- Mientras juegas, Repisa hace en silencio algunas capturas de la pantalla del juego (la primera a los 40 s, luego cada
  minuto y medio, y una última al cerrarlo con la ✕: «donde lo dejaste»). Necesita el servicio de accesibilidad de
  Repisa (el mismo que cierra los juegos del todo).
- Al cerrar el juego se queda con las mejores: 3 en partidas de menos de 20 minutos y 4 en las demás, sin pantallas
  negras ni de carga, sin dos de la misma escena (aunque cambie la luz) y sin la que se repite en momentos distintos (la
  misma carga entre zonas, el menú), repartidas por la partida y siempre la última.
- La próxima vez que pulses Jugar, la pantalla de abajo te las enseña **a la par de la animación de insertar el juego**
  y sigue sin cortes en el panel de la partida (unos 10-12 s): «La última vez en…», el nombre del juego arriba (si es
  largo, más pequeño y en dos líneas), las fotos fundiéndose una en otra con un movimiento lento de cámara y la fecha y
  la hora estampadas en naranja como en una cámara de carrete; la última recupera el color y se funde en el panel.
  Tocar la pantalla lo salta.
- Filtro a elegir (Blanco y negro, de serie; Sepia, Foto antigua o Color) en Ajustes → Pantalla, donde también se apaga.
- Son temporales: se borran al enseñártelas, nunca salen de la consola (tampoco en las copias de Android) y como mucho se
  guardan las de los últimos 30 juegos durante 90 días.

**⏸ Estado «Pausado» y «Dejar fuera de…»**
- Estado nuevo **Pausado** (naranja): empezado y dejado un tiempo. Al volver a jugarlo pasa solo a Jugando. Jugando
  ahora es azul.
- En la ficha de cualquier juego, **🚫 Dejar fuera de…** permite que no cuente en Estadísticas, Tiempo jugado, Tu año en
  Repisa o El dado. En los Terminados, al 100 %, Abandonados y «No aplica» el dado viene marcado de serie (el dado no
  propone lo ya terminado), y se puede desmarcar para que vuelva a salir (un Terraria que quieres rejugar).
- **Ajustes → Temas → Colores de los estados**: cada estado con el color que quieras (rueda de color y código).

**🧠 Colecciones inteligentes** — repisas que se llenan solas con reglas: género, estado, plataforma, duración
(HowLongToBeat), Metacritic mínimo y tiempo sin jugarlo. Se ve cuántos juegos entran mientras las creas.

**🏷 Géneros propios** — crea géneros a tu manera («Relajantes», «Para jugar con amigos»…) desde Ajustes → Colecciones,
desde la ficha (Editar datos) o seleccionando varios juegos. Se conservan al sincronizar.

**🗄 Almacenamiento** (Ajustes) — cuánto ocupa cada sistema, los juegos de PC (GameNative), los emuladores y lo que queda
libre en cada memoria, y qué juegos podrías archivar (terminados, abandonados, copias repetidas, sin jugar hace mucho),
con borrado de la ROM que **nunca** toca tus partidas guardadas ni tus datos del juego (pasa a «Ya no están»).
Mide varios juegos a la vez y guarda lo medido: la segunda vez sale al momento y solo mide los juegos nuevos.

**🎲 Tengo tiempo para jugar** (en el dado) — dices cuánto tiempo tienes y qué te apetece (relajante, desafío,
historia, partidas rápidas o sorpresa) y Repisa te propone juegos con el porqué: cuánto suelen durar tus partidas, tus
géneros favoritos, tus notas, si lo tienes a medias o sin estrenar. Los juegos largos con historia (Red Dead
Redemption, Inazuma Eleven…) ya no se proponen para media hora.

**🎯 Mis objetivos** (en Logros) — metas por año, mes, semana o sin límite: terminar juegos, completar al 100 %,
platinos, empezar pendientes, probar géneros, calificar o estrenar. También objetivos propios con nombre, motivo y
juegos elegidos («Pasarme Persona 5»). Aviso al cumplirlos.

**💸 Ficha de precios de la lista de deseos** — precio en cada país convertido a tu moneda (con muchas monedas a
elegir), el más barato, mínimo histórico, historial de rebajas y comparación con Epic y otras tiendas.

**📊 Estadísticas en pestañas**
- **Resumen**, **Hábitos** (mapa de actividad del año, tus partidas, mes a mes, tiempo hasta terminar), **Gustos**
  (calificación por género y por estudio, tú contra la crítica, variedad), **Biblioteca** (sin estrenar, coste por hora,
  progreso de los pendientes) y **Años** (un año contra otro).
- El mapa de actividad y la comparación por años usan también los días del calendario de partidas (el último día que
  jugaste cada juego según Steam, Epic y los emuladores), no solo lo medido por Repisa.
- «Lo que pagaste» en la ficha (Editar datos) para el coste por hora.

**🕹 Joystick derecho como rueda** — desplaza lo que haya en pantalla (repisas, Ajustes, Diagnóstico, Estadísticas, la
ficha…): un poco inclinado va despacio, para leer; a tope, deprisa. Suelto, se para.

**🎮 Teclado para el mando** — en cualquier campo de texto, con el mando, A abre el teclado de Repisa (Ⓐ escribir,
Ⓑ borrar, Ⓧ espacio, Ⓨ mayúscula, L1/R1 mover, Select símbolos, Start listo). El teclado del sistema ya no se abre
nunca con el mando (se quedaba con los botones y no dejaba salir) y las flechas siempre sacan del campo. Con la pantalla
táctil, todo como siempre.

**💾 Copias de seguridad automáticas** (Ajustes → Datos) — al terminar de jugar, después de cambios y una al día, con
cuántas guardar y, si quieres, también en una carpeta tuya (sobreviven aunque desinstales Repisa). Se restauran con un
toque y antes de restaurar se guarda una copia de cómo estaba.

**📤 Compartir ficha** — imagen con la carátula, tu nota, los aspectos y tu reseña, para compartirla.

**🩺 Diagnóstico** (Ajustes) — cada servicio (Steam, familia de Steam, Epic, RetroAchievements, SteamGridDB,
Metacritic, HowLongToBeat, Wikidata, Wikipedia, GitHub…) con su estado y el error concreto, la última sincronización,
el acceso a las carpetas de ROMs y los juegos sin carátula o sin datos. «Copiar diagnóstico» para enviarlo. Se recorre
con el mando fila a fila.

**📃 Lista compacta** (opcional, Ajustes → Pantalla) — la biblioteca en filas en vez de cajas. Viene apagada.

**🛠 Arreglos**
- B en un submenú de Ajustes vuelve al menú de Ajustes (antes volvía a la repisa).
- Las ventanas de «Partidas» y «Dejar fuera de…» de la ficha son anchas: cada partida en una línea y las opciones una al
  lado de otra.
- Las páginas de Ajustes se pueden bajar con el mando hasta el final aunque lo último sea solo texto.
- Los secretos (sesiones y claves) ya nunca se guardan sin cifrar, y las copias de seguridad nunca los llevan.
- Estadísticas y la ficha se calculan sin trabar la pantalla, también con miles de juegos.
- «Tiempo hasta terminar» ya no cuenta los juegos empezados antes de usar Repisa (Terraria «en 1 día»).
- Quitada la opción «sin internet».

## [0.15.7]

**🛠 Arreglos de «Ya no están»** (revisión completa del código de la 0.15.6)
- Pulsar X (jugar) sobre una caja de «Ya no están» ya no intenta abrir el emulador con una ROM que no existe.
- Cambiar el estado de varios juegos a la vez ya no le quita el estado a los que ya no están: se lo pone.
- Añadir o quitar de una colección también se guarda en los que ya no están (y al borrar una colección, se les quita).
- Metacritic y HowLongToBeat de un juego que ya no está se guardan (antes se volvían a pedir cada vez que se abría).
- Al volver con otro nombre de archivo, la lista de logros guardada (con sus fechas y los marcados a mano) va con él.
- Un mismo juego nunca cuenta dos veces (en la repisa y en «Ya no están»).

**⚡ Rendimiento** — las cajas apagadas comparten un solo filtro y una capa del tamaño de la caja: la repisa va más
ligera aunque haya muchas.

## [0.15.6]

**📦 Los juegos que borras ya no desaparecen de tu historia** — si borras la ROM de un juego para hacer sitio (o un juego
deja de estar en tu cuenta) y tenías algo tuyo en él (estado, nota, notas, horas, favorito, colección o logros):
- Pasa a una repisa nueva al final, **«📦 Ya no están»**, con su caja apagada (sin brillo) pero con su carátula. Se pliega
  como las demás y responde al buscador y a los filtros.
- Su **ficha** se sigue abriendo con todo (nota, Metacritic, HowLongToBeat, horas, partidas, notas, logros) y una etiqueta
  «Ya no está en la consola»; no tiene botón Jugar. «🗑 Borrar para siempre» lo olvida del todo (pide confirmación).
- Sigue contando en **Mis calificaciones** (en su puesto), **estadísticas**, **logros**, el **calendario** (con su nombre
  y carátula), **tu año en Repisa** (en color) y las **horas totales** de arriba y de la pantalla de abajo.
- Si lo vuelves a descargar, vuelve a su repisa en color con todo, **también con otro nombre de archivo** (otra descarga,
  otra región): se reconoce por el título en la misma consola. Un nombre abreviado («PKMN.gba») no se puede reconocer.

**🛠 Arreglos**
- Calendario: los días de la semana abreviados (LUN, MAR, MIÉ…) para que no se partan en la pantalla de la Thor, y la
  línea «El más jugado» ya no queda cortada.

## [0.15.5]

**✨ Icono de la app a elegir** — en Ajustes → Icono de la app hay 23 iconos: el de siempre (con la balda y las cajas
arregladas) y 22 nuevos, como la vitrina de cristal, las estanterías con planta o lámpara, el planeta de juegos, la
ciudad de cajas, el atardecer retro, el rincón acogedor, la tienda retro, el panal de baldas o el gato en la repisa.
Se ven tal como quedarán en el escritorio y el elegido lleva un ✓. El lanzador puede tardar unos segundos en mostrar el
cambio, y en algunos teléfonos Repisa se cierra al cambiarlo (se vuelve a abrir con el icono nuevo). Al cambiar de
icono, puede que haya que volver a poner el acceso directo en el escritorio. El tutorial (el «?» de Ajustes) también
lo explica.

## [0.15.4]

**🎮 Panel de la partida (pantalla de abajo), renovado**
- Más compacto para la pantalla casi cuadrada de la AYN Thor: hora grande, **batería y temperatura**, carátula, tiempo
  de la sesión, estados en dos filas, favorito y logros.
- **⧉ Flotante**: el panel se convierte en una burbuja con la carátula y el tiempo (se arrastra y no se sale de la
  pantalla), para usar otra app abajo (como un traductor) sin dejar de contar la sesión.
- **✕ Cerrar el juego del todo**: cualquier emulador, RetroArch o los juegos de PC con GameNative se cierran de verdad
  (sin quedarse en «tareas»), solo con Repisa: un servicio de accesibilidad propio pulsa «Forzar detención» por ti.
  Se activa una vez en Ajustes → Emuladores.
- **Pantalla «Cerrando…»**: la carátula del juego de fondo, la caja nítida, el nombre y una barra dorada; al terminar,
  **las dos pantallas se desvanecen a la vez** cuando Repisa ya está cargada. La velocidad se ajusta en Ajustes →
  Pantalla (de 0,1 a 1,5 s).

**🏆 Logros conseguidos al volver de jugar** — al cerrar un juego, Repisa mira sus logros (Steam y RetroAchievements)
y te enseña los nuevos en una pastilla dorada, de uno en uno. Se puede apagar en Ajustes → Pantalla.

**⭐ Plantillas de calificación** — todas las que quieras, con nombre («RPG», «Plataformas»…): se eligen al calificar y
se guardan desde un juego. En Ajustes de Mis calificaciones, el peso se pone con **barritas** (la suma nunca pasa del
100 %, con «Repartir por igual»). La plantilla General trae 8 aspectos: Jugabilidad, Historia y narrativa, Diseño del
juego, Contenido y progresión, Dirección artística, Música y sonido, Apartado técnico y Experiencia personal.

**📌 Seguir jugando** — una sola balda; mantén pulsado un juego para quitarlo (vuelve si lo juegas otra vez).

**📅 Calendario** — cada día que juegas queda anotado.

**▶ Animación al jugar** — solo se salta con A, B, X, Y, Start, Select o Enter (no con el volumen, al tocar ni con L/R).

**🛠 Arreglos**
- Con la ficha abierta, el mando ya no mueve las repisas de detrás ni Start/Select abren Ajustes.
- La biblioteca, las partidas y la lista de deseos guardan una copia anterior: si la consola se apaga justo al guardar,
  no se pierde nada.
- Si una carpeta de ROMs no se puede leer (tarjeta SD sacada, permiso perdido), sus juegos ya no desaparecen.
- Las horas de Epic y del grupo familiar de Steam ya no se quedan a 0 si falla una consulta.
- Lo que cambias mientras Repisa busca carátulas (copia preferente, separar copias…) ya no se pisa.
- Las barritas de Ajustes ya no atrapan el mando (arriba/abajo pasa al siguiente ajuste).
- Una actualización descargada a medias ya no se intenta instalar.

**⚡ Rendimiento** — menos procesador, batería y temperatura mientras juegas: el trabajo de fondo espera a que vuelvas,
Repisa suelta su caché de carátulas para dejarle la RAM al juego, la pantalla de abajo no se redibuja cada segundo y
moverse con el mando ya no vuelve a dibujar todas las baldas. Sincronizar, ordenar y buscar gastan bastante menos.

## [0.15.3]

**🧭 Tutorial dentro de la app** — señala cada botón con una explicación corta (la pantalla se oscurece salvo lo
que se explica), con «Anterior», «Siguiente» y «Saltar tutorial». Recorre la repisa (logros, estadísticas, buscar,
ruleta, calificaciones, sincronizar, filtros, ordenar, repisas y la barra rápida) y Ajustes (cuentas, emuladores,
carátulas y datos, tiempo de juego, pantalla, temas, colecciones, copia de seguridad y versiones nuevas). Sale al
terminar la guía de inicio y con el botón **«?»** de Ajustes, junto a «Sincronizar todo».

**👋 Guía de inicio** — dos pasos nuevos (recomendados y opcionales): **RetroAchievements** para los logros de los
juegos emulados y **SteamGridDB** para tener muchas más carátulas, con botones para conseguir la clave y pegarla.

**🎨 Tema personalizado mucho más libre**
- **Foto de fondo**: cualquier imagen de tu galería cubre la pared de la vitrina, con **«Oscurecer»** (para que se
  vean bien las carátulas) y **«Filtro del color de la luz»** (tiñe la foto con el color de luz elegido).
- **Rueda de colores 🎨** en cada fila (pared, baldas, luz y placas): cualquier color, con su brillo en una barra
  vertical; con el mando, ←/→ tono, ↑/↓ intensidad.
- **Color de las placas** («Seguir jugando», «Mi colección»…).

**✨ Tu año en Repisa, del 8 de octubre al 8 de octubre** — cada 8 de octubre sale el resumen del año que termina y
se puede ver hasta el 8 de octubre siguiente, cuando lo sustituye el nuevo (la gráfica de meses empieza en octubre).
El primero sale cuando Repisa lleva al menos medio año en uso; mientras tanto, el botón dice cuándo estará.

## [0.15.2]

**🏆 Logros de Repisa y platinos**
- Muchos más logros propios: **53 por juego**, de bronce, plata y oro, y más difíciles (horas, rachas, días distintos,
  terminarlo, superar lo que dice HowLongToBeat…), y logros de Repisa para toda la colección.
- **💎 Platino**: un juego lo consigue al marcarlo como 100 % con todos sus logros (Steam, RetroAchievements… o, si no
  tiene, todos los de bronce y plata de Repisa). Con la **fecha real** (la de su último logro), un diamante en la caja y
  la **colección de platinos** en la pantalla de logros.
- «Últimos logros» y «Logros de Repisa» se pliegan y despliegan.

**🎯 «Hoy juego…»** — en la pantalla de abajo, una sugerencia del día: el juego que llevas tiempo sin tocar o uno que
espera en pendientes (con lo que dura según HowLongToBeat).

**📅 Estrenos en el calendario** — los juegos de tu lista de deseos de Steam aparecen el día que salen; solo los que
aún no han salido (el día después, desaparecen).

**🌙 Tu semana en el salvapantallas** — en la pantalla de abajo, las horas de cada uno de los últimos 7 días, el total
y los días jugados.

**🎮 Las consolas, dibujadas**
- Los dibujos de las animaciones (Nintendo redibujada a partir de fotos: botones, Home, captura, +/−…) sirven ahora de
  **iconos**, todos con el mismo tamaño: junto a la placa de cada repisa al agrupar por consola y en la ficha de la
  pantalla de abajo, con cuántos juegos y horas llevas en esa consola.
- **Mis consolas** (Estadísticas): tus consolas en baldas, ordenadas por año, con sus juegos y horas. Al elegir una, la
  repisa muestra solo sus juegos; con Atrás o la ✕ del filtro vuelves a «Mis consolas».
- La Atari 2600 pasa al grupo Atari (como «2600») en Ajustes → Pantalla → Ver las animaciones.

**🏷 Géneros mucho mejores**
- **Steam y Epic**: los géneros salen de las **etiquetas de la comunidad de Steam** (JRPG, FPS, Souls-like,
  Metroidvania…) en vez de los de la ficha (Acción, Rol). Los de Epic se emparejan con el mismo juego en Steam.
- **Emuladores**: GameTDB y Wikidata; si no hay, el de su serie o el del mismo juego en Steam; y en remasterizaciones
  («Regeneration», «25th Anniversary»…), el del juego original.
- **Géneros nuevos**: FPS, Gacha, Soulslike, Hack and slash, Sigilo, Fantasía, Ciencia ficción, Battle royale y Party.
  Los nombres sueltos sin traducir («Gacha game») pasan a su género.
- Encuentra juegos con nombres difíciles: entre corchetes («[REDACTED]»), con ®/™, con coletillas («Legacy Mode»,
  «Public Testing», «Game of the Year Edition») o con las palabras pegadas («G-MODEArchives+ Persona3…»).
- Al actualizar, Repisa repasa los géneros de toda la biblioteca una vez (primero los juegos sin género), y
  **Ajustes → Carátulas y datos → «Buscar géneros que faltan»** lo repite cuando quieras.
- Al editar un juego, los géneros se eligen **tocándolos**; si escribes «fps» o «rpg», se reconocen. Lo puesto a mano
  no se cambia nunca.

**🌍 Títulos en varios idiomas** — cada juego de emulador conoce su nombre en inglés y en español (y en japonés, coreano
o chino si su título lo está): «Pokémon Mundo Megamisterioso» = «Pokémon Super Mystery Dungeon».
- El **buscador** lo encuentra por cualquiera de sus nombres.
- Las **copias** en distinto idioma del mismo sistema se unen en una sola caja (con el idioma de la preferente).
- La ficha muestra «También conocido como…».

**Más cómodo**
- **Barra para desplazarte rápido** por las repisas, a la derecha: se arrastra (o se toca para saltar) y muestra el
  nombre de la repisa a la que llegas.
- Con el mando, desde la placa de una repisa, **abajo va al primer juego** (antes podía ir al segundo).
- Pantalla de abajo: los géneros ocupan hasta 3 líneas para que se vean todos, y la descripción queda solo en la ficha.

**⚡ APK más ligero** — de 5,2 a 4,6 MB: solo los idiomas de Repisa, fuentes recortadas al alfabeto latino, sonidos en
OGG y sin textos ni archivos que no se usaban.

## [0.15.1]

**🎨 Temas** (Ajustes → Temas, menú nuevo) — la vitrina ya no es solo de nogal: **madera clara**, **madera oscura**,
**metal cepillado**, **cristal** y **tienda retro** (pared perforada, baldas rojas y luz neón). Y un tema
**personalizado**: eliges la textura (madera, metal, cristal o panel perforado) y los colores de la pared, las baldas
y la luz. Cambia todas las pantallas, también la de abajo.

**📅 Calendario de partidas** (Estadísticas)
- El mes en una cuadrícula: cada día más dorado cuanto más jugaste; al elegir un día salen sus juegos con la carátula,
  la hora y lo que duró cada partida.
- Repisa anota ahora cada partida: las que abres desde Repisa y las horas nuevas que trae la sincronización (jugado en
  el PC, en Steam…). De antes, sale **el último día que jugaste cada juego** según Steam, Epic o el emulador.
- Con el mando: **L1 / R1** cambian de mes y el **joystick derecho** desplaza la lista del día.
- En la ficha de cada juego, «📅 Partidas» muestra su historial.

**✨ Tu año en Repisa** (Estadísticas) — el resumen del año en seis pantallas animadas, con música: horas jugadas, tu
top 5 en la balda, mes a mes, género y sistema favoritos, juegos terminados y tu racha más larga. La última es una
tarjeta que se puede **guardar en la galería** o **compartir**. Se pasa sola, tocando o con A / L1 / R1; Y silencia la
música.

**⭐ Lista de deseos de Steam**
- Una repisa propia al final con tu lista de deseos: **precio en tu moneda** (el de la cuenta de Steam) en una franja
  sobre la carátula; si está de oferta, el descuento, el precio de antes tachado y el nuevo. Al tocar una caja se abre
  su página en la app de Steam (si la tienes) o en el navegador.
- **Ordenar** por orden de Steam, nombre, precio (de mayor a menor o al revés) o mayor descuento, y
  «🔄 Actualizar precios» en la misma línea.
- **Aviso cuando baja un precio**: Repisa lo revisa al sincronizar y también **cada 6 horas con Repisa cerrada**
  (Ajustes → Pantalla → Lista de deseos). Una notificación por cada juego que baje.

**🌙 Salvapantallas** — tras un rato sin tocar nada, tus carátulas flotan despacio por la vitrina a oscuras, en las dos
pantallas; arriba, con la hora y la batería. Nunca, 3, 5, 10, 15 o 20 minutos, o el tiempo que quieras con la barra
(Ajustes → Pantalla), y botón para probarlo.

**Pantalla de abajo** — arriba del todo, un **reloj de 24 horas**, la **cobertura de la red** (tres barritas; en
amarillo si hay wifi sin internet, tachadas sin conexión) y la **batería** con su porcentaje (verde, amarilla desde el
50 %, roja desde el 20 %, y con el rayito al cargar).

**Más cómodo con el mando**
- Ajustes recuerda dónde estabas al volver de un submenú (y el foco vuelve a ese submenú).
- **RetroAchievements** se vincula como Steam y Epic: un botón que abre la ventana para el usuario y la clave; ya
  vinculado, «Sincronizar» y «Desvincular».
- Los campos de texto de Ajustes ya no abren el teclado al pasar por encima con el mando: solo al pulsar A.

**Arreglos**
- Las carátulas ya no se pierden si Repisa las revisa sin conexión (solo se quita una si la tienda dice que no existe).
- La copia de seguridad incluye ahora el registro de partidas y el tema elegido.

## [0.15.0]

**▶ Animación al jugar** — al pulsar «Jugar», la caja del juego se abre, el cartucho, el disco o el disquete vuela
hasta su consola, entra, se enciende la pantalla y la cámara se acerca hasta que se abre el juego. Cada consola está
dibujada a partir de fotos de referencia y con sonidos propios (sin logos ni sonidos de las marcas).
- **Más de 70 sistemas**, cada uno con su forma:
  - **PC** (Steam y Epic): la caja entra en el monitor.
  - **Nintendo**: NES, Super Nintendo, N64, GameCube, Wii, Wii U, Switch y Switch 2; Game Boy, Game Boy Color, Game
    Boy Advance, DS y 3DS (que se abren como un libro), Virtual Boy, Pokémon Mini y Game & Watch.
  - **Sony**: PlayStation, PS2 Slim, PS3, PS4, PS5, PSP (con su UMD) y PS Vita.
  - **Microsoft**: Xbox y Xbox 360. **Sega**: Master System, Mega Drive, Game Gear, Saturn, Dreamcast y SG-1000.
  - **Atari**: 2600, 5200, 7800, Jaguar y Lynx. Y Neo Geo, Neo Geo Pocket, PC Engine, PC-FX, 3DO, CD-i,
    ColecoVision, Intellivision, Vectrex, Odyssey 2, Channel F, WonderSwan, Supervision y N-Gage.
  - **Recreativas**: la moneda entra en la ranura y se enciende el cartel. **Ordenadores antiguos y motores de juego**
    (DOS, Amstrad, Commodore, Amiga, MSX, Spectrum, ScummVM, Doom…): el disquete entra en la disquetera.
- Cada tipo tiene su movimiento: cartuchos que entran por arriba y se quedan asomando, tapas que se levantan,
  bandejas que salen hacia delante, ranuras donde el disco entra de canto, portátiles que se abren…
- **Saltar**: toca la pantalla o pulsa cualquier botón y el juego se abre al momento.
- **Ajustes → Pantalla → Animación al jugar**: *Siempre*, *La primera vez del día* o *Nunca*, y «▸ Ver las animaciones»
  para verlas sin abrir ningún juego (por marcas).
- **Sin deslizamientos**: el juego aparece directamente al terminar la animación, y el panel de la pantalla de abajo
  aparece quieto.

**Sistemas nuevos**
- **Switch 2 con Banana Native**: cada carpeta con `exefs/main.npdm` es un juego (da igual cómo se llame la carpeta)
  y también los `.nup`; el nombre sale del número del juego. Se abren directamente en Banana Native.
- **PS4, PS5 y Xbox 360**, y todo lo que quedaba de la lista de Cocoon: ordenadores antiguos, motores de juego,
  Atari, Coleco, Intellivision, Vectrex, 3DO, CD-i, PC-FX, Neo Geo Pocket, WonderSwan, Virtual Boy, Game & Watch…
- La **DSi** va con la DS, **WiiWare** con la Wii, **Satellaview** con la Super Nintendo, la TurboGrafx y SuperGrafx
  con la PC Engine, la Neo Geo CD con la Neo Geo y Naomi / Atomiswave con las recreativas.

**Jugar**
- **Juegos de Steam instalados con GameNative**: Repisa lee los accesos `.steamappid` que crea Steam Shortcut Generator
  en la carpeta de ROMs y les pone el botón «Jugar»; se abren directamente en GameNative.
- **WatermelonDS**: se detecta solo y arranca el juego de DS directamente; la pantalla de abajo queda libre para los
  juegos de DS y 3DS.

**Carátulas**
- **Wikipedia** como fuente nueva (para juegos muy recientes, como los de Switch 2, que aún no están en otras).
- En consolas con estuche de tamaño único (Switch, 3DS, PS2…) la caja mantiene su forma aunque la imagen venga
  cuadrada.

**¿A qué juego? 🎲** — un *tic* cada vez que una carátula pasa por la marca (rápido al principio y cada vez más
lento) y un sonido de premio al salir el juego.

**Pantalla de abajo** — sin carátula seleccionada (barra de arriba, Ajustes…) vuelve al resumen de la biblioteca, con
los estados en dos líneas y sus colores: «Pendiente: 641 · Jugando: 60 · Terminado: 28…».

## [0.14.3]

> Incluye todo lo de las versiones 0.14.0 a 0.14.3.

### 0.14.3

**Actualizaciones: por qué no salía el aviso**
- El proyecto en GitHub pasó a llamarse **Repisa** y es **privado**: GitHub no deja ver las versiones de un proyecto
  privado a quien no ha iniciado sesión, y Repisa pregunta sin cuenta. Por eso el aviso nunca salía.
- Repisa ya busca las versiones en el proyecto con su nombre nuevo.
- Si el proyecto sigue privado, «Buscar ahora» lo dice claramente en vez de un error genérico.
- **Botón nuevo abajo del todo en Ajustes**: «⬆ Versión · Buscar ahora». Busca la versión nueva
  y, si la hay, abre el mismo aviso para actualizar.

### 0.14.2

**Actualizaciones obligatorias, como en GameNative**
- Repisa busca versión nueva **cada vez que la abres o vuelves a ella** (antes solo una vez cada 6 horas, por eso no
  salía el aviso).
- Si la hay, sale el aviso con las notas del parche y **solo se puede actualizar** (ya no hay «Más tarde» ni
  «Omitir»): descarga el APK con su progreso y abre el instalador de Android.
- La primera vez Android pide permitir que Repisa instale apps: das el permiso, vuelves y **la actualización sigue
  sola**. Si cancelas el instalador, «Actualizar» lo vuelve a abrir sin descargar otra vez.

**Lo tuyo ya no se pierde al desvincular una cuenta** ⚠️
- Antes, al desvincular Steam o Epic (o quitar una fuente), sus juegos se borraban con todo lo tuyo: estado, nota,
  notas, colecciones, favorito, tiempo a mano, carátula propia…
- Ahora Repisa lo guarda aparte y, cuando el juego vuelve (al vincular otra vez, o si reaparece en la tienda o la
  carpeta de ROMs), **lo recupera todo solo**.
- Ese archivo también va en la **copia de seguridad**.

**GitHub** — la página principal del proyecto muestra todas las funciones actuales (estados, colecciones, ruleta…).

### 0.14.1

**Steam: la sesión ya no caduca** ⚠️
- El pase de sesión que da Steam dura solo unas horas. Antes, al caducar salía «La sesión de Steam venció» y había que
  volver a vincular. Ahora Repisa **lo renueva sola** con el pase largo de Steam (el de «recordarme», que dura meses),
  igual que hace un navegador: primero de forma directa y, si no, abriendo la tienda de Steam por detrás sin que lo veas.
- Repisa guarda una copia cifrada de ese pase largo, por si el navegador interno perdiera sus cookies.
- **Volver a vincular** funcionaba mal: una cookie vieja y caducada hacía que la ventana de Steam se cerrara sola antes
  de poder iniciar sesión, y salía «Steam no confirmó la sesión». Ahora la ventana solo se cierra con una sesión buena.
- El token se obtiene por tres caminos distintos (si Steam cambia uno, quedan los otros), y si algo falla el mensaje
  dice el motivo.
- **Epic**: revisado. Su renovación ya era automática; ahora además nunca se renueva dos veces a la vez (eso podía
  gastar el pase de renovación y obligar a vincular de nuevo).
- Si ya te salió el aviso: vuelve a vincular Steam una vez en Ajustes; a partir de ahí se mantiene sola.

**Repisas**
- **Repisas por estado** en este orden: Jugando · Pendiente · Terminado · 100 % · Abandonado · No aplica. Y puedes
  cambiarlo en **Ajustes → Pantalla → Orden de las repisas por estado** (▲ ▼ y «Restaurar orden»). Las estadísticas y
  el menú de estado usan el mismo orden.
- **Plegar repisas**: toca (o pulsa con el mando) la **placa dorada** de una repisa —«Seguir jugando», tus colecciones o
  cualquier otra— y se queda solo la placa con ▸; vuelve a tocarla para desplegarla. Se recuerda al volver a abrir.
- Fuera el chip «☑ Seleccionar»: la selección múltiple se empieza **manteniendo pulsada una carátula**.

**Colecciones**
- Nueva página **Ajustes → 📂 Colecciones**: cada colección con sus juegos, **＋ Añadir juegos** (lista con casillas y
  buscador, para marcar y desmarcar varios), **✕ Quitar** un juego, **Renombrar** y **Borrar** (pide confirmación;
  los juegos no se borran). Ahí también se crean colecciones nuevas, aunque estén vacías (como «Persona»).
- En la barra de selección, **📂 Colección ▾** ahora también tiene **Quitar de colección** (solo muestra las colecciones
  en las que está alguno de los juegos elegidos).

**Logros**
- Juegos de Epic con nombre de edición (p. ej. *Batman Arkham City Game of the Year Edition*): se busca el juego en
  Steam con el nombre entero y, si no sale, con lo esencial («Batman Arkham City»); las demos ya no cuentan.
- Si Steam no responde (está saturado), ya no se dice «no se encontraron logros»: sale un aviso y el botón
  **↻ Recargar** (también arriba en la ventana de logros, para pedirlos de nuevo cuando quieras).

**¿A qué juego? 🎲**
- Gira **más tiempo** (unos 10–12 s) antes de pararse.
- Arreglado el fallo de las portadas generadas: el texto de la franja de la consola («SWITCH», «PlayStation 2»…)
  ya no se mueve de lado a lado mientras gira, y siempre cabe centrado en la franja.

### 0.14.0

**Estados**
- Nuevo estado **∅ No aplica** (gris) para juegos sin final (Fortnite, Counter-Strike, Deadlock…): no cuentan como
  pendientes, no salen en el dado y no entran en «Los más jugados».
- **Estado automático** (Ajustes → Pantalla, activado): los juegos que no hayas marcado son *Pendiente* si no tienen
  tiempo jugado y *Jugando* si lo tienen. Un *Pendiente* con horas nuevas (jugado aquí, en el PC, en Steam o en Epic)
  pasa solo a *Jugando*.
- **Selección múltiple**: mantén pulsada una carátula, toca las demás y usa
  *Estado ▾*, *Colección ▾* o *Seleccionar todo*. Con mando: A o Y marcan; B sale.

**Colecciones propias** (como las de Steam: «Probar», «Prioridad»…) — se crean desde la selección o desde la ficha
(📂 Colecciones) y aparecen como repisas arriba del todo, tras «Seguir jugando». Se renombran o borran en
Ajustes → Pantalla.

**Logros**
- **Steam**: Repisa usa ahora el mismo servicio que la web de Steam, con tu sesión: ves tus logros con su fecha aunque
  el perfil sea privado y sin clave de API. La lista viene de la API pública de Steam (en tu idioma).
- **Epic**: mejor búsqueda de su juego en Steam (sin «Game of the Year», «Definitive Edition», DLC…).
- **🏆 Pantalla de logros** a la izquierda de los totales de arriba: logros conseguidos, juegos con logros, juegos
  completados, logros de Repisa, **últimos logros con su fecha** y el progreso de cada juego.
- Al actualizar se vuelven a pedir una vez los logros de Steam.

**¿A qué juego? 🎲** — filtros en este orden: *Todo* · *Según mis gustos* · *Solo pendientes* · **Plataforma ▾** ·
**Duración ▾** (≤ 5, 10, 15, 20, 30, 40 o 60 h). La ruleta da **2 a 4 vueltas** antes de frenar.

**Ficha** — **▶ Jugar** grande y arriba, bajo el título.

**Panel de la pantalla de abajo** — en pantallas casi cuadradas (la de abajo de la AYN Thor) todo va en columna:
Mi nota/Metacritic/HowLongToBeat a tamaño normal (ya se lee «Historia»), botones que pasan de línea y notas a lo ancho
con letra más grande (tocarlas las edita).

**Estadísticas** — «No aplica» en *Por estado*; «Los más jugados» sin los juegos marcados *No aplica*.

## [0.13.0]

> Incluye todo lo de las versiones 0.12.0 a 0.13.0.

### 0.13.0

> ⚠ **Cambio de firma (solo esta vez).** Desde esta versión Repisa se firma con una clave privada. No se instala
> encima de la 0.12.0: antes de nada, en la 0.12.0 haz **Ajustes → Copia de seguridad y versión → Exportar mis
> datos**; luego desinstala Repisa, instala la 0.13.0 y en la guía de inicio pulsa **«Tengo una copia: importarla»**.
> Después vuelve a vincular Steam/Epic y a elegir tus carpetas. Las siguientes versiones se instalarán encima.

**Estado de cada juego**
- **Pendiente** (amarillo), **Jugando** (verde claro), **Terminado** (verde oscuro), **100 %** (morado) y
  **Abandonado** (rojo), con su icono (⏳ ▶ ✓ ★ ✕): cinta de color en la esquina de la caja, selector en la ficha y
  en el panel de abajo, **Repisas por → Estado**, y «te faltan ~X h» según HowLongToBeat.
- Si un juego está *Pendiente* y lo juegas desde Repisa, pasa solo a *Jugando*.

**Seguir jugando** — repisa arriba del todo con los últimos jugados (90 días). Se puede quitar en Ajustes → Pantalla.

**¿A qué juego? 🎲** — junto a la lupa: una tira de carátulas gira y se frena en un juego. Filtros: solo pendientes,
≤ 10/20/40 h (HowLongToBeat), sistema y «según mis gustos» (más probabilidad para tus géneros más jugados).
*Jugar*, *Ver ficha* u *Otra vez*; la pantalla de abajo muestra el juego elegido.

**Estadísticas 📊** — tocando los totales de la barra de arriba: horas totales, terminados, pendientes (con las horas
que suman en HowLongToBeat), nota media, juegos por estado, horas por sistema y por género, juegos por década y los
más jugados. La pantalla de abajo muestra un resumen por estado.

**Logros 🏆** (botón en la ficha y en el panel de abajo; nuevo orden «% de logros»)
- **Steam**: tus logros con la **fecha y hora** de cada desbloqueo y el % de jugadores que lo tienen.
- **Juegos de Epic**: la lista de logros de la versión de Steam, para **marcarlos a mano** (se guarda cuándo).
- **RetroAchievements**: vincula tu cuenta (usuario y *Web API Key*) en Ajustes; logros con fecha para GB, GBA, DS,
  N64, SNES, PS1, PS2, PSP, GameCube y más.
- **Logros de Repisa** para cualquier juego (también Switch o 3DS): primera partida, 10/50/100 h, más que
  HowLongToBeat, terminado, 100 %, calificado, con notas, favorito.

**Carátula desde la galería** — en *Buscar carátula*: eliges una foto y la encuadras (mover y ampliar) en un marco
con la proporción real de la caja de ese sistema. Va dentro de la copia de seguridad.

**Guía de primera vez** — importar una copia, vincular Steam/Epic, carpeta de ROMs, permiso de tiempo de juego y
cómo se usa el mando. Se puede volver a ver en Ajustes → Copia de seguridad y versión.

**Género, estudio y año en todos los juegos**
- **Steam y Epic**: si la tienda de Steam limitaba las peticiones, el juego se quedaba sin género ni año para siempre;
  ahora se reintenta. Los juegos de **Epic** (que no da géneros) los toman de la ficha del mismo juego en Steam, y si no
  está, de Wikidata.
- **Emuladores**: Wikidata también busca en español («Pokémon Mundo Misterioso…») y por nombres alternativos.
- Al actualizar, Repisa repasa una vez todos los juegos a los que les falta género, estudio o año.
- **Años imposibles fuera**: la «fecha cero» de las exportaciones de Cocoon/ES-DE (31/12/1969 o 01/01/1970, p. ej.
  *Kirby 64* en 1969) ya no cuenta como año; se busca el real.
- **Estudios unificados** en «Repisas por estudio»: «ATLUS», «Atlus» y «Atlus Co., Ltd.» son el mismo estudio (sin
  mayúsculas, signos ni forma jurídica), y un juego de dos estudios aparece en los dos.

**Seguridad** — clave de firma privada (fuera del repositorio); la de prueba se ha quitado.

### 0.12.0

- **Copia de seguridad**: Ajustes → Copia de seguridad y versión → *Exportar mis datos* / *Importar una copia*.
  Guarda calificaciones, tiempo a mano, favoritos, juegos quitados, copias preferentes, carátulas elegidas, datos
  editados y ajustes. Nunca incluye sesiones, claves ni carpetas.
- **Aviso de versiones nuevas**: al abrir, Repisa mira las releases de GitHub; si hay una nueva muestra sus notas
  del parche y, con *Actualizar*, la descarga y abre el instalador de Android. *Más tarde* / *Omitir esta versión*.
  Se puede desactivar o buscar a mano en Ajustes. (Necesita que el repositorio sea público.)
- **Sesiones de Steam/Epic y claves cifradas** con el almacén seguro de Android; fuera de las copias de Google.
- **Mando**: resaltado dorado claro en todos los botones, chips, opciones y ventanas; los chips de plataforma
  (Todo, Steam, Epic, Emuladores) se ven dorados con borde blanco al seleccionarlos.
- **Panel del juego en la pantalla de abajo mientras juegas**: al pulsar *Jugar*, el juego se abre arriba y abajo
  se queda Repisa con el tiempo de la sesión en vivo, la hora, Mi nota/Metacritic/HowLongToBeat, *Calificar*,
  *Favorito* y *Notas*. Se cierra solo al volver a Repisa. No en DS ni 3DS (usan las dos pantallas). Se puede
  desactivar en Ajustes → Pantalla.
- **Notas personales** por juego (dónde lo dejaste, pistas…): botón *Notas* en la ficha y en el panel; entran en la
  copia de seguridad.
- **Licencia GNU GPL v3**.

## [0.11.4]

> Incluye todo lo de las versiones 0.10.0 a 0.11.4.

### 0.11.4

- **Corregir el tiempo jugado**: Ajustes → Tiempo de juego → «Al escribir el tiempo de un juego a mano»:
  *Sumarlo al tiempo registrado* (como hasta ahora) o *Usarlo como tiempo total del juego* (escribes 17 h 52 min y
  el juego queda con 17 h 52 min, sea más o menos de lo que tenía).
- En modo «sumar», la casilla muestra lo que pusiste a mano: borrarla o ponerla en 0 quita lo añadido.
- Botón **⟲ Reiniciar tiempo** en la ficha (con confirmación): deja el juego en 0; lo que juegues después se vuelve a
  sumar.

### 0.11.3

- **Tiempo a mano en horas y minutos**: Editar datos → «Tiempo jugado fuera de Repisa» con dos casillas (17 h 52 min),
  en lugar de horas con decimales. Se guarda aparte de lo que mide Repisa y se suma al resto.
- Cambiar solo el tiempo ya no «congela» el resto de datos del juego (título, género, carátula siguen
  actualizándose).
- **Quitar de la repisa**: botón en la ficha de cada juego para quitar duplicados o lo que no quieras ver; no vuelve
  al sincronizar. Ajustes → Pantalla → «Volver a mostrarlos».
- La ficha de los juegos de emulador dice su **origen**: tu carpeta de ROMs, una playlist de RetroArch o
  ES-DE/Cocoon.

### 0.11.2

- **Fuera los juegos de Steam/PC que salían como emulados** (Bravely Default Flying Fairy, Persona 5 Royal,
  Xenonia…): Cocoon exporta también tus juegos de PC, y Repisa los añadía como juegos de emulador. Ahora, si tienes
  carpetas de ROMs, solo aparecen los juegos de esas carpetas; Cocoon/ES-DE solo aportan datos (género, estudio,
  última partida…). Los juegos de PC nunca se añaden desde Cocoon: vienen de Steam y Epic.
- Con eso desaparece también el Pokémon Esmeralda repetido (el que venía solo de Cocoon); el de tu carpeta se
  queda y busca su género, estudio y año en Wikidata.

### 0.11.1

- **Fuera los juegos fantasma de Cocoon**: lo que Cocoon conoce pero no está en tus carpetas (DLC, packs, entradas
  viejas, colecciones) ya no se añade como juego si tienes la carpeta de ese sistema. Solo se añaden juegos de
  Cocoon/ES-DE para sistemas de los que no hay ninguna carpeta en Repisa, y nunca DLC ni actualizaciones.
- Las ediciones «+ … Set / Pack / Pass» se emparejan con el juego base: «Dragon Ball Z Kakarot + A New Power
  Awakens Set» de Cocoon da sus datos a tu archivo «Dragon Ball Z Kakarot».
- El diagnóstico lista lo que el frontend tiene pero no se añadió.

### 0.11.0

- **Género, estudio y año en los juegos de emulador**: se buscan solos en segundo plano en **GameTDB** (Switch, 3DS,
  DS, Wii, GameCube y Wii U, con sinopsis) y en **Wikidata** (cualquier consola, también juegos que no están en
  Steam). Ya funcionan las repisas por género, por estudio y por década con los juegos de emulador.
- **Cocoon**: lectura tolerante de los `gamelist.xml` (BOM, «&» sin escapar, datos como atributos, CDATA).
- **Diagnóstico** en Ajustes → Emuladores: botones *Copiar* y *Compartir* con qué archivos encontró Repisa en la
  carpeta de Cocoon/ES-DE y qué leyó de cada uno.
- **Mando**: el icono seleccionado de la barra superior (buscar, calificaciones, sincronizar, ajustes) se ve con un
  círculo dorado; **B en la repisa principal ya no cierra la app**.

### 0.10.0

- **Jugar directo, sin preguntar**: Repisa detecta los emuladores instalados y abre cada juego con el adecuado
  (Eden, Citron o Sudachi para Switch; Azahar, Lime3DS o Citra para 3DS; melonDS o DraStic para DS; Dolphin,
  DuckStation, NetherSX2, PPSSPP, M64Plus FZ, Flycast, Yaba Sanshiro, los .emu de Robert Broglia…) y RetroArch
  con su core como último recurso. Ya no aparece el selector de Android con apps que no son emuladores.
- Ajustes → Emuladores muestra el emulador detectado para cada sistema («Automático: Eden») y deja elegir otro.
- Al pulsar «Escanear emuladores» se indica con qué emulador se abrirá cada sistema.

## [0.9.1]

> Incluye todo lo de las versiones 0.6.0 a 0.9.1.

### 0.9.1

- **Cocoon funciona con cualquier exportación**: Repisa busca los `gamelist.xml` en todas las subcarpetas y reconoce el
  sistema por la carpeta, el nombre del archivo, la etiqueta `<system>` o las extensiones de los juegos.
- Los juegos se emparejan por nombre de archivo **y por título** (también parecido: «Atelier Ryza: Ever Darkness &
  the Secret Hideout» ↔ `Atelier Ryza Ever Darkness and the Secret Hideout [0100…].nsp`), así llegan el género y el
  tiempo de juego aunque Cocoon y tu carpeta de ROMs llamen distinto al juego.
- Lee también las **copias de seguridad de Cocoon** (JSON, SQLite o .zip) para sacar el tiempo de juego registrado.
- **Basta con elegir la carpeta principal** («Cocoon», «RetroArch», «ROMs»…): Repisa busca en las subcarpetas
  las listas, las playlists, los registros de tiempo y las carpetas de cada sistema.
- Al elegir una carpeta de emuladores, ES-DE o Cocoon, **se escanea al momento** (antes había que pulsar
  «Escanear emuladores»).
- Ajustes → Emuladores muestra **qué encontró** (listas, juegos, con género, con tiempo, emparejados) y explica
  paso a paso cómo exportar desde Cocoon.

### 0.9.0

- **Ficha del juego adaptable a todas las carátulas.** Mi nota, Metacritic y HowLongToBeat tienen altura fija y texto
  en una línea; si no caben en una fila (carátulas anchas de DS, 3DS, Nintendo 64 o Game Boy Advance),
  HowLongToBeat pasa a la línea de abajo. La caja de la ficha ocupa como mucho ~40 % del ancho.
- **Metacritic y HowLongToBeat siempre visibles**, con «No disponible» cuando el juego no tiene datos
  (y «…» mientras se consultan).
- **Búsqueda más flexible en Metacritic y HowLongToBeat**: si no encuentra el título completo, prueba el subtítulo,
  el nombre principal y el nombre sin la saga delante («Shin Megami Tensei: Persona 2…» → «Persona 2…»).
- Si faltaban datos, se vuelven a buscar a los 2 días (antes, a las 2 semanas).

### 0.8.0

- **Mucho más fluida**: las proporciones de las carátulas se aplican por lotes (antes cada carátula reconstruía toda
  la biblioteca y daba tirones); unir copias y construir repisas se hace en segundo plano.
- Caché de imágenes en memoria y en disco (hasta 768 MB): las carátulas no se vuelven a descargar.
- Carátulas de Steam a 600×900 (la cuarta parte de peso, igual de nítidas en la caja).
- **Steam es la copia preferente por defecto**; si no hay copia de Steam, la más jugada.
- Fuera paquetes de contenido que no son juegos («Death Stranding Content»).

### 0.7.0

- **Copias del mismo juego unidas en una caja** (ediciones Legacy/Enhanced, el mismo juego en Steam y Epic), con el
  tiempo sumado y el nombre común. Botón **Copias** para elegir la copia preferente o separar una.
- **Fuera herramientas**: editores, kits de mods, servidores dedicados, SDK… (tipo de la tienda de Steam y categoría
  de Epic).
- Pantalla de abajo: globo con mi nota y el tiempo jugado encima de la carátula.
- El idioma se cambia **sin parpadeos** en la pantalla de abajo.
- Mis calificaciones: **ordenar de mayor a menor o al revés y filtrar por estrellas**.

### 0.6.0

- **Epic Games funciona**: corregida la clave del lanzador.
- Ajustes en **submenús** (Emuladores, Carátulas y datos, Tiempo de juego, Pantalla, Idioma).
- Ajustes de calificación dentro de Mis calificaciones.
- Ficha: Mi nota, Metacritic y HowLongToBeat en una fila compacta.
- Barra superior equilibrada: juegos y horas en el centro; ordenar y repisas a la derecha.
- **9 idiomas** con pantalla de bienvenida y banderas: español (España y Latinoamérica), inglés (EE. UU. y Reino
  Unido), francés, alemán, italiano y portugués (Brasil y Portugal).
- Fuera las portadas genéricas de «Nintendo eShop»; IGDB eliminado.

## [0.5.0]

> Incluye todo lo de las versiones 0.1.0 a 0.5.0.

### 0.5.0

- **Calificaciones propias**: aspectos libres con peso en % y nota, escala 0-5 / 0-10 / 0-100, estrellas que se
  llenan en proporción y pantalla Mis calificaciones.
- **Metacritic** (prensa y usuarios) y **HowLongToBeat** (historia, extras y completista) en la ficha.
- **GameTDB**: carátulas sin clave para Switch, 3DS, DS, Wii, GameCube y Wii U.
- Búsqueda de carátulas sin acentos y por palabras clave.
- Tipografías Fredoka y Nunito; versión junto al nombre.

### 0.4.0

- **Grupo familiar de Steam**: juegos compartidos y sus horas.
- **Buscador de carátulas** en la ficha (libretro, SteamGridDB, tienda de Steam) y «Buscar carátulas que faltan».
- Limpieza de nombres de archivo y búsqueda por palabras clave («4262 - Kingdom Hearts 358-2 Days» →
  «Kingdom Hearts 358/2 Days»).
- **Cajas a escala real**: Switch más baja que PS2, DS/3DS pequeñas, N64/SNES apaisadas.
- Icono nuevo y fondo de vitrina de nogal con luz bajo las baldas.

### 0.3.0

- **Tiempo de juego siempre al día**: Steam, Epic y emuladores se sincronizan solos al abrir la app.
- Medición precisa con el permiso **Acceso a datos de uso** (solo el tiempo con el emulador en pantalla).
- Lectura de `gamelist.xml` de ES-DE, Cocoon y Batocera, con tiempo de juego.
- Las partidas no se pierden si Android cierra Repisa mientras juegas.

### 0.2.0

- **Vincular Steam iniciando sesión** en la web oficial (sin clave de API).
- La **carátula real** ocupa todo el frontal de la caja y la caja toma su forma exacta.

### 0.1.0

- Primera versión: repisas de madera con cajas de juegos de Steam, Epic Games y emuladores (carpetas de ROMs, ES-DE,
  RetroArch), ordenar y agrupar, ficha del juego, segunda pantalla de la AYN Thor y control con mando.

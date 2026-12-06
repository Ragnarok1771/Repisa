package com.repisa.app

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.repisa.app.model.Source
import com.repisa.app.R
import com.repisa.app.ui.DetailScreen
import com.repisa.app.ui.GroupMode
import com.repisa.app.ui.LibraryViewModel
import com.repisa.app.ui.RatedScreen
import com.repisa.app.ui.AchievementToastHost
import com.repisa.app.ui.RepisaTheme
import com.repisa.app.ui.SecondScreen
import com.repisa.app.ui.SettingsScreen
import com.repisa.app.ui.ShelfScreen

class RepisaActivity : ComponentActivity() {
    private val vm: LibraryViewModel by lazy { (application as RepisaApp).library() }
    private lateinit var secondScreen: SecondScreen

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(com.repisa.app.i18n.L10n.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        secondScreen = SecondScreen(this, vm)
        // Los juegos se abren desde esta pantalla y sin transición (Android deslizaba Repisa y el juego de lado).
        vm.launcher.starter = { intent, options ->
            startActivity(intent, options)
            @Suppress("DEPRECATION") overridePendingTransition(0, 0)
            if (android.os.Build.VERSION.SDK_INT >= 34) overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        }
        vm.releaseSecondScreen = { secondScreen.stop() }
        debugAnimation(intent)
        setContent {
            com.repisa.app.i18n.Localized {
                RepisaTheme {
                    // Primera vez: elegir idioma antes de nada.
                    if (com.repisa.app.i18n.L10n.current == null) {
                        com.repisa.app.ui.WelcomeScreen { lang -> com.repisa.app.i18n.L10n.setLanguage(application, lang) }
                    } else {
                        App(vm, onSettingsClosed = { secondScreen.update() }, onLanguageChanged = {})
                    }
                }
            }
        }
    }

    /**
     * Joystick derecho: como la rueda del ratón. Desplaza lo que haya en la pantalla (repisas, Ajustes, Diagnóstico,
     * Estadísticas, la ficha...), más rápido cuanto más se inclina: un poco, despacito; a tope, deprisa. Con el
     * calendario abierto, desplaza la lista de partidas del día.
     */
    override fun dispatchGenericMotionEvent(ev: android.view.MotionEvent): Boolean {
        vm.poke()
        if (ev.isFromSource(android.view.InputDevice.SOURCE_JOYSTICK) && ev.actionMasked == android.view.MotionEvent.ACTION_MOVE) {
            val rz = ev.getAxisValue(android.view.MotionEvent.AXIS_RZ)
            val ry = ev.getAxisValue(android.view.MotionEvent.AXIS_RY)
            val v = if (kotlin.math.abs(rz) >= kotlin.math.abs(ry)) rz else ry
            val y = if (kotlin.math.abs(v) < com.repisa.app.ui.StickScroller.DEAD) 0f else v
            if (vm.calendar.value != null) { vm.rightStick.value = y; stickY = 0f }
            else { stickY = y; if (y != 0f) startStickScroll() }
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    /** Joystick derecho como rueda (ver [com.repisa.app.ui.StickScroller]). */
    private val stick by lazy { com.repisa.app.ui.StickScroller(window.decorView) }
    private var stickY: Float
        get() = stick.y
        set(v) { stick.y = v }
    private fun startStickScroll() = stick.start()

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        vm.poke()
        if (ev.actionMasked == android.view.MotionEvent.ACTION_DOWN) com.repisa.app.ui.PadInput.pad = false
        if (vm.screensaver.value) {
            if (ev.actionMasked == android.view.MotionEvent.ACTION_UP) vm.screensaver.value = false
            return true
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onStart() { super.onStart(); secondScreen.start() }
    override fun onPause() {
        // Si se suelta el joystick fuera de Repisa (al abrir un juego), no se sabría: se para aquí.
        stickY = 0f
        vm.onActivityPause()
        super.onPause()
    }

    override fun onStop() {
        secondScreen.stop()
        // Si quedó algún cambio sin copiar, la copia automática se hace al salir (o al abrir un juego).
        vm.flushAutoBackup()
        // Jugando: se suelta casi toda la caché de carátulas en memoria (hasta ~150 MB) para dejársela al juego. Se
        // quedan las más recientes (las que estaban a la vista), así que al volver aparecen igual de rápido.
        if (vm.settings.pendingSessionGame != null) runCatching {
            coil3.SingletonImageLoader.get(this).memoryCache?.let { it.trimToSize(it.maxSize / 4) }
        }
        super.onStop()
    }
    override fun onResume() {
        super.onResume(); vm.poke(); vm.screensaver.value = false; vm.onResume()
        // Si se está cerrando un juego: avisa de cada imagen que pinta Repisa, para quitar «Cerrando…» cuando ya terminó de cargar.
        if (com.repisa.app.launch.ForceStop.awaitingFade) watchDraws(window.decorView)
    }

    /** Mientras sale «Cerrando…», cuenta las imágenes que pinta [v] (se quita solo al terminar). */
    internal fun watchDraws(v: android.view.View) {
        val vto = v.viewTreeObserver
        val l = object : android.view.ViewTreeObserver.OnDrawListener {
            override fun onDraw() {
                com.repisa.app.launch.ForceStop.noteDraw()
                if (!com.repisa.app.launch.ForceStop.awaitingFade) v.post { runCatching { v.viewTreeObserver.removeOnDrawListener(this) } }
            }
        }
        runCatching { vto.addOnDrawListener(l) }
        // Por si no vuelve a pintar nada: se quita igual a los 4 s.
        v.postDelayed({ runCatching { v.viewTreeObserver.removeOnDrawListener(l) } }, 4000)
        v.invalidate()
    }

    override fun onDestroy() {
        vm.launcher.starter = null
        vm.releaseSecondScreen = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        debugAnimation(intent)
    }

    /** Solo en la versión de pruebas: congelar la animación al jugar en un momento (para revisar sus fotogramas). */
    private fun debugAnimation(intent: android.content.Intent?) {
        if (!BuildConfig.DEBUG || intent == null) return
        // Vistas previas de las novedades (solo para revisar capturas).
        intent.getStringExtra("theme")?.let { t -> vm.setTheme(com.repisa.app.ui.ShelfTheme.of(t)) }
        when (intent.getStringExtra("preview")) {
            "wrapped" -> { com.repisa.app.ui.WrappedDebug.slide = intent.getIntExtra("slide", -1); vm.wrapped.value = true }
            "calendar" -> vm.calendar.value = true
            "screensaver" -> window.decorView.postDelayed({ vm.screensaver.value = true }, 2000)
            "settings" -> { vm.debugPage = intent.getStringExtra("page"); vm.inSettings.value = true }
            "close" -> { vm.wrapped.value = null; vm.calendar.value = null; vm.screensaver.value = false; vm.inSettings.value = false }
        }
        val kind = intent.getStringExtra("anim_kind")?.let { runCatching { com.repisa.app.ui.LaunchKind.valueOf(it) }.getOrNull() } ?: return
        vm.previewLaunch(kind, intent.getStringExtra("anim_console"))
        com.repisa.app.ui.LaunchDebug.freezeAt = intent.getFloatExtra("anim_at", -1f).takeIf { it >= 0f }
    }

    /**
     * Botones globales del mando. Se tratan aquí (y no en Compose) para que funcionen
     * aunque todavía no haya ninguna caja enfocada.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        vm.poke()
        // Mando (no teclado físico): los campos de texto usarán el teclado del mando en vez del de la pantalla.
        if (event.isFromSource(android.view.InputDevice.SOURCE_GAMEPAD) || event.isFromSource(android.view.InputDevice.SOURCE_DPAD) ||
            event.isFromSource(android.view.InputDevice.SOURCE_JOYSTICK)) com.repisa.app.ui.PadInput.pad = true
        // Salvapantallas: cualquier botón lo quita (y no hace nada más).
        if (vm.screensaver.value) {
            if (event.action == KeyEvent.ACTION_UP) vm.screensaver.value = false
            return true
        }
        val code = event.keyCode
        // Calendario: L1/R1 cambian de mes siempre; la cruceta o A, si nada tiene el foco (tras tocar la pantalla),
        // se lo devuelven (antes el mando dejaba de responder hasta salir).
        if (vm.calendar.value != null) {
            val mine = when (code) {
                KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_R1 -> true
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_BUTTON_A -> !vm.calendarFocused
                else -> false
            }
            if (mine) {
                if (event.action == KeyEvent.ACTION_UP) vm.calendarKeys.tryEmit(code)
                return true
            }
        }
        // Durante la animación al jugar: solo la saltan A, B, X, Y, Start, Select o Enter. El volumen sigue
        // funcionando (sin saltarla) y lo demás (L/R, gatillos, cruceta...) no hace nada, por si se toca sin querer.
        if (vm.launching.value != null) {
            val skip = code in setOf(KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_X,
                KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_BUTTON_SELECT,
                KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_DPAD_CENTER)
            if (skip) { if (event.action == KeyEvent.ACTION_UP) vm.finishLaunchAnimation(); return true }
            val volume = code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN || code == KeyEvent.KEYCODE_VOLUME_MUTE
            return if (volume) super.dispatchKeyEvent(event) else true
        }
        val global = code == KeyEvent.KEYCODE_BUTTON_START || code == KeyEvent.KEYCODE_BUTTON_SELECT ||
            code == KeyEvent.KEYCODE_BUTTON_L1 || code == KeyEvent.KEYCODE_BUTTON_R1
        // Con el resumen del año o el calendario abiertos, L1/R1 y compañía son para ellos.
        if (!global || vm.wrapped.value != null || vm.calendar.value != null) return super.dispatchKeyEvent(event)
        // Con la ficha de un juego abierta, Start, Select, L1 y R1 no hacen nada (antes abrían Ajustes por debajo).
        if (vm.selectedId.value != null) return true
        if (event.action != KeyEvent.ACTION_UP) return true
        when (code) {
            KeyEvent.KEYCODE_BUTTON_START -> {
                vm.inSettings.value = !vm.inSettings.value
                if (!vm.inSettings.value) secondScreen.update()
            }
            KeyEvent.KEYCODE_BUTTON_SELECT -> {
                val modes = GroupMode.entries
                vm.setGroup(modes[(modes.indexOf(vm.options.value.group) + 1) % modes.size])
                vm.message.value = com.repisa.app.i18n.L10n.s(R.string.msg_group_changed, vm.options.value.group.label)
            }
            else -> {
                val order = listOf<Source?>(null) + Source.entries
                val i = order.indexOf(vm.options.value.source)
                val step = if (code == KeyEvent.KEYCODE_BUTTON_R1) 1 else order.size - 1
                vm.setSource(order[(i + step) % order.size])
            }
        }
        return true
    }
}

@Composable
private fun App(vm: LibraryViewModel, onSettingsClosed: () -> Unit, onLanguageChanged: () -> Unit) {
    val inSettings by vm.inSettings.collectAsState()
    var inRated by rememberSaveable { mutableStateOf(false) }
    var inRandom by rememberSaveable { mutableStateOf(false) }
    var inStats by rememberSaveable { mutableStateOf(false) }
    var inAch by rememberSaveable { mutableStateOf(false) }
    val selectedId by vm.selectedId.collectAsState()
    val games by vm.displayGames.collectAsState()
    val gone by vm.goneGames.collectAsState()
    // También los que ya no están: su ficha se sigue pudiendo abrir (desde su repisa o desde Mis calificaciones).
    val selected = games.firstOrNull { it.id == selectedId } ?: gone.firstOrNull { it.id == selectedId }
    // Al cerrar una ficha (con B, la ✕, Atrás o lo que sea), el foco vuelve a la caja de ese juego.
    var lastSelected by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(selectedId) {
        if (selectedId == null && lastSelected != null) vm.refocus.value = lastSelected
        lastSelected = selectedId
    }
    val snackbar = remember { SnackbarHostState() }
    val detailFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    var detailHasFocus by remember { mutableStateOf(false) }
    val message by vm.message.collectAsState()

    // Al abrir: ¿hay una versión nueva de Repisa? (como mucho cada 6 h; se puede desactivar en Ajustes)
    LaunchedEffect(Unit) { vm.checkForUpdate(quiet = true) }
    val update by vm.update.collectAsState()
    val updateProgress by vm.updateProgress.collectAsState()

    // En Ajustes, estadísticas, logros o calificaciones no hay carátula seleccionada: la pantalla de abajo muestra el resumen.
    LaunchedEffect(inSettings, inStats, inAch, inRated) {
        if (inSettings || inStats || inAch || inRated) vm.focused.value = null
    }

    // Salvapantallas al pasar el tiempo elegido sin tocar nada (no durante la animación al jugar).
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(5_000)
            val minutes = vm.settings.screensaverMinutes
            if (minutes > 0 && !vm.screensaver.value && vm.launching.value == null &&
                System.currentTimeMillis() - vm.lastInteraction > minutes * 60_000L) vm.screensaver.value = true
        }
    }
    val wrapped by vm.wrapped.collectAsState()
    val calendar by vm.calendar.collectAsState()
    val screensaver by vm.screensaver.collectAsState()
    val consolesRoom by vm.consolesRoom.collectAsState()
    // Al salir del filtro por consola: de vuelta a Estadísticas, con «Mis consolas» abierta encima.
    val reopenStats by vm.reopenStats.collectAsState()
    LaunchedEffect(reopenStats) { if (reopenStats) { inStats = true; vm.reopenStats.value = false } }

    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.message.value = null }
    }

    fun closeSettings() { vm.inSettings.value = false; onSettingsClosed() }

    // Siempre activo: en la repisa principal, B/Atrás no cierra la app (se pulsaba sin querer y había que
    // volver a abrirla). Para salir, el botón de inicio.
    BackHandler(enabled = true) {
        when {
            selected != null -> vm.selectedId.value = null
            vm.selecting.value -> vm.endSelection()
            vm.options.value.console != null && !inStats -> vm.closeConsoleFilter()
            inRandom -> inRandom = false
            inStats -> inStats = false
            inAch -> inAch = false
            inRated -> inRated = false
            inSettings -> closeSettings()
            else -> Unit
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color(0xFF16100C)).safeDrawingPadding().onPreviewKeyEvent { e ->
            // Durante la animación al jugar no llega nada a lo de debajo (qué botones la saltan: dispatchKeyEvent).
            if (vm.launching.value != null) return@onPreviewKeyEvent true
            // Ficha abierta (por ejemplo, tocándola con el dedo) sin el foco dentro: el primer botón del mando lo lleva
            // a la ficha, en vez de mover las repisas de detrás.
            if (selected != null && !detailHasFocus && e.type == KeyEventType.KeyDown &&
                e.key.nativeKeyCode in setOf(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT,
                    KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER)) {
                runCatching { detailFocus.requestFocus() }
                return@onPreviewKeyEvent true
            }
            if (e.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
            when (e.key.nativeKeyCode) {
                KeyEvent.KEYCODE_BUTTON_B -> when {
                    vm.wrapped.value != null -> { vm.wrapped.value = null; true }
                    vm.calendar.value != null -> { vm.calendar.value = null; true }
                    vm.consolesRoom.value -> { vm.consolesRoom.value = false; true }
                    selected != null -> { vm.selectedId.value = null; true }
                    vm.selecting.value -> { vm.endSelection(); true }
                    vm.options.value.console != null && !inStats -> { vm.closeConsoleFilter(); true }
                    inRandom -> { inRandom = false; true }
                    inStats -> { inStats = false; true }
                    inAch -> { inAch = false; true }
                    inRated -> { inRated = false; true }
                    // En un submenú de Ajustes, B vuelve al menú de Ajustes (antes cerraba Ajustes entero).
                    inSettings -> { if (vm.settingsBack?.invoke() != true) closeSettings(); true }
                    else -> false
                }
                else -> false
            }
        },
    ) {
        if (inSettings) {
            SettingsScreen(vm, onBack = { closeSettings() }, onLanguageChanged = onLanguageChanged)
        } else androidx.compose.runtime.CompositionLocalProvider(
            com.repisa.app.ui.LocalShowStatus provides remember(inSettings) { vm.settings.showStatusOnBoxes },
        ) {
            when {
                inStats -> com.repisa.app.ui.StatsScreen(vm, onBack = { inStats = false })
                inAch -> com.repisa.app.ui.AchievementsOverview(vm, onBack = { inAch = false }, onOpen = { vm.selectedId.value = it.id })
                inRated -> RatedScreen(vm, onBack = { inRated = false }, onOpen = { vm.selectedId.value = it.id })
                else -> ShelfScreen(vm, onOpenSettings = { vm.inSettings.value = true }, onOpenGame = { vm.selectedId.value = it.id },
                    onOpenRated = { inRated = true }, onOpenRandom = { inRandom = true }, onOpenStats = { inStats = true },
                    onOpenAchievements = { inAch = true })
            }
            if (inRandom) com.repisa.app.ui.RandomPicker(vm, onClose = { inRandom = false }, onOpen = { vm.selectedId.value = it.id })
            selected?.let { DetailScreen(it, vm, onClose = { vm.selectedId.value = null }, focus = detailFocus,
                onFocusInside = { detailHasFocus = it }) }
        }
        val onboarding by vm.onboarding.collectAsState()
        if (onboarding && !inSettings) com.repisa.app.ui.OnboardingScreen(vm, openSettings = { vm.inSettings.value = true },
            onDone = { vm.finishOnboarding(withTour = it) })
        // Tutorial: cada paso abre la pantalla donde está lo que explica (la repisa o Ajustes).
        val tour by vm.tour.collectAsState()
        tour?.let { step ->
            val screen = com.repisa.app.ui.Tour.steps[step].screen
            LaunchedEffect(step) {
                inStats = false; inAch = false; inRated = false; inRandom = false; vm.selectedId.value = null
                vm.inSettings.value = screen == com.repisa.app.ui.TourScreen.SETTINGS
            }
            com.repisa.app.ui.TourOverlay(step, onStep = { vm.tour.value = it }, onClose = { vm.endTour() })
        }
        val launching by vm.launching.collectAsState()
        launching?.let { r ->
            androidx.activity.compose.BackHandler { vm.finishLaunchAnimation() }
            com.repisa.app.ui.LaunchAnimation(r.game, r.kind, onFinish = { vm.finishLaunchAnimation() })
        }
        calendar?.let { sample -> com.repisa.app.ui.PlayCalendar(vm, sample, onClose = { vm.calendar.value = null }) }
        // «Mis consolas»: elegir una vuelve a la repisa con solo sus juegos.
        if (consolesRoom) com.repisa.app.ui.ConsolesRoom(vm, onClose = { vm.consolesRoom.value = false }, onPick = { id ->
            vm.consolesRoom.value = false; inStats = false; vm.setConsoleFilter(id)
        })
        wrapped?.let { sample -> com.repisa.app.ui.WrappedScreen(vm, sample, onClose = { vm.wrapped.value = null }) }
        // Ficha de precios de un juego de la lista de deseos (desde su repisa o el calendario).
        com.repisa.app.ui.WishDetail(vm)
        if (screensaver) com.repisa.app.ui.Screensaver(vm, onClose = { vm.screensaver.value = false; vm.poke() })
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp))
        // «¡Logro conseguido!» al volver de jugar (abajo en el centro, de uno en uno).
        AchievementToastHost(vm)
        update?.let { r -> com.repisa.app.ui.UpdateDialog(r, updateProgress, onUpdate = { vm.installUpdate() },
            onLater = { vm.updateLater() }, onSkip = { vm.skipUpdate() }) }
        // Teclado del mando (encima de todo, también de las ventanas flotantes).
        com.repisa.app.ui.PadKeyboardHost()
    }
}

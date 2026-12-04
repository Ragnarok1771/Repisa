package com.repisa.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Joystick derecho como rueda: desplaza la lista que hay en pantalla, más rápido cuanto más inclinado. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StickScrollerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun speedCurve() {
        assertEquals(0f, StickScroller.speedDpPerSec(0.1f), 0f)            // zona muerta: no se mueve solo
        assertEquals(0f, StickScroller.speedDpPerSec(-0.1f), 0f)
        val slow = StickScroller.speedDpPerSec(0.3f)
        val mid = StickScroller.speedDpPerSec(0.6f)
        val full = StickScroller.speedDpPerSec(1f)
        assertTrue("poco inclinado = despacio ($slow)", slow in 25f..80f)
        assertTrue(mid > slow * 3 && full > mid * 2)
        assertEquals(1100f, full, 1f)                                      // a tope ≈ dos pantallas de la Thor por segundo
        assertEquals(full, StickScroller.speedDpPerSec(-1f), 0f)           // arriba, igual de rápido
    }

    @Test fun scrollsTheListUnderTheCenterBothWays() {
        lateinit var state: LazyListState
        compose.setContent {
            state = rememberLazyListState()
            LazyColumn(Modifier.fillMaxSize(), state = state) {
                items(200) { Text("Juego $it", Modifier.height(48.dp)) }
            }
        }
        compose.waitForIdle()
        val scroller = StickScroller(compose.activity.window.decorView)
        fun pos() = state.firstVisibleItemIndex * 100_000 + state.firstVisibleItemScrollOffset
        val p0 = pos()
        compose.runOnUiThread { repeat(10) { scroller.scrollBy(60f) } }
        compose.waitForIdle()
        val p1 = pos()
        assertTrue("Abajo debe bajar la lista ($p0 → $p1)", p1 > p0)
        compose.runOnUiThread { repeat(10) { scroller.scrollBy(-60f) } }
        compose.waitForIdle()
        assertTrue("Arriba debe subirla", pos() < p1)
    }
}

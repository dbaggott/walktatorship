package app.dnbg.walktatorship

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import app.dnbg.walktatorship.counting.LAUREL_STEPS
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Looks at the laurel of the virtue box as it is drawn, over time. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RewindingLaurelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var shown: @Composable () -> Unit by mutableStateOf({})

    private fun show(content: @Composable () -> Unit) {
        compose.runOnUiThread {
            shown = { Box(Modifier.testTag("drawn")) { content() } }
            Snapshot.sendApplyNotifications()
        }
    }

    private fun start() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            AppTheme { Surface(color = MaterialTheme.colorScheme.surfaceContainer) { shown() } }
        }
    }

    /** Draws the view itself, as capturing an image waits for the clock, which is held here. */
    private fun drawn(): Bitmap {
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        val at = compose.onNodeWithTag("drawn").fetchSemanticsNode().boundsInRoot
        val view = compose.activity.findViewById<View>(android.R.id.content)
        val all = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(all)) }
        return Bitmap.createBitmap(all, at.left.toInt(), at.top.toInt(), at.width.toInt(), at.height.toInt())
    }

    /** The laurel as it is when nothing moves. */
    private fun still(step: Int): Bitmap {
        show { LaurelPin(Rank.CITIZEN, step, BOX_PIN) }
        return drawn()
    }

    private fun play(step: Int, moves: Boolean = true) {
        show { RewindingLaurel(Rank.CITIZEN, step, moves) }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun assertLooks(expected: Bitmap) = assertTrue(drawn().sameAs(expected))

    @Test
    fun itRewindsFromCompleteAndEndsAtTheStepAfterAGlimmer() {
        start()
        val complete = still(LAUREL_STEPS)
        val now = still(4)
        play(4)

        pass(800)
        assertLooks(complete)

        // Complete for 1 s, and then 14 steps back in less than 2 s.
        pass(1000)
        val between = drawn()
        assertFalse(between.sameAs(complete))
        assertFalse(between.sameAs(now))
        pass(1100)
        // Into the first of the two glimmers.
        pass(300)
        assertFalse(drawn().sameAs(now))
        pass(2000)
        assertLooks(now)

        compose.onNodeWithTag("drawn").performClick()
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        pass(500)
        assertLooks(complete)
    }

    @Test
    fun withNoVirtueItGoesBackToOutlinesAndTheFirstPairGlimmers() {
        start()
        val none = still(0)
        play(0)

        // 1 s complete, 2 s back, and half of a glimmer.
        pass(3450)
        assertFalse(drawn().sameAs(none))
        pass(2000)
        assertLooks(none)
    }

    @Test
    fun aCompleteLaurelStaysComplete() {
        start()
        val complete = still(LAUREL_STEPS)
        play(LAUREL_STEPS)

        repeat(12) {
            pass(400)
            assertLooks(complete)
        }
    }

    @Test
    fun withAnimationsOffItShowsTheStepAtOnce() {
        start()
        val now = still(8)
        play(8, moves = false)

        assertLooks(now)
        compose.onNodeWithTag("drawn").performClick()
        pass(1500)
        assertLooks(now)
    }
}

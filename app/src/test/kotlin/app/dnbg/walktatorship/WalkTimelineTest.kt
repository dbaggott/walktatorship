package app.dnbg.walktatorship

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Stamp
import app.dnbg.walktatorship.counting.addWalk
import java.time.Duration
import java.time.Instant
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Looks at the timeline as it is drawn, where a dp is a pixel. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WalkTimelineTest {
    @get:Rule
    val compose = createComposeRule()

    private val now = Instant.parse("2026-12-27T12:00:00Z")
    private var barColor = 0
    private var surfaceColor = 0

    private fun Ledger.stamped(count: Int, at: Instant = now): Ledger =
        (1..count).fold(copy(stamps = stamps + List(count) { Stamp.PERMIT })) { ledger, _ -> ledger.useStamp(at) }

    private fun draw(ledger: Ledger) = draw(timeline(ledger, now))

    private fun draw(timeline: Timeline): Bitmap {
        compose.setContent {
            AppTheme {
                barColor = MaterialTheme.colorScheme.primary.toArgb()
                surfaceColor = MaterialTheme.colorScheme.surface.toArgb()
                Box(Modifier.width(WIDTH.dp).background(MaterialTheme.colorScheme.surface).testTag("drawn")) {
                    WalkTimeline(timeline)
                }
            }
        }
        return compose.onNodeWithTag("drawn").captureToImage().asAndroidBitmap()
    }

    /** The rows that have some of a bar, in the column at [x], give or take the smoothing of edges. */
    private fun Bitmap.barRows(x: Int) = (0 until height).filter { isBar(getPixel(x, it)) }

    private fun isBar(pixel: Int) =
        listOf(16, 8, 0).all { abs((pixel shr it and 0xff) - (barColor shr it and 0xff)) <= 8 }

    /** The column through the middle of a bar with [days] of the 5 left. */
    private fun column(days: Int) = (WIDTH - BAR) * days / 5 + BAR / 2

    private fun nothingIsBelowTheFloor(drawn: Bitmap) {
        for (x in 0 until drawn.width) {
            assertTrue("a bar below the floor at $x", drawn.barRows(x).all { it < FLOOR })
        }
    }

    /** A walk with 3 days left, and stamps just used, which have all 5. */
    private fun walkAndStamps(stamps: Int) = draw(
        Ledger(permitsSince = listOf(now))
            .addWalk(30, now - Duration.ofDays(2), now, perMinute = 4, lasts = Duration.ofDays(5))
            .stamped(stamps),
    )

    private fun theWalkStillShows(stamps: Int) {
        val drawn = walkAndStamps(stamps)
        nothingIsBelowTheFloor(drawn)
        // 120 minutes of the walk beside 30 for each stamp, in about 44 dp.
        val expected = 44 * 120 / maxOf(30 * stamps, 120)
        val rows = drawn.barRows(column(3)).size
        assertTrue("the walk's bar is $rows high, not about $expected", rows >= expected * 3 / 4)
    }

    @Test
    fun sixStampsAtOnceLeaveTheWalksTheirHeight() = theWalkStillShows(6)

    @Test
    fun eightStampsAtOnceLeaveTheWalksTheirHeight() = theWalkStillShows(8)

    @Test
    fun nineStampsAtOnceStayInTheGraph() = theWalkStillShows(9)

    @Test
    fun stampsAnHourApartLeaveTheWalksTheirHeight() {
        var ledger = Ledger(permitsSince = listOf(now))
            .addWalk(30, now - Duration.ofDays(2), now, perMinute = 4, lasts = Duration.ofDays(5))
        for (hoursAgo in 0 until 9) ledger = ledger.stamped(1, now - Duration.ofHours(hoursAgo.toLong()))
        val drawn = draw(ledger)
        nothingIsBelowTheFloor(drawn)
        // No pile of stamps is higher than the walk, so it has the whole scale.
        val rows = drawn.barRows(column(3)).size
        assertTrue("the walk's bar is $rows high", rows >= 33)
    }

    @Test
    fun barsHaveNothingAboveThemWhereverTheirMinutesCameFrom() {
        val bars = Source.entries.mapIndexed { i, source ->
            Bar(Duration.ofDays(i + 1L), 60, 60, source)
        }
        val drawn = draw(Timeline(Duration.ofHours(120), bars))
        // Each is as high as the scale, and above it is only the paper.
        for (days in 1..3) {
            val rows = drawn.barRows(column(days))
            assertTrue("the bar at day $days is $rows", rows.first() <= 5 && rows.size >= 55)
            for (y in 0 until rows.first() - 1) {
                for (x in column(days) - BAR..column(days) + BAR) {
                    assertEquals("something above the bar at $x, $y", surfaceColor, drawn.getPixel(x, y))
                }
            }
        }
    }

    @Test
    fun aClimbOfPileUponPileStaysInTheGraph() {
        // Each bar overlaps the one before and is too high to fit under it, so they climb.
        var below = 0
        var top = 0
        val bars = (0 until 30).map { i ->
            val earned = below + 1
            below = top
            top += earned
            Bar(Duration.ofHours(3L * i + 3), earned, earned, Source.WALK)
        }
        val drawn = draw(Timeline(Duration.ofHours(120), bars))
        nothingIsBelowTheFloor(drawn)
        bars.forEachIndexed { i, bar ->
            val middle = ((WIDTH - BAR) * bar.timeLeft.toHours() / 120).toInt() + BAR / 2
            assertTrue("bar $i is off the graph", drawn.barRows(middle).isNotEmpty())
        }
    }

    private companion object {
        /** The width of the form on a phone 360 dp wide. */
        const val WIDTH = 292
        const val BAR = 5
        const val FLOOR = 63
    }
}

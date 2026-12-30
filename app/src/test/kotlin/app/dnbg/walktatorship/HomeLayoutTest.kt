package app.dnbg.walktatorship

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Sacrifice
import app.dnbg.walktatorship.counting.Virtue
import app.dnbg.walktatorship.counting.makePledge
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** How the top of Home is laid out, with text measured as on a phone 360 dp wide, where a dp is a pixel. High, so that nothing is off it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1600dp-mdpi")
class HomeLayoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun change(changed: (Ledger) -> Ledger) {
        LedgerStore(compose.activity).update(changed)
        compose.waitForIdle()
    }

    private fun bounds(tag: String): Rect =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** As a Distinguished Strider, who has the longest name that is to fit on one line. */
    private fun strider() = change {
        it.copy(permitsSince = List(7) { Instant.now().minus(10, ChronoUnit.DAYS) }, virtue = Virtue(daysMet = 1))
    }

    private fun minutes(total: Int) = change {
        it.copy(walks = it.walks.map { walk -> walk.copy(earned = total) })
    }

    @Test
    fun theRankIsOnOneLineBesideThePinAndTheTimelineBelowBoth() {
        strider()

        val laurel = bounds("laurel")
        val rank = bounds("rank")
        assertTrue("the rank is ${rank.height} high", rank.height <= 30)
        assertTrue(rank.left >= laurel.right)
        assertTrue(bounds("balance").left >= laurel.right)
        assertTrue(bounds("timeline").top >= laurel.bottom)
        assertEquals(292f, bounds("timeline").width, 1f)
    }

    @Test
    fun thePinHasAboutAsMuchRoomOnBothSides() {
        strider()

        val laurel = bounds("laurel")
        // From the edge of the box to the laurel, and from the laurel to the rank.
        assertEquals(laurel.left - SCREEN_EDGE.value, bounds("rank").left - laurel.right, 2f)
    }

    @Test
    fun fourDigitsStandBesideTheirWords() {
        strider()
        minutes(2260)

        assertTrue(bounds("balance").right <= bounds("unit").left)
        assertTrue(bounds("balance").height >= 40)
        assertTrue(bounds("unit").right <= 360 - 34)
    }

    @Test
    fun withLargeTextNothingOverlaps() {
        RuntimeEnvironment.setFontScale(2f)
        compose.activityRule.scenario.recreate()
        strider()
        minutes(2260)

        assertTrue(!bounds("rank").overlaps(bounds("laurel")))
        assertTrue(!bounds("balance").overlaps(bounds("laurel")))
        assertTrue(!bounds("balance").overlaps(bounds("unit")))
        assertTrue(bounds("timeline").top >= bounds("unit").bottom)
        assertTrue(bounds("unit").right <= 360 - 34)
    }

    @Test
    @Config(qualifiers = "w411dp")
    fun theIconOfAPledgeTakesNoRoomAndLeavesTheNameOnOneLine() {
        strider()
        val before = bounds("timeline")

        pledged()

        assertEquals(before, bounds("timeline"))
        assertTrue(bounds("rank").height <= 30)
        assertTrue(!bounds("pledged").overlaps(bounds("rank")))
        assertTrue(!bounds("pledged").overlaps(bounds("unit")))
    }

    @Test
    fun onANarrowPhoneTheLongestNameKeepsClearOfTheIcon() {
        strider()

        pledged()

        assertTrue(!bounds("pledged").overlaps(bounds("rank")))
    }

    @Test
    fun withLargeTextTheIconOfAPledgeOverlapsNothing() {
        for (scale in listOf(1.15f, 1.3f, 1.5f, 2f)) {
            RuntimeEnvironment.setFontScale(scale)
            compose.activityRule.scenario.recreate()
            strider()
            minutes(2260)
            pledged()

            for (other in listOf("laurel", "rank", "balance", "unit")) {
                assertTrue("$other at $scale", !bounds("pledged").overlaps(bounds(other)))
            }
        }
    }

    private fun pledged() {
        change { it.makePledge(20, Duration.ofDays(2), Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)
    }

    @Test
    fun theRankStillOpensTheRanksWhileAppsAreBlocked() {
        blocked()

        compose.onNodeWithTag("rank").performClick()

        compose.onNodeWithTag("tab ${Tab.PERMITS.name}").assertIsSelected()
    }

    @Test
    fun thePinStillOpensTheRanksWhileAppsAreBlocked() {
        blocked()

        compose.onNodeWithTag("laurel").performClick()

        compose.onNodeWithTag("tab ${Tab.PERMITS.name}").assertIsSelected()
    }

    /** By a sacrifice, which blocks apps whatever is set up. */
    private fun blocked() {
        change {
            val now = Instant.now()
            it.copy(sacrifice = Sacrifice(now, now.plus(1, ChronoUnit.DAYS)))
        }
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithTag("blocked").assertExists()
    }
}

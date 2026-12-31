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
    @get:Rule(order = 0)
    val introduced = Introduced()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private fun change(changed: (Ledger) -> Ledger) {
        LedgerStore(compose.activity).update(changed)
        compose.waitForIdle()
    }

    private fun bounds(tag: String): Rect =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** As a Distinguished Strider, who has the longest name that is to fit on one line, or with fewer [permits]. */
    private fun strider(permits: Int = 7) = change {
        it.copy(permitsSince = List(permits) { Instant.now().minus(10, ChronoUnit.DAYS) }, virtue = Virtue(daysMet = 1))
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
    fun aPledgeMovesNothingAndItsIconOverlapsNothing() = pledgeAt(360)

    @Test
    @Config(qualifiers = "w320dp-h1600dp-mdpi")
    fun aPledgeMovesNothingOnANarrowPhone() = pledgeAt(320)

    @Test
    @Config(qualifiers = "w411dp-h1600dp-mdpi")
    fun aPledgeMovesNothingOnAWidePhone() = pledgeAt(411)

    /** For the two longest names, at several sizes of text. */
    private fun pledgeAt(width: Int) {
        for (scale in listOf(1f, 1.15f, 1.3f, 1.5f, 2f)) {
            RuntimeEnvironment.setFontScale(scale)
            compose.activityRule.scenario.recreate()
            for (permits in listOf(6, 7)) {
                val at = "with $permits permits at $width and $scale"
                change { Ledger(walks = it.walks) }
                strider(permits)
                minutes(2260)
                compose.mainClock.advanceTimeBy(1500)
                val before = listOf("laurel", "rank", "balance", "unit", "timeline").associateWith(::bounds)

                pledged()

                for ((tag, was) in before) {
                    val now = bounds(tag)
                    assertEquals("$tag $at", was.top, now.top, 0f)
                    assertEquals("$tag $at", was.height, now.height, 0f)
                    // Large letters leave some room above them in their line, which the box of the icon may reach into.
                    val letters = if (tag == "unit") Rect(now.left, now.top + 4, now.right, now.bottom) else now
                    if (tag != "timeline") assertTrue("$tag $at", !bounds("pledged").overlaps(letters))
                }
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

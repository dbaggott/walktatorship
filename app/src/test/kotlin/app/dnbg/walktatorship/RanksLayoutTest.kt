package app.dnbg.walktatorship

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import app.dnbg.walktatorship.counting.Virtue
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

/** How the top of Ranks is laid out, with text measured as on a phone 360 dp wide, where a dp is a pixel. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1600dp-mdpi")
class RanksLayoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun bounds(tag: String): Rect =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** Opens Ranks with the rank of [permit] and a virtue of three digits. */
    private fun open(permit: Int) {
        LedgerStore(compose.activity).update {
            it.copy(
                permitsSince = List(permit) { Instant.now().minus(10, ChronoUnit.DAYS) },
                virtue = Virtue(daysMet = 888),
            )
        }
        compose.waitForIdle()
        compose.onNodeWithTag("tab ${Tab.PERMITS.name}").performClick()
    }

    @Test
    fun aDistinguishedStriderAndThreeDigitsStandBesideEachOther() {
        open(7)

        val laurel = bounds("laurel")
        val name = bounds("name")
        val virtue = bounds("virtue")
        assertTrue(laurel.right <= name.left)
        assertTrue(name.right <= virtue.left)
        assertTrue(virtue.right <= 360 - 34)
        assertTrue("the name is ${name.height} high", name.height <= 60)
        assertTrue(virtue.top < laurel.bottom)
    }

    @Test
    fun allSevenPassedBadgesFitInOneRow() {
        open(8)

        val badges = (1..7).map { bounds("past $it") }
        assertEquals(1, badges.map { it.top }.distinct().size)
        assertTrue(badges.all { it.width >= 46 })
        assertTrue(badges.last().right <= 360 - 16)
    }

    @Test
    fun withLargeTextNothingOverlaps() {
        RuntimeEnvironment.setFontScale(2f)
        compose.activityRule.scenario.recreate()
        open(7)

        val name = bounds("name")
        assertTrue(!name.overlaps(bounds("laurel")))
        assertTrue(!name.overlaps(bounds("virtue")))
        assertTrue(!bounds("virtue").overlaps(bounds("laurel")))
        assertTrue(bounds("virtue").right <= 360 - 34)
    }
}

package app.dnbg.walktatorship

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
    @get:Rule(order = 0)
    val introduced = Introduced()

    @get:Rule(order = 1)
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
        val name = within(7, "name").translate(bounds("permit 7").topLeft)
        val virtue = bounds("virtue")
        assertTrue(laurel.right <= name.left)
        assertTrue(name.right <= virtue.left)
        assertTrue(virtue.right <= 360 - 34)
        assertTrue("the name is ${name.height} high", name.height <= 32)
        assertTrue(virtue.top < laurel.bottom)
    }

    /** Where [tag] is on the form of the rank of [permit], from its top left. */
    private fun within(permit: Int, tag: String): Rect {
        val form = "permit $permit"
        val node = compose.onNode(hasTestTag(tag) and hasAnyAncestor(hasTestTag(form)), useUnmergedTree = true)
        val origin = bounds(form).topLeft
        return node.fetchSemanticsNode().boundsInRoot.translate(-origin.x, -origin.y)
    }

    @Test
    fun aLockedRankHasItsBadgeAndNameAsFarLeftAsTheRankHeld() {
        open(5)

        val laurel = within(5, "laurel")
        val name = within(5, "name")
        for (number in 6..8) {
            val badge = within(number, "badge")
            val other = within(number, "name")
            assertEquals(laurel.center.x, badge.center.x)
            assertEquals(name.left, other.left)
            assertEquals(badge.center.y, other.center.y, 1f)
            assertTrue("name $number is ${other.height} high", other.height <= 32)
        }
    }

    @Test
    fun aLockedRankWithOneLineSaidOfItIsAbout140High() {
        open(5)

        val high = bounds("permit 8").height
        assertTrue("it is $high high", high in 134f..146f)
    }

    /** The middle of what is printed on [tag], from the top of the screen. */
    private fun inkMiddle(tag: String): Float {
        val image = compose.onNodeWithTag(tag, useUnmergedTree = true).captureToImage().asAndroidBitmap()
        val paper = image.getPixel(0, 0)
        val rows = (0 until image.height).filter { y -> (0 until image.width).any { image.getPixel(it, y) != paper } }
        return bounds(tag).top + (rows.first() + rows.last() + 1) / 2f
    }

    @Test
    fun theVirtueNumberAndItsWordAreCenteredOnTheBadge() {
        open(5)

        assertEquals(bounds("laurel").center.y, inkMiddle("virtue"), 1.5f)
    }

    @Test
    fun withLargeTextTheVirtueNumberStaysCenteredOnTheBadge() {
        RuntimeEnvironment.setFontScale(2f)
        compose.activityRule.scenario.recreate()
        open(5)

        assertEquals(bounds("laurel").center.y, inkMiddle("virtue"), 2f)
    }

    @Test
    fun withLargeTextTheLockedRanksDoNotOverlap() {
        RuntimeEnvironment.setFontScale(2f)
        compose.activityRule.scenario.recreate()
        open(5)

        for (number in 6..8) {
            compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit $number"))
            val badge = within(number, "badge")
            val name = within(number, "name")
            assertTrue(!name.overlaps(badge))
            assertTrue(within(number, "locked").top >= maxOf(name.bottom, badge.bottom))
        }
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

        val name = within(7, "name").translate(bounds("permit 7").topLeft)
        assertTrue(!name.overlaps(bounds("laurel")))
        assertTrue(!name.overlaps(bounds("virtue")))
        assertTrue(!bounds("virtue").overlaps(bounds("laurel")))
        assertTrue(bounds("virtue").right <= 360 - 34)
    }
}

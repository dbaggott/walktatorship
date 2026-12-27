package app.dnbg.walktatorship

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int) = compose.activity.getString(id)

    private fun tap(id: Int) = compose.onNodeWithText(text(id)).performClick()

    /** Taps what may be further down than a small screen shows. */
    private fun scrollAndTap(id: Int) {
        compose.onNodeWithTag("home").performScrollToNode(hasText(text(id)))
        tap(id)
    }

    private fun scrollTo(tag: String) = compose.onNodeWithTag("home").performScrollToNode(hasTestTag(tag))

    private fun confirm() = compose.onNodeWithTag("confirm").performClick()

    private fun addWalk(minutes: String) {
        scrollAndTap(R.string.add_walk)
        compose.onNodeWithTag("length").performTextInput(minutes)
        confirm()
    }

    private fun balanceIs(minutes: Int) {
        scrollTo("balance")
        compose.onNodeWithTag("balance").assertTextEquals("$minutes")
    }

    private fun meterIs(full: Float) {
        scrollTo("meter")
        compose.onNodeWithTag("meter").assertRangeInfoEquals(ProgressBarRangeInfo(full, 0f..1f))
    }

    @Test
    fun opensWithNothingToUse() {
        balanceIs(0)
        meterIs(0f)
        scrollTo("timeline")
        compose.onNodeWithText(text(R.string.timeline_empty)).assertExists()
        scrollTo("next")
        compose.onNodeWithText(text(R.string.tagline)).assertIsDisplayed()
        compose.onNodeWithTag("home").performScrollToNode(hasText(text(R.string.use_minutes)))
        compose.onNodeWithText(text(R.string.use_minutes)).assertIsNotEnabled()
    }

    @Test
    fun aWalkAddedByHandCanBeUsedAndDeleted() {
        addWalk("30")
        balanceIs(60)
        meterIs(0.5f)
        compose.onNodeWithText(text(R.string.timeline_empty)).assertDoesNotExist()
        scrollTo("next")
        compose.onNodeWithTag("next").assertTextContains("60 minutes run out next", substring = true)

        scrollAndTap(R.string.use_minutes)
        compose.onNodeWithTag("use").performTextInput("61")
        compose.onNodeWithTag("confirm").assertIsNotEnabled()
        compose.onNodeWithTag("use").performTextReplacement("25")
        confirm()
        balanceIs(35)
        meterIs(35 / 120f)

        scrollAndTap(R.string.delete)
        confirm()
        balanceIs(0)
    }

    @Test
    fun theDayAndTimeAWalkEndedCanBePicked() {
        scrollAndTap(R.string.add_walk)
        compose.onNodeWithTag("length").performTextInput("30")
        compose.onNodeWithTag("day").performClick()
        tap(R.string.ok)
        compose.onNodeWithTag("time").performClick()
        tap(R.string.ok)
        confirm()
        balanceIs(60)
    }

    @Test
    fun everythingIsStillThereAfterTheAppIsOpenedAgain() {
        scrollAndTap(R.string.change_numbers)
        compose.onNodeWithTag("rate").performTextReplacement("3")
        compose.onNodeWithTag("hours").performTextReplacement("24")
        confirm()
        addWalk("10")
        val saved = LedgerStore(compose.activity).load()

        compose.activityRule.scenario.recreate()

        balanceIs(30)
        assertEquals(3, saved.rules.screenMinutesPerMinuteWalked)
        assertEquals(24, saved.rules.hoursToUse)
        assertEquals(saved, LedgerStore(compose.activity).load())
    }
}

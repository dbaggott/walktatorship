package app.dnbg.walktatorship

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

    private fun confirm() = compose.onNodeWithTag("confirm").performClick()

    private fun addWalk(minutes: String) {
        tap(R.string.add_walk)
        compose.onNodeWithTag("length").performTextInput(minutes)
        confirm()
    }

    private fun balanceIs(minutes: Int) = compose.onNodeWithTag("balance").assertTextEquals("$minutes")

    @Test
    fun opensWithNothingToUse() {
        balanceIs(0)
        compose.onNodeWithText(text(R.string.tagline)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.use_minutes)).assertIsNotEnabled()
    }

    @Test
    fun aWalkAddedByHandCanBeUsedAndDeleted() {
        addWalk("30")
        balanceIs(60)
        compose.onNodeWithTag("next").assertTextContains("60 minutes run out next", substring = true)

        tap(R.string.use_minutes)
        compose.onNodeWithTag("use").performTextInput("61")
        compose.onNodeWithTag("confirm").assertIsNotEnabled()
        compose.onNodeWithTag("use").performTextReplacement("25")
        confirm()
        balanceIs(35)

        tap(R.string.delete)
        confirm()
        balanceIs(0)
    }

    @Test
    fun theDayAndTimeAWalkEndedCanBePicked() {
        tap(R.string.add_walk)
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
        tap(R.string.change_numbers)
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

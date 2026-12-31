package app.dnbg.walktatorship

import android.Manifest
import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.provider.Settings
import androidx.activity.ComponentDialog
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.PLEDGE_FREE
import app.dnbg.walktatorship.counting.PLEDGE_LENGTHS
import app.dnbg.walktatorship.counting.Sacrifice
import app.dnbg.walktatorship.counting.Stamp
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Steps
import app.dnbg.walktatorship.counting.Virtue
import app.dnbg.walktatorship.counting.Stretch
import app.dnbg.walktatorship.counting.weekOf
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.makePledge
import app.dnbg.walktatorship.counting.startRest
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.takeOn
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowSensor

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule(order = 0)
    val introduced = Introduced()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int) = compose.activity.getString(id)

    private fun tap(id: Int) = compose.onNodeWithText(text(id)).performClick()

    private fun open(tab: Tab) = compose.onNodeWithTag("tab ${tab.name}").performClick()

    private fun scrollTo(tag: String, on: Tab = Tab.HOME) =
        compose.onNodeWithTag(on.name.lowercase()).performScrollToNode(hasTestTag(tag))

    private fun scrollToRow(row: SemanticsMatcher) = compose.onNodeWithTag("walks").performScrollToNode(row)

    private fun confirm() = compose.onNodeWithTag("confirm").performClick()

    /** Saves a walk of the hour before, as the app does when it notices one. */
    private fun walk(minutes: Int, daysAgo: Long = 0, steps: Int? = null) {
        val last = Instant.now().minus(daysAgo * 24 + 1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES)
        LedgerStore(compose.activity).update {
            it.count(Stretch(last.minus(minutes - 1L, ChronoUnit.MINUTES), last, minutes, steps))
        }
        compose.waitForIdle()
    }

    private fun balanceIs(minutes: Int) {
        scrollTo("balance")
        compose.onNodeWithTag("balance").assertTextEquals("$minutes")
    }

    private fun ledger() = LedgerStore(compose.activity).load()

    private fun change(changed: (Ledger) -> Ledger) {
        LedgerStore(compose.activity).update(changed)
        compose.waitForIdle()
    }

    /** As if the permits held were granted a few days ago, so that walks of two days count. */
    private fun holding(permit: Int, daysAgo: Long = 3) = change {
        val since = Instant.now().minus(daysAgo, ChronoUnit.DAYS)
        it.copy(permitsSince = List(permit) { since }, shortAt = since)
    }

    /** Opens the declaration on the application, and attests it. */
    private fun apply() {
        scrollTo("goals")
        compose.onNodeWithTag("apply").performScrollTo().performClick()
        tap(R.string.attest)
    }

    private fun sheetHas(stamps: String) {
        open(Tab.STAMPS)
        compose.onNodeWithTag("sheet").assertContentDescriptionEquals(stamps)
    }

    private fun tapNotification(flags: Int = 0) {
        val tapped = shadowOf(openFromNotification(compose.activity)).savedIntent
        compose.activityRule.scenario.onActivity {
            InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, Intent(tapped).addFlags(flags))
        }
        compose.waitForIdle()
    }

    private fun isOn(tab: Tab) = compose.onNodeWithTag("tab ${tab.name}").assertIsSelected()

    @Test
    fun aNotificationLeadsHomeAndClosesWhatWasOpen() {
        open(Tab.STAMPS)
        compose.onNodeWithTag("use").performClick()

        tapNotification()

        isOn(Tab.HOME)
        compose.onNodeWithTag("confirm").assertDoesNotExist()
        open(Tab.WALKS)
        tapNotification()
        isOn(Tab.HOME)
    }

    @Test
    fun theLastTabStaysWhenTheScreenIsMadeAnew() {
        open(Tab.WALKS)
        compose.activityRule.scenario.recreate()
        isOn(Tab.WALKS)
    }

    @Test
    fun openingFromTheRecentAppsIsNoTapOnANotification() {
        open(Tab.WALKS)
        tapNotification(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)
        isOn(Tab.WALKS)
    }

    @Test
    fun opensOnTheLastTabAlsoAfterBeingClosed() {
        open(Tab.PERMITS)
        compose.waitForIdle()
        compose.activityRule.scenario.close()
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitForIdle()
            isOn(Tab.PERMITS)
        }
        val tapped = shadowOf(openFromNotification(ApplicationProvider.getApplicationContext())).savedIntent
        ActivityScenario.launch<MainActivity>(tapped).use {
            compose.waitForIdle()
            isOn(Tab.HOME)
        }
    }

    @Test
    fun aRationIsDonatedOnlyOnceConfirmedAndGivesVirtueButNoMinutes() {
        open(Tab.STAMPS)
        compose.onNodeWithTag("donate").performScrollTo().performClick()
        assertEquals(1, ledger().stamps.size)
        confirm()

        compose.onNodeWithText(text(R.string.receipt_title)).assertExists()
        compose.onNodeWithTag("understood").performClick()
        compose.onNodeWithText(text(R.string.receipt_title)).assertDoesNotExist()
        compose.onNodeWithTag("donate").assertIsNotEnabled()
        assertEquals(3, ledger().virtue.total)
        open(Tab.HOME)
        balanceIs(60)
        open(Tab.PERMITS)
        compose.onNodeWithText("Rations donated: 1").assertDoesNotExist()
        compose.onNodeWithContentDescription("Virtue: 3").performClick()
        compose.onNodeWithText("Virtue: 3").assertExists()
        compose.onNodeWithText("Rations donated: 1").assertExists()
    }

    @Test
    fun theLaurelSaysHowFarItHasGrownAndATapOnItOpensTheRanks() {
        compose.onNodeWithContentDescription("Laurel of virtue: no leaves yet.").assertExists()
        change { it.copy(virtue = Virtue(donated = 12)) }

        compose.onNodeWithContentDescription("Laurel of virtue: grown 5 of 18 steps.").performClick()

        isOn(Tab.PERMITS)
    }

    @Test
    fun theVirtueNumberIsAButtonThatShowsWhatEarnedIt() {
        open(Tab.PERMITS)
        val number = compose.onNodeWithTag("virtue")
        number.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        number.assert(SemanticsMatcher("opens it") { it.config[SemanticsActions.OnClick].label == "show what earned it" })
        compose.onNodeWithText("Pledges kept").assertDoesNotExist()

        number.performClick()
        compose.onNodeWithText("Virtue: 0").assertExists()
        compose.onNodeWithText("Pledges kept").assertExists()
        // The one among the ranks, and the one in the box.
        compose.onAllNodesWithContentDescription("Laurel of virtue: no leaves yet.").assertCountEquals(2)
        compose.onNodeWithTag("understood").performClick()

        compose.onNodeWithText("Pledges kept").assertDoesNotExist()
    }

    @Test
    fun aPassedRankIsABadgeThatGivesItsNameAndMottoOnATap() {
        open(Tab.PERMITS)
        compose.onNodeWithTag("past").assertDoesNotExist()
        holding(3)
        compose.onNodeWithTag("past 3").assertDoesNotExist()
        compose.onNodeWithText("Resident").assertDoesNotExist()
        val badge = compose.onNodeWithContentDescription("Resident")
        badge.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "held"))

        badge.performClick()

        compose.onNodeWithText("Resident").assertExists()
        compose.onNodeWithText(text(R.string.rank_resident_line)).assertExists()
        compose.onNodeWithTag("understood").performClick()
        compose.onNodeWithText("Resident").assertDoesNotExist()
    }

    @Test
    fun opensWithPermitOneAnHourAndAStamp() {
        compose.onNodeWithText("The Walktatorship").assertIsDisplayed()
        balanceIs(60)
        compose.onNodeWithText("1 ration").assertDoesNotExist()
        scrollTo("goals")
        compose.onNodeWithText("Application: Resident").assertExists()
        compose.onNodeWithText("In the last 7 days, the bearer has completed:").assertExists()
        sheetHas("1 ration")
    }

    @Test
    fun theRankHeldIsNamedBesideTheMinutesAndItsLineOnlyOnTheRanks() {
        holding(3)
        compose.onNodeWithTag("rank").assertTextEquals("Citizen")
        compose.onNodeWithText(text(R.string.rank_citizen_line)).assertDoesNotExist()

        open(Tab.PERMITS)
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 3"))

        compose.onNodeWithText(text(R.string.rank_citizen_line)).assertExists()
        compose.onNodeWithText(text(R.string.current_rank)).assertExists()
    }

    @Test
    fun theRankOnHomeIsAButtonThatOpensTheRanksAtIt() {
        holding(5)
        // Left scrolled to the last rank.
        open(Tab.PERMITS)
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 8"))
        open(Tab.HOME)

        val rank = compose.onNodeWithTag("rank")
        // Without the arrow, which is only seen.
        rank.assertTextEquals("Model Citizen")
        rank.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        rank.assert(SemanticsMatcher("opens Ranks") { it.config[SemanticsActions.OnClick].label == "open Ranks" })
        rank.assertTouchHeightIsEqualTo(48.dp)
        rank.performClick()

        isOn(Tab.PERMITS)
        // From the top, with the badges of the ranks passed over the one held.
        compose.onNodeWithTag("past").assertIsDisplayed()
        compose.onNodeWithTag("permit 5").assertIsDisplayed()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        isOn(Tab.HOME)
    }

    @Test
    fun theBottomBarOpensTheRanksWhereTheyWereLeft() {
        holding(5)
        compose.onNodeWithTag("rank").performClick()
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 8"))
        val top = { compose.onNodeWithTag("permit 8").fetchSemanticsNode().positionInRoot.y }
        val left = top()

        open(Tab.HOME)
        compose.activityRule.scenario.recreate()
        open(Tab.PERMITS)

        assertEquals(left, top(), 1f)
    }

    @Test
    fun theFirstRankOpensTheRanksFromTheTop() {
        compose.onNodeWithTag("rank").performClick()

        compose.onNodeWithTag("permit 1").assertIsDisplayed()
        // The name of the screen, beside the one in the bar at the bottom.
        compose.onAllNodesWithText(text(R.string.ranks)).assertCountEquals(2)
    }

    @Test
    fun aWalkThatWasTooShortDoesNotShowAsProgress() {
        holding(1)
        walk(8)
        scrollTo("goals")
        compose.onNodeWithText("0 of 1").assertExists()

        walk(10, daysAgo = 1)

        compose.onNodeWithText("1 of 1").assertExists()
    }

    @Test
    fun homeSaysThatItIsCalibratingBeforeTheThirdDay() {
        for (day in 1L..2) walk(10, daysAgo = day, steps = 1000)
        scrollTo("walking")

        compose.onNodeWithText("Calibrating").assertExists()
        compose.onNodeWithContentDescription("Minutes walked: 0. Calibrating, no goal yet.").assertExists()
        compose.onNodeWithText("Nothing on record yet today. The Walktatorship is waiting.").assertDoesNotExist()
        compose.onNodeWithText("EXEMPLARY").assertDoesNotExist()
    }

    @Test
    fun homeSaysThatAGoalOfFewDaysIsStillSettling() {
        for (day in 1L..3) walk(20, daysAgo = day)
        scrollTo("walking")

        compose.onNodeWithContentDescription("Longest walk: 0. Goal 20–22, not met. The goal is still settling.")
            .assertExists()
        compose.onNodeWithText("Nothing on record yet today. The Walktatorship is waiting.").assertExists()
        compose.onNodeWithText("Calibrating").assertDoesNotExist()
    }

    @Test
    fun homeGivesEachMeterItsGoalByItsOwnDays() {
        walk(20, daysAgo = 1)
        for (day in 2L..3) walk(20, daysAgo = day, steps = 2000)
        scrollTo("walking")

        compose.onNodeWithContentDescription("Steps on walks: 0. Calibrating, no goal yet.").assertExists()
        compose.onNodeWithContentDescription("Minutes walked: 0. Goal 20–22, not met. The goal is still settling.")
            .assertExists()
        compose.onNodeWithText("Calibrating").assertDoesNotExist()
    }

    @Test
    fun homeSetsTodaysWalkingBesideItsGoals() {
        for (day in 1L..7) walk(20, daysAgo = day)
        scrollTo("walking")
        compose.onNodeWithContentDescription("Longest walk: 0. Goal 20–22, not met.").assertExists()
        compose.onNodeWithText("Nothing on record yet today. The Walktatorship is waiting.").assertExists()

        change {
            val last = Instant.now().truncatedTo(ChronoUnit.MINUTES)
            it.count(Stretch(last, last, 30))
        }
        scrollTo("walking")

        compose.onNodeWithContentDescription("Minutes walked: 30. Goal 20–22, met and passed.").assertExists()
        compose.onNodeWithText("Beyond the goal. This has been noted in your file.").assertExists()
    }

    @Test
    fun aStampCanBeUsedOnceAsked() {
        open(Tab.STAMPS)
        compose.onNodeWithTag("use").performClick()
        confirm()
        compose.onNodeWithTag("green stamp").assertDoesNotExist()
        compose.onNodeWithTag("use").assertIsNotEnabled()
        compose.onNodeWithTag("sheet").assertContentDescriptionEquals("0 rations")
        open(Tab.HOME)
        balanceIs(90)
    }

    @Test
    fun theAffidavitSaysWhatIsAttestedAndCanBeWithdrawn() {
        holding(3)
        scrollTo("goals")
        compose.onNodeWithTag("apply").performScrollTo().performClick()
        compose.onNodeWithText("Affidavit").assertExists()
        compose.onNodeWithText("only 2 minutes of screen time for every minute walked", substring = true)
            .assertExists()

        tap(R.string.withdraw)

        compose.onNodeWithText("Affidavit").assertDoesNotExist()
        compose.onNodeWithTag("verdict").assertDoesNotExist()
        assertNull(ledger().denied)
    }

    @Test
    fun aDeniedApplicationIsStampedAndCanBeMadeAgain() {
        holding(1)
        walk(20)
        scrollTo("goals")
        compose.onNodeWithTag("apply").performScrollTo().performClick()
        compose.onNodeWithText(text(R.string.attest)).assertExists()
        // Held still from here, to look at the stamp while it is there.
        compose.mainClock.autoAdvance = false
        tap(R.string.attest)
        compose.mainClock.advanceTimeBy(500)

        compose.onNodeWithTag("verdict", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("DENIED").assertExists()

        compose.mainClock.advanceTimeBy(5000)
        compose.mainClock.autoAdvance = true
        compose.onNodeWithTag("verdict").assertDoesNotExist()
        compose.onNodeWithText("Application: Resident").assertExists()
        assertEquals(2, ledger().denied)
        compose.activityRule.scenario.recreate()
        open(Tab.PERMITS)
        // Below the rank held.
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 2"))
        compose.onNodeWithText("DENIED").assertExists()
    }

    @Test
    fun withTheWalkingDoneButTheBalanceNotItIsNotYetAndSaysWhy() {
        holding(1, daysAgo = 2)
        walk(20, daysAgo = 1)
        walk(20)
        scrollTo("goals")
        compose.onNodeWithTag("apply").performScrollTo().performClick()
        compose.onNodeWithText(text(R.string.attest)).assertExists()
        compose.mainClock.autoAdvance = false
        tap(R.string.attest)
        compose.mainClock.advanceTimeBy(500)

        compose.onNodeWithText("NOT YET").assertExists()
        compose.onNodeWithText(text(R.string.not_yet_title)).assertDoesNotExist()

        compose.mainClock.advanceTimeBy(5000)
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText(text(R.string.not_yet_title)).assertExists()
        assertEquals(1, ledger().permit)
        // It stays until it is closed.
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(text(R.string.not_yet_text)).assertExists()
        tap(R.string.understood)
        compose.onNodeWithText(text(R.string.not_yet_title)).assertDoesNotExist()

        open(Tab.PERMITS)
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 2"))
        compose.onNodeWithText("NOT YET").assertExists()
        compose.onNodeWithText("DENIED").assertDoesNotExist()
    }

    @Test
    fun whatWasSavedBeforeTheBalanceWasKeptTrackOfDoesSoFromNow() {
        val since = Instant.now().minus(30, ChronoUnit.DAYS).toEpochMilli()
        val before = Instant.now()
        compose.activity.getSharedPreferences("ledger", 0).edit()
            .putString("ledger", """{"walks":[],"levels":[$since]}""").commit()

        val shortAt = ledger().shortAt!!

        assertTrue(shortAt >= before.truncatedTo(ChronoUnit.MILLIS))
        assertEquals(shortAt.toEpochMilli(), ledger().shortAt!!.toEpochMilli())
    }

    @Test
    fun aGrantedPermitComesIntoForceAndTheNextApplicationSlidesIn() {
        holding(1)
        walk(20, daysAgo = 1)
        walk(20)

        apply()

        // 60 to start with, and two walks of 80. The stamp is kept, not used.
        compose.mainClock.advanceTimeBy(5000)
        balanceIs(220)
        scrollTo("goals")
        compose.onNodeWithText("Application: Citizen").assertExists()
        compose.onNodeWithTag("verdict").assertDoesNotExist()
        compose.onNodeWithTag("flying").assertDoesNotExist()
        sheetHas("2 rations")
        open(Tab.PERMITS)
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 2"))
        compose.onNodeWithText(text(R.string.current_rank)).assertExists()
        compose.onNodeWithText("DENIED").assertDoesNotExist()
    }

    @Test
    fun permitsHeldAreGrantedAndLaterOnesLocked() {
        open(Tab.PERMITS)
        compose.onAllNodesWithText("GRANTED").assertCountEquals(1)
        compose.onNodeWithTag("permits").performScrollToNode(hasTestTag("permit 2"))
        compose.onNodeWithText(text(R.string.rank_resident_line)).assertExists()
        compose.onAllNodesWithText(text(R.string.locked_rank))[0].assertExists()
        compose.onNodeWithTag("start HALF_PAY").assertDoesNotExist()
    }

    @Test
    fun withTheLastPermitAChallengeIsPickedOnHomeAndGivenUpOnTheStamps() {
        holding(8, daysAgo = 0)
        scrollTo("pick")
        compose.onNodeWithTag("start EVERY_DAY").performScrollTo().performClick()
        confirm()

        assertEquals(Challenge.EVERY_DAY, ledger().goingOn?.challenge)
        scrollTo("standing")
        compose.onNodeWithContentDescription("Day 1, today").assertExists()
        compose.onNodeWithContentDescription("Day 7, ahead").assertExists()
        compose.onNodeWithText("Gives 3 rations.").assertExists()
        compose.onNodeWithText(text(R.string.give_up)).assertDoesNotExist()

        open(Tab.STAMPS)
        compose.onNodeWithTag("stamps").performScrollToNode(hasText(text(R.string.give_up)))
        compose.onNodeWithText(text(R.string.give_up)).performClick()
        confirm()
        assertNull(ledger().goingOn)
    }

    @Test
    fun couponsPeopleHadAreGreenStamps() {
        val ends = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MINUTES).toEpochMilli()
        val walk = """{"id":1,"walked":0,"endedAt":${ends - 86_400_000},"earned":30,""" +
            """"runsOutAt":$ends,"used":0,"halves":0,"source":"COUPON"}"""
        compose.activity.getSharedPreferences("ledger", 0).edit().putString(
            "ledger",
            """{"walks":[$walk],"levels":[${ends - 86_400_000}],"attempts":[],"coupons":3}""",
        ).commit()

        val ledger = ledger()

        assertEquals(List(3) { Stamp.PERMIT }, ledger.stamps)
        assertEquals(Source.STAMP, ledger.walks.single().source)
        assertEquals(1, ledger.permit)
        LedgerStore(compose.activity).save(ledger)
        assertEquals(ledger, ledger())
    }

    @Test
    fun aNoticedWalkShowsUpInTheWalksAndCanBeDeleted() {
        walk(30)
        balanceIs(180)

        open(Tab.WALKS)
        scrollToRow(hasText("+120 min"))
        compose.onNodeWithText("· 30 min", substring = true).assertExists()
        compose.onNodeWithText("+120 min").assertExists()
        // Not the minutes to start with.
        compose.onNodeWithText("+60 min").assertDoesNotExist()
        // Steps that weren't kept aren't shown, and not as none.
        compose.onNodeWithText("step", substring = true).assertDoesNotExist()

        val delete = hasContentDescription("Delete the 30 min walk, ended", substring = true)
        compose.onNode(delete).performClick()
        confirm()
        compose.onNode(delete).assertDoesNotExist()
        open(Tab.HOME)
        balanceIs(60)
        assertEquals(true, LedgerStore(compose.activity).load().walks.single { it.source == Source.WALK }.deleted)
    }

    // Tall enough for the chart and all of the rows, as only those in sight are there to be found.
    @Test
    @Config(qualifiers = "h2000dp")
    fun theReportsDateEachPromotionAmongTheWalks() {
        val now = Instant.now()
        val granted = listOf(400L, 300, 2).map { now.minus(it, ChronoUnit.DAYS) }
        val walked = now.minus(1, ChronoUnit.DAYS)
        val month = LocalDate.now().minusDays(350).withDayOfMonth(1)
        val walk = Walk(1, 20, walked, 60, walked.plus(5, ChronoUnit.DAYS), startedAt = walked.minus(19, ChronoUnit.MINUTES))
        // Walked over six months ago, so shown added up.
        val before = month.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()
        val old = Walk(2, 20, before, 60, before.plus(5, ChronoUnit.DAYS), startedAt = before.minus(19, ChronoUnit.MINUTES))
        change { it.copy(walks = listOf(old, walk), permitsSince = granted) }
        open(Tab.WALKS)

        compose.onNodeWithTag("promotion 3").assertTextContains("Promoted to Citizen")
        compose.onNodeWithTag("promotion 2").assertTextContains("Promoted to Resident")
        // Where everyone starts is no promotion.
        compose.onNodeWithTag("promotion 1").assertDoesNotExist()

        val order = listOf("walk 1", "promotion 3", "promotion 2", "summary ${weekOf(month)}")
        assertEquals(order, order.sortedBy { compose.onNodeWithTag(it).fetchSemanticsNode().positionInRoot.y })
    }

    @Test
    fun aWalksStepsAreShown() {
        val last = Instant.now().minus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES)
        LedgerStore(compose.activity).update {
            it.count(Stretch(last.minus(9, ChronoUnit.MINUTES), last, 10, steps = 1234))
        }
        open(Tab.WALKS)

        scrollToRow(hasText("1,234 steps"))
        compose.onNodeWithText("1,234 steps").assertExists()
    }

    @Test
    fun aWalkShowsInTheWalksBeforeItCounts() {
        open(Tab.WALKS)
        val minute = Instant.now().epochSecond / 60
        StepStore(compose.activity).save(Steps(mapOf(minute - 1 to 90, minute to 80), boot = 1))
        compose.waitForIdle()

        compose.onNodeWithText("Counts once it reaches 5 min").assertExists()
        compose.onNodeWithText("2 min", substring = true).assertExists()
    }

    @Test
    fun aWeekWithWalksOnlyAfterTheMonthTurnedIsNamedAfterItsMonday() {
        // Sunday 1 June 2025, of the week that started on Monday 26 May.
        val last = LocalDate.parse("2025-06-01").atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()
        change { it.copy(walks = listOf(Walk(1, 10, last, 20, last, startedAt = last))) }
        open(Tab.WALKS)
        // The walk may have been moved to the database, which is read without holding up the screen.
        compose.waitUntil { compose.onAllNodesWithTag("strip").fetchSemanticsNodes().isNotEmpty() }

        scrollTo("summary 2025-05-26", Tab.WALKS)
        compose.onNodeWithTag("summary 2025-05-26").assertExists()
    }

    @Test
    fun oldWalksAreShownAddedUpAndStayAfterTheAppIsOpenedAgain() {
        walk(30, daysAgo = 400)
        // Moved to the database as the app comes to the front.
        compose.activityRule.scenario.recreate()
        open(Tab.WALKS)
        // Read without holding up the screen.
        compose.waitUntil { compose.onAllNodesWithTag("strip").fetchSemanticsNodes().isNotEmpty() }

        scrollToRow(hasText("1 walk · 30 min"))
        compose.onNodeWithText("Week of", substring = true).assertExists()
        compose.onNodeWithText("1 walk · 30 min").assertExists()
        assertEquals(0, ledger().walks.count { it.source == Source.WALK })
        assertEquals(30, LedgerStore(compose.activity).olderWalks()?.single()?.walkedMinutes)
    }

    @Test
    fun timesAreShownAsTheSettingsSay() {
        val noon = Instant.parse("2026-12-20T11:50:00Z")
        val zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        try {
            android.provider.Settings.System.putString(
                compose.activity.contentResolver,
                android.provider.Settings.System.TIME_12_24,
                "24",
            )
            // AM and PM also on a phone set to 24 hours, until the app is told otherwise.
            assertEquals("11:50 AM – 12:10 PM", timeSpan(compose.activity, noon, noon.plusSeconds(1200)))
            assertEquals("7:50 – 8:12 AM", timeSpan(compose.activity, noon.minusSeconds(14400), noon.minusSeconds(13080)))

            open(Tab.SETTINGS)
            tap(R.string.hours_24)

            assertEquals("11:50 – 12:10", timeSpan(compose.activity, noon, noon.plusSeconds(1200)))
            assertEquals("11:50", clockTime(compose.activity, noon))
        } finally {
            TimeZone.setDefault(zone)
        }
    }

    @Test
    fun backLeadsHome() {
        open(Tab.WALKS)
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        balanceIs(60)
    }

    @Test
    fun withoutUsageAccessItSaysThatNothingIsCounted() {
        // Robolectric allows it unless told otherwise.
        allowUsageAccess(compose.activity, AppOpsManager.MODE_IGNORED)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notCounting")
        compose.onNodeWithText(text(R.string.not_counting)).assertIsDisplayed()

        allowUsageAccess(compose.activity)
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithText(text(R.string.not_counting)).assertDoesNotExist()
    }

    @Test
    fun itAsksToBlockAppsOnceTheRestIsSetUp() {
        compose.onNodeWithText(text(R.string.not_blocking)).assertDoesNotExist()
        val context = compose.activity
        shadowOf(context.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        shadowOf(context.application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notBlocking")
        compose.onNodeWithText(text(R.string.not_blocking)).assertIsDisplayed()

        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ComponentName(context, BlockService::class.java).flattenToString(),
        )
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithText(text(R.string.not_blocking)).assertDoesNotExist()
    }

    private fun sentTo(): String? = shadowOf(compose.activity.application).nextStartedActivity?.action

    @Test
    fun usageAccessIsAskedForOnlyOnceAgreedTo() {
        allowUsageAccess(compose.activity, AppOpsManager.MODE_IGNORED)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notCounting")

        tap(R.string.allow_usage)
        compose.onNodeWithText(text(R.string.usage_sees)).assertExists()
        compose.onNodeWithText(text(R.string.accessibility_sees)).assertDoesNotExist()
        compose.runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText(text(R.string.usage_sees)).assertDoesNotExist()
        assertNull(sentTo())

        tap(R.string.allow_usage)
        compose.onNodeWithTag("decline").performClick()
        compose.onNodeWithText(text(R.string.usage_sees)).assertDoesNotExist()
        assertNull(sentTo())

        // Home still offers it, and says it all again.
        tap(R.string.allow_usage)
        compose.onNodeWithText(text(R.string.usage_sees)).assertExists()
        compose.onNodeWithTag("agree").performClick()
        assertEquals(Settings.ACTION_USAGE_ACCESS_SETTINGS, sentTo())
    }

    @Test
    fun aNotificationClosesWhatIsToBeAgreedTo() {
        allowUsageAccess(compose.activity, AppOpsManager.MODE_IGNORED)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notCounting")
        tap(R.string.allow_usage)

        tapNotification()

        isOn(Tab.HOME)
        compose.onNodeWithTag("agree").assertDoesNotExist()
        assertNull(sentTo())
    }

    @Test
    fun blockingIsAskedForOnlyOnceAgreedTo() {
        val context = compose.activity
        shadowOf(context.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        shadowOf(context.application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notBlocking")
        while (sentTo() != null) Unit

        tap(R.string.turn_on_blocking)
        compose.onNodeWithText(text(R.string.accessibility_sees)).assertExists()
        compose.onNodeWithText(text(R.string.usage_sees)).assertDoesNotExist()
        compose.onNodeWithTag("decline").performClick()
        assertNull(sentTo())

        tap(R.string.turn_on_blocking)
        compose.onNodeWithTag("agree").performClick()
        assertEquals(Settings.ACTION_ACCESSIBILITY_SETTINGS, sentTo())
    }

    @Test
    fun aPhoneWithoutAStepCounterSaysSo() {
        compose.onNodeWithText(text(R.string.no_step_counter)).assertIsDisplayed()
    }

    @Test
    fun theAppSaysWhyItAsksAndWhatToDoWhenRefused() {
        shadowOf(compose.activity.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText(text(R.string.why_permissions)).assertIsDisplayed()

        tap(R.string.allow)
        val asked = shadowOf(compose.activity).lastRequestedPermission
        compose.activity.onRequestPermissionsResult(
            asked.requestCode,
            asked.requestedPermissions,
            IntArray(asked.requestedPermissions.size) { PackageManager.PERMISSION_DENIED },
        )
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithText(text(R.string.refused)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.open_settings)).assertExists()
    }

    private fun scrollSettingsTo(matcher: SemanticsMatcher) =
        compose.onNodeWithTag("settings").performScrollToNode(matcher)

    private val isLocked = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Locked")

    @Test
    fun theThemeIsTheSystemsUntilAnotherIsChosenAndThenStays() {
        assertEquals(ThemeChoice.SYSTEM, themeChoice(compose.activity))
        open(Tab.SETTINGS)
        compose.onNodeWithText(text(R.string.theme_system)).assertIsSelected()

        tap(R.string.theme_dark)
        compose.activityRule.scenario.recreate()

        compose.onNodeWithText(text(R.string.theme_dark)).assertIsSelected()
        assertEquals(ThemeChoice.DARK, themeChoice(compose.activity))
    }

    @Test
    fun theSettingsEndWithTheVersion() {
        val activity = compose.activity
        shadowOf(activity.packageManager).getInternalMutablePackageInfo(activity.packageName).versionName = "9.8.7"
        open(Tab.SETTINGS)

        scrollSettingsTo(hasText("Version 9.8.7"))
        compose.onNodeWithText("Version 9.8.7").assertIsDisplayed()
    }

    @Test
    fun theSettingsHaveAPaperOnPrivacy() {
        open(Tab.SETTINGS)
        scrollSettingsTo(hasTestTag("privacy"))
        compose.onNodeWithTag("privacy").performClick()
        compose.onNodeWithText(text(R.string.privacy_secret)).assertExists()

        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(text(R.string.privacy_secret)).assertExists()

        compose.onNodeWithTag("policy").performClick()
        val opened = shadowOf(compose.activity.application).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, opened.action)
        assertEquals("https://walktatorship.dnbg.app/privacy", opened.dataString)

        tap(R.string.understood)
        compose.onNodeWithText(text(R.string.privacy_secret)).assertDoesNotExist()
    }

    private fun rationed() = RationedAppsStore(compose.activity).load()

    private fun takeOff(app: String) {
        scrollSettingsTo(hasTestTag("remove $app"))
        compose.onNodeWithTag("remove $app").performClick()
    }

    @Test
    fun appsCanOnlyBeTakenOffWithMoreThanAnHourLeft() {
        install("some.game")
        ration("some.feed", "some.game")
        // The minutes to start with are not more than an hour.
        open(Tab.SETTINGS)
        scrollSettingsTo(hasTestTag("remove some.game"))
        compose.onNodeWithTag("remove some.game").assert(isLocked)
        takeOff("some.game")

        compose.onNodeWithTag("removeLocked")
            .assertTextEquals("Apps leave the list only with more than 60 minutes of screen time. You have 60.")
        compose.onNodeWithText("DENIED").assertExists()
        tap(R.string.understood)
        assertEquals(setOf("some.feed", "some.game"), rationed())

        walk(10)
        scrollSettingsTo(hasTestTag("remove some.game"))
        compose.onNodeWithTag("remove some.game").assert(!isLocked)
            .assertContentDescriptionEquals("Take some.game off the list")
        takeOff("some.game")
        assertEquals(setOf("some.feed"), rationed())
    }

    @Test
    fun theLastAppStaysOnTheList() {
        walk(10)
        open(Tab.SETTINGS)
        takeOff("some.feed")

        compose.onNodeWithTag("removeLocked").assertTextContains("at least one app", substring = true)
        assertEquals(setOf("some.feed"), rationed())
    }

    @Test
    fun anAppThatCouldNotBeTakenOffRightAwayIsAddedOnlyOnceAsked() {
        install("some.game")
        open(Tab.SETTINGS)
        scrollSettingsTo(hasTestTag("add"))
        compose.onNodeWithTag("add").performClick()
        compose.onNodeWithText("some.game").performClick()
        assertEquals(setOf("some.feed"), rationed())

        confirm()

        assertEquals(setOf("some.feed", "some.game"), rationed())
    }

    @Test
    fun anAppIsAddedAtOnceWithMoreThanAnHourLeft() {
        install("some.game")
        walk(10)
        open(Tab.SETTINGS)
        scrollSettingsTo(hasTestTag("add"))
        compose.onNodeWithTag("add").performClick()
        compose.onNodeWithText("some.game").performClick()

        assertEquals(setOf("some.feed", "some.game"), rationed())
    }

    @Test
    fun everythingIsStillThereAfterTheAppIsOpenedAgain() {
        LedgerStore(compose.activity).update {
            it.copy(permitsSince = List(8) { _ -> Instant.now().minus(1, ChronoUnit.DAYS) }).takeOn(Challenge.EVERY_DAY, Instant.now())
        }
        walk(10)
        val saved = LedgerStore(compose.activity).load()
        open(Tab.SETTINGS)

        compose.activityRule.scenario.recreate()

        // It opens on the settings again.
        compose.onNodeWithTag("settings").assertExists()
        open(Tab.HOME)
        balanceIs(70)
        assertEquals(saved, LedgerStore(compose.activity).load())
    }

    @Test
    fun whatWasSavedBeforeThereWerePermitsStays() {
        val ends = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MINUTES).toEpochMilli()
        val walk = """{"id":1,"walked":10,"endedAt":${ends - 86_400_000},"earned":30,""" +
            """"runsOutAt":$ends,"used":5}"""
        compose.activity.getSharedPreferences("ledger", 0).edit()
            .putString("ledger", """{"rate":3,"hours":48,"walks":[$walk]}""").commit()

        val ledger = LedgerStore(compose.activity).load()

        assertEquals(85, ledger.balance(Instant.now()))
        assertEquals(6, ledger.walks.first().halvesPerMinute)
        assertEquals(listOf(Stamp.PERMIT), ledger.stamps)
        assertEquals(ledger, LedgerStore(compose.activity).load())
    }

    /** Sets up all that blocking needs. */
    private fun canBlock() {
        val context = compose.activity
        shadowOf(context.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        shadowOf(context.application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ComponentName(context, BlockService::class.java).flattenToString(),
        )
        compose.mainClock.advanceTimeBy(1500)
    }

    private fun toPledge() {
        open(Tab.STAMPS)
        compose.onNodeWithTag("stamps").performScrollToNode(hasTestTag("pledge"))
    }

    private fun press(tag: String, times: Int = 1) =
        repeat(times) { compose.onNodeWithTag(tag).performScrollTo().performClick() }

    @Test
    fun aPledgeIsOnlyTakenWhenAppsCanBeBlocked() {
        toPledge()

        compose.onNodeWithText(text(R.string.pledge_unenforced)).assertExists()
        compose.onNodeWithTag("give").assertDoesNotExist()
    }

    @Test
    fun aPledgeSetsALimitForEachHour() {
        canBlock()
        toPledge()
        compose.onNodeWithTag("free").assertTextEquals("20 min")
        compose.onNodeWithTag("length").assertTextEquals("24 hours")
        compose.onNodeWithTag("gives").assertContentDescriptionEquals(compose.activity.getString(R.string.pledge_gives_virtue, 2))
        press("more length")
        compose.onNodeWithTag("length").assertTextEquals("2 days")
        compose.onNodeWithTag("length words").assertTextContains("until", substring = true)
        compose.onNodeWithTag("gives").assertContentDescriptionEquals("Gives 1 ration at the end")

        compose.onNodeWithText("Pledge 20 minutes an hour for 2 days").performScrollTo().performClick()
        compose.onNodeWithText("Pledge 20 minutes an hour for 2 days?").assertExists()
        confirm()

        compose.onNodeWithTag("left").assertTextEquals("40 min left")
        compose.onNodeWithTag("ends").assertTextEquals("this hour")
        hourSays("0 used", "20 pledged")
        compose.onNodeWithTag("standing words")
            .assertTextContains("1 ration at the end.\nPledge ends", substring = true)
        // The minutes are there to use.
        open(Tab.HOME)
        compose.onNodeWithTag("blocked").assertDoesNotExist()
        balanceIs(60)
        compose.onNodeWithTag("pledged")
            .assertContentDescriptionContains("Pledged: 40 minutes may still be used before", substring = true)
        assertEquals(ledger(), ledger().also { LedgerStore(compose.activity).save(it) })
    }

    @Test
    fun onceTheHoursLimitIsUsedRationsWait() {
        canBlock()
        change { it.makePledge(45, Duration.ofDays(2), Instant.now()) }
        change { it.use(15, Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)

        toPledge()
        compose.onNodeWithTag("left").assertTextEquals("15 min used")
        compose.onNodeWithTag("ends").assertTextContains("Apps open at", substring = true)
        hourSays("15 used", "45 pledged")
        compose.onNodeWithTag("stamps").performScrollToNode(hasTestTag("use"))
        compose.onNodeWithTag("use").assertIsNotEnabled()
        compose.onNodeWithText(text(R.string.no_stamps_in_pledge)).assertExists()
    }

    private fun said(id: Int, vararg of: Any) = compose.activity.getString(id, *of)

    @Test
    fun aShortPledgeSaysWhatVirtueItGives() {
        canBlock()
        toPledge()
        compose.onNodeWithTag("gives").assertContentDescriptionEquals(said(R.string.pledge_gives_virtue, 2))
        press("less length", 7)
        compose.onNodeWithTag("gives").assertContentDescriptionEquals(said(R.string.pledge_gives_neither))
    }

    @Test
    fun aShortPledgeSaysWhatTheWeekLeavesOfItsVirtue() {
        canBlock()
        // For both, as the chosen pledge may end in the next week.
        val today = LocalDate.now()
        fun given(amount: Int) = change {
            val end = today.plusDays(1)
            it.copy(virtue = Virtue(fromPledges = amount, pledgeWeek = weekOf(end), inPledgeWeek = amount))
        }
        given(1)
        toPledge()
        if (weekOf(today) != weekOf(today.plusDays(1))) return
        compose.onNodeWithTag("gives").assertContentDescriptionEquals(said(R.string.pledge_gives_rest, 1, 2))
        given(2)
        compose.onNodeWithTag("gives").assertContentDescriptionEquals(said(R.string.pledge_week_full, 2))
        compose.onNodeWithTag("give").performScrollTo().performClick()
        // On the card, and in the question before it is final.
        compose.onAllNodesWithContentDescription(said(R.string.pledge_week_full, 2)).assertCountEquals(2)
    }

    @Test
    fun aShortPledgeThatWasBrokenSaysThatItGivesNoVirtue() {
        change { it.makePledge(20, Duration.ofHours(24), Instant.now()) }
        countScreenTime(compose.activity)
        compose.mainClock.advanceTimeBy(1500)

        toPledge()
        compose.onNodeWithTag("standing words").assertTextContains(text(R.string.pledge_broken_virtue), substring = true)
    }

    @Test
    fun theMinutesAreSaidToBeRemaining() {
        compose.onNodeWithTag("balance").assertContentDescriptionEquals("60 minutes of screen time remaining")
        change { it.use(59, Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithTag("balance").assertContentDescriptionEquals("1 minute of screen time remaining")
    }

    @Test
    fun aPledgeSaysThatBlockingWasSwitchedOffInIt() {
        // Nothing is turned on, as after turning blocking off.
        change { it.makePledge(20, Duration.ofDays(2), Instant.now()) }
        countScreenTime(compose.activity)
        compose.mainClock.advanceTimeBy(1500)

        toPledge()
        compose.onNodeWithTag("standing words").assertTextContains(text(R.string.pledge_broken), substring = true)
    }

    @Test
    fun noAppIsTakenOffDuringAPledge() {
        install("some.game")
        ration("some.feed", "some.game")
        canBlock()
        change { it.makePledge(10, Duration.ofDays(1), Instant.now()) }
        change { it.copy(walks = it.walks.map { walk -> walk.copy(earned = 600) }) }
        open(Tab.SETTINGS)
        takeOff("some.game")

        compose.onNodeWithTag("removeLocked").assertTextContains("during a pledge", substring = true)
    }

    @Test
    fun noPledgeIsTakenWithoutARationedAppOnThePhone() {
        ration("some.uninstalled")
        canBlock()
        toPledge()

        compose.onNodeWithText(text(R.string.pledge_unrationed)).assertExists()
        compose.onNodeWithTag("give").assertDoesNotExist()
    }

    @Test
    fun theBarShowsTheChosenMinutesOfAnHour() {
        canBlock()
        toPledge()
        compose.onNodeWithTag("asks").assertTextEquals(said(R.string.pledge_asks))
        hourSays("40 for apps", "20 pledged")
        press("less free")
        hourSays("45 for apps", "15 pledged")
        press("more free", PLEDGE_FREE.lastIndex - 1)
        hourSays("No apps", "60 pledged")
    }

    private fun hourSays(first: String, last: String) {
        compose.onNodeWithTag("hour first").assertTextEquals(first)
        compose.onNodeWithTag("hour last").assertTextEquals(last)
    }

    @Test
    fun withFewerMinutesThanTheHourAllowsOnlyAScreenReaderIsToldWhy() {
        canBlock()
        change { it.use(48, Instant.now()).makePledge(20, Duration.ofDays(1), Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)

        toPledge()
        compose.onNodeWithTag("left").assertTextEquals("12 min left")
        compose.onNodeWithTag("ends").assertTextEquals(said(R.string.pledge_this_hour))
        compose.onNodeWithTag("hour").assertContentDescriptionEquals(said(R.string.pledge_all_minutes))
        compose.onNodeWithText(said(R.string.pledge_all_minutes)).assertDoesNotExist()
    }

    @Test
    fun withNoMinutesTheCardSaysNoneAreLeftAndNothingOfWhenAppsOpen() {
        canBlock()
        change { it.use(60, Instant.now()).makePledge(20, Duration.ofDays(1), Instant.now()) }
        // Both with the hour's limit still to use, and with it used.
        for (inHour in listOf(0, 40)) {
            change { it.copy(pledge = it.pledge!!.copy(used = inHour)) }
            compose.mainClock.advanceTimeBy(1500)

            toPledge()
            compose.onNodeWithTag("left").assertTextEquals("0 min left")
            compose.onNodeWithTag("ends").assertDoesNotExist()
            compose.onNodeWithTag("hour").assertContentDescriptionEquals(said(R.string.pledge_no_minutes))
        }
    }

    @Test
    fun theCommonwealthIsAboveTheChallenges() {
        open(Tab.STAMPS)
        compose.onNodeWithTag("stamps").performScrollToNode(hasText(text(R.string.challenges)))
        val pledge = compose.onNodeWithTag("pledge").fetchSemanticsNode().boundsInRoot
        val challenges = compose.onNodeWithText(text(R.string.challenges)).fetchSemanticsNode().boundsInRoot
        assertTrue(pledge.bottom <= challenges.top)
    }

    @Test
    fun theDialsStopAtTheirEnds() {
        canBlock()
        toPledge()
        press("less free", 2)
        compose.onNodeWithTag("free").assertTextEquals("10 min")
        compose.onNodeWithTag("less free").assertIsNotEnabled()
        press("more free", PLEDGE_FREE.lastIndex)
        compose.onNodeWithTag("free").assertTextEquals("60 min")
        compose.onNodeWithTag("more free").assertIsNotEnabled()

        press("less length", 7)
        compose.onNodeWithTag("length").assertTextEquals("1 hour")
        compose.onNodeWithTag("less length").assertIsNotEnabled()
        press("more length", PLEDGE_LENGTHS.lastIndex)
        compose.onNodeWithTag("length").assertTextEquals("7 days")
        compose.onNodeWithTag("more length").assertIsNotEnabled()
    }

    @Test
    fun theTimeLeftOfASacrificeIsSaidInTheLargestUnits() {
        toPledge()
        val left = mapOf(
            Duration.ofDays(7) to "7 d 0 h",
            Duration.ofDays(1) to "1 d 0 h",
            Duration.ofMinutes(84) to "1 h 24 min",
            Duration.ofMinutes(24) to "24 min",
        )
        for ((length, words) in left) {
            change {
                val now = Instant.now()
                // Half a minute into its first minute, which counts whole.
                it.copy(sacrifice = Sacrifice(now, now.plus(length).minusSeconds(30)))
            }
            compose.mainClock.advanceTimeBy(1500)
            compose.onNodeWithTag("stamps").performScrollToNode(hasTestTag("pledge"))
            compose.onNodeWithTag("left").assertTextEquals(words)
        }
    }

    @Test
    fun homeStampsTheMinutesWhileAppsAreBlockedAndSaysWhy() {
        canBlock()
        change { it.makePledge(60, Duration.ofDays(1), Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)

        balanceIs(60)
        compose.onNodeWithTag("pledged").assertDoesNotExist()
        compose.onNodeWithTag("blocked").assertContentDescriptionContains("Blocked until", substring = true)
        compose.onNodeWithTag("blocked").performClick()
        compose.onNodeWithText("The bearer has pledged every hour until", substring = true).assertExists()
        compose.onNodeWithTag("opens").assertTextContains("Apps open again", substring = true)
        tap(R.string.understood)
        compose.onNodeWithTag("opens").assertDoesNotExist()
    }

    @Test
    fun withNoMinutesHomeHasNoStamp() {
        canBlock()
        change { it.use(60, Instant.now()).makePledge(60, Duration.ofDays(1), Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)

        balanceIs(0)
        compose.onNodeWithTag("blocked").assertDoesNotExist()
        compose.onNodeWithTag("pledged").assertContentDescriptionEquals(said(R.string.pledge_home_no_minutes))
    }

    @Test
    fun aTapOnTheIconOfAPledgeOpensItInTheCommonwealth() {
        change { it.makePledge(20, Duration.ofDays(2), Instant.now()) }
        // Left further down, so that it has to be scrolled back.
        open(Tab.STAMPS)
        compose.onNodeWithTag("stamps").performScrollToIndex(COMMONWEALTH + 4)
        open(Tab.HOME)

        compose.onNodeWithTag("pledged").performClick()

        isOn(Tab.STAMPS)
        compose.onNodeWithText(text(R.string.common_wealth)).assertIsDisplayed()
        compose.onNodeWithTag("card ring", useUnmergedTree = true).assertExists()
    }

    @Test
    fun thereIsNoIconOnHomeWithoutAPledgeButOneOnItsCard() {
        compose.onNodeWithTag("pledged").assertDoesNotExist()

        toPledge()

        compose.onNodeWithTag("card ring", useUnmergedTree = true).assertExists()
    }

    @Test
    fun theRestIsOnAt45MinutesAndLockedOnceWarnedOf() {
        canBlock()
        open(Tab.SETTINGS)
        scrollSettingsTo(hasTestTag("rest"))
        compose.onNodeWithTag("rest switch").assertIsOn()
        compose.onNodeWithTag("rest after").assertTextEquals("45 min")
        compose.onNodeWithTag("more rest after").performScrollTo().performClick()
        assertEquals(50, ledger().restAfter)

        change { it.startRest(Instant.now()) }
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithTag("rest switch").assertIsNotEnabled()
        compose.onNodeWithTag("less rest after").assertIsNotEnabled()
        compose.onNodeWithTag("more rest after").assertIsNotEnabled()
    }

    @Test
    fun theRestSaysWhatItNeeds() {
        open(Tab.SETTINGS)
        scrollSettingsTo(hasTestTag("rest"))

        // It can still be switched off, but not set to work.
        compose.onNodeWithTag("rest switch").performClick()
        compose.onNodeWithTag("rest switch").assertIsOff().assertIsNotEnabled()
        compose.onNodeWithText(text(R.string.rest_unenforced)).assertExists()
    }
}

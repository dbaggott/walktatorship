package app.dnbg.walktatorship

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Walk
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The charts on the Reports tab, on a screen tall enough for them and the list. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w390dp-h2000dp")
class ReportsTest {
    @get:Rule(order = 0)
    val introduced = Introduced()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private val today = LocalDate.now()

    /** A walk at the start of the day, so that today's is never in the future by the date. */
    private fun walk(id: Long, daysAgo: Long, minutes: Int = 20): Walk {
        val from = today.minusDays(daysAgo).atStartOfDay(ZoneId.systemDefault()).toInstant()
        val last = from.plusSeconds(60L * (minutes - 1))
        return Walk(id, minutes, last, minutes * 2, last.plusSeconds(86_400), startedAt = from, steps = minutes * 100)
    }

    private fun reports(vararg walks: Walk, ranked: List<Long> = listOf(40)) {
        val since = ranked.map {
            today.minusDays(it).atStartOfDay(ZoneId.systemDefault()).toInstant()
        }
        LedgerStore(compose.activity).save(Ledger(walks.toList(), permitsSince = since))
        compose.waitForIdle()
        compose.onNodeWithTag("tab WALKS").performClick()
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun open(key: String) {
        compose.onNodeWithTag("report $key").performScrollTo()
        tap("report $key")
    }

    private fun headline() = compose.onNodeWithTag("headline")

    private fun shown(vararg rows: String) = rows.forEach { compose.onNodeWithTag(it).assertExists() }

    private fun gone(vararg rows: String) = rows.forEach { compose.onNodeWithTag(it).assertDoesNotExist() }

    @Test
    fun withoutWalksThereIsOnlyTheLine() {
        reports(ranked = listOf(10, 3))

        // Once the walks in the database have been read.
        compose.waitUntil {
            compose.onAllNodesWithText("Your walks will show up here.").fetchSemanticsNodes().isNotEmpty()
        }
        gone("strip", "chart", "promotion 2")
    }

    @Test
    fun aTapOnABarNarrowsTheListToItAndASecondShowsAll() {
        reports(walk(1, daysAgo = 3, minutes = 30), walk(2, daysAgo = 1))
        // 30, 0 and 20 minutes on the days since the first walk that are over.
        headline().assertTextContains("17 min a day on average", substring = true)

        // The last bar is today, so this is the day 3 days ago.
        tap("column 10")

        headline().assertTextContains("30 min on ", substring = true)
        headline().assertTextContains("1 walk · 3,000 steps")
        shown("walk 1")
        gone("walk 2")

        tap("column 10")

        shown("walk 1", "walk 2")
    }

    @Test
    fun anotherReportShowsAllAgainAndTheLastOneStays() {
        reports(walk(1, daysAgo = 3), walk(2, daysAgo = 1))
        tap("column 10")

        open("steps")

        shown("walk 1", "walk 2")
        compose.onNodeWithTag("report steps").assertIsSelected()
        compose.onNodeWithTag("report minutes").assertIsNotSelected()
        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
        compose.onNodeWithTag("report steps").assertIsSelected()
        compose.onNodeWithText("Steps on walks").assertExists()
    }

    @Test
    fun theChoiceOfWeeksIsRemembered() {
        reports(walk(1, daysAgo = 1))
        compose.onNodeWithTag("by DAY").assertIsSelected()

        tap("by WEEK")
        compose.activityRule.scenario.recreate()
        compose.waitForIdle()

        compose.onNodeWithTag("by WEEK").assertIsSelected()
    }

    @Test
    fun ranksListOnlyThePromotionsAndATapListsThatOne() {
        reports(walk(1, daysAgo = 3), ranked = listOf(40, 10, 2))

        open("ranks")

        headline().assertTextContains("2 promotions", substring = true)
        shown("promotion 2", "promotion 3")
        gone("walk 1")

        tap("tenure 2")

        // Walked while a Resident.
        headline().assertTextContains("20 min as Resident", substring = true)
        headline().assertTextContains("1 walk · 2,000 steps")
        shown("promotion 2")
        gone("promotion 3", "walk 1")
    }

    @Test
    fun aWeekdayNarrowsTheListToItsWalks() {
        reports(walk(1, daysAgo = 7), walk(2, daysAgo = 1), walk(3, daysAgo = 35))
        open("hours")
        val day = today.minusDays(7).dayOfWeek

        tap("row ${day.name}")

        shown("walk 1")
        // Another weekday, and one longer ago than 4 weeks.
        gone("walk 2", "walk 3")
    }

    @Test
    fun theCalendarSaysItsDaysInWords() {
        reports(walk(1, daysAgo = 0))
        open("attendance")

        headline().assertTextContains("1 day with a walk", substring = true)
        val spoken = compose.onNodeWithTag("calendar").fetchSemanticsNode()
            .config[SemanticsProperties.ContentDescription].single()
        check(spoken.contains("${today.month.name.lowercase().replaceFirstChar { it.uppercase() }} 1")) { spoken }
    }

    @Test
    fun aBarSaysWhatItShows() {
        reports(walk(1, daysAgo = 0), ranked = listOf(40))
        open("longest")

        val spoken = compose.onNodeWithTag("column 11").fetchSemanticsNode()
            .config[SemanticsProperties.ContentDescription].single()
        check(spoken.startsWith("Longest walk in the week of ") && spoken.endsWith(": 20 min")) { spoken }
        open("hours")
        compose.onNodeWithTag("row ${today.minusDays(1).dayOfWeek.name}").assertContentDescriptionEquals(
            "${today.minusDays(1).dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }}: no walks",
        )
    }
}

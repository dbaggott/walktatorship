package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SummariesTest {
    private val now = Instant.parse("2030-12-28T12:00:00Z")

    private fun at(day: String) = Instant.parse("${day}T10:00:00Z")

    private fun walked(vararg days: String) =
        days.fold(Ledger()) { ledger, day -> ledger.addWalk(10, at(day), now) }

    private fun Ledger.condensed(at: Instant = now) = condense(at, ZoneOffset.UTC)

    private fun week(from: String, walks: Int) =
        Summary(LocalDate.parse(from), false, walks, 10 * walks, 20 * walks, null)

    @Test
    fun aWeekIsAddedUpOnceAllOfItIsOverSixMonthsOld() {
        // Six months before is Friday 28 June; its week ends on Sunday the 30th.
        val ledger = walked("2030-06-21", "2030-06-23", "2030-06-24")

        val condensed = ledger.condensed()

        assertEquals(listOf(week("2030-06-17", 2)), condensed.summaries)
        assertEquals(listOf(at("2030-06-24")), condensed.walks.map { it.endedAt })
        assertEquals(condensed, condensed.condensed())
    }

    @Test
    fun laterWalksOfAWeekAreAddedToIt() {
        val first = walked("2029-03-05").condensed()
        val more = first.addWalk(10, at("2029-03-06"), now).condensed()

        assertEquals(listOf(week("2029-03-05", 2)), more.summaries)
    }

    @Test
    fun monthsOverThreeYearsOldAddUpOnlyTheirOwnDays() {
        // The week of Monday 29 November 2027 has days in November and December.
        val weeks = walked("2027-11-30", "2027-12-02").condensed(at("2029-01-01"))
        assertEquals(listOf(week("2027-11-29", 1), week("2027-12-01", 1)), weeks.summaries)

        // At the end of 2030, only November is over 36 months old as a whole.
        val months = weeks.condensed()

        val november = Summary(LocalDate.parse("2027-11-01"), true, 1, 10, 20, null)
        assertEquals(listOf(november, week("2027-12-01", 1)), months.summaries)
    }

    @Test
    fun stepsAreOnlyAddedUpIfAllWereKept() {
        val counted = week("2029-03-05", 1).copy(steps = 900)
        assertNull(listOf(counted, week("2029-03-05", 1)).total().steps)
        assertEquals(1800, listOf(counted, counted).total().steps)
    }

    @Test
    fun aWalkShowsAsStartingUntilItCountsOrStops() {
        val start = Instant.parse("2030-12-28T11:00:00Z")
        fun steps(minutes: Int) = Steps((0 until minutes).associate { start.epochSecond / 60 + it to 100 })

        assertEquals(3, Ledger().startingWalk(steps(3), start + Duration.ofMinutes(3))?.minutes)
        // Stopped too long.
        assertNull(Ledger().startingWalk(steps(3), start + Duration.ofMinutes(6)))
        // Long enough, so it is a walk.
        assertNull(Ledger().startingWalk(steps(5), start + Duration.ofMinutes(5)))
    }
}

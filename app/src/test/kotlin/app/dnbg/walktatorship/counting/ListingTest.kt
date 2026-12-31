package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ListingTest {
    private val now = Instant.parse("2030-12-28T12:00:00Z")

    private fun at(day: String) = Instant.parse("${day}T10:00:00Z")

    private fun walked(vararg days: String) =
        days.fold(Ledger()) { ledger, day -> ledger.addWalk(10, at(day), now) }

    private fun Ledger.listing(at: Instant = now) = record(at, ZoneOffset.UTC).listing()

    private fun week(from: String, walks: Int, steps: Int? = null) =
        Summary(LocalDate.parse(from), false, walks, 10 * walks, 20 * walks, steps)

    @Test
    fun aWeekIsAddedUpOnceAllOfItIsOverSixMonthsOld() {
        // Six months before is Friday 28 June; its week ends on Sunday the 30th.
        val listing = walked("2030-06-21", "2030-06-23", "2030-06-24").listing()

        assertEquals(listOf(week("2030-06-17", 2)), listing.summaries)
        assertEquals(setOf(3L), listing.single)
    }

    @Test
    fun monthsOverThreeYearsOldAddUpOnlyTheirOwnDays() {
        // The week of Monday 29 November 2027 has days in November and December.
        val ledger = walked("2027-11-30", "2027-12-02")
        assertEquals(listOf(week("2027-11-29", 2)), ledger.listing(at("2029-01-01")).summaries)

        // At the end of 2030, only November is over 36 months old as a whole.
        val november = Summary(LocalDate.parse("2027-11-01"), true, 1, 10, 20, null)
        assertEquals(listOf(week("2027-11-29", 1), november), ledger.listing().summaries)
    }

    @Test
    fun theStepsAreThoseThatWereKept() {
        val ledger = walked("2029-03-05", "2029-03-06")
        assertNull(ledger.listing().summaries.single().steps)

        val counted = ledger.copy(walks = ledger.walks.map { if (it.id == 1L) it.copy(steps = 900) else it })

        assertEquals(listOf(week("2029-03-05", 2, steps = 900)), counted.listing().summaries)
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

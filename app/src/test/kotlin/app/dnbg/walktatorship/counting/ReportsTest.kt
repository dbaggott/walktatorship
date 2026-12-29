package app.dnbg.walktatorship.counting

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReportsTest {
    private val zone = ZoneOffset.UTC

    // A Monday.
    private val today = LocalDate.parse("2026-12-28")
    private val now = at("2026-12-28T12:00")

    private fun at(time: String): Instant = LocalDateTime.parse(time).toInstant(zone)

    private fun walk(id: Long, start: String, minutes: Int = 20, deleted: Boolean = false): Walk {
        val from = at(start)
        val last = from.plusSeconds(60L * (minutes - 1))
        return Walk(id, minutes, last, minutes * 2, last.plusSeconds(3600), startedAt = from, deleted = deleted)
    }

    private fun record(vararg walks: Walk, ranked: List<String> = emptyList()) =
        Ledger(walks.toList(), permitsSince = ranked.map(::at)).record(now, zone)

    @Test
    fun deletedWalksAndRationsAreLeftOut() {
        val ration = Walk(3, 0, now, 30, now.plusSeconds(60), source = Source.STAMP)
        val record = Ledger(
            listOf(walk(1, "2026-12-28T08:00"), walk(2, "2026-12-28T09:00", deleted = true), ration),
        ).record(now, zone)

        assertEquals(listOf(1L), record.outings.map { it.id })
    }

    @Test
    fun aWalkBelongsToTheDayItStarted() {
        val record = record(walk(1, "2026-12-27T23:50", 30))

        assertEquals(today.minusDays(1), record.outings.single().date)
    }

    @Test
    fun weeksGoFromMondayAndTheLatestIsThisOne() {
        val weeks = Period.WEEK.spans(today)

        assertEquals(12, weeks.size)
        assertEquals(LocalDate.parse("2026-10-12"), weeks.first().start)
        assertEquals(Span(today, today.plusDays(6)), weeks.last())
        assertEquals(14, Period.DAY.spans(today).size)
        assertEquals(LocalDate.parse("2026-07-01"), Period.MONTH.spans(today).first().start)
    }

    @Test
    fun theAverageLeavesOutWhatGoesOnAndWhatWasBeforeTheFirstWalk() {
        // Two weeks ago, none last week, and today.
        val record = record(walk(1, "2026-12-15T08:00", 40), walk(2, "2026-12-28T08:00", 99))

        assertEquals(20, record.average(Period.WEEK))
        assertNull(record.average(Period.MONTH))
    }

    @Test
    fun minutesStartOnDaysUntilThereAreTwoWeeks() {
        assertEquals(Period.DAY, record(walk(1, "2026-12-15T08:00")).periodAtFirst)
        assertEquals(Period.WEEK, record(walk(1, "2026-12-14T08:00")).periodAtFirst)
    }

    @Test
    fun theCalendarHas26WeeksUpToToday() {
        val days = record().calendar()

        assertEquals(25 * 7 + 1, days.size)
        assertEquals(today, days.last())
        assertEquals(listOf(0, 1, 1, 2, 2, 3, 3, 4, 4), listOf(0, 1, 14, 15, 29, 30, 44, 45, 90).map(::shade))
    }

    @Test
    fun hoursGoFurtherThanFiveToElevenOnlyForWalksOutsideThat() {
        fun hours(vararg walks: Walk) = hoursShown(record(*walks).timed)

        assertEquals(5..23, hours(walk(1, "2026-12-27T08:00")))
        assertEquals(4..23, hours(walk(1, "2026-12-27T04:30")))
        assertEquals(5..24, hours(walk(1, "2026-12-27T23:30", 20)))
        assertEquals(0..24, hours(walk(1, "2026-12-27T23:50", 20)))
    }

    @Test
    fun hoursHaveTheLast4WeeksAndSayHowManyStartBeforeNoon() {
        val record = record(
            walk(1, "2026-11-30T08:00"),
            walk(2, "2026-12-01T08:00"),
            walk(3, "2026-12-26T11:59"),
            walk(4, "2026-12-27T12:00"),
        )

        assertEquals(listOf(2L, 3L, 4L), record.timed.map { it.id })
        assertEquals(67, record.beforeNoon)
    }

    @Test
    fun aRankIsHeldUntilTheNextAndTheCurrentOneUpToToday() {
        val record = record(ranked = listOf("2026-12-01T09:00", "2026-12-12T09:00", "2026-12-20T23:00"))

        assertEquals(listOf(11, 8, 8), record.tenures().map { it.days })
        assertEquals(2, record.promotions)
        assertEquals(listOf(2), record.promotedIn(LocalDate.parse("2026-12-07"), LocalDate.parse("2026-12-13")))
    }
}

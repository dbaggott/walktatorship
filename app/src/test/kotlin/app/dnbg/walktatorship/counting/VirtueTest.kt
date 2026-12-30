package app.dnbg.walktatorship.counting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class VirtueTest {
    private val zone = ZoneId.of("UTC")

    /** A Monday. */
    private val monday = Instant.parse("2026-06-01T08:00:00Z")

    private fun Ledger.walked(daysLater: Long, minutes: Int): Ledger {
        val first = monday.plus(daysLater, ChronoUnit.DAYS)
        val last = first.plus(minutes - 1L, ChronoUnit.MINUTES)
        return count(Stretch(first, last, minutes, steps = minutes * 100, zone = zone)).noteGoals(this, zone)
    }

    private fun days(count: Int) = (0L until count).fold(Ledger()) { ledger, day -> ledger.walked(day, 10) }

    /**
     * Seven days of 10 minutes, which make the goals 10 to 11 minutes, 1000 to
     * 1100 steps and a longest walk of 10 to 11. The last four have goals, and meet them.
     */
    private fun history() = days(7)

    private fun Ledger.pledged(free: Int, hours: Long, at: Instant): Ledger {
        val length = Duration.ofHours(hours)
        return makePledge(free, length, at).settle(at + length + Duration.ofMinutes(1), zone)
    }

    @Test
    fun aDayWithAllGoalsMetCountsOnce() {
        val met = history().walked(7, 20)
        assertEquals(5, met.virtue.total)

        val more = met.walked(7, 40)
        assertEquals(5, more.virtue.total)
    }

    @Test
    fun aDayShortOfAGoalOrWithoutGoalsGivesNothing() {
        // The fourth day is the first with goals.
        assertEquals(1, days(4).virtue.total)
        assertEquals(0, days(3).virtue.total)
        assertEquals(4, history().walked(7, 9).virtue.total)
    }

    @Test
    fun deletingAWalkNeitherTakesVirtueNorLetsTheDayCountAgain() {
        val met = history().walked(7, 20)
        val again = met.deleteWalk(met.walks.last().id).let { left ->
            val first = monday.plus(7, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS)
            left.count(Stretch(first, first.plusSeconds(29 * 60), 30, 3000, zone)).noteGoals(left, zone)
        }
        assertEquals(5, again.virtue.total)
    }

    @Test
    fun aShortPledgeEarnsByTheHoursGivenUp() {
        assertEquals(2, pledgeVirtue(20, Duration.ofHours(24)))
        assertEquals(1, pledgeVirtue(60, Duration.ofHours(4)))
        assertEquals(0, pledgeVirtue(45, Duration.ofHours(4)))
        assertEquals(0, pledgeVirtue(60, Duration.ofDays(2)))
    }

    @Test
    fun pledgesEarnAtMostTwoInAWeek() {
        val first = Ledger().pledged(60, 8, monday)
        assertEquals(2, first.virtue.total)
        val sameWeek = first.pledged(60, 8, monday.plus(5, ChronoUnit.DAYS))
        assertEquals(2, sameWeek.virtue.total)
        // Ends on the next Monday.
        val nextWeek = sameWeek.pledged(60, 8, monday.plus(6, ChronoUnit.DAYS).plus(12, ChronoUnit.HOURS))
        assertEquals(4, nextWeek.virtue.total)
    }

    @Test
    fun aBrokenPledgeEarnsNothing() {
        val made = Ledger().makePledge(60, Duration.ofHours(8), monday).breakPledge(monday.plusSeconds(60))
        assertEquals(0, made.settle(monday.plus(9, ChronoUnit.HOURS), zone).virtue.total)
    }

    @Test
    fun aDonationTakesARationAndGivesNoMinutes() {
        val ledger = Ledger(stamps = listOf(Stamp.PERMIT, Stamp.CHALLENGE)).donateStamp()
        assertEquals(listOf(Stamp.PERMIT), ledger.stamps)
        assertEquals(3, ledger.virtue.total)
        assertEquals(0, ledger.balance(monday))
    }

    @Test
    fun theLaurelGrowsAtTheFirstVirtueAndThenForEverySevenUpToEighteen() {
        assertEquals(0, Virtue().step)
        assertEquals(1, Virtue().nextStepAt)
        assertEquals(1, Virtue(daysMet = 1).step)
        assertEquals(14, Virtue(daysMet = 1).nextStepAt)
        assertEquals(1, Virtue(daysMet = 13).step)
        assertEquals(2, Virtue(daysMet = 14).step)
        assertEquals(21, Virtue(daysMet = 14).nextStepAt)
        assertNull(Virtue(daysMet = 126).nextStepAt)
        assertEquals(17, Virtue(daysMet = 125).step)
        assertEquals(18, Virtue(daysMet = 126).step)
        assertEquals(18, Virtue(daysMet = 500).step)
    }
}

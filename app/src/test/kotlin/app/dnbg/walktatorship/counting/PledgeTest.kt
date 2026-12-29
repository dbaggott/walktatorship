package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PledgeTest {
    private val start = Instant.parse("2026-12-28T12:00:00Z")
    private val hour = Duration.ofHours(1)
    private val day = Duration.ofDays(1)
    private val twoDays = Duration.ofDays(2)
    private val new = Ledger().start(start)

    private fun minute(minutes: Long) = start.plusSeconds(60 * minutes)

    /** Uses a minute at each of so many minutes [from] then. */
    private fun Ledger.used(from: Long, minutes: Int) =
        (0 until minutes).fold(this) { ledger, i -> ledger.use(1, minute(from + i)) }

    private fun Ledger.rationsAtTheEnd(until: Instant) = settle(until).stamps.size - stamps.size

    @Test
    fun appsAreShutOnceTheHoursLimitIsUsedUntilTheNextHour() {
        val ledger = new.makePledge(20, day, start).used(1, 39)

        assertEquals(PledgeHour(1, minute(60)), ledger.pledgeHour(minute(40)))
        assertNull(ledger.shutUntil(minute(40)))

        val spent = ledger.used(40, 1)
        assertEquals(minute(60), spent.shutUntil(minute(41)))
        assertEquals(0, spent.usable(minute(59)))
        // The minutes stay.
        assertEquals(20, spent.balance(minute(59)))
        assertNull(spent.shutUntil(minute(60)))
        assertEquals(20, spent.usable(minute(60)))
    }

    @Test
    fun whatIsNotUsedDoesNotCarryOver() {
        val ledger = new.makePledge(45, day, start).used(1, 5).used(61, 3)

        assertEquals(12, ledger.pledgeHour(minute(70))?.left)
        assertEquals(15, ledger.pledgeHour(minute(120))?.left)
    }

    @Test
    fun theHoursAreCountedFromWhenItIsMade() {
        val ledger = new.makePledge(20, day, minute(10).plusSeconds(1))

        assertEquals(minute(11) + day, ledger.pledge?.until)
        assertEquals(minute(71), ledger.pledgeHour(minute(30))?.ends)
        assertEquals(minute(131), ledger.pledgeHour(minute(71))?.ends)
    }

    @Test
    fun aWholeHourIsAsASacrifice() {
        val ledger = new.makePledge(60, day, start)

        assertEquals(0, ledger.usable(minute(5)))
        assertEquals(60, ledger.balance(minute(5)))
        assertEquals(new.walks.single().runsOutAt + day, ledger.walks.single().runsOutAt)
        assertNull(ledger.pledgeHour(minute(5)))
        assertEquals(60, ledger.balance(start + day))
    }

    @Test
    fun oneAtATime() {
        val ledger = new.makePledge(10, day, start)

        assertEquals(ledger, ledger.makePledge(60, twoDays, minute(5)))
        val sacrificed = new.sacrificeFor(day, start)
        assertEquals(sacrificed, sacrificed.makePledge(10, day, minute(5)))
    }

    @Test
    fun rationsAreOnlyUsedWhileAppsAreOpen() {
        val ledger = new.makePledge(45, day, start)

        assertEquals(0, ledger.useStamp(minute(1)).stamps.size)
        val spent = ledger.used(1, 15)
        assertEquals(spent, spent.useStamp(minute(30)))
        // They don't raise the limit.
        assertEquals(15, ledger.useStamp(minute(1)).pledgeHour(minute(2))?.left)
        assertEquals(0, spent.useStamp(minute(60)).stamps.size)
    }

    @Test
    fun aRationForEachFullDayGivenUpAndAtLeastOneForMoreThanADay() {
        val table = mapOf(
            10 to listOf(1, 1, 1),
            15 to listOf(1, 1, 1),
            20 to listOf(1, 1, 2),
            30 to listOf(1, 1, 3),
            45 to listOf(1, 2, 5),
            60 to listOf(2, 3, 7),
        )
        for ((free, rations) in table) {
            assertEquals("$free", rations, listOf(2L, 3L, 7L).map { pledgeRations(free, Duration.ofDays(it)) })
            assertEquals(0, pledgeRations(free, day))
        }
    }

    @Test
    fun rationsComeAtTheEndOnceAndAreBlack() {
        val ledger = new.makePledge(20, Duration.ofDays(7), start)
        val end = start + Duration.ofDays(7)

        assertEquals(ledger, ledger.settle(end - hour))
        val settled = ledger.settle(end)
        assertEquals(listOf(Stamp.CHALLENGE, Stamp.CHALLENGE), settled.stamps.takeLast(2))
        assertEquals(settled, settled.settle(end + day))
    }

    @Test
    fun theNextPledgeDoesNotLoseWhatTheLastGave() {
        val ledger = new.makePledge(60, twoDays, start)

        assertEquals(3, ledger.makePledge(10, hour, start + twoDays).stamps.size)
    }

    @Test
    fun oneThatBlockingWasSwitchedOffInGivesNone() {
        val ledger = new.makePledge(20, twoDays, start).breakPledge(minute(5))

        assertEquals(0, ledger.rationsAtTheEnd(start + twoDays))
        // Switched off once it was over, it takes nothing back.
        val kept = new.makePledge(20, twoDays, start)
        assertEquals(kept, kept.breakPledge(start + twoDays))
    }
}

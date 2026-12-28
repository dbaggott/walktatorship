package app.dnbg.walktatorship

import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Rules
import app.dnbg.walktatorship.counting.addWalk
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineTest {
    private val now = Instant.parse("2026-12-27T12:00:00Z")

    private fun hours(hours: Long) = Duration.ofHours(hours)

    private fun Ledger.walk(minutes: Int, ago: Long = 0) = addWalk(minutes, now - hours(ago), now)

    @Test
    fun aNewWalkIsAtTheRightAndReachesTheLineWhenItRunsOut() {
        val ledger = Ledger().walk(30)
        val new = timeline(ledger, now)
        assertEquals(1f, new.place(new.bars.single().timeLeft))
        val end = timeline(ledger, now + hours(48))
        assertEquals(end.place(Duration.ZERO), end.place(end.bars.single().timeLeft))
        assertEquals(hours(6), end.past)
    }

    @Test
    fun whatIsFilledOnTheLiveBarsAddsUpToTheBalance() {
        val ledger = Ledger().walk(30, ago = 50).walk(20, ago = 45).walk(15).use(25, now)
        val shown = timeline(ledger, now)
        assertEquals(ledger.balance(now), shown.bars.filter { it.state != BarState.RAN_OUT }.sumOf { it.unused })
        assertEquals(listOf(BarState.RAN_OUT, BarState.SOON, BarState.LIVE), shown.bars.map { it.state })
        assertEquals(60, shown.lost)
    }

    @Test
    fun aBarTurnsOrangeSixHoursBeforeItRunsOut() {
        val ledger = Ledger().walk(10)
        fun state(later: Duration) = timeline(ledger, now + later).bars.single().state
        assertEquals(BarState.LIVE, state(hours(42) - Duration.ofSeconds(1)))
        assertEquals(BarState.SOON, state(hours(42)))
        assertEquals(BarState.RAN_OUT, state(hours(48)))
        // With all of it used, there is nothing to nudge about.
        val used = timeline(ledger.use(20, now), now + hours(42))
        assertEquals(BarState.LIVE, used.bars.single().state)
    }

    @Test
    fun aWalkLongGoneIsNotShown() {
        val ledger = Ledger().walk(10)
        assertEquals(1, timeline(ledger, now + hours(54)).bars.size)
        assertEquals(0, timeline(ledger, now + hours(55)).bars.size)
    }

    @Test
    fun walksKeepTheirTimeLeftWhenTheWindowIsMadeShorter() {
        val ledger = Ledger().walk(10).copy(rules = Rules(hoursToUse = 24))
        val shown = timeline(ledger, now)
        assertEquals(hours(48), shown.bars.single().timeLeft)
        assertEquals(1f, shown.place(shown.bars.single().timeLeft))
    }
}

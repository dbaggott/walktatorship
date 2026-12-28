package app.dnbg.walktatorship

import app.dnbg.walktatorship.counting.Ledger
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
    fun aNewWalkIsAtTheFarEndAndComesTowardNow() {
        val ledger = Ledger().walk(30)
        val new = timeline(ledger, now)
        // Permit 1's 5 days.
        assertEquals(hours(120), new.ahead)
        assertEquals(0f, new.place(Duration.ZERO))
        val later = timeline(ledger, now + hours(24))
        assertEquals(hours(24), later.bars.single().timeLeft)
        assertEquals(0.2f, later.place(later.bars.single().timeLeft))
    }

    @Test
    fun whatIsFilledOnTheBarsAddsUpToTheBalanceAndWhatRanOutIsGone() {
        val ledger = Ledger().walk(30, ago = 50).walk(20, ago = 45).walk(15).use(25, now)
        val shown = timeline(ledger, now)
        assertEquals(2, shown.bars.size)
        assertEquals(ledger.balance(now), shown.bars.sumOf { it.unused })
    }

    @Test
    fun aBarIsGoneOnceItRunsOut() {
        val ledger = Ledger().walk(10)
        assertEquals(1, timeline(ledger, now + hours(48) - Duration.ofSeconds(1)).bars.size)
        assertEquals(0, timeline(ledger, now + hours(48)).bars.size)
    }

    @Test
    fun walksWithLongerLeftThanTheLevelGivesAreStillOnIt() {
        val ledger = Ledger().addWalk(10, now, now, lasts = hours(200))
        val shown = timeline(ledger, now)
        assertEquals(hours(200), shown.bars.single().timeLeft)
        assertEquals(1f, shown.place(shown.bars.single().timeLeft))
    }
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class SacrificeTest {
    private val start = Instant.parse("2026-12-28T12:00:00Z")
    private val hour = Duration.ofHours(1)
    private val lasts = Duration.ofDays(5)
    private val new = Ledger().start(start)

    private fun minute(minutes: Long) = start.plusSeconds(60 * minutes)

    private fun Ledger.walk(from: Long, to: Long) =
        count(Stretch(minute(from), minute(to), (to - from + 1).toInt()))

    @Test
    fun noMinutesCanBeUsedUntilItEnds() {
        val ledger = new.sacrificeFor(hour, start)

        assertEquals(0, ledger.usable(minute(59)))
        assertEquals(60, ledger.balance(minute(59)))
        assertEquals(60, ledger.balance(minute(60)))
    }

    @Test
    fun noMinutesAreUsedInIt() {
        val ledger = new.sacrificeFor(hour, minute(10))

        assertEquals(59, ledger.use(1, minute(9)).balance(minute(10)))
        assertEquals(60, ledger.use(1, minute(10)).balance(minute(10)))
        assertEquals(59, ledger.use(1, minute(70)).balance(minute(70)))
    }

    @Test
    fun minutesRunOutThatMuchLater() {
        val ledger = new.sacrificeFor(hour, minute(10))

        assertEquals(start + lasts + hour, ledger.walks.single().runsOutAt)
    }

    @Test
    fun minutesThatHadRunOutStaySo() {
        val after = start + lasts + hour

        assertEquals(0, new.sacrificeFor(hour, after).balance(after))
    }

    @Test
    fun aWalkDuringItWaitsForItsEnd() {
        val ledger = new.sacrificeFor(hour, start).walk(10, 19)

        assertEquals(minute(60) + lasts, ledger.walks.last().runsOutAt)
        // It grows, and still waits only until the end.
        assertEquals(minute(60) + lasts, ledger.walk(10, 30).walks.last().runsOutAt)
        // Going on past the end, it has nothing to wait for.
        assertEquals(minute(70) + lasts, ledger.walk(10, 70).walks.last().runsOutAt)
    }

    @Test
    fun aWalkGoingOnWhenItStartsWaitsForWhatIsLeftOfIt() {
        val ledger = new.walk(0, 9).sacrificeFor(hour, minute(10)).walk(0, 20)

        assertEquals(minute(70) + lasts, ledger.walks.last().runsOutAt)
    }

    @Test
    fun aSecondOneAddsToWhatTheFirstPutOff() {
        val ledger = new.sacrificeFor(hour, start).sacrificeFor(hour, minute(60))

        assertEquals(start + lasts + hour + hour, ledger.walks.single().runsOutAt)
    }

    @Test
    fun oneAtATime() {
        val ledger = new.sacrificeFor(hour, start)

        assertEquals(ledger, ledger.sacrificeFor(Duration.ofDays(1), minute(5)))
    }

    @Test
    fun noRationIsUsedInIt() {
        val ledger = new.sacrificeFor(hour, start)

        assertEquals(ledger, ledger.useStamp(minute(5)))
    }

    @Test
    fun itIsNeverShorterThanAsked() {
        assertEquals(minute(61), sacrificeEnd(start.plusSeconds(1), hour))
    }
}

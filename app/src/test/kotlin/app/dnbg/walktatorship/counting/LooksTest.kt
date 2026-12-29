package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class LooksTest {
    private val now = Instant.parse("2026-12-28T12:00:00Z")

    private fun seconds(seconds: Long) = Duration.ofSeconds(seconds)

    private fun left(minutes: Int, runsOutIn: Duration = Duration.ofDays(1)) =
        Ledger(listOf(Walk(1, 0, now, minutes, now + runsOutIn)))

    private fun wait(ledger: Ledger, since: Long = 0, unbilled: Long = 0) =
        ledger.untilNextLook(now, seconds(since), seconds(2)) {
            Screen(now - seconds(2), unbilled = seconds(unbilled))
        }

    @Test
    fun withPlentyOfMinutesEveryHalfMinute() {
        assertEquals(seconds(30), wait(left(100)))
        assertEquals(seconds(10), wait(left(100), since = 20))
    }

    @Test
    fun everySecondWhenNearlyOutOrOut() {
        assertEquals(seconds(1), wait(left(2)))
        assertEquals(seconds(1), wait(left(0)))
        assertEquals(seconds(1), wait(left(100).sacrificeFor(Duration.ofHours(1), now)))
    }

    @Test
    fun asSoonAsMinutesRunOut() {
        assertEquals(seconds(7), wait(left(100, runsOutIn = seconds(7))))
    }

    @Test
    fun asSoonAsAWarningIsDue() {
        assertEquals(seconds(10), wait(left(31), unbilled = 50))
        assertEquals(seconds(30), wait(left(31), unbilled = 10))
        // Not sooner than screen time can be counted again.
        assertEquals(seconds(5), wait(left(16), unbilled = 59))
        assertEquals(seconds(30), wait(left(30), unbilled = 50))
    }
}

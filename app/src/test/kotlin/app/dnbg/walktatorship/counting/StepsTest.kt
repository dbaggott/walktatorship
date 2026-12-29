package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StepsTest {
    private val start = Instant.parse("2026-12-27T10:00:00Z")

    private fun at(minute: Int) = start + Duration.ofMinutes(minute.toLong())

    /** A phone whose step counter is read once in each minute it walks in. */
    private class Phone(val start: Instant) {
        var steps = Steps().read(1, 1000, start - Duration.ofHours(1), start)
        var ledger = Ledger()
        private var counter = 1000L
        private var now = start

        fun walk(vararg minutes: Int, perMinute: Int = 100) = walk(minutes.asIterable(), perMinute)

        fun walk(minutes: Iterable<Int>, perMinute: Int = 100) = apply {
            for (minute in minutes) {
                val at = start + Duration.ofMinutes(minute.toLong())
                now = maxOf(now, at)
                counter += perMinute
                steps = steps.read(1, counter, at, now)
                ledger = steps.stretches().fold(ledger) { counted, stretch -> counted.count(stretch) }
            }
        }

        val walked get() = ledger.shownWalks.map { it.walkedMinutes }
    }

    private fun phone() = Phone(start)

    @Test
    fun aWalkCountsFromFiveMinutesAndThenAllOfThem() {
        val phone = phone().walk(0..3)
        assertTrue(phone.ledger.walks.isEmpty())
        phone.walk(4)
        assertEquals(listOf(5), phone.walked)
        assertEquals(20, phone.ledger.balance(at(4)))
        phone.walk(5)
        assertEquals(listOf(6), phone.walked)
        assertEquals(at(5), phone.ledger.walks.single().endedAt)
        assertEquals(at(5) + Duration.ofDays(5), phone.ledger.walks.single().runsOutAt)
    }

    @Test
    fun aWalkKeepsAllItsStepsAlsoThoseOfPauses() {
        val phone = phone().walk(0..4).walk(5, perMinute = 20)
        // Not in the walk, as it doesn't go on to there yet.
        assertEquals(500, phone.ledger.walks.single().steps)
        phone.walk(6)
        assertEquals(620, phone.ledger.walks.single().steps)
        // More steps in a minute that is already counted.
        phone.walk(6, perMinute = 30)
        assertEquals(650, phone.ledger.walks.single().steps)
        assertEquals(listOf(6), phone.walked)
    }

    @Test
    fun aWalkWhoseFirstStepsAreForgottenKeepsNoneOrThoseItHad() {
        val walk = phone().walk(0..9).ledger.walks.single()
        val rest = Stretch(at(5), at(9), 5, steps = 500)
        assertEquals(1000, Ledger(listOf(walk)).count(rest).walks.single().steps)
        assertEquals(null, Ledger(listOf(walk.copy(steps = null))).count(rest).walks.single().steps)
    }

    @Test
    fun aWalkingMinuteHasAtLeastFiftySteps() {
        assertTrue(phone().walk(0..9, perMinute = 49).ledger.walks.isEmpty())
        assertEquals(listOf(5), phone().walk(0..4, perMinute = 50).walked)
    }

    @Test
    fun aPauseOfTwoMinutesDoesNotEndAWalkAndEarnsNothing() {
        assertEquals(listOf(6), phone().walk(0, 1, 2, 5, 6, 7).walked)
        assertTrue(phone().walk(0, 1, 2, 6, 7, 8).ledger.walks.isEmpty())
        assertEquals(listOf(5, 5), phone().walk(0..4).walk(8..12).walked)
    }

    @Test
    fun stepsReportedLateCountForTheMinutesTheyWereWalkedIn() {
        var steps = Steps().read(1, 0, at(0), at(0), ZoneOffset.UTC)
        // All of it arrives half an hour later, with the time of each reading.
        for (minute in 1..6) steps = steps.read(1, minute * 80L, at(minute), at(36), ZoneOffset.UTC)
        assertEquals(listOf(Stretch(at(1), at(6), 6, steps = 480, zone = ZoneOffset.UTC)), steps.stretches())
    }

    @Test
    fun lateStepsCanJoinTwoWalks() {
        val phone = phone().walk(0..4).walk(10..14)
        phone.ledger = phone.ledger.use(30, at(14))
        // Readings older than the latest one only happen here, to fill the gap.
        phone.walk(7)
        assertEquals(listOf(11), phone.walked)
        assertEquals(44 - 30, phone.ledger.balance(at(14)))
    }

    @Test
    fun itCarriesOnAfterThePhoneRestarts() {
        var steps = Steps().read(1, 5000, at(0), at(0)).read(1, 5100, at(1), at(1))
        // The counter starts again from nothing, so the first reading is only where to count from.
        steps = steps.read(2, 30, at(2), at(2))
        assertEquals(mapOf(at(1).epochSecond / 60 to 100), steps.byMinute)
        steps = steps.read(2, 130, at(3), at(3))
        assertEquals(100, steps.byMinute[at(3).epochSecond / 60])
    }

    @Test
    fun aDeletedWalkStaysAwayAlsoWhileItGoesOn() {
        val phone = phone().walk(0..4)
        phone.ledger = phone.ledger.deleteWalk(1)
        phone.walk(5..20)
        assertEquals(emptyList<Int>(), phone.walked)
        assertEquals(0, phone.ledger.balance(at(20)))
        // The next one counts.
        phone.walk(30..34)
        assertEquals(listOf(5), phone.walked)
    }

    @Test
    fun aDeletedWalkIsForgottenOnceItsStepsAre() {
        val ledger = phone().walk(0..4).ledger.deleteWalk(1)
        assertEquals(1, ledger.forgetDeleted(at(4) + STEPS_KEPT).walks.size)
        assertEquals(0, ledger.forgetDeleted(at(5) + STEPS_KEPT).walks.size)
    }

    @Test
    fun aWalkGoesOnUntilThePauseIsTooLong() {
        val walk = phone().walk(0..4).ledger.walks.single()
        assertTrue(walk.isGoingOn(at(7)))
        assertTrue(!walk.isGoingOn(at(8)))
    }
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LedgerTest {
    private val now = Instant.parse("2026-12-27T12:00:00Z")

    private fun hours(hours: Long) = Duration.ofHours(hours)

    private fun Ledger.walk(minutes: Int, ago: Long = 0) = addWalk(minutes, now - hours(ago), now)

    @Test
    fun aMinuteWalkedEarnsTwoForFortyEightHours() {
        val ledger = Ledger().walk(30)
        assertEquals(60, ledger.balance(now))
        assertEquals(Expiry(60, now + hours(48)), ledger.nextToRunOut(now))
    }

    @Test
    fun minutesRunOutFortyEightHoursAfterTheWalkEnded() {
        val ledger = Ledger().walk(30, ago = 10)
        val end = now + hours(38)
        assertEquals(60, ledger.balance(end - Duration.ofSeconds(1)))
        assertEquals(0, ledger.balance(end))
        assertNull(ledger.nextToRunOut(end))
    }

    @Test
    fun eachWalkRunsOutOnItsOwnClock() {
        val ledger = Ledger().walk(10, ago = 20).walk(15)
        assertEquals(50, ledger.balance(now))
        assertEquals(Expiry(20, now + hours(28)), ledger.nextToRunOut(now))
        assertEquals(30, ledger.balance(now + hours(28)))
    }

    @Test
    fun walksThatRunOutTogetherAreCountedTogether() {
        val ledger = Ledger().walk(10).walk(5)
        assertEquals(Expiry(30, now + hours(48)), ledger.nextToRunOut(now))
    }

    @Test
    fun theMinutesThatRunOutSoonestAreUsedFirst() {
        // Added newest first, so that the order of adding can't be what decides.
        val ledger = Ledger().walk(15).walk(10, ago = 20).use(25, now)
        assertEquals(listOf(5, 20), ledger.walks.map { it.used })
        assertEquals(Expiry(25, now + hours(48)), ledger.nextToRunOut(now))
    }

    @Test
    fun soonestMeansTheEndOfTheWindowNotOfTheWalk() {
        val long = Ledger().walk(10, ago = 20)
        val ledger = long.copy(rules = Rules(hoursToUse = 1)).walk(10).use(5, now)
        assertEquals(listOf(0, 5), ledger.walks.map { it.used })
    }

    @Test
    fun minutesThatRanOutAreNotUsed() {
        val ledger = Ledger().walk(10, ago = 47).walk(10)
        val later = now + hours(2)
        assertEquals(listOf(0, 5), ledger.use(5, later).walks.map { it.used })
    }

    @Test
    fun whatIsMoreThanThereIsIsIgnored() {
        val ledger = Ledger().walk(10).use(21, now)
        assertEquals(0, ledger.balance(now))
        assertEquals(listOf(20), ledger.walks.map { it.used })
        assertEquals(20, ledger.walk(10).balance(now))
    }

    @Test
    fun useCountedLateTakesWhatThereWasThen() {
        val ledger = Ledger().walk(10, ago = 47).walk(10)
        // Two hours ago, before the newer walk and before the older one ran out.
        assertEquals(listOf(5, 0), ledger.use(5, now - hours(2)).walks.map { it.used })
    }

    @Test
    fun thereIsNoLimitOnHowManyAreSaved() {
        val ledger = (1..10).fold(Ledger()) { ledger, _ -> ledger.walk(1440) }
        assertEquals(28_800, ledger.balance(now))
    }

    @Test
    fun changedNumbersCountOnlyForWalksAddedAfterwards() {
        val before = Ledger().walk(10)
        val after = before.copy(rules = Rules(3, 24))
        assertEquals(before.walks, after.walks)
        val ledger = after.walk(10)
        assertEquals(50, ledger.balance(now))
        assertEquals(Expiry(30, now + hours(24)), ledger.nextToRunOut(now))
    }

    @Test
    fun deletingAWalkTakesWhatWasLeftOfIt() {
        val ledger = Ledger().walk(10, ago = 1).walk(10).use(5, now)
        assertEquals(20, ledger.deleteWalk(1).balance(now))
        assertEquals(15, ledger.deleteWalk(2).balance(now))
    }
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveTest {
    private val now = Instant.parse("2030-12-28T12:00:00Z")

    private fun ago(days: Long) = now - Duration.ofDays(days)

    private fun Ledger.walked(daysAgo: Long, lasts: Duration = Duration.ofHours(48)) =
        addWalk(10, ago(daysAgo), now, lasts = lasts)

    @Test
    fun onlyOldWalksWithNothingLeftAreMoved() {
        val ledger = Ledger().walked(101).walked(99).walked(200, lasts = Duration.ofDays(300))

        assertEquals(listOf(1L), ledger.walksToMove(now).map { it.id })
        assertEquals(listOf(2L, 3L), ledger.withoutOld(now).walks.map { it.id })
    }

    @Test
    fun numbersAreNotUsedAgainWithNoWalksLeft() {
        val moved = Ledger().walked(200).walked(150).withoutOld(now)
        assertEquals(emptyList<Walk>(), moved.walks)

        assertEquals(3L, moved.start(now).walks.single().id)
    }

    @Test
    fun theNumberOfAWalkJoinedOrDeletedStaysUsed() {
        val ledger = Ledger().walked(1).walked(0)

        assertEquals(2L, ledger.deleteWalk(2).highestId)
    }
}

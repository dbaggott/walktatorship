package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PermitsTest {
    private val zone = ZoneOffset.UTC
    private val start = Instant.parse("2026-12-01T08:00:00Z")

    private fun at(day: Long = 0, minute: Long = 0) = start + Duration.ofDays(day) + Duration.ofMinutes(minute)

    /** A walk of so many minutes, from [minute] of [day]. */
    private fun Ledger.walk(minutes: Int, day: Long, minute: Long = 1) =
        count(Stretch(at(day, minute), at(day, minute + minutes - 1), minutes))

    private fun started() = Ledger().start(start)

    /** With a permit, granted at the start, and nothing walked. */
    private fun holding(permit: Int) = started().copy(permitsSince = List(permit) { start })

    private fun top() = holding(8).copy(walks = emptyList(), stamps = emptyList())

    private fun Ledger.newest() = walks.last()

    private fun Ledger.lasted() = Duration.between(newest().endedAt, newest().runsOutAt)

    private fun Ledger.apply(day: Long, minute: Long = 600) = applyForPermit(at(day, minute), zone)

    private fun Ledger.done(day: Long) = progress(at(day, 600), zone)

    /** Meets what permit 2 requires: 2 walks, one of 10 minutes, 40 in all. */
    private fun qualified() = started().walk(20, day = 0).walk(20, day = 1)

    @Test
    fun aPersonStartsWithPermitOneAnHourAndAStamp() {
        val ledger = started()
        assertEquals(1, ledger.permit)
        assertEquals(listOf(Stamp.PERMIT), ledger.stamps)
        assertEquals(60, ledger.balance(start))
        assertEquals(Expiry(60, at(5)), ledger.nextToRunOut(start))
        assertEquals(ledger, ledger.start(at(1)))
    }

    @Test
    fun someoneWhoAlreadyUsesTheAppKeepsWalksAndMinutes() {
        val before = Ledger().addWalk(30, at(minute = -60), start)
        val ledger = before.start(start)
        assertEquals(before.walks.single(), ledger.walks.first())
        assertEquals(before.balance(start) + 60, ledger.balance(start))
        // Walks from before don't count toward a permit.
        assertEquals(Requirements(0, 0, 0), ledger.progress(start, zone))
    }

    @Test
    fun eachPermitHasItsNumbers() {
        val walks = (1..8).map { holding(it).walk(11, day = 1) }
        assertEquals(listOf(44, 33, 33, 22, 22, 22, 16, 11), walks.map { it.newest().earned })
        assertEquals(listOf(5L, 5, 4, 4, 3, 2, 2, 2), walks.map { it.lasted().toDays() })
    }

    @Test
    fun eachPermitRequiresWhatTheTableSays() {
        assertEquals(
            listOf(
                Requirements(2, 10, 40),
                Requirements(3, 15, 70),
                Requirements(4, 20, 100),
                Requirements(5, 30, 130),
                Requirements(5, 40, 150),
                Requirements(6, 45, 180),
                Requirements(6, 60, 210),
            ),
            (1..7).map { holding(it).nextRequirements },
        )
        assertNull(holding(8).progress(start, zone))
    }

    @Test
    fun aGrowingWalkRoundsItsTotalDownNotEachPart() {
        var ledger = holding(7)
        for (minutes in 5..11) ledger = ledger.walk(minutes, day = 1)
        assertEquals(16, ledger.newest().earned)
    }

    @Test
    fun allThreeRequirementsGrantThePermit() {
        assertTrue(qualified().qualifies(at(1, 600), zone))
        // Two walks on one day count as two.
        assertTrue(started().walk(20, day = 0).walk(20, day = 0, minute = 60).qualifies(at(0, 600), zone))
        assertFalse("one walk", started().walk(60, day = 0).qualifies(at(0, 600), zone))
        assertFalse("too little", started().walk(20, day = 0).walk(19, day = 1).qualifies(at(1, 600), zone))
        val short = (0L..4).fold(started()) { ledger, i -> ledger.walk(9, day = 0, minute = 1 + i * 30) }
        assertFalse("no long walk", short.qualifies(at(0, 600), zone))
    }

    @Test
    fun onlyTodayAndTheSixDaysBeforeCount() {
        assertEquals(Requirements(2, 10, 40), qualified().done(6))
        // The walk of the first day is now 7 days old.
        assertEquals(Requirements(1, 10, 20), qualified().done(7))
        assertEquals(Requirements(0, 0, 0), qualified().done(8))
        assertFalse(qualified().qualifies(at(7, 600), zone))
    }

    @Test
    fun aDayIsOneOfTheCalendarNot24Hours() {
        // Late on the first day: still counted late on the seventh, and not just after midnight.
        val ledger = started().walk(20, day = 0, minute = 15 * 60)
        assertEquals(1, ledger.progress(at(6, 15 * 60 + 59), zone)!!.walks)
        assertEquals(0, ledger.progress(at(7, -7 * 60), zone)!!.walks)
    }

    @Test
    fun aDeletedWalkDoesNotCount() {
        val ledger = qualified()
        val without = ledger.deleteWalk(ledger.newest().id)
        assertEquals(Requirements(1, 10, 20), without.done(1))
        assertEquals(1, without.apply(1).permit)
    }

    @Test
    fun aGrantedPermitGivesAStampAndStartsAgain() {
        val ledger = qualified()
        val granted = ledger.apply(3)
        assertEquals(2, granted.permit)
        assertEquals(listOf(Stamp.PERMIT, Stamp.PERMIT), granted.stamps)
        assertNull(granted.denied)
        assertEquals(Requirements(0, 0, 0), granted.done(3))
        assertEquals(ledger.walks, granted.walks)
    }

    @Test
    fun aDenialStaysUntilThatPermitIsGranted() {
        val denied = started().walk(20, day = 0).apply(0)
        assertEquals(1, denied.permit)
        assertEquals(2, denied.denied)
        assertEquals(listOf(Stamp.PERMIT), denied.stamps)
        assertNull(denied.walk(20, day = 1).apply(3).denied)
    }

    /** Whether an application then, with the walking done, is granted. */
    private fun Ledger.grantedOn(day: Long, minute: Long = 600) = apply(day, minute).permit == permit + 1

    @Test
    fun thePermitHeldHasToBeThreeDaysOld() {
        val ledger = qualified()
        assertFalse(ledger.grantedOn(2, 23 * 60))
        assertTrue(ledger.grantedOn(3, 0))
        val notYet = ledger.apply(1)
        assertEquals(2, notYet.denied)
        assertTrue(notYet.notYet)
        assertTrue(notYet.tellNotYet)
        assertFalse(notYet.toldNotYet().tellNotYet)
        assertTrue(notYet.toldNotYet().notYet)
        val granted = notYet.apply(3)
        assertNull(granted.denied)
        assertFalse(granted.notYet)
        assertFalse(granted.tellNotYet)
    }

    @Test
    fun withTheWalkingNotDoneItIsDeniedWhateverTheBalance() {
        val denied = started().walk(20, day = 0).apply(1)
        assertFalse(denied.notYet)
        assertFalse(denied.tellNotYet)
        // A later denial replaces a not yet.
        val later = qualified().apply(1).apply(20)
        assertEquals(2, later.denied)
        assertFalse(later.notYet)
    }

    /** All minutes used but [left] on day 3, and then what was walked for. */
    private fun usedUpTo(left: Int): Ledger {
        val ledger = qualified()
        return ledger.use(ledger.balance(at(3)) - left, at(3))
    }

    @Test
    fun theBalanceHasToHaveStayedAtFifteenForThreeDays() {
        assertTrue(usedUpTo(15).grantedOn(3))
        assertFalse("too little now", usedUpTo(14).grantedOn(3))
        val again = usedUpTo(14).walk(40, day = 4)
        assertFalse("earned since", again.grantedOn(4))
        // Short until the walk on day 4, which starts the three days.
        val fed = again.walk(20, day = 6)
        assertFalse(fed.grantedOn(7, 0))
        assertTrue(fed.grantedOn(7, 60))
    }

    @Test
    fun aBalanceThatRanOutCountsAsShort() {
        // What was started with and walked for has all run out by day 7.
        val ledger = qualified().walk(20, day = 8).walk(20, day = 9)
        assertFalse(ledger.grantedOn(9))
        assertTrue(ledger.walk(20, day = 11).grantedOn(11, 700))
    }

    @Test
    fun aRationRaisesTheBalanceAndDoesNotHideThatItWasShort() {
        val short = usedUpTo(0)
        val fed = short.useStamp(at(3, 60))
        assertEquals(30, fed.balance(at(3, 60)))
        assertFalse(fed.grantedOn(5))
        assertTrue(fed.walk(20, day = 5).grantedOn(6, 60))
    }

    @Test
    fun screenTimeCountedLateStillShowsThatTheBalanceWasShort() {
        val ledger = qualified()
        val left = ledger.balance(at(3))
        // Walked for before the screen time of earlier is counted.
        val late = ledger.walk(40, day = 4).use(left, at(3))
        assertTrue(late.balance(at(4, 600)) >= READY_MINUTES)
        assertFalse(late.grantedOn(4))
    }

    @Test
    fun aPermitIsNeverTakenAway() {
        val granted = qualified().apply(3)
        assertEquals(2, granted.apply(30).permit)
        assertEquals(2, granted.settle(at(30)).permit)
    }

    @Test
    fun aWalkThatGoesOnWhileAPermitIsGrantedKeepsTheOldNumbers() {
        val ledger = qualified().walk(8, day = 4)
        val grown = ledger.apply(4, 5).walk(20, day = 4)
        assertEquals(80, grown.newest().earned)
        // It belongs to the old permit's application.
        assertEquals(Requirements(0, 0, 0), grown.done(4))
    }

    @Test
    fun aWalkTooShortToCountWhenAPermitIsGrantedHasTheNumbersOfItsStart() {
        val granted = qualified().apply(4, 3)
        assertEquals(40, granted.walk(10, day = 4).newest().earned)
        assertEquals(30, granted.walk(10, day = 4, minute = 4).newest().earned)
    }

    @Test
    fun aStampGivesThirtyMinutesThatLastAsThePermitSays() {
        val ledger = holding(3).copy(walks = emptyList()).useStamp(at(1))
        assertEquals(emptyList<Stamp>(), ledger.stamps)
        assertEquals(Expiry(30, at(5)), ledger.nextToRunOut(at(1)))
        assertEquals(20, ledger.use(10, at(1)).balance(at(1)))
        assertEquals(ledger, ledger.useStamp(at(2)))
    }

    @Test
    fun theLastStampIsTheOneUsed() {
        val ledger = started().copy(stamps = listOf(Stamp.PERMIT, Stamp.CHALLENGE))
        assertEquals(listOf(Stamp.PERMIT), ledger.useStamp(at(1)).stamps)
    }

    @Test
    fun challengesOpenWithPermitEightOneAtATime() {
        assertNull(holding(7).takeOn(Challenge.HALF_PAY, start).goingOn)
        val ledger = top().takeOn(Challenge.HALF_PAY, start)
        assertEquals(ledger, ledger.takeOn(Challenge.USE_IT_TODAY, at(1)))
    }

    @Test
    fun aChallengesNumbersCountForWalksThatStartWhileItGoesOn() {
        val half = top().takeOn(Challenge.HALF_PAY, at(1))
        val walked = half.walk(11, day = 1)
        assertEquals(5, walked.newest().earned)
        assertEquals(Duration.ofDays(2), walked.lasted())
        assertEquals(11, half.walk(11, day = 0).newest().earned)
        val today = top().takeOn(Challenge.USE_IT_TODAY, at(1)).walk(11, day = 1)
        assertEquals(11, today.newest().earned)
        assertEquals(Duration.ofHours(12), today.lasted())
    }

    @Test
    fun aWalkThatGoesOnWhenAChallengeEndsKeepsItsNumbers() {
        val ledger = top().takeOn(Challenge.HALF_PAY, start)
        val grown = ledger.walk(10, day = 3, minute = -20).settle(at(3, 5)).walk(100, day = 3, minute = -20)
        assertEquals(50, grown.newest().earned)
        // Only the 20 minutes of it that were in time count for the challenge.
        assertEquals(Result.FAILED, grown.attempts.single().result)
        assertEquals(20, grown.walkedFor(grown.attempts.single(), at(3)))
    }

    @Test
    fun aWalkThatBeganBeforeAChallengeKeepsThePermitsNumbersAndDoesNotCount() {
        val ledger = top().walk(10, day = 1).takeOn(Challenge.HALF_PAY, at(1, 5)).walk(90, day = 1)
        assertEquals(90, ledger.newest().earned)
        assertEquals(0, ledger.walkedFor(ledger.goingOn!!, at(2)))
    }

    @Test
    fun aChallengeDoneGivesItsStampsAtItsEnd() {
        val ledger = top().takeOn(Challenge.HALF_PAY, start).walk(60, day = 0)
        assertEquals(ledger, ledger.settle(at(3, -1)))
        val done = ledger.settle(at(3))
        assertEquals(Result.DONE, done.attempts.single().result)
        assertEquals(listOf(Stamp.CHALLENGE), done.stamps)
        assertEquals(done, done.settle(at(4)))
        // It can be done again.
        assertEquals(Challenge.HALF_PAY, done.takeOn(Challenge.HALF_PAY, at(4)).goingOn?.challenge)
    }

    @Test
    fun aChallengeFailsOnceTheLastStepsAreIn() {
        val ledger = top().takeOn(Challenge.USE_IT_TODAY, start).walk(59, day = 0)
        assertEquals(ledger, ledger.settle(at(3, 2)))
        val failed = ledger.settle(at(3, 3))
        assertEquals(Result.FAILED, failed.attempts.single().result)
        assertEquals(emptyList<Stamp>(), failed.stamps)
        assertEquals(ledger.walks, failed.walks)
    }

    @Test
    fun aDeletedWalkDoesNotCountForAChallenge() {
        val ledger = top().takeOn(Challenge.HALF_PAY, start).walk(60, day = 0)
        assertEquals(Result.FAILED, ledger.deleteWalk(ledger.newest().id).settle(at(4)).attempts.single().result)
    }

    @Test
    fun everyDayAsksForTwentyMinutesInEachTwentyFourHours() {
        var ledger = top().takeOn(Challenge.EVERY_DAY, start)
        for (day in 0L..6) ledger = ledger.walk(20, day).settle(at(day, 60))
        assertEquals(Challenge.EVERY_DAY, ledger.goingOn?.challenge)
        assertEquals(List(3) { Stamp.CHALLENGE }, ledger.settle(at(7)).stamps)
    }

    @Test
    fun everyDayEndsAsSoonAsADayIsMissed() {
        val ledger = top().takeOn(Challenge.EVERY_DAY, start).walk(20, day = 0).walk(19, day = 1)
        val failed = ledger.settle(at(2, 3))
        assertEquals(Result.FAILED, failed.attempts.single().result)
        // Walks from after the missed day have the permit's numbers again.
        assertEquals(20, failed.walk(20, day = 2, minute = 10).newest().earned)
    }

    @Test
    fun givingUpEndsTheNumbersAndGivesNothing() {
        val ledger = top().takeOn(Challenge.HALF_PAY, start).walk(60, day = 0).giveUp(at(1))
        assertNull(ledger.goingOn)
        assertEquals(emptyList<Stamp>(), ledger.stamps)
        assertEquals(30, ledger.newest().earned)
        assertEquals(30, ledger.walk(30, day = 1, minute = 10).newest().earned)
    }

    @Test
    fun aWalkBegunInTheMinuteAChallengeIsGivenUpHasThePermitsNumbers() {
        val press = at(1).plusSeconds(10)
        val half = top().takeOn(Challenge.HALF_PAY, start).giveUp(press)
        assertEquals(60, half.walk(60, day = 1, minute = 0).newest().earned)
        val today = top().takeOn(Challenge.USE_IT_TODAY, start).giveUp(press)
        assertEquals(Duration.ofDays(2), today.walk(60, day = 1, minute = 0).lasted())
    }

    @Test
    fun aWalkBegunInTheMinuteAPersonStartsCounts() {
        val ledger = Ledger().start(start.plusSeconds(10)).walk(10, day = 0, minute = 0)
        assertEquals(Requirements(1, 10, 10), ledger.progress(at(0, 30), zone))
    }
}

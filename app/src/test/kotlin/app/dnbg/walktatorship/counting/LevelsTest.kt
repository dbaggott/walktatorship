package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelsTest {
    private val zone = ZoneOffset.UTC
    private val start = Instant.parse("2026-12-01T08:00:00Z")

    private fun at(day: Long = 0, minute: Long = 0) = start + Duration.ofDays(day) + Duration.ofMinutes(minute)

    /** A walk of so many minutes, from [minute] of [day]. */
    private fun Ledger.walk(minutes: Int, day: Long, minute: Long = 1) =
        count(Stretch(at(day, minute), at(day, minute + minutes - 1), minutes))

    private fun started() = Ledger().start(start)

    /** At a level, reached at the start, with nothing walked. */
    private fun atLevel(level: Int) = started().copy(levelsSince = List(level) { start })

    private fun top() = atLevel(8).copy(walks = emptyList(), coupons = 0)

    private fun Ledger.newest() = walks.last()

    private fun Ledger.lasted() = Duration.between(newest().endedAt, newest().runsOutAt)

    private fun Ledger.open(day: Long) = mayMoveUp(at(day, 600), zone)

    @Test
    fun aPersonStartsAtLevelOneWithAnHourAndACoupon() {
        val ledger = started()
        assertEquals(1, ledger.level)
        assertEquals(1, ledger.coupons)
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
        assertEquals(1, ledger.coupons)
        // Walks from before don't count toward the goals.
        assertEquals(Goals(0, 0, 0), ledger.progress(start, zone))
    }

    @Test
    fun eachLevelHasItsNumbers() {
        val walks = (1..8).map { atLevel(it).walk(11, day = 1) }
        assertEquals(listOf(44, 33, 33, 22, 22, 22, 16, 11), walks.map { it.newest().earned })
        assertEquals(listOf(5L, 5, 4, 4, 3, 2, 2, 2), walks.map { it.lasted().toDays() })
    }

    @Test
    fun aGrowingWalkRoundsItsTotalDownNotEachPart() {
        var ledger = atLevel(7)
        for (minutes in 5..11) ledger = ledger.walk(minutes, day = 1)
        assertEquals(16, ledger.newest().earned)
    }

    @Test
    fun allThreeGoalsOpenTheNextLevel() {
        // 2 days in one week, one walk of 10, 40 in all.
        assertTrue(started().walk(20, day = 0).walk(20, day = 6).open(6))
        assertFalse("one day", started().walk(20, day = 0).walk(20, day = 0, minute = 60).open(0))
        assertFalse("no week", started().walk(20, day = 0).walk(20, day = 7).open(7))
        assertFalse("too little", started().walk(20, day = 0).walk(19, day = 1).open(1))
        val short = (0L..1).fold(started()) { ledger, day ->
            (0L..2).fold(ledger) { inner, i -> inner.walk(9, day, 1 + i * 30) }
        }
        assertFalse("no long walk", short.open(1))
    }

    @Test
    fun theDaysShownAreThoseOfTheLastSevenUntilThereAreEnough() {
        val one = started().walk(10, day = 0)
        assertEquals(1, one.progress(at(6), zone)!!.days)
        assertEquals(0, one.progress(at(7), zone)!!.days)
        // Once reached, it stays reached.
        assertEquals(2, one.walk(10, day = 1).progress(at(30), zone)!!.days)
    }

    @Test
    fun aDeletedWalkDoesNotCount() {
        val ledger = started().walk(20, day = 0).walk(20, day = 1)
        val without = ledger.deleteWalk(ledger.newest().id)
        assertEquals(Goals(1, 10, 20), without.progress(at(1), zone))
        assertEquals(without, without.moveUp(at(1, 600), zone))
    }

    @Test
    fun movingUpGivesACouponAndStartsTheGoalsAgain() {
        val ledger = started().walk(20, day = 0).walk(20, day = 1)
        val up = ledger.moveUp(at(1, 600), zone)
        assertEquals(2, up.level)
        assertEquals(2, up.coupons)
        assertEquals(Goals(0, 0, 0), up.progress(at(1, 600), zone))
        assertEquals(ledger.walks, up.walks)
        assertEquals(up, up.moveUp(at(1, 601), zone))
    }

    @Test
    fun aLevelWaitsForAsLongAsAPersonLikes() {
        val ledger = started().walk(20, day = 0).walk(20, day = 1)
        assertTrue(ledger.open(100))
        assertEquals(1, ledger.level)
    }

    @Test
    fun aWalkThatGoesOnWhileTheLevelChangesKeepsTheOldNumbers() {
        val ledger = started().walk(20, day = 0).walk(20, day = 1).walk(8, day = 2)
        val grown = ledger.moveUp(at(2, 5), zone).walk(20, day = 2)
        assertEquals(80, grown.newest().earned)
        // It belongs to the old level's goals.
        assertEquals(Goals(0, 0, 0), grown.progress(at(2, 60), zone))
    }

    @Test
    fun aWalkTooShortToCountWhenTheLevelChangesHasTheNumbersOfItsStart() {
        val up = started().walk(20, day = 0).walk(20, day = 1).moveUp(at(2, 3), zone)
        assertEquals(40, up.walk(10, day = 2).newest().earned)
        assertEquals(30, up.walk(10, day = 2, minute = 4).newest().earned)
    }

    @Test
    fun aCouponGivesThirtyMinutesThatLastAsTheLevelSays() {
        val ledger = atLevel(3).copy(walks = emptyList()).useCoupon(at(1))
        assertEquals(0, ledger.coupons)
        assertEquals(Expiry(30, at(5)), ledger.nextToRunOut(at(1)))
        assertEquals(20, ledger.use(10, at(1)).balance(at(1)))
        assertEquals(ledger, ledger.useCoupon(at(2)))
    }

    @Test
    fun challengesOpenAtLevelEightOneAtATime() {
        assertNull(atLevel(7).takeOn(Challenge.HALF_PAY, start).goingOn)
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
    fun aWalkThatBeganBeforeAChallengeKeepsTheLevelsNumbersAndDoesNotCount() {
        val ledger = top().walk(10, day = 1).takeOn(Challenge.HALF_PAY, at(1, 5)).walk(90, day = 1)
        assertEquals(90, ledger.newest().earned)
        assertEquals(0, ledger.walkedFor(ledger.goingOn!!, at(2)))
    }

    @Test
    fun aChallengeDoneGivesItsCouponsAtItsEnd() {
        val ledger = top().takeOn(Challenge.HALF_PAY, start).walk(60, day = 0)
        assertEquals(ledger, ledger.settle(at(3, -1)))
        val done = ledger.settle(at(3))
        assertEquals(Result.DONE, done.attempts.single().result)
        assertEquals(1, done.coupons)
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
        assertEquals(0, failed.coupons)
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
        assertEquals(3, ledger.settle(at(7)).coupons)
    }

    @Test
    fun everyDayEndsAsSoonAsADayIsMissed() {
        val ledger = top().takeOn(Challenge.EVERY_DAY, start).walk(20, day = 0).walk(19, day = 1)
        val failed = ledger.settle(at(2, 3))
        assertEquals(Result.FAILED, failed.attempts.single().result)
        // Walks from after the missed day have the level's numbers again.
        assertEquals(20, failed.walk(20, day = 2, minute = 10).newest().earned)
    }

    @Test
    fun givingUpEndsTheNumbersAndGivesNothing() {
        val ledger = top().takeOn(Challenge.HALF_PAY, start).walk(60, day = 0).giveUp(at(1))
        assertNull(ledger.goingOn)
        assertEquals(0, ledger.coupons)
        assertEquals(30, ledger.newest().earned)
        assertEquals(30, ledger.walk(30, day = 1, minute = 10).newest().earned)
    }

    @Test
    fun aWalkBegunInTheMinuteAChallengeIsGivenUpHasTheLevelsNumbers() {
        val press = at(1).plusSeconds(10)
        val half = top().takeOn(Challenge.HALF_PAY, start).giveUp(press)
        assertEquals(60, half.walk(60, day = 1, minute = 0).newest().earned)
        val today = top().takeOn(Challenge.USE_IT_TODAY, start).giveUp(press)
        assertEquals(Duration.ofDays(2), today.walk(60, day = 1, minute = 0).lasted())
    }

    @Test
    fun aWalkBegunInTheMinuteAPersonStartsCountsTowardTheGoals() {
        val ledger = Ledger().start(start.plusSeconds(10)).walk(10, day = 0, minute = 0)
        assertEquals(Goals(1, 10, 10), ledger.progress(at(0, 30), zone))
    }
}

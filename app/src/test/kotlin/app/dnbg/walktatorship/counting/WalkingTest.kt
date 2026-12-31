package app.dnbg.walktatorship.counting

import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkingTest {
    private val now = Instant.parse("2026-12-20T18:00:00Z")

    private fun walk(daysAgo: Long, minutes: Int, steps: Int? = minutes * 100, id: Long = daysAgo * 1000 + minutes): Walk {
        val at = now.minus(daysAgo, ChronoUnit.DAYS)
        return Walk(id, minutes, at, minutes, at, startedAt = at.minusSeconds(60L * (minutes - 1)), steps = steps)
    }

    private fun walking(walks: List<Walk>) = Ledger(walks).walking(now, ZoneOffset.UTC)

    private fun days(vararg minutes: Int) = minutes.mapIndexed { i, it -> walk(i + 1L, it) }

    @Test
    fun theGoalGoesFromTheMiddleDayToWhereTheBestQuarterBegins() {
        val walking = walking(days(10, 20, 25, 25, 30, 32, 164))

        assertEquals(Goal(25, 31), walking.minutes.goal)
        assertEquals(Goal(2500, 3100), walking.steps.goal)
    }

    @Test
    fun aGoalOfDaysAllAlikeStillHasAWidth() {
        val walking = walking(days(30, 30, 30, 30, 30, 30, 30))

        assertEquals(Goal(30, 33), walking.minutes.goal)
        assertEquals(Goal(3000, 3300), walking.steps.goal)
    }

    @Test
    fun todayAddsUpItsWalksAndIsNoPastDay() {
        val walking = walking(listOf(walk(0, 10), walk(0, 15), walk(1, 20)))

        assertEquals(25, walking.minutes.today)
        assertEquals(2500, walking.steps.today)
        assertEquals(15, walking.longest.today)
        assertEquals(listOf(20), walking.minutes.past)
        assertNull(walking.minutes.goal)
        // Room past the best day.
        assertEquals(40f, walking.minutes.scale)
    }

    @Test
    fun aWalkBelongsToTheDayItStarted() {
        val midnight = Instant.parse("2026-12-20T00:00:00Z")
        val over = Walk(1, 20, midnight.plusSeconds(600), 20, now, startedAt = midnight.minusSeconds(600))

        val walking = walking(listOf(over))

        assertEquals(0, walking.minutes.today)
        assertEquals(listOf(20), walking.minutes.past)
    }

    @Test
    fun deletedWalksAndRationsDoNotCount() {
        val walking = walking(listOf(walk(0, 10).copy(deleted = true), walk(1, 30).copy(source = Source.STAMP)))

        assertEquals(0, walking.minutes.today)
        assertEquals(emptyList<Int>(), walking.minutes.past)
    }

    @Test
    fun onlyTheLast28DaysCountWithEnoughWalkingDaysInThem() {
        val walking = walking((22L..28).map { walk(it, 20) } + walk(29, 90))

        assertEquals(List(7) { 20 }, walking.minutes.past)
    }

    @Test
    fun withFewerItLooksFurtherBackForTheLatestSeven() {
        val walking = walking((1L..3).map { walk(it, 20) } + (40L..48).map { walk(it, 30) })

        assertEquals(List(3) { 20 } + List(4) { 30 }, walking.minutes.past)
    }

    @Test
    fun nothingOlderThan90DaysIsLookedAt() {
        val walking = walking((89L..96).map { walk(it, 20) })

        assertEquals(2, walking.minutes.past.size)
        assertNull(walking.minutes.goal)
    }

    @Test
    fun daysWithStepsNotKeptAreLeftOutForTheStepsAlone() {
        val walking = walking(days(20, 20, 20) + walk(1, 10, steps = null, id = 1))

        assertEquals(2, walking.steps.past.size)
        assertNull(walking.steps.goal)
        assertEquals(3, walking.minutes.past.size)
        assertEquals(Goal(20, 22), walking.longest.goal)
    }

    @Test
    fun aGoalComesWithTheThirdDayAndSettlesByTheSeventh() {
        assertNull(walking(days(20, 20)).minutes.goal)
        assertEquals(0, walking(days(20, 20)).minutes.unsettled)
        for (count in 3..8) {
            val minutes = walking(days(*IntArray(count) { 20 })).minutes

            assertEquals(Goal(20, 22), minutes.goal)
            assertEquals(maxOf(0, 7 - count), minutes.unsettled)
        }
    }

    @Test
    fun aGoalStillSettlingIsMetLikeAnyOther() {
        assertTrue(walking(days(20, 20, 20) + walk(0, 20)).allMet)
    }

    @Test
    fun aGoalIsMetFromItsStartAndPassedAboveItsEnd() {
        val past = days(20, 20, 20, 20, 20, 20, 20)

        assertFalse(walking(past + walk(0, 19)).allMet)
        assertTrue(walking(past + walk(0, 20)).allMet)
        assertFalse(walking(past + walk(0, 22)).minutes.beyond)
        assertTrue(walking(past + walk(0, 23)).minutes.beyond)
    }
}

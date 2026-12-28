package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTest {
    private val start = Instant.parse("2026-12-27T12:00:00Z")

    private fun at(seconds: Long) = start.plusSeconds(seconds)

    private fun event(seconds: Long, happened: Happened, app: String = "video") =
        ScreenEvent(at(seconds), happened, app, "Main")

    private fun used(upTo: Long, vararg events: ScreenEvent) =
        Screen(start).read(events.toList(), at(upTo)) { it != "maps" }.minutesUsedAt

    @Test
    fun eachFullMinuteOfAnAppCounts() {
        assertEquals(listOf(at(70), at(130)), used(150, event(10, Happened.OPENED)))
    }

    @Test
    fun shortUsesAddUp() {
        val minutes = used(
            300,
            event(0, Happened.OPENED),
            event(40, Happened.LEFT),
            event(100, Happened.OPENED),
            event(130, Happened.LEFT),
        )
        assertEquals(listOf(at(120)), minutes)
    }

    @Test
    fun aFreeAppDoesNot() {
        assertEquals(emptyList<Instant>(), used(600, event(0, Happened.OPENED, "maps")))
    }

    @Test
    fun nothingCountsWhileTheScreenIsOffOrLocked() {
        val off = used(600, event(0, Happened.OPENED), event(30, Happened.SCREEN_OFF))
        val locked = used(600, event(0, Happened.LOCKED), event(1, Happened.OPENED))
        assertEquals(emptyList<Instant>(), off + locked)
    }

    @Test
    fun anAppBesideAFreeOneCounts() {
        assertEquals(1, used(60, event(0, Happened.OPENED, "maps"), event(0, Happened.OPENED)).size)
    }

    @Test
    fun closingAnEarlierScreenLeavesALikeOneInFront() {
        val minutes = used(
            70,
            event(0, Happened.OPENED),
            event(10, Happened.LEFT),
            event(10, Happened.OPENED),
            event(11, Happened.CLOSED),
        )
        assertEquals(1, minutes.size)
    }

    @Test
    fun anAppThatClosesWithoutLeavingStopsCounting() {
        assertEquals(emptyList<Instant>(), used(600, event(0, Happened.OPENED), event(30, Happened.CLOSED)))
    }

    @Test
    fun aPhoneThatLostPowerDoesNotCountTheTimeItWasOff() {
        assertEquals(emptyList<Instant>(), used(9000, event(0, Happened.OPENED), event(8000, Happened.STARTED_UP)))
    }

    @Test
    fun readingInPartsCountsTheSame() {
        val first = Screen(start).read(listOf(event(0, Happened.OPENED)), at(50)) { true }
        val second = first.screen.read(emptyList(), at(70)) { true }
        assertEquals(listOf(at(60)), first.minutesUsedAt + second.minutesUsedAt)
        assertEquals(Duration.ofSeconds(10), second.screen.unbilled)
    }
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RestTest {
    private val start = Instant.parse("2026-12-28T12:00:00Z")
    private val day = Duration.ofDays(1)
    private val lasts = Duration.ofDays(5)
    private val new = Ledger().start(start).setRest(true, 30, start)

    private fun minute(minutes: Long) = start.plusSeconds(60 * minutes)

    private fun at(seconds: Long) = start.plusSeconds(seconds)

    private fun reasons(ledger: Ledger, now: Instant) = ledger.shut(now)?.blocks?.map { it.reason }

    @Test
    fun aWarningThenTimeToFinishAndThenTheRest() {
        val ledger = new.startRest(start)

        assertEquals(at(30), ledger.shut(at(0))?.opens)
        assertEquals(listOf(Reason.WARNING), reasons(ledger, at(0)))
        assertEquals(0, ledger.usable(at(29)))
        assertNull(ledger.shut(at(30)))
        assertEquals(60, ledger.usable(at(30)))
        assertEquals(59, ledger.use(1, at(100)).balance(at(100)))
        assertEquals(listOf(Reason.REST), reasons(ledger, at(210)))
        assertEquals(at(510), ledger.shut(at(210))?.opens)
        assertNull(ledger.shut(at(510)))
    }

    @Test
    fun noMinutesAreUsedOrRunOutWhileItBlocks() {
        val ledger = new.startRest(start)

        assertEquals(60, ledger.use(1, at(10)).balance(at(10)))
        assertEquals(60, ledger.use(1, at(300)).balance(at(300)))
        assertEquals(start + lasts + Duration.ofSeconds(330), ledger.walks.single().runsOutAt)
    }

    @Test
    fun timeAlreadySpentAwayShortensItAndWhatItHeld() {
        val ledger = new.startRest(start).restEnds(at(400))

        assertEquals(at(400), ledger.rest?.until)
        assertEquals(start + lasts + Duration.ofSeconds(220), ledger.walks.single().runsOutAt)
        assertEquals(ledger, ledger.restEnds(at(500)))
    }

    @Test
    fun thereIsNoneWithoutBeingOnOrWithoutMinutes() {
        val off = new.setRest(false, 30, start)
        assertEquals(off, off.startRest(start))
        val none = new.use(60, start)
        assertEquals(none, none.startRest(start))
    }

    @Test
    fun thereIsNoWayOutOfOne() {
        val ledger = new.startRest(start)

        for (time in listOf(at(1), at(100), at(400))) {
            assertEquals(ledger, ledger.setRest(false, 30, time))
            assertEquals(ledger, ledger.setRest(true, 120, time))
            assertEquals(ledger, ledger.useStamp(time))
        }
        assertEquals(false, ledger.setRest(false, 30, at(510)).restOn)
    }

    @Test
    fun reasonsThatFollowOnEachOtherCountTogether() {
        val ledger = new.makePledge(45, day, start).startRest(minute(55)).use(15, minute(57))

        // The rest begins at 58:30 and lasts to 63:30, past the end of the hour.
        assertEquals(listOf(Reason.HOUR, Reason.REST), reasons(ledger, minute(57)))
        assertEquals(at(63 * 60 + 30), ledger.shut(minute(57))?.opens)
    }

    @Test
    fun aPledgesHourLimitKeepsMinutesFromRunningOut() {
        val ledger = new.makePledge(45, day, start).use(15, minute(20))

        assertEquals(start + lasts + Duration.ofMinutes(40), ledger.walks.single().runsOutAt)
        assertEquals(45, ledger.use(1, minute(30)).balance(minute(30)))
    }

    @Test
    fun timeSharedByTwoHoldsCountsOnce() {
        val ledger = new.hold(Hold(minute(10), minute(30))).hold(Hold(minute(20), minute(40)))

        assertEquals(start + lasts + Duration.ofMinutes(30), ledger.walks.single().runsOutAt)
    }

    @Test
    fun holdsAreForgottenOnceNoWalkNeedsThem() {
        val ledger = new.hold(Hold(minute(10), minute(30)))

        assertEquals(1, ledger.forgetHolds(start + day + day).holds.size)
        assertEquals(0, ledger.forgetHolds(start + lasts + lasts).holds.size)
    }

    private fun opened(seconds: Long, app: String) = ScreenEvent(at(seconds), Happened.OPENED, app, "Main")

    private fun left(seconds: Long, app: String) = ScreenEvent(at(seconds), Happened.LEFT, app, "Main")

    private fun Screen.after(upTo: Long, vararg events: ScreenEvent, rest: Rest? = null) =
        read(events.toList(), at(upTo), rest) { it != "free" }

    @Test
    fun timeOnAllAppsAddsUpUntilFiveMinutesAway() {
        val used = Screen(start).after(600, opened(0, "a"), left(300, "a"), opened(300, "b"), left(600, "b")).screen
        assertEquals(Duration.ofSeconds(600), used.stretch)
        // Not quite long enough away, in two reads.
        val away = used.after(750).screen.after(899).screen
        assertEquals(Duration.ofSeconds(600), away.stretch)
        assertEquals(Duration.ZERO, away.after(900).screen.stretch)
        val off = used.after(900, ScreenEvent(at(600), Happened.SCREEN_OFF)).screen
        assertEquals(Duration.ZERO, off.stretch)
    }

    @Test
    fun timeAwayBeforeTheRestCountsTowardIt() {
        val rest = Rest(start, 30)
        // Put down during the warning, and picked up after more than the rest.
        val read = Screen(start).after(
            600,
            opened(0, "a"),
            ScreenEvent(at(10), Happened.SCREEN_OFF),
            ScreenEvent(at(500), Happened.SCREEN_ON),
            rest = rest,
        )
        assertEquals(at(310), read.restEnds)
    }

    @Test
    fun inAnAppWhenItBeginsItLastsFiveMinutes() {
        val rest = Rest(start, 30)
        val read = Screen(start).after(220, opened(0, "a"), rest = rest)

        assertEquals(at(510), read.restEnds)
    }
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant

// What screen time uses minutes. Like the rest of the counting, nothing here
// knows about Android, and the time is always passed in.

private val MINUTE: Duration = Duration.ofMinutes(1)

enum class Happened {
    /** A screen of an app came to the front, or left it, or was closed. */
    OPENED, LEFT, CLOSED,
    SCREEN_ON, SCREEN_OFF, LOCKED, UNLOCKED,
    SHUT_DOWN, STARTED_UP,
}

/** Something the phone noted. [app] and [screen] are only there for an app's screen. */
data class ScreenEvent(val at: Instant, val happened: Happened, val app: String = "", val screen: String = "")

/**
 * What was read, when each minute of use was full, and when the rest is over,
 * if it began in what was read.
 */
data class Reading(val screen: Screen, val minutesUsedAt: List<Instant>, val restEnds: Instant? = null)

/**
 * What the phone showed [until] a time, and the [unbilled] use that isn't a whole
 * minute yet. [open] has the app of each screen in front, of which there are two
 * with a split screen. [toClose] counts the screens that left and weren't closed.
 * [stretch] is the time on apps that use minutes toward the next rest, and they
 * have been left alone since [awaySince], if none is in front.
 */
data class Screen(
    val until: Instant,
    val on: Boolean = true,
    val locked: Boolean = false,
    val open: Map<String, String> = emptyMap(),
    val toClose: Map<String, Int> = emptyMap(),
    val unbilled: Duration = Duration.ZERO,
    val stretch: Duration = Duration.ZERO,
    val awaySince: Instant? = null,
) {
    /** The apps in front that [uses] minutes, which are none while the screen is off or locked. */
    fun inUse(uses: (String) -> Boolean): Set<String> =
        if (on && !locked) open.values.filter(uses).toSet() else emptySet()

    /**
     * Reads what happened since [until], in order, up to [upTo]. Time counts
     * while the screen is on and unlocked, with an app in front that [uses] minutes.
     */
    fun read(events: List<ScreenEvent>, upTo: Instant, rest: Rest? = null, uses: (String) -> Boolean): Reading {
        var screen = this
        val minutes = mutableListOf<Instant>()
        var restEnds: Instant? = null

        fun advance(time: Instant) {
            if (time <= screen.until) return
            val passed = Duration.between(screen.until, time)
            screen = if (screen.inUse(uses).isNotEmpty()) {
                var unbilled = screen.unbilled + passed
                while (unbilled >= MINUTE) {
                    unbilled -= MINUTE
                    minutes += time - unbilled
                }
                screen.copy(until = time, unbilled = unbilled, stretch = screen.stretch + passed, awaySince = null)
            } else {
                val since = screen.awaySince ?: screen.until
                val rested = Duration.between(since, time) >= REST_LENGTH
                screen.copy(until = time, awaySince = since, stretch = if (rested) Duration.ZERO else screen.stretch)
            }
        }

        fun passTo(time: Instant) {
            if (rest != null && !rest.settled && screen.until < rest.begins && rest.begins <= time) {
                advance(rest.begins)
                // Time already spent away counts toward the rest.
                restEnds = (screen.awaySince ?: rest.begins) + REST_LENGTH
            }
            val over = restEnds ?: rest?.until
            if (over != null && screen.until < over && over <= time) {
                advance(over)
                screen = screen.copy(stretch = Duration.ZERO)
            }
            advance(time)
        }

        for (event in events) {
            // A phone that lost power noted no shutdown, so nobody knows until
            // when the last app was in front.
            if (event.happened == Happened.STARTED_UP) screen = screen.copy(open = emptyMap())
            passTo(event.at)
            screen = screen.after(event)
        }
        passTo(upTo)
        return Reading(screen, minutes, restEnds)
    }

    private fun after(event: ScreenEvent): Screen {
        val key = "${event.app}/${event.screen}"
        return when (event.happened) {
            Happened.OPENED -> copy(open = open + (key to event.app))
            Happened.LEFT ->
                if (key in open) copy(open = open - key, toClose = toClose + (key to (toClose[key] ?: 0) + 1)) else this
            // One that left closes later, when another like it may be in front.
            // One that closes without having left, as after a crash, is gone.
            Happened.CLOSED -> when (val waiting = toClose[key] ?: 0) {
                0 -> copy(open = open - key)
                1 -> copy(toClose = toClose - key)
                else -> copy(toClose = toClose + (key to waiting - 1))
            }
            Happened.SCREEN_ON -> copy(on = true)
            Happened.SCREEN_OFF -> copy(on = false)
            Happened.LOCKED -> copy(locked = true)
            Happened.UNLOCKED -> copy(locked = false)
            Happened.SHUT_DOWN, Happened.STARTED_UP ->
                copy(on = true, locked = false, open = emptyMap(), toClose = emptyMap())
        }
    }
}

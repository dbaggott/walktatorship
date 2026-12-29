package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit

// Screen time given up altogether: what a pledge of the whole hour does, and
// what was made as a sacrifice before there were pledges. Like the rest of the counting, nothing here
// knows about Android, and the time is always passed in.

/**
 * A time in which apps are blocked, with a [Hold] on the minutes.
 */
data class Sacrifice(val from: Instant, val until: Instant)

/** The sacrifice that is going on at [now], if one is. */
fun Ledger.sacrificing(now: Instant): Sacrifice? = sacrifice?.takeIf { now < it.until }

/** A sacrifice made at [now] ends on a whole minute, and is never shorter than asked. */
fun sacrificeEnd(now: Instant, length: Duration): Instant {
    val minute = now.truncatedTo(ChronoUnit.MINUTES)
    return (if (minute == now) minute else minute.plus(1, ChronoUnit.MINUTES)) + length
}

/** Gives up screen time from [now] for [length]. One at a time. */
fun Ledger.sacrificeFor(length: Duration, now: Instant): Ledger {
    if (sacrificing(now) != null) return this
    val made = Sacrifice(now.truncatedTo(ChronoUnit.MINUTES), sacrificeEnd(now, length))
    return copy(sacrifice = made).hold(Hold(made.from, made.until))
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit

// Screen time given up altogether: what a pledge of the whole hour does, and
// what was made as a sacrifice before there were pledges. Like the rest of the counting, nothing here
// knows about Android, and the time is always passed in.

/**
 * A time in which it is as if there were no minutes. None are used in it, and
 * none run out: those there are wait for [until].
 */
data class Sacrifice(val from: Instant, val until: Instant)

/** The sacrifice that is going on at [now], if one is. */
fun Ledger.sacrificing(now: Instant): Sacrifice? = sacrifice?.takeIf { now < it.until }

/** A sacrifice made at [now] ends on a whole minute, and is never shorter than asked. */
fun sacrificeEnd(now: Instant, length: Duration): Instant {
    val minute = now.truncatedTo(ChronoUnit.MINUTES)
    return (if (minute == now) minute else minute.plus(1, ChronoUnit.MINUTES)) + length
}

/**
 * Puts off when the walk's minutes run out by the time [sacrifice] takes from
 * them, unless they had run out before it.
 */
fun Walk.heldBy(sacrifice: Sacrifice?): Walk {
    val plain = runsOutAt - held
    val gap = if (sacrifice == null || plain <= sacrifice.from || endedAt >= sacrifice.until) {
        Duration.ZERO
    } else {
        Duration.between(maxOf(sacrifice.from, endedAt), sacrifice.until)
    }
    return copy(runsOutAt = plain + gap, held = gap)
}

/** Gives up screen time from [now] for [length]. One at a time. */
fun Ledger.sacrificeFor(length: Duration, now: Instant): Ledger {
    if (sacrificing(now) != null) return this
    val made = Sacrifice(now.truncatedTo(ChronoUnit.MINUTES), sacrificeEnd(now, length))
    // What an earlier sacrifice put off stays put off.
    return copy(walks = walks.map { it.copy(held = Duration.ZERO).heldBy(made) }, sacrifice = made)
}

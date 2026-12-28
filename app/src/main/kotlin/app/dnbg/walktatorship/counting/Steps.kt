package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant

// What makes steps a walk. Like the rest of the counting, nothing here knows
// about Android, and the time is always passed in.

/** A minute with at least this many steps is a walking minute. */
const val WALKING_STEPS = 50

/** A walk counts from this many walking minutes, and then all of them do. */
const val SHORTEST_WALK = 5

/** A walk goes on through this many minutes in a row that aren't walking minutes. */
const val LONGEST_PAUSE = 2

/** How long steps are remembered, for those the phone reports late. */
val STEPS_KEPT: Duration = Duration.ofHours(24)

private fun minuteOf(time: Instant) = Math.floorDiv(time.epochSecond, 60L)

private fun startOf(minute: Long) = Instant.ofEpochSecond(minute * 60)

/**
 * Walking minutes with no long pause between them: the [first] and the [last],
 * and how many there are, which leaves the pauses out. [steps] are all of those
 * from the first minute to the last, the pauses' too.
 */
data class Stretch(val first: Instant, val last: Instant, val minutes: Int, val steps: Int? = null)

/**
 * The steps of each recent minute, and the last reading of the step counter,
 * which counts up from when the phone started. [boot] tells one start from another.
 */
data class Steps(val byMinute: Map<Long, Int> = emptyMap(), val boot: Int? = null, val counter: Long = 0) {
    /**
     * Takes a reading of the counter made [at] a time, which may be a while
     * before [now]. The steps since the reading before count for that minute.
     * The first reading after the phone started only says where to count from.
     */
    fun read(boot: Int, counter: Long, at: Instant, now: Instant): Steps {
        val new = if (boot == this.boot) (counter - this.counter).coerceAtLeast(0) else 0
        val oldest = minuteOf(now - STEPS_KEPT)
        val kept = byMinute.filterKeys { it >= oldest }.toMutableMap()
        val minute = minuteOf(minOf(at, now))
        if (new > 0 && minute >= oldest) kept.merge(minute, new.toInt(), Int::plus)
        return Steps(kept, boot, counter)
    }

    fun stretches(): List<Stretch> {
        val walking = byMinute.filterValues { it >= WALKING_STEPS }.keys.sorted()
        val stretches = mutableListOf<MutableList<Long>>()
        for (minute in walking) {
            val current = stretches.lastOrNull()
            if (current != null && minute - current.last() <= LONGEST_PAUSE + 1) {
                current += minute
            } else {
                stretches += mutableListOf(minute)
            }
        }
        return stretches.map { minutes ->
            val span = minutes.first()..minutes.last()
            val steps = byMinute.filterKeys { it in span }.values.sum()
            Stretch(startOf(span.first), startOf(span.last), minutes.size, steps)
        }
    }
}

/** Whether more walking could still be added to this walk. */
fun Walk.isGoingOn(now: Instant) =
    startedAt != null && !deleted && minuteOf(now) - minuteOf(endedAt) <= LONGEST_PAUSE + 1

/**
 * The walking that goes on but isn't long enough to count yet, or null. It is
 * gone if it stops before it is.
 */
fun Ledger.startingWalk(steps: Steps, now: Instant): Stretch? = steps.stretches().lastOrNull()?.takeIf { stretch ->
    stretch.minutes < SHORTEST_WALK &&
        minuteOf(now) - minuteOf(stretch.last) <= LONGEST_PAUSE + 1 &&
        walks.none { it.startedAt != null && it.endedAt in stretch.first..stretch.last }
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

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
 * from the first minute to the last, the pauses' too. [zone] is the phone's time
 * zone at the first.
 */
data class Stretch(
    val first: Instant,
    val last: Instant,
    val minutes: Int,
    val steps: Int? = null,
    val zone: ZoneId? = null,
)

/**
 * The steps of each recent minute, and the last reading of the step counter,
 * which counts up from when the phone started. [boot] tells one start from another.
 * [byDay] has all the steps of each recent day, and [zones] the phone's time zone
 * from a minute on.
 */
data class Steps(
    val byMinute: Map<Long, Int> = emptyMap(),
    val boot: Int? = null,
    val counter: Long = 0,
    val byDay: Map<LocalDate, Int> = emptyMap(),
    val zones: Map<Long, ZoneId> = emptyMap(),
) {
    /**
     * Takes a reading of the counter made [at] a time, which may be a while
     * before [now], with the phone in [zone] now. The steps since the reading
     * before count for that minute, and for the day it was then.
     *
     * The first reading after the phone started only says where to count walks
     * from. Its steps still count for the day, if the phone started that day, at
     * [bootedAt]. [stepsOn] has what a day that is no longer here had, or null if
     * that can't be told, and then the day is left as it is.
     */
    fun read(
        boot: Int,
        counter: Long,
        at: Instant,
        now: Instant,
        zone: ZoneId = ZoneId.systemDefault(),
        bootedAt: Instant? = null,
        stepsOn: (LocalDate) -> Int? = { 0 },
    ): Steps {
        val noted = inZone(now, zone)
        val new = if (boot == this.boot) (counter - this.counter).coerceAtLeast(0) else 0
        val oldest = minuteOf(now - STEPS_KEPT)
        val kept = byMinute.filterKeys { it >= oldest }.toMutableMap()
        val minute = minuteOf(minOf(at, now))
        if (new > 0 && minute >= oldest) kept.merge(minute, new.toInt(), Int::plus)

        val then = noted.zoneAt(minute) ?: zone
        fun dateOf(time: Instant) = time.atZone(then).toLocalDate()
        val date = dateOf(startOf(minute))
        val restarted = this.boot != null && boot != this.boot
        val ofTheDay = if (restarted && bootedAt != null && dateOf(bootedAt) == date) counter else new
        val days = byDay.toMutableMap()
        if (ofTheDay > 0) {
            (days[date] ?: stepsOn(date))?.let { days[date] = it + ofTheDay.toInt() }
        }
        return Steps(kept, boot, counter, days, noted.zones)
    }

    /** Notes that the phone is in [zone] at [now]. */
    fun inZone(now: Instant, zone: ZoneId): Steps {
        // The one in force when the oldest remembered steps were taken is kept too.
        val before = zones.keys.filter { it < minuteOf(now - STEPS_KEPT) }.maxOrNull()
        val kept = zones.filterKeys { before == null || it >= before }
        val latest = kept.keys.maxOrNull()?.let(kept::get)
        return copy(zones = if (latest == zone) kept else kept + (minuteOf(now) to zone))
    }

    /** The phone's time zone in a [minute], or the first one noted for one before that. */
    private fun zoneAt(minute: Long): ZoneId? =
        (zones.keys.filter { it <= minute }.maxOrNull() ?: zones.keys.minOrNull())?.let(zones::get)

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
            Stretch(startOf(span.first), startOf(span.last), minutes.size, steps, zoneAt(span.first))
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

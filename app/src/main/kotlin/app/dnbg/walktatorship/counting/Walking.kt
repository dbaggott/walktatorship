package app.dnbg.walktatorship.counting

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

// Today's walking beside that of past days. It changes nothing, and a day with all goals met earns virtue.

/** A goal is worked out from the walking days among this many before today. */
const val GOAL_DAYS = 28L

/** With fewer than [SETTLED_DAYS] in those, the latest ones are looked for this far back. */
const val FURTHEST_DAYS = 90L

/** With fewer walking days than this there is no goal yet. */
const val FEWEST_DAYS = 3

/** A goal from fewer walking days than this is still settling. It is also how many are looked for further back. */
const val SETTLED_DAYS = 7

/** How far past the end of its goal, or its best day, a meter's scale goes. */
private const val SCALE_PAST_GOAL = 1.6f

/** A goal is reached at [from], and passed above [to]. */
data class Goal(val from: Int, val to: Int)

/** A number of [today], the same of each [past] day it is compared with, and the goal those give. */
data class Meter(val today: Int, val past: List<Int>, val goal: Goal?) {
    val met: Boolean get() = goal != null && today >= goal.from

    val beyond: Boolean get() = goal != null && today > goal.to

    /** How many more days it takes for the goal to settle, or 0 if it has or there is none. */
    val unsettled: Int get() = if (goal == null) 0 else maxOf(0, SETTLED_DAYS - past.size)

    /** What is at the end of the scale: some way past the goal or, without one, past the best day so far. */
    val scale: Float
        get() = (goal?.to ?: maxOf(today, past.maxOrNull() ?: 0, 1)) * SCALE_PAST_GOAL
}

/** The minutes walked, the steps on walks and the longest walk. */
data class Walking(val minutes: Meter, val steps: Meter, val longest: Meter) {
    val allMet: Boolean get() = minutes.met && steps.met && longest.met
}

/**
 * A walk belongs to the calendar day it started on, where it was walked. Days
 * without one are left out.
 */
fun Ledger.walking(now: Instant, zone: ZoneId): Walking = walkingOn(now.atZone(zone).toLocalDate(), zone)

/** The walking of the day [today], beside that of the days before it. */
fun Ledger.walkingOn(today: LocalDate, zone: ZoneId): Walking {
    val days = shownWalks.filter { it.source == Source.WALK }
        .groupBy { it.date(zone) }
    val todays = days[today].orEmpty()
    // Newest first.
    val before = days.filterKeys { it < today && it >= today.minusDays(FURTHEST_DAYS) }
        .toSortedMap(reverseOrder<LocalDate>())

    fun meter(unit: Int, counts: (List<Walk>) -> Boolean = { true }, of: (List<Walk>) -> Int): Meter {
        val known = before.filterValues(counts)
        val recent = known.filterKeys { it >= today.minusDays(GOAL_DAYS) }.values.toList()
        val past = (if (recent.size >= SETTLED_DAYS) recent else known.values.take(SETTLED_DAYS)).map(of)
        return Meter(of(todays), past, if (past.size >= FEWEST_DAYS) goal(past, unit) else null)
    }

    return Walking(
        minutes = meter(1) { walks -> walks.sumOf { it.walkedMinutes } },
        // A day with a walk whose steps weren't kept would look like less than it was.
        steps = meter(100, counts = { walks -> walks.all { it.steps != null } }) { walks ->
            walks.sumOf { it.steps ?: 0 }
        },
        longest = meter(1) { walks -> walks.maxOfOrNull { it.walkedMinutes } ?: 0 },
    )
}

/**
 * From the middle day to where the best quarter of days begins, each rounded to
 * whole [unit]s. It is at least a tenth as wide as where it starts, so that it
 * can be seen also when the days are all alike.
 */
private fun goal(days: List<Int>, unit: Int): Goal {
    val sorted = days.sorted()

    // Between two days where the place falls between them.
    fun units(part: Double): Int {
        val place = (sorted.size - 1) * part
        val below = place.toInt()
        val above = minOf(below + 1, sorted.lastIndex)
        return ((sorted[below] + (sorted[above] - sorted[below]) * (place - below)) / unit).roundToInt()
    }

    val from = units(0.5)
    val narrowest = maxOf(1, (from + 9) / 10)
    return Goal(from * unit, maxOf(units(0.75), from + narrowest) * unit)
}

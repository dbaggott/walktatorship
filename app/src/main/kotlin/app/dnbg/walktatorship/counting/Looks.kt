package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant

// When blocking next has something to look at. Like the rest of the counting,
// nothing here knows about Android, and the time is always passed in.

/** Screen time is counted at most this often, as each count is saved. */
val COUNT_APART: Duration = Duration.ofSeconds(5)

private val OFTEN: Duration = Duration.ofSeconds(1)
private val SELDOM: Duration = Duration.ofSeconds(30)

/** With this many minutes left or fewer, they are nearly out. */
private const val NEARLY_OUT = 2

/**
 * How long blocking can wait after [now] before it looks again, with screen time
 * last counted [sinceCount] ago. [screen] is what was saved then, and [settle]
 * how long it takes for a time to be counted. A window that comes up, and
 * anything that is saved, call for a look without waiting.
 */
fun Ledger.untilNextLook(now: Instant, sinceCount: Duration, settle: Duration, screen: () -> Screen?): Duration {
    val left = usable(now)
    // Also while apps are blocked, or a pledge soon will.
    val inHour = pledgeHour(now)?.left
    if (left <= NEARLY_OUT || (inHour != null && inHour <= NEARLY_OUT)) return OFTEN
    val due = mutableListOf(SELDOM - sinceCount)
    // A rest begins with nothing saved to say so, and is warned of once it is due.
    val resting = resting(now)
    if (resting != null) {
        if (resting.begins > now) due += Duration.between(now, resting.begins)
    } else if (restOn) {
        screen()?.let {
            val stretch = it.stretch + Duration.between(it.until, now)
            due += maxOf(Duration.ofMinutes(restAfter.toLong()) - stretch, OFTEN)
        }
    }
    // Minutes run out with nothing saved to say so.
    walks.filter { it.left(now) > 0 }.minOfOrNull { it.runsOutAt }?.let { due += Duration.between(now, it) }
    // The next minute used calls for a warning, which is to come on time.
    if (callsForWarning(left, left - 1)) {
        screen()?.let {
            val full = it.until + (Duration.ofMinutes(1) - it.unbilled) + settle
            due += maxOf(Duration.between(now, full), COUNT_APART - sinceCount)
        }
    }
    return maxOf(due.min(), Duration.ZERO)
}

package app.dnbg.walktatorship

import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.levelNumbers
import java.time.Duration
import java.time.Instant

// What the timeline of walks shows. Where it goes on the screen is in Display.kt.

/** A bar with minutes left turns orange this long before they run out. */
private val SOON: Duration = Duration.ofHours(6)

enum class BarState { LIVE, SOON, RAN_OUT }

/**
 * A walk's bar. It is as high as [earned], and filled for [unused] of those: what
 * can still be used, or for one that ran out, what was lost.
 */
data class Bar(val timeLeft: Duration, val earned: Int, val unused: Int, val state: BarState)

/**
 * The timeline reaches from [past] beyond the line where minutes run out, to
 * [ahead] of it. The bars are in the order they run out.
 */
data class Timeline(val ahead: Duration, val past: Duration, val bars: List<Bar>) {
    val lost: Int get() = bars.filter { it.state == BarState.RAN_OUT }.sumOf { it.unused }

    /** Where something with [timeLeft] is, from 0 at the left end to 1 at the right. */
    fun place(timeLeft: Duration): Float =
        (timeLeft + past).toMillis().toFloat() / (ahead + past).toMillis()
}

fun timeline(ledger: Ledger, now: Instant): Timeline {
    val window = ledger.levelNumbers.lasts
    // Walks added when there was longer to use them can have more left than that.
    val ahead = maxOf(window, ledger.shownWalks.maxOfOrNull { Duration.between(now, it.runsOutAt) } ?: window)
    val past = ahead.dividedBy(8)
    val bars = ledger.shownWalks.sortedBy { it.runsOutAt }.mapNotNull { walk ->
        val timeLeft = Duration.between(now, walk.runsOutAt)
        if (timeLeft < past.negated()) return@mapNotNull null
        val state = when {
            walk.hasRunOut(now) -> BarState.RAN_OUT
            timeLeft <= SOON && walk.used < walk.earned -> BarState.SOON
            else -> BarState.LIVE
        }
        Bar(timeLeft, walk.earned, walk.earned - walk.used, state)
    }
    return Timeline(ahead, past, bars)
}

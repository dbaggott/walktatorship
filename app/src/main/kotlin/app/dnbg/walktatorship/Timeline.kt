package app.dnbg.walktatorship

import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.permitNumbers
import java.time.Duration
import java.time.Instant

// What the timeline of walks shows. Where it goes on the screen is in Display.kt.

/** A bar for minutes that haven't run out. It is as high as [earned], and filled for [unused] of those. */
data class Bar(val timeLeft: Duration, val earned: Int, val unused: Int, val source: Source)

/** The timeline reaches from now to [ahead] of it. The bars are in the order they run out. */
data class Timeline(val ahead: Duration, val bars: List<Bar>) {
    /** Where something with [timeLeft] is, from 0 for now to 1 at the far end. */
    fun place(timeLeft: Duration): Float = timeLeft.toMillis().toFloat() / ahead.toMillis()
}

fun timeline(ledger: Ledger, now: Instant): Timeline {
    val window = ledger.permitNumbers.lasts
    // Walks added when there was longer to use them can have more left than that.
    val ahead = maxOf(window, ledger.shownWalks.maxOfOrNull { Duration.between(now, it.runsOutAt) } ?: window)
    val bars = ledger.shownWalks.filterNot { it.hasRunOut(now) }.sortedBy { it.runsOutAt }.map {
        Bar(Duration.between(now, it.runsOutAt), it.earned, it.earned - it.used, it.source)
    }
    return Timeline(ahead, bars)
}

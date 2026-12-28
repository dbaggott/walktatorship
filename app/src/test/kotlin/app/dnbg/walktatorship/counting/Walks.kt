package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit

/** A walk as it was added by hand, before walks were noticed. Ones like it are still on phones. */
fun Ledger.addWalk(
    minutes: Int,
    endedAt: Instant,
    now: Instant,
    perMinute: Int = 2,
    lasts: Duration = Duration.ofHours(48),
): Ledger {
    require(endedAt <= now)
    val ended = endedAt.truncatedTo(ChronoUnit.MINUTES)
    val walk = Walk(
        id = (walks.maxOfOrNull { it.id } ?: 0) + 1,
        walkedMinutes = minutes,
        endedAt = ended,
        earned = minutes * perMinute,
        runsOutAt = ended + lasts,
        halvesPerMinute = 2 * perMinute,
    )
    return copy(walks = walks + walk)
}

/** So many minutes run out at [at]. */
data class Expiry(val minutes: Int, val at: Instant)

/** The minutes that run out first, or null if there are none. */
fun Ledger.nextToRunOut(now: Instant): Expiry? {
    val left = walks.filter { it.left(now) > 0 }
    val at = left.minOfOrNull { it.runsOutAt } ?: return null
    return Expiry(left.filter { it.runsOutAt == at }.sumOf { it.left(now) }, at)
}

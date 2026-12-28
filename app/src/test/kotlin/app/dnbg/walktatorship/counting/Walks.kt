package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit

/** A walk as it was added by hand, before walks were noticed. Ones like it are still on phones. */
fun Ledger.addWalk(minutes: Int, endedAt: Instant, now: Instant): Ledger {
    require(endedAt <= now)
    val ended = endedAt.truncatedTo(ChronoUnit.MINUTES)
    val walk = Walk(
        id = (walks.maxOfOrNull { it.id } ?: 0) + 1,
        walkedMinutes = minutes,
        endedAt = ended,
        earned = minutes * rules.screenMinutesPerMinuteWalked,
        runsOutAt = ended + Duration.ofHours(rules.hoursToUse.toLong()),
    )
    return copy(walks = walks + walk)
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit

// The counting rules. Nothing here knows about Android or the screen, and the
// time is always passed in.

/** The two numbers a person can change. */
data class Rules(val screenMinutesPerMinuteWalked: Int = 2, val hoursToUse: Int = 48) {
    init {
        require(screenMinutesPerMinuteWalked in RATE)
        require(hoursToUse in HOURS)
    }

    companion object {
        val RATE = 1..100
        val HOURS = 1..8760
    }
}

/** The lengths a walk can have, in minutes. */
val WALK_MINUTES = 1..1440

/**
 * A walk and what is left of what it earned. [earned] and [runsOutAt] are fixed
 * when it is added, so that later changes to the [Rules] leave it alone.
 */
data class Walk(
    val id: Long,
    val walkedMinutes: Int,
    val endedAt: Instant,
    val earned: Int,
    val runsOutAt: Instant,
    val used: Int = 0,
) {
    fun hasRunOut(now: Instant) = now >= runsOutAt

    fun left(now: Instant) = if (hasRunOut(now)) 0 else earned - used
}

/** So many minutes run out at [at]. */
data class Expiry(val minutes: Int, val at: Instant)

data class Ledger(val rules: Rules = Rules(), val walks: List<Walk> = emptyList()) {
    fun balance(now: Instant): Int = walks.sumOf { it.left(now) }

    /** The minutes that run out first, or null if there are none. */
    fun nextToRunOut(now: Instant): Expiry? {
        val left = walks.filter { it.left(now) > 0 }
        val at = left.minOfOrNull { it.runsOutAt } ?: return null
        return Expiry(left.filter { it.runsOutAt == at }.sumOf { it.left(now) }, at)
    }

    /** Adds a walk that has ended. Times are kept to the minute. */
    fun addWalk(walkedMinutes: Int, endedAt: Instant, now: Instant): Ledger {
        require(walkedMinutes in WALK_MINUTES)
        require(endedAt <= now) { "A walk can't end in the future" }
        val ended = endedAt.truncatedTo(ChronoUnit.MINUTES)
        val walk = Walk(
            id = (walks.maxOfOrNull { it.id } ?: 0) + 1,
            walkedMinutes = walkedMinutes,
            endedAt = ended,
            earned = walkedMinutes * rules.screenMinutesPerMinuteWalked,
            runsOutAt = ended + Duration.ofHours(rules.hoursToUse.toLong()),
        )
        return copy(walks = walks + walk)
    }

    /**
     * Takes a walk out, with what is left of it. Minutes already used from it
     * aren't taken from other walks instead.
     */
    fun deleteWalk(id: Long): Ledger = copy(walks = walks.filterNot { it.id == id })

    /** Uses minutes, those that run out soonest first. */
    fun use(minutes: Int, now: Instant): Ledger {
        require(minutes in 1..balance(now)) { "Can't use $minutes of ${balance(now)} minutes" }
        var wanted = minutes
        val taken = walks.sortedWith(compareBy({ it.runsOutAt }, { it.endedAt }, { it.id }))
            .associate { walk ->
                val take = minOf(wanted, walk.left(now))
                wanted -= take
                walk.id to take
            }
        return copy(walks = walks.map { it.copy(used = it.used + taken.getValue(it.id)) })
    }
}

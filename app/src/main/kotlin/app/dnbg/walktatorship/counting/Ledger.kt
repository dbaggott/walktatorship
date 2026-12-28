package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant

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

/**
 * A walk and what is left of what it earned. What a minute of it earns, and how
 * long after its end it [runsOutAt], are fixed when it is first counted, so
 * that later changes to the [Rules] leave it alone.
 *
 * A walk that was noticed has the time it [startedAt]. One added by hand, before
 * walks were noticed, doesn't. A noticed walk that was [deleted] is kept a
 * while, unseen, so that the same steps don't bring it back.
 */
data class Walk(
    val id: Long,
    val walkedMinutes: Int,
    val endedAt: Instant,
    val earned: Int,
    val runsOutAt: Instant,
    val used: Int = 0,
    val startedAt: Instant? = null,
    val deleted: Boolean = false,
) {
    fun hasRunOut(now: Instant) = now >= runsOutAt

    fun left(now: Instant) = if (deleted || hasRunOut(now)) 0 else earned - used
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

    /** The walks to show, which leaves out the deleted ones. */
    val shownWalks: List<Walk> get() = walks.filterNot { it.deleted }

    /**
     * Counts a stretch of walking: as a new walk, or as more of the one already
     * counted from it. Steps reported late can join two walks into one.
     */
    fun count(stretch: Stretch): Ledger {
        val known = walks.filter { it.startedAt != null && it.endedAt in stretch.first..stretch.last }
        val first = known.minByOrNull { it.endedAt }
        if (first == null) {
            if (stretch.minutes < SHORTEST_WALK) return this
            val walk = Walk(
                id = (walks.maxOfOrNull { it.id } ?: 0) + 1,
                walkedMinutes = stretch.minutes,
                endedAt = stretch.last,
                earned = stretch.minutes * rules.screenMinutesPerMinuteWalked,
                runsOutAt = stretch.last + Duration.ofHours(rules.hoursToUse.toLong()),
                startedAt = stretch.first,
            )
            return copy(walks = walks + walk)
        }
        // A deleted walk and one that wasn't stay as they are.
        if (known.any { it.deleted != first.deleted }) return this
        val more = stretch.minutes - known.sumOf { it.walkedMinutes }
        if (more <= 0) return this
        val grown = first.copy(
            walkedMinutes = stretch.minutes,
            endedAt = stretch.last,
            earned = known.sumOf { it.earned } + more * (first.earned / first.walkedMinutes),
            runsOutAt = stretch.last + Duration.between(first.endedAt, first.runsOutAt),
            used = known.sumOf { it.used },
            startedAt = minOf(first.startedAt!!, stretch.first),
        )
        val joined = known.map { it.id }.toSet() - first.id
        return copy(walks = walks.filterNot { it.id in joined }.map { if (it.id == first.id) grown else it })
    }

    /**
     * Takes a walk out, with what is left of it. Minutes already used from it
     * aren't taken from other walks instead.
     */
    fun deleteWalk(id: Long): Ledger = copy(
        walks = walks.mapNotNull {
            when {
                it.id != id -> it
                it.startedAt == null -> null
                else -> it.copy(deleted = true)
            }
        },
    )

    /** Drops the deleted walks whose steps are no longer remembered. */
    fun forgetDeleted(now: Instant): Ledger =
        copy(walks = walks.filterNot { it.deleted && it.endedAt < now - STEPS_KEPT })

    /**
     * Uses minutes as of [at], those that run out soonest first. Screen time may
     * be counted a while after it happened, so this takes only from walks that
     * had started by then and hadn't run out. What is more than they have left
     * is ignored: minutes are never owed.
     */
    fun use(minutes: Int, at: Instant): Ledger {
        var wanted = minutes
        val taken = walks.filter { (it.startedAt ?: it.endedAt) <= at }
            .sortedWith(compareBy({ it.runsOutAt }, { it.endedAt }, { it.id }))
            .associate { walk ->
                val take = minOf(wanted, walk.left(at))
                wanted -= take
                walk.id to take
            }
        return copy(walks = walks.map { it.copy(used = it.used + (taken[it.id] ?: 0)) })
    }
}

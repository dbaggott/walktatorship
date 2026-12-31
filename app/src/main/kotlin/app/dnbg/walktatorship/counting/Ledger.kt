package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

// The counting rules. Nothing here knows about Android or the screen, and the
// time is always passed in.

/** Where minutes came from. */
enum class Source { WALK, STAMP, START }

/**
 * A walk and what is left of what it earned. What a minute of it earns, and how
 * long after its end it [runsOutAt], are those of when it started, so that
 * a new permit and challenges leave it alone. The minutes of a used stamp, and
 * those a person starts with, are kept the same way, with nothing walked.
 *
 * A walk that was noticed has the time it [startedAt]. One added by hand, before
 * walks were noticed, doesn't. A noticed walk that was [deleted] is kept a
 * while, unseen, so that the same steps don't bring it back. [steps] are those
 * from its start to its end, or null if they weren't kept. [held] is how much
 * later it runs out for the times apps were blocked. [zone] is the time zone it
 * was walked in, or null if that wasn't kept.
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
    val halvesPerMinute: Int = 0,
    val source: Source = Source.WALK,
    val steps: Int? = null,
    val held: Duration = Duration.ZERO,
    val zone: ZoneId? = null,
) {
    fun hasRunOut(now: Instant) = now >= runsOutAt

    fun left(now: Instant) = if (deleted || hasRunOut(now)) 0 else earned - used

    /** The day it is shown on: the one it started on where it was walked, or else [elsewhere]. */
    fun date(elsewhere: ZoneId): LocalDate = (startedAt ?: endedAt).atZone(zone ?: elsewhere).toLocalDate()
}

/**
 * [permitsSince] has when each permit that is held was granted, permit 1 first.
 * [attempts] are the goes at challenges, and [stamps] those not yet used, in the
 * order they were issued. [denied] is the permit that was last applied for and
 * not granted, which was [notYet] if only the balance was in the way, as a
 * person has still to be told with [tellNotYet]. [shortAt] is the last time the
 * balance is known to have been under [READY_MINUTES], or else when keeping
 * track of that began. [sacrifice] is the latest time in which all screen time was given
 * up, and [pledge] the latest one made. [holds] are the times apps were blocked
 * for another reason than running out. With [restOn], a rest comes after
 * [restAfter] minutes on apps, and [rest] is the latest one. [virtue] is what has
 * been given up for good. [lastId] is the highest number a walk has had, so that
 * none is used again once its walk is gone.
 */
data class Ledger(
    val walks: List<Walk> = emptyList(),
    val permitsSince: List<Instant> = emptyList(),
    val attempts: List<Attempt> = emptyList(),
    val stamps: List<Stamp> = emptyList(),
    val denied: Int? = null,
    val notYet: Boolean = false,
    val tellNotYet: Boolean = false,
    val shortAt: Instant? = null,
    val sacrifice: Sacrifice? = null,
    val pledge: Pledge? = null,
    val holds: List<Hold> = emptyList(),
    val restOn: Boolean = true,
    val restAfter: Int = 45,
    val rest: Rest? = null,
    val lastId: Long = 0,
    val virtue: Virtue = Virtue(),
) {
    /** The minutes there are, also while apps are blocked. See [usable]. */
    fun balance(now: Instant): Int = walks.sumOf { it.left(now) }

    /**
     * Starts with permit 1, with minutes and a stamp, so that apps aren't blocked
     * at once. This is for a new person, and for one who used the app before
     * there were permits, whose walks stay. Once started, it changes nothing.
     */
    fun start(now: Instant): Ledger {
        if (permitsSince.isNotEmpty()) return this
        // On a whole minute, so that a walk begun in this one counts.
        val since = now.truncatedTo(ChronoUnit.MINUTES)
        val started = copy(permitsSince = listOf(since), stamps = stamps + Stamp.PERMIT)
        return started.give(STARTING_MINUTES, Source.START, now)
    }

    /**
     * Turns the last stamp into minutes, which last as long as the permit's do.
     * Not while apps are blocked, when they couldn't be used, or a rest is on its way.
     */
    fun useStamp(now: Instant): Ledger = if (stamps.isEmpty() || shut(now) != null || resting(now) != null) {
        this
    } else {
        copy(stamps = stamps.dropLast(1)).give(STAMP_MINUTES, Source.STAMP, now)
    }

    private fun give(minutes: Int, source: Source, now: Instant): Ledger {
        // On a whole minute, as walks are.
        val at = now.truncatedTo(ChronoUnit.MINUTES)
        val given = Walk(highestId + 1, 0, at, minutes, at + permitNumbers.lasts, source = source)
        return noteShort(now).adding(given.heldBy(holds))
    }

    /**
     * Notes it if the balance is short at [time]. Between gains it only goes
     * down, so that looking just before each gain misses no time it was short.
     */
    private fun noteShort(time: Instant) = if (balance(time) < READY_MINUTES) shortAsOf(time) else this

    private fun shortAsOf(time: Instant) = copy(shortAt = shortAt?.let { maxOf(it, time) } ?: time)

    /**
     * Whether the balance has stayed up long enough for the next permit: not
     * short for [READY_AFTER], all of it with the current permit.
     */
    fun ready(now: Instant): Boolean {
        val since = listOfNotNull(permitsSince.lastOrNull(), shortAt).maxOrNull() ?: return false
        return balance(now) >= READY_MINUTES && Duration.between(since, now) >= READY_AFTER
    }

    /** The highest number a walk has had. */
    val highestId: Long get() = maxOf(lastId, walks.maxOfOrNull { it.id } ?: 0)

    private fun adding(walk: Walk) = copy(walks = walks + walk, lastId = maxOf(highestId, walk.id))

    /** The ledger with only the walks that [keep] says, whose numbers stay used. */
    fun keeping(keep: (Walk) -> Boolean): Ledger {
        val kept = walks.filter(keep)
        return if (kept.size == walks.size) this else copy(walks = kept, lastId = highestId)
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
            val numbers = numbersAt(stretch.first)
            val walk = Walk(
                id = highestId + 1,
                walkedMinutes = stretch.minutes,
                endedAt = stretch.last,
                earned = numbers.earned(stretch.minutes),
                runsOutAt = stretch.last + numbers.lasts,
                startedAt = stretch.first,
                halvesPerMinute = numbers.halvesPerMinute,
                steps = stretch.steps,
                zone = stretch.zone,
            )
            return noteShort(stretch.last).adding(walk.heldBy(holds))
        }
        // A deleted walk and one that wasn't stay as they are.
        if (known.any { it.deleted != first.deleted }) return this
        // The stretch's steps are the walk's while it still reaches back to the
        // start of it: the earliest minutes are forgotten after a while.
        val steps = stretch.steps?.takeIf { known.all { stretch.first <= it.startedAt!! } }
        val more = stretch.minutes - known.sumOf { it.walkedMinutes }
        if (more <= 0) {
            // Steps can still come in for a minute that is already counted.
            if (steps == null || known.size > 1 || steps == first.steps) return this
            return copy(walks = walks.map { if (it.id == first.id) it.copy(steps = steps) else it })
        }
        // The whole walk's total is rounded down, not each part that was added to it.
        val rate = first.halvesPerMinute
        val added = (first.walkedMinutes + more) * rate / 2 - first.walkedMinutes * rate / 2
        val grown = first.copy(
            walkedMinutes = stretch.minutes,
            endedAt = stretch.last,
            earned = known.sumOf { it.earned } + added,
            runsOutAt = stretch.last + Duration.between(first.endedAt, first.runsOutAt - first.held),
            held = Duration.ZERO,
            used = known.sumOf { it.used },
            startedAt = minOf(first.startedAt!!, stretch.first),
            steps = steps ?: first.steps.takeIf { known.size == 1 },
        ).heldBy(holds)
        val joined = known.map { it.id }.toSet() - first.id
        val left = noteShort(stretch.last).keeping { it.id !in joined }
        return left.copy(walks = left.walks.map { if (it.id == first.id) grown else it })
    }

    /**
     * Takes a walk out, with what is left of it. Minutes already used from it
     * aren't taken from other walks instead.
     */
    fun deleteWalk(id: Long): Ledger {
        val left = keeping { it.id != id || it.startedAt != null }
        return left.copy(walks = left.walks.map { if (it.id == id) it.copy(deleted = true) else it })
    }

    /** Drops the deleted walks whose steps are no longer remembered. */
    fun forgetDeleted(now: Instant): Ledger = keeping { !it.deleted || it.endedAt >= now - STEPS_KEPT }

    /**
     * Uses minutes as of [at], those that run out soonest first. Screen time may
     * be counted a while after it happened, so this takes only from walks that
     * had started by then and hadn't run out. What is more than they have left
     * is ignored: minutes are never owed. Nothing is taken for a time in a hold.
     */
    fun use(minutes: Int, at: Instant): Ledger {
        if (holds.any { at >= it.from && at < it.until }) return this
        var wanted = minutes
        val taken = walks.filter { (it.startedAt ?: it.endedAt) <= at }
            .sortedWith(compareBy({ it.runsOutAt }, { it.endedAt }, { it.id }))
            .associate { walk ->
                val take = minOf(wanted, walk.left(at))
                wanted -= take
                walk.id to take
            }
        var used = copy(walks = walks.map { it.copy(used = it.used + (taken[it.id] ?: 0)) })
        // Counted late, it can have left too little then, however much was earned since.
        val had = used.walks.filter { (it.startedAt ?: it.endedAt) <= at }.sumOf { it.left(at) }
        if (had < READY_MINUTES) used = used.shortAsOf(at)
        return used.countInPledge(minutes, at)
    }
}

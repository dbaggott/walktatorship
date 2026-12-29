package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

// Screen time pledged: so many minutes of every hour stay free. Like the rest of
// the counting, nothing here knows about Android, and the time is always passed in.

private const val HOUR_MINUTES = 60

private val DAY: Duration = Duration.ofDays(1)

/**
 * A pledge to go [free] minutes of every hour without the apps that use minutes,
 * in the whole hours counted [from] when it was made, [until] it ends. Of the
 * [hour] that was used in last, counted from 0, so many minutes are [used].
 * [broken] once blocking or counting was switched off, after which it gives no
 * rations and no virtue. [settled] once it has ended and given what it gives.
 */
data class Pledge(
    val from: Instant,
    val until: Instant,
    val free: Int,
    val hour: Long = 0,
    val used: Int = 0,
    val broken: Boolean = false,
    val settled: Boolean = false,
) {
    /** The whole hour is pledged, which makes it as a sacrifice: see [Sacrifice]. */
    val whole: Boolean get() = free == HOUR_MINUTES

    /** How many minutes may be used in each hour. */
    val limit: Int get() = HOUR_MINUTES - free

    /** The virtue it earns at its end, unless it is [broken] or the week has had its most. */
    val virtue: Int get() = pledgeVirtue(free, Duration.between(from, until))

    /** The rations it gives at its end, unless it is [broken]. */
    val rations: Int get() = pledgeRations(free, Duration.between(from, until))

    fun hourOf(time: Instant): Long = Duration.between(from, time).toHours().coerceAtLeast(0)
}

/** How many minutes of every hour can be pledged, from the fewest. */
val PLEDGE_FREE = listOf(10, 15, 20, 30, 45, HOUR_MINUTES)

/** How long a pledge can last, from the shortest. */
val PLEDGE_LENGTHS: List<Duration> = listOf(1L, 2L, 3L, 4L, 6L, 8L, 12L, 24L).map(Duration::ofHours) +
    listOf(2L, 3L, 7L).map(Duration::ofDays)

/**
 * A ration for each full 24 hours given up in all, and at least one, for a
 * pledge that lasts longer than 24 hours. A shorter one gives none.
 */
fun pledgeRations(free: Int, length: Duration): Int {
    if (length <= DAY) return 0
    val givenUp = free * length.toHours()
    return maxOf(1, (givenUp / DAY.toMinutes()).toInt())
}

/**
 * The hour of a pledge with a limit: how many minutes of it may still be used,
 * and when it [ends], which is when the next begins or the pledge is over.
 */
data class PledgeHour(val left: Int, val ends: Instant)

/** The pledge that is going on at [now], if one is. */
fun Ledger.pledging(now: Instant): Pledge? = pledge?.takeIf { now < it.until }

/** The hour of the pledge at [now], if one with a limit is going on. */
fun Ledger.pledgeHour(now: Instant): PledgeHour? {
    val going = pledging(now)?.takeUnless { it.whole } ?: return null
    val hour = going.hourOf(now)
    val used = if (hour == going.hour) going.used else 0
    return PledgeHour(maxOf(0, going.limit - used), minOf(going.from + Duration.ofHours(hour + 1), going.until))
}

/** When apps open again, if the pledge blocks them at [now] for this hour's limit. */
fun Ledger.shutUntil(now: Instant): Instant? = pledgeHour(now)?.takeIf { it.left == 0 }?.ends

/** The minutes that can be used at [now]. Where there are none, apps are blocked. */
fun Ledger.usable(now: Instant): Int = if (shut(now) != null) 0 else balance(now)

/** Makes a pledge at [now]. One at a time, and not during a sacrifice. */
fun Ledger.makePledge(free: Int, length: Duration, now: Instant): Ledger {
    if (pledging(now) != null || sacrificing(now) != null) return this
    // It ends on a whole minute, as a sacrifice does, and its hours are whole ones.
    val until = sacrificeEnd(now, length)
    val made = Pledge(until - length, until, free)
    // What the last one gave isn't to be lost with it.
    val settled = settlePledge(now)
    val ledger = if (made.whole) settled.sacrificeFor(length, now) else settled
    return ledger.copy(pledge = made)
}

/** Counts minutes used at [at] toward the limit of their hour. */
fun Ledger.countInPledge(minutes: Int, at: Instant): Ledger {
    val going = pledging(at)?.takeUnless { it.whole } ?: return this
    val hour = going.hourOf(at)
    // Of an hour that has passed, nothing more is to be known.
    if (hour < going.hour) return this
    val before = if (hour == going.hour) going.used else 0
    val counted = copy(pledge = going.copy(hour = hour, used = before + minutes))
    if (before >= going.limit || before + minutes < going.limit) return counted
    return counted.hold(Hold(at, minOf(going.from + Duration.ofHours(hour + 1), going.until)))
}

/** Marks that blocking or counting was off at [now], if a pledge was going on. */
fun Ledger.breakPledge(now: Instant): Ledger {
    val going = pledging(now) ?: return this
    return copy(pledge = going.copy(broken = true))
}

/** Gives the rations and the virtue of a pledge that has ended, once. */
fun Ledger.settlePledge(now: Instant, zone: ZoneId = ZoneId.systemDefault()): Ledger {
    val ended = pledge?.takeIf { now >= it.until && !it.settled } ?: return this
    val given = if (ended.broken) 0 else ended.rations
    return copy(
        pledge = ended.copy(settled = true),
        stamps = stamps + List(given) { Stamp.CHALLENGE },
        virtue = if (ended.broken) virtue else virtue.keptPledge(ended.virtue, ended.until, zone),
    )
}

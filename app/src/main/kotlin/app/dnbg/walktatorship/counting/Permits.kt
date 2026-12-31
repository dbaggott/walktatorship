package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

// The permits, what they require, and the challenges. Like the rest of the
// counting, nothing here knows about Android, and the time is always passed in.

/**
 * What a minute walked earns, counted in half minutes so that 1.5 and 0.5 are
 * exact, and how long what is earned [lasts].
 */
data class Numbers(val halvesPerMinute: Int, val lasts: Duration) {
    /** What a walk of so many minutes earns, rounded down to whole minutes. */
    fun earned(walkedMinutes: Int): Int = walkedMinutes * halvesPerMinute / 2
}

private fun days(days: Int): Duration = Duration.ofDays(days.toLong())

/**
 * What a permit requires within [DAYS_COUNTED] days: so many [walks], one walk
 * of [longest] minutes, and [total] minutes in all.
 */
data class Requirements(val walks: Int, val longest: Int, val total: Int)

/** Today and the 6 days before it. */
const val DAYS_COUNTED = 7

/** A permit, and what it [requires]. The first is everyone's, and requires nothing. */
data class Permit(val numbers: Numbers, val requires: Requirements?)

/** Permit 1 comes first. */
val PERMITS = listOf(
    Permit(Numbers(8, days(5)), null),
    Permit(Numbers(6, days(5)), Requirements(2, 10, 40)),
    Permit(Numbers(6, days(4)), Requirements(3, 15, 70)),
    Permit(Numbers(4, days(4)), Requirements(4, 20, 100)),
    Permit(Numbers(4, days(3)), Requirements(5, 30, 130)),
    Permit(Numbers(4, days(2)), Requirements(5, 40, 150)),
    Permit(Numbers(3, days(2)), Requirements(6, 45, 180)),
    Permit(Numbers(2, days(2)), Requirements(6, 60, 210)),
)

/**
 * A permit is only granted to someone who has had at least [READY_MINUTES] all
 * of the last [READY_AFTER]. This isn't told anywhere until it is in the way.
 */
const val READY_MINUTES = 15
val READY_AFTER: Duration = days(3)

/** A ration stamp not yet used, by what it was issued for. */
enum class Stamp { PERMIT, CHALLENGE }

/** What a stamp gives, in minutes of screen time. */
const val STAMP_MINUTES = 30

/** The minutes a person starts with. */
const val STARTING_MINUTES = 60

/**
 * A challenge lasts [days] times 24 hours. It asks for [minutes] walked: in all
 * that time, or with [daily] in each 24 hours of it. While it goes on, its
 * numbers take the place of the permit's.
 */
enum class Challenge(
    val days: Int,
    val minutes: Int,
    val daily: Boolean,
    val stamps: Int,
    private val halvesPerMinute: Int? = null,
    private val lasts: Duration? = null,
) {
    HALF_PAY(3, 60, false, 1, halvesPerMinute = 1),
    USE_IT_TODAY(3, 60, false, 1, lasts = Duration.ofHours(12)),
    EVERY_DAY(7, 20, true, 3, halvesPerMinute = 1),
    ;

    fun replacing(numbers: Numbers) =
        Numbers(halvesPerMinute ?: numbers.halvesPerMinute, lasts ?: numbers.lasts)
}

enum class Result { DONE, FAILED, GIVEN_UP }

/**
 * A go at a challenge. Its numbers count for walks that start [from] then, and
 * before [until]. It has no [result] while it goes on. [seen] once a person has
 * been told how it went.
 */
data class Attempt(
    val challenge: Challenge,
    val from: Instant,
    val until: Instant,
    val result: Result? = null,
    val seen: Boolean = false,
)

/** How long after its time a challenge waits for the last steps before it fails. */
val LAST_STEPS: Duration = Duration.ofMinutes(3)

private val DAY: Duration = Duration.ofDays(1)

/** The permit that is in force, from 1. */
val Ledger.permit: Int get() = permitsSince.size.coerceAtLeast(1)

/** The permit's own numbers, which a challenge doesn't change. */
val Ledger.permitNumbers: Numbers get() = PERMITS[permit - 1].numbers

/** The numbers for a walk that starts at [time]. */
fun Ledger.numbersAt(time: Instant): Numbers {
    val permit = PERMITS[permitsSince.count { it <= time }.coerceAtLeast(1) - 1].numbers
    val attempt = attempts.lastOrNull { time >= it.from && time < it.until }
    return attempt?.challenge?.replacing(permit) ?: permit
}

/** The walks that started [since] a time, which leaves out stamps and deleted ones. */
private fun Ledger.walkedSince(since: Instant?) = shownWalks.filter {
    it.source == Source.WALK && it.startedAt != null && (since == null || it.startedAt >= since)
}

/** What the next permit requires, or null if there is none. */
val Ledger.nextRequirements: Requirements? get() = PERMITS.getOrNull(permit)?.requires

/**
 * How far along the next permit's requirements are, none further than what is
 * asked, or null with the last permit. Only walks since the current permit count,
 * and of those the ones that started today or on the 6 days before.
 */
fun Ledger.progress(now: Instant, zone: ZoneId): Requirements? {
    val asked = nextRequirements ?: return null
    val first = now.atZone(zone).toLocalDate().minusDays(DAYS_COUNTED - 1L)
    val walks = walkedSince(permitsSince.lastOrNull())
        .filter { it.startedAt!!.atZone(zone).toLocalDate() >= first }
    return Requirements(
        minOf(walks.size, asked.walks),
        minOf(walks.maxOfOrNull { it.walkedMinutes } ?: 0, asked.longest),
        minOf(walks.sumOf { it.walkedMinutes }, asked.total),
    )
}

/** Whether all the requirements of the next permit are met. */
fun Ledger.qualifies(now: Instant, zone: ZoneId): Boolean =
    permitsSince.isNotEmpty() && nextRequirements != null && progress(now, zone) == nextRequirements

/** Walks start on whole minutes, so one begun in the minute of a press starts from then on. */
private fun minuteOf(press: Instant) = press.truncatedTo(ChronoUnit.MINUTES)

/**
 * Applies for the next permit. Granted, it comes into force and issues a stamp.
 * Denied, that is kept until it is granted. With the requirements met but the
 * balance not [ready][Ledger.ready], it is denied as not yet.
 */
fun Ledger.applyForPermit(now: Instant, zone: ZoneId): Ledger = when {
    nextRequirements == null -> this
    !qualifies(now, zone) -> copy(denied = permit + 1, notYet = false, tellNotYet = false)
    !ready(now) -> copy(denied = permit + 1, notYet = true, tellNotYet = true)
    else -> copy(
        permitsSince = permitsSince + minuteOf(now),
        stamps = stamps + Stamp.PERMIT,
        denied = null,
        notYet = false,
        tellNotYet = false,
    )
}

/** Marks that a person has been told why it is not yet. */
fun Ledger.toldNotYet(): Ledger = copy(tellNotYet = false)

/** The challenge that is going on, if one is. */
val Ledger.goingOn: Attempt? get() = attempts.lastOrNull()?.takeIf { it.result == null }

val Ledger.challengesAreOpen: Boolean get() = permit == PERMITS.size

fun Ledger.takeOn(challenge: Challenge, now: Instant): Ledger {
    if (!challengesAreOpen || goingOn != null) return this
    val from = minuteOf(now)
    val attempt = Attempt(challenge, from, from + DAY.multipliedBy(challenge.days.toLong()))
    return copy(attempts = attempts + attempt)
}

private fun Ledger.end(result: Result, until: Instant, seen: Boolean = false): Ledger {
    val attempt = goingOn ?: return this
    return copy(
        attempts = attempts.dropLast(1) + attempt.copy(result = result, until = until, seen = seen),
        stamps = stamps + List(if (result == Result.DONE) attempt.challenge.stamps else 0) { Stamp.CHALLENGE },
    )
}

fun Ledger.giveUp(now: Instant): Ledger {
    val at = minuteOf(now)
    return end(Result.GIVEN_UP, minOf(at, goingOn?.until ?: at), seen = true)
}

/** Marks that a person has been told how the challenges went. */
fun Ledger.seen(): Ledger = copy(attempts = attempts.map { if (it.result == null) it else it.copy(seen = true) })

/** The 24 hours of a challenge: which of them, and from when until when. */
data class Part(val number: Int, val from: Instant, val until: Instant)

/** For a daily challenge the 24 hours that [time] is in, and for another all of it. */
fun Attempt.part(time: Instant): Part {
    if (!challenge.daily) return Part(1, from, until)
    val index = Duration.between(from, time).dividedBy(DAY).coerceIn(0, challenge.days - 1L)
    val start = from + DAY.multipliedBy(index)
    return Part(index.toInt() + 1, start, start + DAY)
}

/**
 * The minutes walked toward what the attempt asks, in the part that [time] is
 * in. Only walks that started while it went on count, and of one that goes on
 * past the end of the part, only what was walked within it.
 */
fun Ledger.walkedFor(attempt: Attempt, time: Instant): Int {
    val part = attempt.part(time)
    return walkedSince(attempt.from).sumOf { walk ->
        val first = maxOf(walk.startedAt!!, part.from)
        val end = minOf(walk.endedAt + Duration.ofMinutes(1), part.until)
        val within = (Duration.between(first, end).toMillis() + 59_999) / 60_000
        within.coerceIn(0, walk.walkedMinutes.toLong()).toInt()
    }
}

/** Ends what has come to its end by [now]: a pledge, and a challenge. */
fun Ledger.settle(now: Instant, zone: ZoneId = ZoneId.systemDefault()): Ledger =
    settlePledge(now, zone).settleChallenge(now).forgetHolds(now)

/**
 * Ends the challenge that is going on if it is done or has failed by [now]. A
 * daily one fails as soon as a day of it was missed.
 */
private fun Ledger.settleChallenge(now: Instant): Ledger {
    val attempt = goingOn ?: return this
    val challenge = attempt.challenge
    var allMet = true
    for (index in 0 until if (challenge.daily) challenge.days else 1) {
        val start = attempt.from + DAY.multipliedBy(index.toLong())
        if (walkedFor(attempt, start) >= challenge.minutes) continue
        val end = attempt.part(start).until
        if (now >= end + LAST_STEPS) return end(Result.FAILED, end)
        allMet = false
    }
    return if (allMet && now >= attempt.until) end(Result.DONE, attempt.until) else this
}

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

// The levels, their goals, and the challenges. Like the rest of the counting,
// nothing here knows about Android, and the time is always passed in.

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
 * What it takes to open the next level: walking on [days] days within any 7,
 * one walk of [longest] minutes, and [total] minutes in all.
 */
data class Goals(val days: Int, val longest: Int, val total: Int)

/** A level, and the [goals] that open the next one. The top level has none. */
data class Level(val numbers: Numbers, val goals: Goals?)

/** Level 1 comes first. */
val LEVELS = listOf(
    Level(Numbers(8, days(5)), Goals(2, 10, 40)),
    Level(Numbers(6, days(5)), Goals(3, 15, 80)),
    Level(Numbers(6, days(4)), Goals(4, 20, 120)),
    Level(Numbers(4, days(4)), Goals(5, 30, 150)),
    Level(Numbers(4, days(3)), Goals(5, 40, 200)),
    Level(Numbers(4, days(2)), Goals(6, 45, 250)),
    Level(Numbers(3, days(2)), Goals(6, 60, 300)),
    Level(Numbers(2, days(2)), null),
)

/** What a coupon gives, in minutes of screen time. */
const val COUPON_MINUTES = 30

/** The minutes a person starts with. */
const val STARTING_MINUTES = 60

/**
 * A challenge lasts [days] times 24 hours. It asks for [minutes] walked: in all
 * that time, or with [daily] in each 24 hours of it. While it goes on, its
 * numbers take the place of the level's.
 */
enum class Challenge(
    val days: Int,
    val minutes: Int,
    val daily: Boolean,
    val coupons: Int,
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

/** The level that is on, from 1. */
val Ledger.level: Int get() = levelsSince.size.coerceAtLeast(1)

/** The level's own numbers, which a challenge doesn't change. */
val Ledger.levelNumbers: Numbers get() = LEVELS[level - 1].numbers

/** The numbers for a walk that starts at [time]. */
fun Ledger.numbersAt(time: Instant): Numbers {
    val level = LEVELS[levelsSince.count { it <= time }.coerceAtLeast(1) - 1].numbers
    val attempt = attempts.lastOrNull { time >= it.from && time < it.until }
    return attempt?.challenge?.replacing(level) ?: level
}

/** The walks that started [since] a time, which leaves out coupons and deleted ones. */
private fun Ledger.walkedSince(since: Instant?) = shownWalks.filter {
    it.source == Source.WALK && it.startedAt != null && (since == null || it.startedAt >= since)
}

/**
 * How far along the level's goals are, none further than what is asked, or null
 * at the top. The days are the most in any 7 once that is enough, and until then
 * those of the last 7, which walking today can add to.
 */
fun Ledger.progress(now: Instant, zone: ZoneId): Goals? {
    val goals = LEVELS[level - 1].goals ?: return null
    val walks = walkedSince(levelsSince.lastOrNull())
    val dates = walks.map { it.startedAt!!.atZone(zone).toLocalDate() }.toSet()
    fun inWeekFrom(first: LocalDate) = dates.count { it >= first && it <= first.plusDays(6) }
    val best = dates.maxOfOrNull(::inWeekFrom) ?: 0
    val days = if (best >= goals.days) best else inWeekFrom(now.atZone(zone).toLocalDate().minusDays(6))
    return Goals(
        minOf(days, goals.days),
        minOf(walks.maxOfOrNull { it.walkedMinutes } ?: 0, goals.longest),
        minOf(walks.sumOf { it.walkedMinutes }, goals.total),
    )
}

/** Whether all the goals are reached, so that the next level is open. */
fun Ledger.mayMoveUp(now: Instant, zone: ZoneId): Boolean =
    levelsSince.isNotEmpty() && level < LEVELS.size && progress(now, zone) == LEVELS[level - 1].goals

/** Walks start on whole minutes, so one begun in the minute of a press starts from then on. */
private fun minuteOf(press: Instant) = press.truncatedTo(ChronoUnit.MINUTES)

/** Moves up to the next level, if it is open, which gives a coupon. */
fun Ledger.moveUp(now: Instant, zone: ZoneId): Ledger =
    if (mayMoveUp(now, zone)) copy(levelsSince = levelsSince + minuteOf(now), coupons = coupons + 1) else this

/** The challenge that is going on, if one is. */
val Ledger.goingOn: Attempt? get() = attempts.lastOrNull()?.takeIf { it.result == null }

val Ledger.challengesAreOpen: Boolean get() = level == LEVELS.size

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
        coupons = coupons + if (result == Result.DONE) attempt.challenge.coupons else 0,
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

/**
 * Ends the challenge that is going on if it is done or has failed by [now]. A
 * daily one fails as soon as a day of it was missed.
 */
fun Ledger.settle(now: Instant): Ledger {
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

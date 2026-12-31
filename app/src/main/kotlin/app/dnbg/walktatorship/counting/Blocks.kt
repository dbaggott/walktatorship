package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant

// What blocks apps while there are minutes, and the compulsory rest. Like the
// rest of the counting, nothing here knows about Android, and the time is
// always passed in.

/**
 * A time in which apps are blocked for another reason than running out. No
 * minutes are used in it, and none run out: those there are wait for [until].
 */
data class Hold(val from: Instant, val until: Instant)

/**
 * Puts off when the walk's minutes run out by the time [holds] take from them,
 * unless they had run out before. Time that two of them share counts once.
 */
fun Walk.heldBy(holds: List<Hold>): Walk {
    val plain = runsOutAt - held
    var runsOut = plain
    var covered = endedAt
    for (hold in holds.sortedBy { it.from }) {
        val start = maxOf(hold.from, covered)
        if (hold.until <= start) continue
        if (runsOut <= start) break
        runsOut += Duration.between(start, hold.until)
        covered = hold.until
    }
    return copy(runsOutAt = runsOut, held = Duration.between(plain, runsOut))
}

/** Holds [added] too, also what hasn't begun yet. */
fun Ledger.hold(vararg added: Hold): Ledger = withHolds(holds + added)

private fun Ledger.withHolds(changed: List<Hold>): Ledger =
    copy(holds = changed, walks = walks.map { it.heldBy(changed) })

/** Drops the holds that no walk can need again, as one counted again is put off anew. */
fun Ledger.forgetHolds(now: Instant): Ledger {
    val needed = holds.filter { hold ->
        hold.until >= now - STEPS_KEPT ||
            walks.any { !it.hasRunOut(now) && it.endedAt < hold.until && it.runsOutAt > hold.from }
    }
    return if (needed.size == holds.size) this else copy(holds = needed)
}

/** How long apps are blocked to say that a rest is coming. */
val REST_WARNING: Duration = Duration.ofSeconds(30)

/** How long there is to finish up after the warning. */
val REST_FINISH: Duration = Duration.ofMinutes(3)

/**
 * How long a rest lasts. It is also how long in a row away from the apps that
 * use minutes starts the count toward one again.
 */
val REST_LENGTH: Duration = Duration.ofMinutes(5)

/** The minutes on apps before a rest that can be chosen. */
val REST_AFTER = listOf(10, 15, 20, 25, 30, 40, 45, 50, 60, 75, 90, 120)

/**
 * A rest that was warned of [from] then, [after] so many minutes on apps. It
 * lasts [until] a time, which is [settled] once it has begun, when it is known
 * how long the phone was already left alone.
 */
data class Rest(
    val from: Instant,
    val after: Int,
    val until: Instant = from + REST_WARNING + REST_FINISH + REST_LENGTH,
    val settled: Boolean = false,
) {
    val warned: Instant get() = from + REST_WARNING
    val begins: Instant get() = warned + REST_FINISH
}

/** The rest that is on its way or going on at [now], from its warning to its end. */
fun Ledger.resting(now: Instant): Rest? = rest?.takeIf { now < it.until }

/** Switches the rest on or off, and sets when it comes. Not while one is on its way. */
fun Ledger.setRest(on: Boolean, after: Int, now: Instant): Ledger =
    if (resting(now) != null) this else copy(restOn = on, restAfter = after)

/** Warns of a rest at [now]. With no minutes to use there is none, as apps are blocked anyway. */
fun Ledger.startRest(now: Instant): Ledger {
    if (!restOn || resting(now) != null || usable(now) == 0) return this
    val made = Rest(now, restAfter)
    return copy(rest = made).hold(Hold(made.from, made.warned), Hold(made.begins, made.until))
}

/** Sets when the rest that has begun is over, once. */
fun Ledger.restEnds(end: Instant): Ledger {
    val going = rest?.takeUnless { it.settled } ?: return this
    val others = holds - Hold(going.begins, going.until)
    return copy(rest = going.copy(until = end, settled = true)).withHolds(others + Hold(going.begins, end))
}

/** Why apps are blocked while there are minutes. */
enum class Reason { WARNING, REST, PLEDGE, HOUR, SACRIFICE }

/** A time in which apps are blocked for one [reason]. */
data class Block(val reason: Reason, val from: Instant, val until: Instant)

/**
 * Apps are blocked until they [open], for all of these, some of which may only
 * begin while another one still goes on.
 */
data class Shut(val blocks: List<Block>, val opens: Instant)

/** How apps are blocked at [now] other than for having no minutes, or null if they aren't. */
fun Ledger.shut(now: Instant): Shut? {
    val blocks = listOfNotNull(
        sacrificing(now)?.let {
            Block(if (pledging(now)?.whole == true) Reason.PLEDGE else Reason.SACRIFICE, it.from, it.until)
        },
        shutUntil(now)?.let { Block(Reason.HOUR, now, it) },
        rest?.let { Block(Reason.WARNING, it.from, it.warned) },
        rest?.let { Block(Reason.REST, it.begins, it.until) },
    ).filter { it.until > now }
    var opens = now
    while (true) {
        opens = blocks.filter { it.from <= opens && it.until > opens }.maxOfOrNull { it.until } ?: break
    }
    return if (opens == now) null else Shut(blocks.filter { it.from <= opens }, opens)
}

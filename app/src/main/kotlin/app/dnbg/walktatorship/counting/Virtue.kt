package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// Virtue, which is what was given up beside what was walked. It buys nothing and
// is never lost. Like the rest of the counting, nothing here knows about Android.

/** What a donated ration earns. */
const val DONATION_VIRTUE = 3

/** A pledge earns 1 for each so many full hours given up in all. */
const val PLEDGE_HOURS_A_VIRTUE = 4

/** The most that pledges earn in a week, Monday to Sunday, by when they end. */
const val PLEDGE_VIRTUE_A_WEEK = 2

/** The first step of the laurel comes with this much virtue, so that the first good deed shows. */
const val FIRST_STEP_VIRTUE = 1

/** How much virtue each later step of the laurel takes: the second comes at twice this, and so on. */
const val VIRTUE_A_STEP = 7

/** The laurel has grown all it can after this many steps. */
const val LAUREL_STEPS = 18

/** How far back the days that have earned are remembered. No walk is counted that late. */
private const val DAYS_REMEMBERED = 7L

/**
 * What virtue came from: so many rations [donated], [daysMet] days on which all
 * the goals were met, and [fromPledges]. [recentDays] are the latest of those
 * days, so that none counts twice. Of the week from the Monday [pledgeWeek],
 * pledges have given [inPledgeWeek].
 */
data class Virtue(
    val donated: Int = 0,
    val daysMet: Int = 0,
    val recentDays: Set<LocalDate> = emptySet(),
    val fromPledges: Int = 0,
    val pledgeWeek: LocalDate? = null,
    val inPledgeWeek: Int = 0,
) {
    val fromRations: Int get() = donated * DONATION_VIRTUE

    val total: Int get() = fromRations + daysMet + fromPledges

    /** How far the laurel has grown, from 0 to [LAUREL_STEPS]. */
    val step: Int
        get() = if (total < FIRST_STEP_VIRTUE) 0 else (total / VIRTUE_A_STEP).coerceIn(1, LAUREL_STEPS)

    /** The virtue at which the laurel grows next, or null once it has grown all it can. */
    val nextStepAt: Int?
        get() = when {
            step == 0 -> FIRST_STEP_VIRTUE
            step < LAUREL_STEPS -> (step + 1) * VIRTUE_A_STEP
            else -> null
        }

    /** What pledges have given in the week that [date] is in. */
    fun fromPledgesInWeek(date: LocalDate): Int = if (weekOf(date) == pledgeWeek) inPledgeWeek else 0

    /** How much of [amount] a pledge that ends at [end] would give, as far as that week allows. */
    fun pledgeWouldGive(amount: Int, end: Instant, zone: ZoneId): Int =
        minOf(amount, PLEDGE_VIRTUE_A_WEEK - fromPledgesInWeek(end.atZone(zone).toLocalDate())).coerceAtLeast(0)

    internal fun met(day: LocalDate): Virtue {
        val days = recentDays + day
        val oldest = days.max().minusDays(DAYS_REMEMBERED)
        return copy(daysMet = daysMet + 1, recentDays = days.filter { it >= oldest }.toSet())
    }
}

/**
 * What a pledge of [free] minutes of every hour for [length] earns, before the
 * week's most is heeded. One of more than 24 hours gives rations instead.
 */
fun pledgeVirtue(free: Int, length: Duration): Int =
    if (length > Duration.ofDays(1)) 0 else (free * length.toHours() / (60 * PLEDGE_HOURS_A_VIRTUE)).toInt()

/** Adds what a pledge that was kept to [end] earns, as far as that week allows. */
internal fun Virtue.keptPledge(amount: Int, end: Instant, zone: ZoneId): Virtue {
    val date = end.atZone(zone).toLocalDate()
    val before = fromPledgesInWeek(date)
    val given = pledgeWouldGive(amount, end, zone)
    if (given == 0) return this
    return copy(fromPledges = fromPledges + given, pledgeWeek = weekOf(date), inPledgeWeek = before + given)
}

/** Gives the last ration to the Walktatorship, for virtue and no screen time. */
fun Ledger.donateStamp(): Ledger = if (stamps.isEmpty()) {
    this
} else {
    copy(stamps = stamps.dropLast(1), virtue = virtue.copy(donated = virtue.donated + 1))
}

/**
 * Counts each day on which all of today's goals are now met, once, of those that
 * have more walking than [before]. Other days are left alone, so that nothing
 * earns by what was walked before there was virtue, or by deleting walks.
 */
fun Ledger.noteGoals(before: Ledger, zone: ZoneId): Ledger {
    val known = before.walks.toSet()
    val walked = walks.filter { it.source == Source.WALK && !it.deleted && it !in known }
        .map { it.date(zone) }
        .toSortedSet()
    val noted = walked.fold(virtue) { noted, day ->
        if (day in noted.recentDays || !walkingOn(day, zone).allMet) noted else noted.met(day)
    }
    return if (noted == virtue) this else copy(virtue = noted)
}

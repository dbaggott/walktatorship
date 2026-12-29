package app.dnbg.walktatorship.counting

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

// What the charts of the reports are drawn from. Like today's walking, it earns
// nothing and changes nothing.

/**
 * A walk as the reports see it: [minutes] walked, on the calendar day it started.
 * [from] and [to] are the times on the clock it started and ended, which only a
 * noticed walk has. The day and the times are those where it was walked.
 */
data class Outing(
    val id: Long,
    val at: Instant,
    val date: LocalDate,
    val minutes: Int,
    val steps: Int? = null,
    val from: LocalDateTime? = null,
    val to: LocalDateTime? = null,
    val earned: Int = 0,
)

/**
 * All there is to report, as of [today]: every walk, and when each rank that is
 * held was granted, the first rank first.
 */
data class Record(
    val today: LocalDate,
    val zone: ZoneId,
    val outings: List<Outing>,
    val ranked: List<Instant> = emptyList(),
) {
    val isEmpty: Boolean get() = outings.isEmpty()

    /** The day of the first walk on record. */
    val first: LocalDate? = outings.minOfOrNull { it.date }

    val days: Int by lazy { outings.map { it.date }.distinct().size }

    val promotions: Int get() = (ranked.size - 1).coerceAtLeast(0)

    fun dateOf(time: Instant): LocalDate = time.atZone(zone).toLocalDate()

    /** The walks from [start] to [end], both included. */
    fun between(start: LocalDate, end: LocalDate): List<Outing> = outings.filter { it.date in start..end }

    /** The numbers of the ranks granted from [start] to [end]. The first rank is no promotion. */
    fun promotedIn(start: LocalDate, end: LocalDate): List<Int> =
        ranked.indices.drop(1).filter { dateOf(ranked[it]) in start..end }.map { it + 1 }
}

/**
 * Every walk to report: the ledger's, and the [older] ones that were moved out
 * of it. Deleted walks, rations and the minutes everyone starts with are left out.
 */
fun Ledger.allWalks(older: List<Walk>): List<Walk> {
    // One that is in both, as after a move that stopped halfway, counts once.
    val here = walks.map { it.id }.toSet()
    return shownWalks.filter { it.source == Source.WALK } + older.filter { it.id !in here }
}

fun Ledger.record(now: Instant, zone: ZoneId, older: List<Walk> = emptyList()): Record = Record(
    today = now.atZone(zone).toLocalDate(),
    zone = zone,
    outings = allWalks(older).map { walk ->
        val there = walk.zone ?: zone
        Outing(
            id = walk.id,
            at = walk.startedAt ?: walk.endedAt,
            date = walk.date(zone),
            minutes = walk.walkedMinutes,
            steps = walk.steps,
            from = walk.startedAt?.atZone(there)?.toLocalDateTime(),
            // Its last minute is walked too.
            to = walk.startedAt?.let { walk.endedAt.plus(1, ChronoUnit.MINUTES).atZone(there).toLocalDateTime() },
            earned = walk.earned,
        )
    },
    ranked = permitsSince,
)

/** A day, a week from Monday to Sunday, or a calendar month, with both its ends. */
data class Span(val start: LocalDate, val end: LocalDate)

/** What the minutes are added up by, and how many of those are shown. */
enum class Period(val shown: Int) {
    DAY(14),
    WEEK(12),
    MONTH(6),
    ;

    /** The latest [shown] of these, oldest first, the last of them with [today] in it. */
    fun spans(today: LocalDate, count: Int = shown): List<Span> = (count - 1L downTo 0).map { back ->
        when (this) {
            DAY -> today.minusDays(back).let { Span(it, it) }
            WEEK -> weekOf(today).minusWeeks(back).let { Span(it, it.plusDays(6)) }
            MONTH -> today.withDayOfMonth(1).minusMonths(back).let { Span(it, it.withDayOfMonth(it.lengthOfMonth())) }
        }
    }
}

/** With less walking on record than this, minutes are shown by day until another choice is made. */
private const val DAYS_FIRST = 14L

val Record.periodAtFirst: Period
    get() = if (first == null || first > today.minusDays(DAYS_FIRST)) Period.DAY else Period.WEEK

fun Record.minutesIn(spans: List<Span>): List<Int> =
    spans.map { span -> between(span.start, span.end).sumOf { it.minutes } }

/**
 * The average minutes of those shown that are over and aren't from before the
 * first walk, or null if there is none yet.
 */
fun Record.average(period: Period): Int? {
    val first = first ?: return null
    val over = period.spans(today).dropLast(1).filter { it.end >= first }
    return if (over.isEmpty()) null else minutesIn(over).average().roundToInt()
}

/** The weeks of the attendance calendar, the last of them this one. */
const val ATTENDANCE_WEEKS = 26

/** Every day of the calendar up to today. */
fun Record.calendar(weeks: Int = ATTENDANCE_WEEKS): List<LocalDate> {
    val monday = weekOf(today).minusWeeks(weeks - 1L)
    return (0..ChronoUnit.DAYS.between(monday, today)).map { monday.plusDays(it) }
}

/** How dark a day of the calendar is: 0 for none, then up to 4 for 45 minutes or more. */
fun shade(minutes: Int): Int = if (minutes <= 0) 0 else minOf(minutes / 15 + 1, 4)

/** The days, today among them, whose walks are laid over each other by time of day. */
const val HOURS_DAYS = 28L

/** The walks of the last 4 weeks that have a time they started. */
val Record.timed: List<Outing>
    get() = outings.filter { it.from != null && it.date > today.minusDays(HOURS_DAYS) && it.date <= today }

/** The percent of the [timed] walks that started before noon, or null without any. */
val Record.beforeNoon: Int?
    get() = timed.takeIf { it.isNotEmpty() }
        ?.let { walks -> (walks.count { it.from!!.hour < 12 } * 100.0 / walks.size).roundToInt() }

private const val DAY_MINUTES = 24 * 60

/** Minutes after midnight where a walk starts and ends. The end is past 24 hours if it is on the next day. */
fun Outing.onTheClock(): IntRange {
    val start = from!!.hour * 60 + from.minute
    val length = ChronoUnit.MINUTES.between(from, to).toInt().coerceIn(1, DAY_MINUTES)
    return start..start + length
}

/** The hours the chart of them goes from and to: 5 to 23, or further for walks outside that. */
fun hoursShown(walks: List<Outing>): IntRange {
    val times = walks.map { it.onTheClock() }
    // What goes on past midnight is drawn at the start of its row.
    if (times.any { it.last > DAY_MINUTES }) return 0..24
    val from = minOf(5, times.minOfOrNull { it.first / 60 } ?: 5)
    val to = maxOf(23, times.maxOfOrNull { (it.last + 59) / 60 } ?: 23)
    return from..to
}

/** The walks of a weekday among the [timed] ones. */
fun Record.on(day: DayOfWeek): List<Outing> = timed.filter { it.date.dayOfWeek == day }

/** A rank held from one grant until the next, or until now. */
data class Tenure(val rank: Int, val since: Instant, val until: Instant?, val days: Int)

fun Record.tenures(): List<Tenure> = ranked.mapIndexed { index, since ->
    val until = ranked.getOrNull(index + 1)
    val days = ChronoUnit.DAYS.between(dateOf(since), until?.let(::dateOf) ?: today)
    Tenure(index + 1, since, until, days.toInt().coerceAtLeast(0))
}

package app.dnbg.walktatorship.counting

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// The list of the reports shows old walks added up. Every walk is kept, and the
// totals are worked out from them when they are shown.

/** Walks are listed one by one for this many months, and then by week. */
const val MONTHS_LISTED_BY_WALK = 6L

/** Weeks are listed for this many months, and then by month. */
const val MONTHS_LISTED_BY_WEEK = 36L

/**
 * The walks of a week, from its Monday, or if [monthly], of a month, added up.
 * [steps] are those of the walks whose steps were kept, or null if none were.
 */
data class Summary(
    val from: LocalDate,
    val monthly: Boolean,
    val walks: Int,
    val walkedMinutes: Int,
    val earned: Int,
    val steps: Int?,
)

/** The Monday of the week that [date] is in. */
fun weekOf(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/** The walks to list one by one, and the totals of the others: the weeks, then the months, newest first. */
data class Listing(val single: Set<Long>, val summaries: List<Summary>)

/**
 * A week is added up once all of it is over six months old, and a month once all
 * of it is over 36 months old. A week that is in two months then has only the
 * walks of the one that isn't.
 */
fun Record.listing(): Listing {
    val walksBefore = today.minusMonths(MONTHS_LISTED_BY_WALK)
    val weeksBefore = today.minusMonths(MONTHS_LISTED_BY_WEEK)
    val (old, single) = outings.partition { weekOf(it.date).plusDays(6) < walksBefore }
    val summaries = old
        .groupBy {
            val monthly = it.date.withDayOfMonth(it.date.lengthOfMonth()) < weeksBefore
            monthly to if (monthly) it.date.withDayOfMonth(1) else weekOf(it.date)
        }
        .map { (key, walks) ->
            val (monthly, from) = key
            val steps = walks.mapNotNull { it.steps }
            Summary(
                from,
                monthly,
                walks.size,
                walks.sumOf { it.minutes },
                walks.sumOf { it.earned },
                steps.takeIf { it.isNotEmpty() }?.sum(),
            )
        }
        .sortedWith(compareBy<Summary> { it.monthly }.thenByDescending { it.from })
    return Listing(single.map { it.id }.toSet(), summaries)
}

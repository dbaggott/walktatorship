package app.dnbg.walktatorship.counting

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

// Old walks are kept as totals, so that what is saved doesn't grow forever.

/** Walks are kept one by one for this many months, and then by week. */
const val MONTHS_KEPT_BY_WALK = 6L

/** Weeks are kept for this many months, and then by month. */
const val MONTHS_KEPT_BY_WEEK = 36L

/**
 * The walks of a week or, if [monthly], of a month, added up. [from] is the
 * first day they can be of. A week that is in two months is kept as two, one
 * for each, so that the months add up right later. [steps] is null if they
 * weren't kept for all of the walks.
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

/** These added up, from the first day of them. */
fun List<Summary>.total(): Summary = reduce { a, b ->
    a.copy(
        from = minOf(a.from, b.from),
        walks = a.walks + b.walks,
        walkedMinutes = a.walkedMinutes + b.walkedMinutes,
        earned = a.earned + b.earned,
        steps = if (a.steps == null || b.steps == null) null else a.steps + b.steps,
    )
}

/**
 * Adds up the walks of each week that is over six months old as a whole, and
 * the weeks of each month that is over 36 months old as a whole. Walks with
 * time left to use them stay. Minutes from rations that are as old are
 * dropped, as nothing shows them.
 */
fun Ledger.condense(now: Instant, zone: ZoneId): Ledger {
    val today = now.atZone(zone).toLocalDate()
    val walksBefore = today.minusMonths(MONTHS_KEPT_BY_WALK)
    val weeksBefore = today.minusMonths(MONTHS_KEPT_BY_WEEK)

    // By the day it is shown on.
    fun Walk.date() = (startedAt ?: endedAt).atZone(zone).toLocalDate()
    fun Summary.isDueForMonth() = !monthly && from.withDayOfMonth(from.lengthOfMonth()) < weeksBefore

    val old = walks.filter { it.hasRunOut(now) && weekOf(it.date()).plusDays(6) < walksBefore }
    if (old.isEmpty() && summaries.none { it.isDueForMonth() }) return this

    val added = old.filter { it.source == Source.WALK && !it.deleted }.map {
        val date = it.date()
        val from = maxOf(weekOf(date), date.withDayOfMonth(1))
        Summary(from, false, 1, it.walkedMinutes, it.earned, it.steps)
    }
    val condensed = (summaries + added)
        // A week's part is in one month, so this leaves it a key of its own.
        .groupBy { it.monthly to it.from }
        .map { (_, parts) -> parts.total() }
        .map { if (it.isDueForMonth()) it.copy(from = it.from.withDayOfMonth(1), monthly = true) else it }
        .groupBy { it.monthly to it.from }
        .map { (_, parts) -> parts.total() }
        .sortedBy { it.from }
    return copy(walks = walks - old.toSet(), summaries = condensed)
}

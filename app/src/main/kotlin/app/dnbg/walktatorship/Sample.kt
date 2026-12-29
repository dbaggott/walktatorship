package app.dnbg.walktatorship

import app.dnbg.walktatorship.counting.Outing
import app.dnbg.walktatorship.counting.Record
import java.time.LocalDate
import java.time.ZoneOffset

// Made-up walks, which the small pictures of the reports are drawn from while
// there are too few real ones. They are always the same.

val SAMPLE: Record = run {
    val today = LocalDate.of(2026, 6, 28)
    val zone = ZoneOffset.UTC
    val starts = listOf(7, 8, 7, 12, 7, 18, 10)
    val outings = (0L until 182).filter { (it * 7 + it / 3) % 5 != 0L }.map { back ->
        val day = today.minusDays(back)
        val minutes = 8 + (back * 17 % 41 + back / 7 * 11 % 23).toInt()
        val from = day.atTime(starts[(back % 7).toInt()], (back * 13 % 50).toInt())
        Outing(back, from.toInstant(zone), day, minutes, minutes * 105, from, from.plusMinutes(minutes.toLong()))
    }
    Record(
        today,
        zone,
        outings,
        // Ranks held for 11, 28, 70, 49 and 22 days.
        ranked = listOf(180L, 169L, 141L, 71L, 22L).map { today.minusDays(it).atTime(9, 0).toInstant(zone) },
    )
}

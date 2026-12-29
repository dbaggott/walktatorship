package app.dnbg.walktatorship

import android.content.Context
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// How times are written on the screen. The words are English, so the names of
// days and months are too; 12 or 24 hours is what the settings say.

private const val KEY = "24Hours"

private fun preferences(context: Context) = context.getSharedPreferences("display", Context.MODE_PRIVATE)

/** Whether times are written with 24 hours, rather than with AM and PM, as they are at first. */
fun shows24Hours(context: Context): Boolean = preferences(context).getBoolean(KEY, false)

fun show24Hours(context: Context, on: Boolean) = preferences(context).edit().putBoolean(KEY, on).apply()

fun clockTime(context: Context, time: Instant): String =
    format(if (shows24Hours(context)) "HH:mm" else "h:mm a", time)

/** "7:50 – 8:12 AM", which says AM or PM once where it is the same for both. */
fun timeSpan(context: Context, from: Instant, to: Instant): String {
    val once = !shows24Hours(context) && format("a", from) == format("a", to)
    val start = if (once) format("h:mm", from) else clockTime(context, from)
    return context.getString(R.string.from_to, start, clockTime(context, to))
}

/** "today", "tomorrow", "yesterday" or a date. */
fun day(context: Context, time: Instant, now: Instant): String {
    val date = time.atZone(ZoneId.systemDefault()).toLocalDate()
    val today = now.atZone(ZoneId.systemDefault()).toLocalDate()
    return when (date) {
        today -> context.getString(R.string.today)
        today.plusDays(1) -> context.getString(R.string.tomorrow)
        today.minusDays(1) -> context.getString(R.string.yesterday)
        else -> format(if (date.year == today.year) "EEE d MMM" else "d MMM yyyy", time)
    }
}

/** "7 Jun 2027", for days long past. */
fun date(day: LocalDate): String = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US).format(day)

/** "June 2027". */
fun month(day: LocalDate): String = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US).format(day)

fun dayAndTime(context: Context, time: Instant, now: Instant): String =
    context.getString(R.string.day_and_time, day(context, time, now), clockTime(context, time))

/** The first whole minute from [time] on, so that nothing is said to open before it does. */
private fun wholeMinute(time: Instant): Instant {
    val minute = time.truncatedTo(ChronoUnit.MINUTES)
    return if (minute == time) time else minute.plus(1, ChronoUnit.MINUTES)
}

/** When something ends, after "until": "3:42 PM", or with the day if that isn't today. */
fun endTime(context: Context, time: Instant, now: Instant): String {
    val end = wholeMinute(time)
    val today = day(context, end, now) == context.getString(R.string.today)
    return if (today) clockTime(context, end) else dayAndTime(context, end, now)
}

/** When apps open again: "at 3:42 PM", or "tomorrow at 3:42 PM". */
fun openingTime(context: Context, time: Instant, now: Instant): String {
    val end = endTime(context, time, now)
    val today = day(context, wholeMinute(time), now) == context.getString(R.string.today)
    return if (today) context.getString(R.string.at_time, end) else end
}

private fun format(pattern: String, time: Instant): String =
    DateTimeFormatter.ofPattern(pattern, Locale.US).withZone(ZoneId.systemDefault()).format(time)

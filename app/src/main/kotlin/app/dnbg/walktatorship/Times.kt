package app.dnbg.walktatorship

import android.content.Context
import android.text.format.DateFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// How times are written on the screen. The words are English, so the names of
// days and months are too; 12 or 24 hours follows the phone.

fun clockTime(context: Context, time: Instant): String =
    format(if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a", time)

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

fun dayAndTime(context: Context, time: Instant, now: Instant): String =
    context.getString(R.string.day_and_time, day(context, time, now), clockTime(context, time))

/** How long it is until [time], rounded up to the minute, or from two days on to the hour. */
fun timeUntil(context: Context, time: Instant, now: Instant): String {
    val minutes = (Duration.between(now, time).toMillis() + 59_999) / 60_000
    val hours = (minutes + 59) / 60
    return when {
        hours > 48 && hours % 24 == 0L -> context.getString(R.string.in_whole_days, hours / 24)
        hours > 48 -> context.getString(R.string.in_days, hours / 24, hours % 24)
        minutes < 60 -> context.getString(R.string.in_minutes, minutes)
        minutes % 60 == 0L -> context.getString(R.string.in_whole_hours, minutes / 60)
        else -> context.getString(R.string.in_hours, minutes / 60, minutes % 60)
    }
}

private fun format(pattern: String, time: Instant): String =
    DateTimeFormatter.ofPattern(pattern, Locale.UK).withZone(ZoneId.systemDefault()).format(time)

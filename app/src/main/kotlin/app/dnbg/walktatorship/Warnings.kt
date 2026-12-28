package app.dnbg.walktatorship

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import app.dnbg.walktatorship.counting.callsForWarning
import java.time.Instant

private const val CHANNEL = "running_out"
private const val WARNING = 2
private const val KEY = "minutesLeft"

/** Warns when few minutes are left, once for each step down. */
fun warnWhenLow(context: Context, now: Instant) {
    val preferences = context.getSharedPreferences("warnings", Context.MODE_PRIVATE)
    val before = preferences.getInt(KEY, 0)
    val left = LedgerStore(context).load().balance(now)
    if (left == before) return
    preferences.edit().putInt(KEY, left).apply()
    val notifications = context.getSystemService(NotificationManager::class.java)
    // At zero, or with minutes newly earned, an earlier warning is no longer true.
    if (left == 0 || left > before) return notifications.cancel(WARNING)
    if (!callsForWarning(before, left)) return

    notifications.createNotificationChannel(
        // High: it pops up over the app that is using the minutes.
        NotificationChannel(CHANNEL, context.getString(R.string.warning_channel), NotificationManager.IMPORTANCE_HIGH),
    )
    val open = Intent(context, MainActivity::class.java)
    // Without the permission to show notifications, this does nothing.
    notifications.notify(
        WARNING,
        Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_walk)
            .setColor(context.getColor(R.color.notification_accent))
            .setContentTitle(context.resources.getQuantityString(R.plurals.minutes_left, left, left))
            .setContentText(
                context.getString(if (blockingIsOn(context)) R.string.warning_blocks else R.string.warning_walk),
            )
            .setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE))
            .setAutoCancel(true)
            .build(),
    )
}

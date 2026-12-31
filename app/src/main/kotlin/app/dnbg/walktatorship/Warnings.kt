package app.dnbg.walktatorship

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import app.dnbg.walktatorship.counting.callsForWarning
import app.dnbg.walktatorship.counting.shut
import java.time.Instant

private const val CHANNEL = "running_out"
private const val WARNING = 2
private const val KEY = "minutesLeft"

/** Warns when few minutes are left, once for each step down. */
fun warnWhenLow(context: Context, now: Instant) {
    val preferences = context.getSharedPreferences("warnings", Context.MODE_PRIVATE)
    val before = preferences.getInt(KEY, 0)
    val ledger = LedgerStore(context).load()
    val notifications = context.getSystemService(NotificationManager::class.java)
    // While apps are blocked, none are running out.
    if (ledger.shut(now) != null) return notifications.cancel(WARNING)
    val left = ledger.balance(now)
    if (left == before) return
    preferences.edit().putInt(KEY, left).apply()
    // At zero, or with minutes newly earned, an earlier warning is no longer true.
    if (left == 0 || left > before) return notifications.cancel(WARNING)
    if (!callsForWarning(before, left)) return

    notifications.createNotificationChannel(
        // High: it pops up over the app that is using the minutes.
        NotificationChannel(CHANNEL, context.getString(R.string.warning_channel), NotificationManager.IMPORTANCE_HIGH),
    )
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
            .setContentIntent(openFromNotification(context))
            .setAutoCancel(true)
            .build(),
    )
}

package app.dnbg.walktatorship

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import app.dnbg.walktatorship.counting.isGoingOn
import app.dnbg.walktatorship.counting.noteGoals
import app.dnbg.walktatorship.counting.settle
import java.time.Instant
import java.time.ZoneId

private const val CHANNEL = "walks"
private const val NOTIFICATION = 1

/** How long the phone may hold back steps to save power, in microseconds. */
private const val REPORT_WITHIN = 30_000_000

/**
 * Watches the step counter and counts the walks, also while the app is closed.
 * Android keeps it running, with a notification to show for it.
 */
class WalkService : Service(), SensorEventListener {
    private val sensors by lazy { getSystemService(SensorManager::class.java) }
    private val notifications by lazy { getSystemService(NotificationManager::class.java) }
    private var watching = false
    private var shown: String? = null

    // Says when a walk has ended, which no step does.
    private val everyMinute = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            countScreenTime(context)
            // Challenges end while the app is closed.
            val now = Instant.now()
            val ledger = LedgerStore(context)
            ledger.update { it.settle(now) }
            ledger.moveOldWalks(now)
            showState()
        }
    }

    // So that steps reported late still go by the zone they were taken in.
    private val newZone = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val zone = intent.getStringExtra(Intent.EXTRA_TIMEZONE)?.let(::zoneCalled) ?: return
            val store = StepStore(context)
            // Before the first reading there is nothing to note it with.
            val steps = store.load().takeIf { it.boot != null } ?: return
            store.save(steps.inZone(Instant.now(), zone), zone = zone)
        }
    }

    override fun onCreate() {
        super.onCreate()
        notifications.createNotificationChannel(
            // Low: no sound, and nothing pops up.
            NotificationChannel(CHANNEL, getString(R.string.notification_channel), NotificationManager.IMPORTANCE_LOW),
        )
        registerReceiver(everyMinute, IntentFilter(Intent.ACTION_TIME_TICK))
        registerReceiver(newZone, IntentFilter(Intent.ACTION_TIMEZONE_CHANGED))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val counter = stepCounter(this)
        if (counter == null || !mayReadSteps(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        val state = state()
        shown = state
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION, notification(state), ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        } else {
            startForeground(NOTIFICATION, notification(state))
        }
        if (watching) {
            sensors.flush(this)
        } else {
            watching = sensors.registerListener(this, counter, SensorManager.SENSOR_DELAY_NORMAL, REPORT_WITHIN)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        sensors.unregisterListener(this)
        unregisterReceiver(everyMinute)
        unregisterReceiver(newZone)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onSensorChanged(event: SensorEvent) {
        val now = Instant.now()
        // The event's time is when the steps were taken, on the clock that
        // starts with the phone. It can be well before now.
        val ago = (SystemClock.elapsedRealtimeNanos() - event.timestamp).coerceAtLeast(0)
        val boot = Settings.Global.getInt(contentResolver, Settings.Global.BOOT_COUNT, 0)
        val store = StepStore(this)
        val zone = ZoneId.systemDefault()
        val steps = store.load(now, zone).read(
            boot,
            event.values[0].toLong(),
            at = now.minusNanos(ago),
            now = now,
            zone = zone,
            bootedAt = now.minusMillis(SystemClock.elapsedRealtime()),
            stepsOn = store::stepsOn,
        )
        store.save(steps, now, zone)
        // First, so that no walk pays for screen time from before it.
        countScreenTime(this, now)
        LedgerStore(this).update { ledger ->
            steps.stretches().fold(ledger.forgetDeleted(now)) { counted, stretch -> counted.count(stretch) }
                .noteGoals(ledger, zone)
                .settle(now)
        }
        showState()
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    /** What the notification says. */
    private fun state(): String {
        val now = Instant.now()
        val walk = LedgerStore(this).load().walks.filter { it.isGoingOn(now) }.maxByOrNull { it.endedAt }
        return if (walk == null) getString(R.string.watching) else getString(R.string.walking_for, walk.walkedMinutes)
    }

    private fun showState() {
        if (!watching) return
        val state = state()
        if (state == shown) return
        shown = state
        // Without the permission to show notifications, this does nothing.
        notifications.notify(NOTIFICATION, notification(state))
    }

    private fun notification(state: String): Notification = Notification.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.ic_walk)
        .setColor(getColor(R.color.notification_accent))
        .setContentTitle(state)
        .setContentIntent(openFromNotification(this))
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setShowWhen(false)
        .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
        .build()

    companion object {
        /** Starts watching, if the phone can and may. */
        fun start(context: Context) {
            if (stepCounter(context) != null && mayReadSteps(context)) {
                context.startForegroundService(Intent(context, WalkService::class.java))
            }
        }
    }
}

/** Starts watching again after the phone restarts, or the app is updated. */
class StartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            WalkService.start(context)
        }
    }
}

/** The phone's step counter, preferably the kind that wakes the phone to report. */
fun stepCounter(context: Context): Sensor? = context.getSystemService(SensorManager::class.java).run {
    getDefaultSensor(Sensor.TYPE_STEP_COUNTER, true) ?: getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
}

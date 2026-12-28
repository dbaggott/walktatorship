package app.dnbg.walktatorship

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Happened
import app.dnbg.walktatorship.counting.Screen
import app.dnbg.walktatorship.counting.ScreenEvent
import java.time.Duration
import java.time.Instant

/** The phone may note things a moment late, so the last of them are left for next time. */
private val SETTLE: Duration = Duration.ofSeconds(2)

/** About as far back as the phone remembers what was on the screen. */
private val FURTHEST_BACK: Duration = Duration.ofDays(7)

fun maySeeUsage(context: Context): Boolean =
    context.getSystemService(AppOpsManager::class.java).unsafeCheckOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName,
    ) == AppOpsManager.MODE_ALLOWED

/**
 * Uses minutes for the screen time since the last count. The phone notes what is
 * on the screen also while this app is closed. Only for the main thread.
 */
fun countScreenTime(context: Context, now: Instant = Instant.now()) {
    count(context, now)
    warnWhenLow(context, now)
}

/**
 * The apps in front at [now] that use minutes, which are none while the screen
 * is off or locked. Reads on from the last count, without counting.
 */
fun appsUsingMinutes(context: Context, now: Instant = Instant.now()): Set<String> {
    if (!maySeeUsage(context)) return emptySet()
    val saved = ScreenStore(context).load() ?: return emptySet()
    if (saved.until >= now) return emptySet()
    val uses = usesMinutes(context)
    val screen = saved.read(events(context, saved.until, now), now, uses).screen
    return if (screen.on && !screen.locked) screen.open.values.filter(uses).toSet() else emptySet()
}

private fun count(context: Context, now: Instant) {
    val store = ScreenStore(context)
    // Screen time from before the permission, or while it was taken back, isn't counted.
    if (!maySeeUsage(context)) return store.clear()
    val upTo = now - SETTLE
    val saved = store.load()
    // Nothing to read on from, also after the phone's clock was set back.
    if (saved == null || saved.until > now) return store.save(Screen(upTo))
    if (saved.until >= upTo) return
    val from = if (saved.until < upTo - FURTHEST_BACK) Screen(upTo - FURTHEST_BACK) else saved

    val read = from.read(events(context, from.until, upTo), upTo, usesMinutes(context))
    val ledger = LedgerStore(context).update { old ->
        read.minutesUsedAt.fold(old) { ledger, at -> ledger.use(1, at) }
    }
    // At zero, not even a part of a minute is left to pay for later.
    store.save(if (ledger.balance(upTo) == 0) read.screen.copy(unbilled = Duration.ZERO) else read.screen)
}

private fun events(context: Context, from: Instant, to: Instant): List<ScreenEvent> {
    val noted = context.getSystemService(UsageStatsManager::class.java)
        .queryEvents(from.toEpochMilli(), to.toEpochMilli()) ?: return emptyList()
    val event = UsageEvents.Event()
    return buildList {
        while (noted.getNextEvent(event)) {
            val happened = when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> Happened.OPENED
                UsageEvents.Event.ACTIVITY_PAUSED -> Happened.LEFT
                UsageEvents.Event.ACTIVITY_STOPPED -> Happened.CLOSED
                UsageEvents.Event.SCREEN_INTERACTIVE -> Happened.SCREEN_ON
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> Happened.SCREEN_OFF
                UsageEvents.Event.KEYGUARD_SHOWN -> Happened.LOCKED
                UsageEvents.Event.KEYGUARD_HIDDEN -> Happened.UNLOCKED
                UsageEvents.Event.DEVICE_SHUTDOWN -> Happened.SHUT_DOWN
                UsageEvents.Event.DEVICE_STARTUP -> Happened.STARTED_UP
                else -> continue
            }
            add(
                ScreenEvent(
                    Instant.ofEpochMilli(event.timeStamp),
                    happened,
                    event.packageName.orEmpty(),
                    event.className.orEmpty(),
                ),
            )
        }
    }
}

/** Says that screen time isn't counted, why the app asks, and where to allow it. */
@Composable
fun NotCountingCard() {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth().testTag("notCounting")) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.not_counting), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.why_usage), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.how_usage), style = MaterialTheme.typography.bodyMedium)
            Button({ openUsageSettings(context) }) { Text(stringResource(R.string.open_settings)) }
        }
    }
}

private fun openUsageSettings(context: Context) {
    val all = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    try {
        // Some phones go straight to this app's switch when told which.
        context.startActivity(Intent(all).setData(Uri.fromParts("package", context.packageName, null)))
    } catch (_: ActivityNotFoundException) {
        context.startActivity(all)
    }
}

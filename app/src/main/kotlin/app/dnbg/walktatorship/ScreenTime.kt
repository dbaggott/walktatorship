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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import app.dnbg.walktatorship.counting.Happened
import app.dnbg.walktatorship.counting.Screen
import app.dnbg.walktatorship.counting.ScreenEvent
import app.dnbg.walktatorship.counting.restEnds
import app.dnbg.walktatorship.counting.usable
import java.time.Duration
import java.time.Instant

/** The phone may note things a moment late, so the last of them are left for next time. */
val SETTLE: Duration = Duration.ofSeconds(2)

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
 * on the screen also while this app is closed. [uses] looks up which apps use
 * minutes. Only for the main thread.
 */
fun countScreenTime(
    context: Context,
    now: Instant = Instant.now(),
    uses: () -> (String) -> Boolean = { usesMinutes(context) },
) {
    // A pledge gives nothing if apps couldn't be blocked at some time in it.
    checkPledge(context, now)
    count(context, now, uses)
    warnWhenLow(context, now)
}

/**
 * What the phone shows at [now], read on from the last count without counting,
 * or null if that isn't known.
 */
fun screenNow(context: Context, now: Instant, uses: (String) -> Boolean): Screen? {
    if (!maySeeUsage(context)) return null
    val saved = ScreenStore(context).load() ?: return null
    if (saved.until >= now) return null
    return saved.read(events(context, saved.until, now), now, LedgerStore(context).load().rest, uses).screen
}

/**
 * The apps in front at [now] that use minutes, which are none while the screen
 * is off or locked.
 */
fun appsUsingMinutes(
    context: Context,
    now: Instant = Instant.now(),
    uses: () -> (String) -> Boolean = { usesMinutes(context) },
): Set<String> {
    if (!maySeeUsage(context)) return emptySet()
    val used = uses()
    return screenNow(context, now, used)?.inUse(used).orEmpty()
}

private fun count(context: Context, now: Instant, uses: () -> (String) -> Boolean) {
    val store = ScreenStore(context)
    // Screen time from before the permission, or while it was taken back, isn't counted.
    if (!maySeeUsage(context)) return store.clear()
    val upTo = now - SETTLE
    val saved = store.load()
    // Nothing to read on from, also after the phone's clock was set back.
    if (saved == null || saved.until > now) return store.save(Screen(upTo))
    if (saved.until >= upTo) return
    val from = if (saved.until < upTo - FURTHEST_BACK) Screen(upTo - FURTHEST_BACK) else saved

    val ledgers = LedgerStore(context)
    val read = from.read(events(context, from.until, upTo), upTo, ledgers.load().rest, uses())
    val ledger = ledgers.update { old ->
        // First, so that a rest that was cut short takes no minutes after its end.
        val rested = read.restEnds?.let(old::restEnds) ?: old
        read.minutesUsedAt.fold(rested) { ledger, at -> ledger.use(1, at) }
    }
    // At zero, not even a part of a minute is left to pay for later.
    store.save(if (ledger.usable(upTo) == 0) read.screen.copy(unbilled = Duration.ZERO) else read.screen)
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
fun NotCountingCard(declined: () -> Unit = {}) {
    val context = LocalContext.current
    var asking by rememberSaveable { mutableStateOf(false) }
    AskCard(stringResource(R.string.not_counting), Modifier.testTag("notCounting")) {
        Text(stringResource(R.string.why_usage), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.how_usage), style = MaterialTheme.typography.bodyMedium)
        MainButton(stringResource(R.string.allow_usage)) { asking = true }
    }
    if (asking) {
        Disclosure(
            R.string.usage_title,
            listOf(R.string.usage_sees, R.string.usage_does, R.string.stays_on_phone),
            agree = {
                asking = false
                openUsageSettings(context)
            },
            decline = {
                asking = false
                declined()
            },
            close = { asking = false },
        )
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

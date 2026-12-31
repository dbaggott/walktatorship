package app.dnbg.walktatorship

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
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
import app.dnbg.walktatorship.counting.COUNT_APART
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.breakPledge
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.resting
import app.dnbg.walktatorship.counting.shut
import app.dnbg.walktatorship.counting.startRest
import app.dnbg.walktatorship.counting.untilNextLook
import app.dnbg.walktatorship.counting.usable
import java.time.Duration
import java.time.Instant

/** The phone notes which app is in front a moment after it says that a window changed. */
private const val NOTED_AFTER = 300L

/** Whether walks can be noticed, and so whether there is a way to earn minutes. */
private fun canEarn(context: Context) = stepCounter(context) != null && mayReadSteps(context)

/** Whether a person has turned blocking on, in the phone's accessibility settings. */
fun blockingIsOn(context: Context): Boolean {
    val ours = ComponentName(context, BlockService::class.java)
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        .orEmpty()
        .split(':')
        .any { ComponentName.unflattenFromString(it) == ours }
}

/** Whether apps would be blocked and their use counted, which takes all of these. */
fun enforces(context: Context) = blockingIsOn(context) && maySeeUsage(context) && canEarn(context)

/** Notes on a pledge that is going on if blocking or counting is switched off. */
fun checkPledge(context: Context, now: Instant = Instant.now()) {
    val store = LedgerStore(context)
    val going = store.load().pledging(now)
    if (going != null && !going.broken && !enforces(context)) store.update { it.breakPledge(now) }
}

/**
 * Blocks the apps that use minutes while there are none, or a pledge or a
 * compulsory rest holds them, and starts that rest. It is an accessibility
 * service for what only that may do: bring up a screen over another app. It
 * can't read what is on the screen.
 *
 * To spare the battery, it looks when a window comes up or something is saved,
 * and otherwise only as often as the minutes left call for. While the screen is
 * off it sets no times to look.
 */
class BlockService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val stops = mutableListOf<() -> Unit>()

    /** When screen time was last counted here, on the clock that starts with the phone. */
    private var counted: Long? = null

    /** Which apps use minutes, until that can have changed. */
    private var lookedUp: ((String) -> Boolean)? = null
    private var lookedUpWith: String? = null

    private val regularly = Runnable { look() }

    private val soon = Runnable {
        // Another app to call with is picked in a window, which then closes.
        if (lookedUp != null && callsWith(this) != lookedUpWith) lookedUp = null
        block()
    }

    private val screen = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                handler.removeCallbacks(regularly)
            } else {
                // The screen came on, or the phone's clock was set: count at once.
                counted = null
                lookNow()
            }
        }
    }

    private val installed = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = forgetApps()
    }

    override fun onCreate() {
        super.onCreate()
        registerReceiver(
            screen,
            IntentFilter(Intent.ACTION_SCREEN_ON).apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_TIME_CHANGED)
            },
        )
        registerReceiver(
            installed,
            IntentFilter(Intent.ACTION_PACKAGE_ADDED).apply {
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addAction(Intent.ACTION_PACKAGE_CHANGED)
                addDataScheme("package")
            },
        )
        stops += LedgerStore(this).watch(::lookNow)
        stops += RationedAppsStore(this).watch(::forgetApps)
    }

    public override fun onServiceConnected() = lookNow()

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        handler.removeCallbacks(soon)
        handler.postDelayed(soon, NOTED_AFTER)
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        // This is where a person turning blocking off is noticed at once.
        checkPledge(this)
        stops.forEach { it() }
        unregisterReceiver(screen)
        unregisterReceiver(installed)
        handler.removeCallbacks(regularly)
        handler.removeCallbacks(soon)
        super.onDestroy()
    }

    /** Looks as soon as whatever is being done now, such as saving, is done. */
    private fun lookNow() {
        handler.removeCallbacks(regularly)
        handler.post(regularly)
    }

    private fun forgetApps() {
        lookedUp = null
        lookNow()
    }

    private fun uses(): (String) -> Boolean = lookedUp ?: usesMinutes(this).also {
        lookedUp = it
        lookedUpWith = callsWith(this)
    }

    /** Counts, warns and blocks as is due, and sets when to do so again. */
    private fun look() {
        if (!getSystemService(PowerManager::class.java).isInteractive) return
        val now = Instant.now()
        val clock = SystemClock.uptimeMillis()
        var last = counted
        if (last == null || clock - last >= COUNT_APART.toMillis()) {
            countScreenTime(this, now, ::uses)
            last = clock
            counted = clock
        } else {
            warnWhenLow(this, now)
        }
        block()
        val wait = LedgerStore(this).load()
            .untilNextLook(now, Duration.ofMillis(clock - last), SETTLE) { ScreenStore(this).load() }
        handler.removeCallbacks(regularly)
        // A millisecond more, so as not to come just before what is waited for.
        handler.postDelayed(regularly, wait.toMillis() + 1)
    }

    private fun block() {
        val now = Instant.now()
        // Without a way to earn minutes, the phone would stay blocked for good.
        if (!canEarn(this)) return
        val ledger = LedgerStore(this).load()
        if (ledger.usable(now) > 0 && !restStarts(ledger, now)) return
        val apps = appsUsingMinutes(this, now, ::uses)
        val app = apps.firstOrNull() ?: return
        // A screen over one half of a split screen would leave the other in use.
        if (apps.size > 1) performGlobalAction(GLOBAL_ACTION_HOME)
        startActivity(
            Intent(this, BlockedActivity::class.java)
                .putExtra(BlockedActivity.APP, app)
                // No user action: a video app isn't to shrink into a floating window.
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
        )
    }

    /** Warns of a rest if an app is in front after the time set, without one. Says whether it did. */
    private fun restStarts(ledger: Ledger, now: Instant): Boolean {
        if (!ledger.restOn || ledger.resting(now) != null) return false
        val limit = Duration.ofMinutes(ledger.restAfter.toLong())
        val saved = ScreenStore(this).load() ?: return false
        // Not even all the time since the last count would make it due.
        if (saved.stretch + Duration.between(saved.until, now) < limit || !enforces(this)) return false
        val screen = screenNow(this, now, uses()) ?: return false
        if (screen.stretch < limit || screen.inUse(uses()).isEmpty()) return false
        return LedgerStore(this).update { it.startRest(now) }.shut(now) != null
    }
}

/** Says that nothing is blocked, why the app asks, and where to turn it on. */
@Composable
fun NotBlockingCard(declined: () -> Unit = {}) {
    val context = LocalContext.current
    var asking by rememberSaveable { mutableStateOf(false) }
    AskCard(stringResource(R.string.not_blocking), Modifier.testTag("notBlocking")) {
        Text(stringResource(R.string.why_blocking), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.how_blocking), style = MaterialTheme.typography.bodyMedium)
        MainButton(stringResource(R.string.turn_on_blocking)) { asking = true }
    }
    if (asking) {
        Disclosure(
            R.string.accessibility_title,
            listOf(
                R.string.accessibility_why,
                R.string.accessibility_sees,
                R.string.accessibility_does,
                R.string.stays_on_phone,
            ),
            agree = {
                asking = false
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            },
            decline = {
                asking = false
                declined()
            },
            close = { asking = false },
        )
    }
}

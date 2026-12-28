package app.dnbg.walktatorship

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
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
import java.time.Instant

/** The phone notes which app is in front a moment after it says that a window changed. */
private const val NOTED_AFTER = 300L
private const val EVERY = 1000L

/** Screen time is counted on every so many of the looks, as each count is saved. */
private const val COUNT_EVERY = 5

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

/**
 * Blocks the apps that use minutes while there are none. It is an accessibility
 * service for what only that may do: bring up a screen over another app. It
 * can't read what is on the screen.
 */
class BlockService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var looks = 0

    private val regularly = object : Runnable {
        override fun run() {
            if (getSystemService(PowerManager::class.java).isInteractive) {
                if (looks++ % COUNT_EVERY == 0) countScreenTime(this@BlockService)
                block()
            }
            handler.postDelayed(this, EVERY)
        }
    }

    private val soon = Runnable { block() }

    override fun onServiceConnected() {
        handler.removeCallbacks(regularly)
        handler.post(regularly)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        handler.removeCallbacks(soon)
        handler.postDelayed(soon, NOTED_AFTER)
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(regularly)
        handler.removeCallbacks(soon)
        super.onDestroy()
    }

    private fun block() {
        val now = Instant.now()
        // Without a way to earn minutes, the phone would stay blocked for good.
        if (!canEarn(this) || LedgerStore(this).load().balance(now) > 0) return
        val apps = appsUsingMinutes(this, now)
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
}

/** Says that nothing is blocked, why the app asks, and where to turn it on. */
@Composable
fun NotBlockingCard() {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth().testTag("notBlocking")) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.not_blocking), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.why_blocking), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.how_blocking), style = MaterialTheme.typography.bodyMedium)
            Button({ context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
                Text(stringResource(R.string.open_settings))
            }
        }
    }
}

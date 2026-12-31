package app.dnbg.walktatorship

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

private const val FROM_NOTIFICATION = "fromNotification"

/** Opens the app on the home screen, for a tap on one of its notifications. */
fun openFromNotification(context: Context): PendingIntent {
    // As the app's icon opens it, so that Android keeps to one of the app, whichever opened it.
    val open = Intent(context, MainActivity::class.java)
        .setAction(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        .putExtra(FROM_NOTIFICATION, true)
    return PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE)
}

/** Whether a notification was just tapped. Android hands the same intent over again from the recent apps. */
private val Intent.isFromNotification
    get() = getBooleanExtra(FROM_NOTIFICATION, false) && flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0

class MainActivity : ComponentActivity() {
    /** A notification was tapped, and the app hasn't gone to the home screen for it yet. */
    private var notified by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Not when the screen is only made anew, as after turning the phone.
        notified = savedInstanceState == null && intent.isFromNotification
        val store = LedgerStore(applicationContext)
        setContent {
            AppTheme {
                Surface(Modifier.fillMaxSize()) {
                    var introduced by remember { mutableStateOf(introDone(this)) }
                    if (introduced) {
                        App(store, notified = notified, wentHome = { notified = false })
                    } else {
                        Intro { introduced = true }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.isFromNotification) notified = true
    }

    override fun onResume() {
        super.onResume()
        // Before the steps below, so that no walk pays for screen time from before it.
        countScreenTime(this)
        // Also asks for the steps the phone hasn't reported yet.
        WalkService.start(this)
    }
}

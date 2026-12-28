package app.dnbg.walktatorship

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.COUPON_MINUTES
import app.dnbg.walktatorship.counting.SHORTEST_WALK
import java.time.Instant

/** What comes up over a blocked app. */
class BlockedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = LedgerStore(applicationContext)
        val app = intent.getStringExtra(APP)?.let { nameOf(this, it) }
        setContent {
            AppTheme {
                Surface(Modifier.fillMaxSize()) { Blocked(store, app, ::useCoupon, ::goHome, ::openApp, ::finish) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Asks for the steps the phone hasn't reported yet.
        WalkService.start(this)
    }

    private fun useCoupon() {
        // First, so that the coupon doesn't pay for screen time from before it.
        countScreenTime(this)
        LedgerStore(applicationContext).update { it.useCoupon(Instant.now()) }
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        finish()
    }

    private fun openApp() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    companion object {
        /** The extra that says which app is blocked. */
        const val APP = "app"
    }
}

/** What the app is called, or null if the phone doesn't say. */
private fun nameOf(context: Context, app: String): String? = try {
    context.packageManager.getApplicationInfo(app, 0).loadLabel(context.packageManager).toString()
} catch (_: PackageManager.NameNotFoundException) {
    null
}

@Composable
private fun Blocked(
    store: LedgerStore,
    app: String?,
    useCoupon: () -> Unit,
    goHome: () -> Unit,
    openApp: () -> Unit,
    done: () -> Unit,
) {
    var ledger by remember { mutableStateOf(store.load()) }
    DisposableEffect(store) {
        ledger = store.load()
        val stop = store.watch { ledger = store.load() }
        onDispose { stop() }
    }
    val left = ledger.balance(Instant.now())
    // Back would only return to the blocked app.
    BackHandler(left == 0, goHome)
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(32.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            // The footprints of the app.
            Icon(
                painterResource(R.drawable.ic_walk),
                null,
                Modifier.padding(20.dp).size(48.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            "$left",
            Modifier.padding(top = 24.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.displayLarge,
        )
        Text(
            pluralStringResource(R.plurals.minutes_of_screen_time, left),
            style = MaterialTheme.typography.titleMedium,
        )
        val button = Modifier.fillMaxWidth()
        if (left > 0) {
            Text(
                stringResource(R.string.earned_again),
                Modifier.padding(top = 32.dp, bottom = 40.dp),
                textAlign = TextAlign.Center,
            )
            MainButton(stringResource(R.string.done), button, done)
        } else {
            Text(
                if (app == null) stringResource(R.string.app_blocked) else stringResource(R.string.named_blocked, app),
                Modifier.padding(top = 32.dp),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.walk_to_earn, SHORTEST_WALK),
                Modifier.padding(top = 12.dp, bottom = 40.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            MainButton(stringResource(R.string.go_home), button, goHome)
            if (ledger.coupons > 0) {
                FilledTonalButton(useCoupon, button.padding(top = 8.dp).heightIn(min = 52.dp)) {
                    Text(stringResource(R.string.use_coupon_for, COUPON_MINUTES))
                }
                Text(
                    pluralStringResource(R.plurals.coupons_left, ledger.coupons, ledger.coupons),
                    Modifier.padding(top = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TextButton(openApp, Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.open_app)) }
        }
    }
}

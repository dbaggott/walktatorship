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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.SHORTEST_WALK
import app.dnbg.walktatorship.counting.STAMP_MINUTES
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.sacrificing
import app.dnbg.walktatorship.counting.shutUntil
import app.dnbg.walktatorship.counting.usable
import java.time.Instant
import kotlinx.coroutines.delay

/** What comes up over a blocked app. */
class BlockedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = LedgerStore(applicationContext)
        val app = intent.getStringExtra(APP)?.let { nameOf(this, it) }
        setContent {
            AppTheme {
                Surface(Modifier.fillMaxSize()) { Blocked(store, app, ::useStamp, ::goHome, ::openApp, ::finish) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Asks for the steps the phone hasn't reported yet.
        WalkService.start(this)
    }

    private fun useStamp() {
        // First, so that the stamp doesn't pay for screen time from before it.
        countScreenTime(this)
        LedgerStore(applicationContext).update { it.useStamp(Instant.now()) }
        play(this, Sound.TEAR)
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
    useStamp: () -> Unit,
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
    // A sacrifice, a pledge and its hours end with nothing saved to say so.
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = Instant.now()
        }
    }
    // A ledger saved after the last tick is read as of when it was saved.
    val at = remember(ledger, now) { Instant.now() }
    val left = ledger.usable(at)
    val pledge = ledger.pledging(at)
    val shutUntil = ledger.shutUntil(at)
    // A sacrifice made before there were pledges.
    val sacrifice = ledger.sacrificing(at)?.takeIf { pledge == null }
    // With no minutes to use anyway, the hour's limit isn't what is in the way.
    val limited = shutUntil?.takeIf { ledger.balance(at) > 0 }
    val whole = pledge?.takeIf { it.whole }
    // Back would only return to the blocked app.
    BackHandler(left == 0, goHome)
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Masthead()
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(SCREEN_EDGE),
            Arrangement.Center,
        ) {
            val button = Modifier.fillMaxWidth()
            Form(spacing = 14.dp) {
                if (left > 0) {
                    Text(
                        "$left",
                        button,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        pluralStringResource(R.plurals.minutes_unit, left),
                        button,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(stringResource(R.string.earned_again), button, textAlign = TextAlign.Center)
                    MainButton(stringResource(R.string.done), button, act = done)
                } else {
                    Text(
                        stringResource(
                            when {
                                sacrifice != null -> R.string.sacrifice_noted
                                whole != null -> R.string.pledge_noted
                                limited != null -> R.string.pledge_hour_used
                                else -> R.string.not_in_order
                            },
                        ),
                        button,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    DoubleRule()
                    val context = LocalContext.current
                    val until = sacrifice?.let { dayAndTime(context, it.until, at) }
                    val pledged = whole?.let { dayAndTime(context, it.until, at) }
                    val opens = limited?.let { clockTime(context, it) }
                    Text(
                        when {
                            pledged != null && app != null -> stringResource(R.string.named_pledged, app, pledged)
                            pledged != null -> stringResource(R.string.app_pledged, pledged)
                            opens != null && app != null -> stringResource(R.string.named_limited, app, opens)
                            opens != null -> stringResource(R.string.app_limited, opens)
                            until != null && app != null -> stringResource(R.string.named_sacrificed, app, until)
                            until != null -> stringResource(R.string.app_sacrificed, until)
                            app != null -> stringResource(R.string.named_blocked, app)
                            else -> stringResource(R.string.app_blocked)
                        },
                        style = MaterialTheme.typography.bodyLarge.typed(),
                    )
                    val given = sacrifice != null || whole != null
                    if (!given && limited == null) Text(stringResource(R.string.walk_to_earn, SHORTEST_WALK))
                    MainButton(stringResource(R.string.go_home), button, act = goHome)
                    if (ledger.stamps.isNotEmpty() && !given && shutUntil == null) {
                        SecondButton(stringResource(R.string.use_stamp_for, STAMP_MINUTES), button, act = useStamp)
                        Text(
                            pluralStringResource(R.plurals.stamps_left, ledger.stamps.size, ledger.stamps.size),
                            button,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    QuietButton(stringResource(R.string.open_app), Modifier.align(Alignment.CenterHorizontally), openApp)
                }
            }
        }
    }
}

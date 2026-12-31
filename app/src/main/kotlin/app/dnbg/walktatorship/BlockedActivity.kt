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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.SHORTEST_WALK
import app.dnbg.walktatorship.counting.STAMP_MINUTES
import app.dnbg.walktatorship.counting.Reason
import app.dnbg.walktatorship.counting.resting
import app.dnbg.walktatorship.counting.shut
import app.dnbg.walktatorship.counting.usable
import java.time.Duration
import java.time.Instant
import java.util.Locale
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
    // A rest, a pledge and its hours end with nothing saved to say so.
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(200)
            now = Instant.now()
        }
    }
    // A ledger saved after the last tick is read as of when it was saved.
    val at = remember(ledger, now) { Instant.now() }
    val left = ledger.usable(at)
    val shut = ledger.shut(at)
    val warned = ledger.rest?.takeIf { at >= it.from && at < it.warned }
    // With no minutes to use anyway, an hour's limit isn't what is in the way.
    val held = shut?.takeIf { going -> ledger.balance(at) > 0 || going.blocks.any { it.reason != Reason.HOUR } }
    // The warning closes by itself, back to the app that was open.
    var warnedHere by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(warned != null, left > 0) {
        if (warned != null) warnedHere = true else if (warnedHere && left > 0) done()
    }
    // Back would only return to the blocked app.
    BackHandler(left == 0, goHome)
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Masthead()
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(SCREEN_EDGE),
            Arrangement.Center,
        ) {
            val button = Modifier.fillMaxWidth()
            val openOurs = @Composable {
                Box(button, Alignment.Center) { QuietButton(stringResource(R.string.open_app), act = openApp) }
            }
            Form(spacing = 14.dp) {
                when {
                    warned != null -> {
                        Headline(stringResource(R.string.rest_coming))
                        DoubleRule()
                        Countdown(Duration.between(at, warned.warned))
                        Typed(stringResource(R.string.rest_coming_why, warned.after))
                        Typed(stringResource(R.string.rest_coming_then))
                    }
                    left > 0 -> {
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
                    }
                    held != null -> {
                        Headline(blockedTitle(held))
                        DoubleRule()
                        Countdown(Duration.between(at, held.opens))
                        val opens = openingTime(LocalContext.current, held.opens, at)
                        Typed(
                            if (app != null) {
                                stringResource(R.string.named_limited, app, opens)
                            } else {
                                stringResource(R.string.app_limited, opens)
                            },
                        )
                        if (held.blocks.size > 1) Reasons(ledger, held, at, TextAlign.Center)
                        // With no minutes left, the time alone won't open them.
                        if (ledger.balance(at) == 0) Typed(stringResource(R.string.walk_to_earn, SHORTEST_WALK))
                        Typed(stringResource(R.string.walk_suggested))
                        MainButton(stringResource(R.string.go_home), button, act = goHome)
                        openOurs()
                    }
                    else -> {
                        Headline(stringResource(R.string.not_in_order))
                        DoubleRule()
                        Text(
                            if (app != null) {
                                stringResource(R.string.named_blocked, app)
                            } else {
                                stringResource(R.string.app_blocked)
                            },
                            style = MaterialTheme.typography.bodyLarge.typed(),
                        )
                        Text(stringResource(R.string.walk_to_earn, SHORTEST_WALK))
                        MainButton(stringResource(R.string.go_home), button, act = goHome)
                        if (ledger.stamps.isNotEmpty() && shut == null && ledger.resting(at) == null) {
                            SecondButton(stringResource(R.string.use_stamp_for, STAMP_MINUTES), button, act = useStamp)
                            Text(
                                pluralStringResource(R.plurals.stamps_left, ledger.stamps.size, ledger.stamps.size),
                                button,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                        openOurs()
                    }
                }
            }
        }
    }
}

/** What a block screen is headed, in red. */
@Composable
private fun Headline(words: String) {
    Text(
        words,
        Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
}

/** How long is left, as "4:12" within the hour. */
@Composable
private fun Countdown(left: Duration) {
    // A second that has begun counts whole.
    val seconds = (left.toMillis().coerceAtLeast(0) + 999) / 1000
    val large = MaterialTheme.typography.displayLarge
    Text(
        if (seconds < 3600) String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60) else timeLeft(left),
        Modifier.fillMaxWidth().testTag("countdown"),
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        style = large,
        autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = large.fontSize),
    )
}

@Composable
private fun Typed(words: String) {
    Text(words, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge.typed())
}

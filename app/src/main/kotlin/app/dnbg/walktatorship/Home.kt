package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.isGoingOn
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

@Composable
fun Home(store: LedgerStore, clock: () -> Instant = Instant::now) {
    var ledger by remember { mutableStateOf(store.load()) }
    var now by remember { mutableStateOf(clock()) }
    var inSettings by rememberSaveable { mutableStateOf(false) }
    var changingNumbers by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }

    // Walks are noticed, and saved, while the app is open.
    DisposableEffect(store) {
        ledger = store.load()
        val stop = store.watch { ledger = store.load() }
        onDispose { stop() }
    }

    val context = LocalContext.current
    var noticing by remember { mutableStateOf(noticing(context)) }

    var countingScreenTime by remember { mutableStateOf(maySeeUsage(context)) }
    var blocking by remember { mutableStateOf(blockingIsOn(context)) }

    // Minutes run out while the app is open, and while it is in the background.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var seconds = 0
            while (true) {
                now = clock()
                // Beside another app on a split screen, this one is open while minutes are used.
                if (seconds++ % 10 == 0) countScreenTime(context, now)
                // The permissions can be given or taken in the phone's settings.
                noticing = noticing(context)
                countingScreenTime = maySeeUsage(context)
                blocking = blockingIsOn(context)
                delay(1000)
            }
        }
    }

    fun change(changed: (Ledger, Instant) -> Ledger) {
        now = clock()
        ledger = store.update { changed(it, now) }
        changingNumbers = false
        deleting = null
    }

    if (inSettings) {
        Settings(store, ledger.rules, ledger.balance(now), { changingNumbers = true }) { inSettings = false }
    } else LazyColumn(
        Modifier.fillMaxSize().safeDrawingPadding().testTag("home"),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (noticing != Noticing.ON) {
            item { NoticingCard(noticing) }
        }
        if (!countingScreenTime) {
            item { NotCountingCard() }
        }
        // Last, as at zero it blocks the settings that the others lead to.
        val othersDone = noticing == Noticing.ON || noticing == Noticing.NOTIFICATIONS_OFF
        if (othersDone && countingScreenTime && !blocking) {
            item { NotBlockingCard() }
        }
        item { Balance(ledger, now) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Meter(ledger.balance(now))
                // Walks run out on whole minutes, so this is exact, and draws the timeline once a minute, not every second.
                val minute = now.truncatedTo(ChronoUnit.MINUTES)
                WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) })
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val rate = ledger.rules.screenMinutesPerMinuteWalked
                val hours = ledger.rules.hoursToUse
                Text(
                    stringResource(
                        R.string.rules,
                        pluralStringResource(R.plurals.minutes, rate, rate),
                        pluralStringResource(R.plurals.hours, hours, hours),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                TextButton({ inSettings = true }) { Text(stringResource(R.string.settings)) }
            }
        }
        if (ledger.shownWalks.isNotEmpty()) {
            item {
                Text(
                    stringResource(R.string.walks),
                    Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            val newestFirst = ledger.shownWalks.sortedWith(compareBy<Walk> { it.endedAt }.thenBy { it.id }).reversed()
            items(newestFirst, key = { it.id }) { walk -> WalkRow(walk, now) { deleting = walk.id } }
        }
    }

    if (changingNumbers) {
        NumbersDialog(ledger.rules, { changingNumbers = false }) { rules ->
            change { old, _ -> old.copy(rules = rules) }
        }
    }
    ledger.shownWalks.find { it.id == deleting }?.let { walk ->
        DeleteWalkDialog(walk, walk.left(now), walk.isGoingOn(now), { deleting = null }) {
            change { old, _ -> old.deleteWalk(walk.id) }
        }
    }
}

@Composable
private fun Balance(ledger: Ledger, now: Instant) {
    val context = LocalContext.current
    val balance = ledger.balance(now)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$balance", Modifier.testTag("balance"), style = MaterialTheme.typography.displayLarge)
        Text(
            pluralStringResource(R.plurals.minutes_of_screen_time, balance),
            style = MaterialTheme.typography.titleMedium,
        )
        val next = ledger.nextToRunOut(now)
        Text(
            if (next == null) {
                stringResource(R.string.tagline)
            } else {
                pluralStringResource(
                    R.plurals.run_out_next,
                    next.minutes,
                    next.minutes,
                    dayAndTime(context, next.at, now),
                    timeUntil(context, next.at, now),
                )
            },
            Modifier.padding(top = 16.dp).testTag("next"),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WalkRow(walk: Walk, now: Instant, delete: () -> Unit) {
    val context = LocalContext.current
    Column {
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (walk.isGoingOn(now)) {
                        stringResource(R.string.walk_going_on, walk.walkedMinutes)
                    } else {
                        stringResource(R.string.walk_title, walk.walkedMinutes, dayAndTime(context, walk.endedAt, now))
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    when {
                        walk.used == walk.earned -> stringResource(R.string.walk_used_up, walk.earned)
                        walk.hasRunOut(now) ->
                            stringResource(R.string.walk_run_out, walk.earned - walk.used, walk.earned)
                        else -> stringResource(
                            R.string.walk_left,
                            walk.left(now),
                            walk.earned,
                            dayAndTime(context, walk.runsOutAt, now),
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(delete) { Text(stringResource(R.string.delete)) }
        }
    }
}

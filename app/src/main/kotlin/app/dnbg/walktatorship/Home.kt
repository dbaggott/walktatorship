package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.dnbg.walktatorship.counting.COUPON_MINUTES
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.giveUp
import app.dnbg.walktatorship.counting.isGoingOn
import app.dnbg.walktatorship.counting.level
import app.dnbg.walktatorship.counting.levelNumbers
import app.dnbg.walktatorship.counting.moveUp
import app.dnbg.walktatorship.counting.numbersAt
import app.dnbg.walktatorship.counting.seen
import app.dnbg.walktatorship.counting.settle
import app.dnbg.walktatorship.counting.takeOn
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

@Composable
fun Home(store: LedgerStore, clock: () -> Instant = Instant::now) {
    var ledger by remember { mutableStateOf(store.load()) }
    var now by remember { mutableStateOf(clock()) }
    var inSettings by rememberSaveable { mutableStateOf(false) }
    var inLevels by rememberSaveable { mutableStateOf(false) }
    var movedUp by rememberSaveable { mutableStateOf<Int?>(null) }
    var usingCoupon by rememberSaveable { mutableStateOf(false) }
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
                // A challenge can end while the app is open.
                if (ledger.settle(now) != ledger) store.update { it.settle(now) }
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
        deleting = null
        usingCoupon = false
    }

    fun useCoupon() {
        // First, so that the coupon doesn't pay for screen time from before it.
        countScreenTime(context)
        change { old, now -> old.useCoupon(now) }
    }

    // Kept here, as the list is not on the screen while another one is.
    val list = rememberLazyListState()
    val celebrating = movedUp
    if (celebrating != null) {
        MovedUp(celebrating, save = { movedUp = null }) {
            useCoupon()
            movedUp = null
        }
    } else if (inSettings) {
        Settings(store, ledger.numbersAt(now), ledger.balance(now)) { inSettings = false }
    } else if (inLevels) {
        AllLevels(
            ledger,
            now,
            takeOn = { challenge -> change { old, at -> old.takeOn(challenge, at) } },
            giveUp = { change { old, at -> old.settle(at).giveUp(at) } },
        ) { inLevels = false }
    } else Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), Arrangement.End) {
            IconAction(R.drawable.ic_settings, stringResource(R.string.settings)) { inSettings = true }
        }
        val newestFirst = ledger.shownWalks.sortedWith(compareBy<Walk> { it.endedAt }.thenBy { it.id }).reversed()
        LazyColumn(
            Modifier.fillMaxSize().testTag("home"),
            state = list,
            contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 32.dp),
        ) {
            val card = Modifier.padding(bottom = 16.dp)
            if (noticing != Noticing.ON) {
                item { Box(card) { NoticingCard(noticing) } }
            }
            if (!countingScreenTime) {
                item { Box(card) { NotCountingCard() } }
            }
            // Last, as at zero it blocks the settings that the others lead to.
            val othersDone = noticing == Noticing.ON || noticing == Noticing.NOTIFICATIONS_OFF
            if (othersDone && countingScreenTime && !blocking) {
                item { Box(card) { NotBlockingCard() } }
            }
            item { Balance(ledger, now) }
            ledger.attempts.lastOrNull()?.takeIf { it.result != null && !it.seen }?.let { attempt ->
                item { Box(card) { OutcomeCard(attempt) { change { old, _ -> old.seen() } } } }
            }
            item {
                Box(card) {
                    LevelCard(ledger, now, seeAll = { inLevels = true }) {
                        val before = ledger.level
                        change { old, at -> old.moveUp(at, ZoneId.systemDefault()) }
                        // Not when the goals turn out not to be reached after all.
                        movedUp = ledger.level.takeIf { it > before }
                    }
                }
            }
            if (ledger.coupons > 0) {
                item { Box(card) { CouponCard(ledger.coupons) { usingCoupon = true } } }
            }
            item {
                // Walks run out on whole minutes, so this is exact, and draws the timeline once a minute, not every second.
                val minute = now.truncatedTo(ChronoUnit.MINUTES)
                Card(colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer)) {
                    Box(Modifier.padding(16.dp)) {
                        WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) })
                    }
                }
            }
            if (newestFirst.isNotEmpty()) {
                item {
                    Text(
                        stringResource(R.string.walks),
                        Modifier.fillMaxWidth().padding(start = 4.dp, top = 28.dp, bottom = 12.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                itemsIndexed(newestFirst, key = { _, walk -> walk.id }) { index, walk ->
                    WalkRow(walk, now, Modifier.listRow(index, newestFirst.size)) { deleting = walk.id }
                }
            }
        }
    }

    if (usingCoupon && ledger.coupons > 0) {
        AskDialog(
            title = stringResource(R.string.use_coupon_title),
            text = stringResource(R.string.use_coupon_text, COUPON_MINUTES, lasting(ledger.levelNumbers.lasts)),
            confirm = stringResource(R.string.use_coupon),
            close = { usingCoupon = false },
            act = ::useCoupon,
        )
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
    Column(Modifier.fillMaxWidth().padding(bottom = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "$balance",
            Modifier.testTag("balance"),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.displayLarge,
        )
        Text(
            pluralStringResource(R.plurals.minutes_of_screen_time, balance),
            style = MaterialTheme.typography.titleMedium,
        )
        val next = ledger.nextToRunOut(now)
        Surface(
            Modifier.padding(top = 20.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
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
                Modifier.padding(horizontal = 20.dp, vertical = 12.dp).testTag("next"),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun WalkRow(walk: Walk, now: Instant, modifier: Modifier, delete: () -> Unit) {
    val context = LocalContext.current
    val goingOn = walk.isGoingOn(now)
    val ended = dayAndTime(context, walk.endedAt, now)
    Row(
        modifier.padding(start = 20.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(
                when {
                    walk.source == Source.COUPON -> stringResource(R.string.coupon_used, ended)
                    walk.source == Source.START -> stringResource(R.string.to_start_with, ended)
                    goingOn -> stringResource(R.string.walk_going_on, walk.walkedMinutes)
                    else -> stringResource(R.string.walk_title, walk.walkedMinutes, ended)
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
        // Only a walk can have been wrongly noticed.
        if (walk.source == Source.WALK) {
            IconAction(
                R.drawable.ic_delete,
                if (goingOn) {
                    stringResource(R.string.delete_walk_going_on, walk.walkedMinutes)
                } else {
                    stringResource(R.string.delete_walk, walk.walkedMinutes, ended)
                },
                act = delete,
            )
        }
    }
}

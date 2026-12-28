package app.dnbg.walktatorship

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.dnbg.walktatorship.counting.COUPON_MINUTES
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.giveUp
import app.dnbg.walktatorship.counting.goingOn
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
import kotlinx.coroutines.delay

/** The screens that the bar at the bottom leads to. */
enum class Tab(@param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    HOME(R.string.home, R.drawable.ic_home),
    LEVELS(R.string.levels, R.drawable.ic_levels),
    WALKS(R.string.walks, R.drawable.ic_walk),
    SETTINGS(R.string.settings, R.drawable.ic_settings),
}

@Composable
fun App(store: LedgerStore, clock: () -> Instant = Instant::now) {
    var ledger by remember { mutableStateOf(store.load()) }
    var now by remember { mutableStateOf(clock()) }
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var movedUp by rememberSaveable { mutableStateOf<Int?>(null) }
    var usingCoupon by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }
    var starting by rememberSaveable { mutableStateOf<Challenge?>(null) }
    var givingUp by rememberSaveable { mutableStateOf(false) }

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
        starting = null
        givingUp = false
    }

    fun useCoupon() {
        // First, so that the coupon doesn't pay for screen time from before it.
        countScreenTime(context)
        change { old, now -> old.useCoupon(now) }
    }

    // Keeps where each screen is scrolled to while another one is shown.
    val screens = rememberSaveableStateHolder()
    val celebrating = movedUp
    if (celebrating != null) {
        MovedUp(celebrating, save = { movedUp = null }) {
            useCoupon()
            movedUp = null
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    Tab.entries.forEach {
                        NavigationBarItem(
                            selected = it == tab,
                            onClick = { tab = it },
                            icon = { Icon(painterResource(it.icon), null) },
                            label = { Text(stringResource(it.title)) },
                            modifier = Modifier.testTag("tab ${it.name}"),
                        )
                    }
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { insets ->
            BackHandler(tab != Tab.HOME) { tab = Tab.HOME }
            Box(Modifier.padding(insets).consumeWindowInsets(insets)) {
                screens.SaveableStateProvider(tab) {
                    when (tab) {
                        Tab.HOME -> Home(
                            ledger,
                            now,
                            noticing,
                            countingScreenTime,
                            blocking,
                            useCoupon = { usingCoupon = true },
                            seen = { change { old, _ -> old.seen() } },
                            moveUp = {
                                val before = ledger.level
                                change { old, at -> old.moveUp(at, ZoneId.systemDefault()) }
                                // Not when the goals turn out not to be reached after all.
                                movedUp = ledger.level.takeIf { it > before }
                            },
                            start = { starting = it },
                        )

                        Tab.LEVELS -> AllLevels(
                            ledger,
                            now,
                            useCoupon = { usingCoupon = true },
                            start = { starting = it },
                            giveUp = { givingUp = true },
                        )

                        Tab.WALKS -> Walks(ledger, now) { deleting = it }
                        Tab.SETTINGS -> Settings(store, ledger.numbersAt(now), ledger.balance(now))
                    }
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
    starting?.let { challenge ->
        StartChallengeDialog(challenge, { starting = null }) {
            change { old, at -> old.takeOn(challenge, at) }
        }
    }
    if (givingUp && ledger.goingOn != null) {
        AskDialog(
            title = stringResource(R.string.give_up_title),
            text = stringResource(R.string.give_up_text),
            confirm = stringResource(R.string.give_up),
            close = { givingUp = false },
            destructive = true,
        ) {
            change { old, at -> old.settle(at).giveUp(at) }
        }
    }
}

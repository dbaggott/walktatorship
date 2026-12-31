package app.dnbg.walktatorship

import android.animation.ValueAnimator
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.DONATION_VIRTUE
import app.dnbg.walktatorship.counting.donateStamp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.allWalks
import app.dnbg.walktatorship.counting.STAMP_MINUTES
import app.dnbg.walktatorship.counting.applyForPermit
import app.dnbg.walktatorship.counting.giveUp
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.isGoingOn
import app.dnbg.walktatorship.counting.makePledge
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.permitNumbers
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.progress
import app.dnbg.walktatorship.counting.resting
import app.dnbg.walktatorship.counting.setRest
import app.dnbg.walktatorship.counting.sacrificing
import app.dnbg.walktatorship.counting.seen
import app.dnbg.walktatorship.counting.settle
import app.dnbg.walktatorship.counting.takeOn
import app.dnbg.walktatorship.counting.toldNotYet
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** The screens that the bar at the bottom leads to. */
enum class Tab(@param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    HOME(R.string.home, R.drawable.ic_home),
    PERMITS(R.string.ranks, R.drawable.ic_pin),
    STAMPS(R.string.stamps, R.drawable.ic_stamp),
    WALKS(R.string.walks, R.drawable.ic_walk),
    SETTINGS(R.string.settings, R.drawable.ic_settings),
}

private const val LAST_TAB = "tab"

private fun tabs(context: Context) = context.getSharedPreferences("tabs", Context.MODE_PRIVATE)

/** The screen shown when the app was last used, also if it has been closed since. */
private fun lastTab(context: Context): Tab {
    val name = tabs(context).getString(LAST_TAB, null)
    return Tab.entries.find { it.name == name } ?: Tab.HOME
}

/** [notified] asks for the home screen, and [wentHome] says it has been shown. */
@Composable
fun App(
    store: LedgerStore,
    clock: () -> Instant = Instant::now,
    notified: Boolean = false,
    wentHome: () -> Unit = {},
) {
    val context = LocalContext.current
    var ledger by remember { mutableStateOf(store.load()) }
    var now by remember { mutableStateOf(clock()) }
    var tab by rememberSaveable { mutableStateOf(if (notified) Tab.HOME else lastTab(context)) }
    var applying by rememberSaveable { mutableStateOf<Int?>(null) }
    var usingStamp by rememberSaveable { mutableStateOf(false) }
    var donating by rememberSaveable { mutableStateOf(false) }
    var donated by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }
    var starting by rememberSaveable { mutableStateOf<Challenge?>(null) }
    var givingUp by rememberSaveable { mutableStateOf(false) }
    // The minutes of every hour, and for how long, that are about to be pledged.
    var pledging by rememberSaveable { mutableStateOf<Pair<Int, Duration>?>(null) }
    // The passed rank whose motto is shown.
    var honoring by rememberSaveable { mutableStateOf<Int?>(null) }
    var showingVirtue by rememberSaveable { mutableStateOf(false) }
    // The access that is about to be asked for.
    var asking by rememberSaveable { mutableStateOf<Access?>(null) }
    var verdict by remember { mutableStateOf<Verdict?>(null) }
    var torn by remember { mutableStateOf<Torn?>(null) }

    val stepStore = remember { StepStore(context) }
    var steps by remember { mutableStateOf(stepStore.load()) }

    // Read only for the reports, and kept while another screen is shown.
    var older by remember { mutableStateOf<List<Walk>?>(null) }
    // Read again once walks have been moved or deleted.
    val here = ledger.walks.map { it.id }
    LaunchedEffect(tab == Tab.WALKS, here) {
        if (tab == Tab.WALKS) older = withContext(Dispatchers.IO) { store.olderWalks().orEmpty() }
    }

    // Walks are noticed, and saved, while the app is open.
    DisposableEffect(store) {
        ledger = store.load()
        val stop = store.watch { ledger = store.load() }
        steps = stepStore.load()
        val stopSteps = stepStore.watch { steps = stepStore.load() }
        onDispose {
            stop()
            stopSteps()
        }
    }

    var noticing by remember { mutableStateOf(noticing(context)) }

    var countingScreenTime by remember { mutableStateOf(maySeeUsage(context)) }
    var blocking by remember { mutableStateOf(blockingIsOn(context)) }
    var rationed by remember { mutableStateOf(rationsSomething(context)) }
    // Off in the phone's settings, or to save battery, nothing is to move.
    var moves by remember { mutableStateOf(ValueAnimator.areAnimatorsEnabled()) }

    // Minutes run out while the app is open, and while it is in the background.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Old walks are moved, also on a phone that notices none.
            store.moveOldWalks(clock())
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
                rationed = rationsSomething(context)
                moves = ValueAnimator.areAnimatorsEnabled()
                delay(1000)
            }
        }
    }

    // Keeps where each screen is scrolled to while another one is shown.
    val screens = rememberSaveableStateHolder()
    // Kept here, so that a tap on the rank on Home can move the ranks to it.
    val ranks = rememberLazyListState()
    // And this, for a tap on the icon of a pledge on Home.
    val rations = rememberLazyListState()

    // A tap on a notification leaves whatever was open for the home screen.
    LaunchedEffect(notified) {
        if (notified) {
            // The settings keep their own pop-ups, which would be open again on the way back.
            if (tab == Tab.SETTINGS) screens.removeState(Tab.SETTINGS)
            tab = Tab.HOME
            torn = null
            applying = null
            usingStamp = false
            donating = false
            donated = false
            deleting = null
            starting = null
            givingUp = false
            pledging = null
            honoring = null
            showingVirtue = false
            asking = null
            wentHome()
        }
    }

    LaunchedEffect(tab) { tabs(context).edit().putString(LAST_TAB, tab.name).apply() }

    LaunchedEffect(verdict) {
        verdict?.let {
            it.show(moves) { sound -> play(context, sound) }
            verdict = null
        }
    }

    fun change(changed: (Ledger, Instant) -> Ledger) {
        now = clock()
        ledger = store.update { changed(it, now) }
        deleting = null
        applying = null
        usingStamp = false
        donating = false
        starting = null
        givingUp = false
        pledging = null
    }

    // Without all of these, nothing would be blocked.
    val enforced = blocking && countingScreenTime &&
        (noticing == Noticing.ON || noticing == Noticing.NOTIFICATIONS_OFF)

    fun pledge(free: Int, length: Duration) {
        // First, so that screen time from before it is paid for.
        countScreenTime(context)
        change { old, at -> old.makePledge(free, length, at) }
        // Takes back a warning that the minutes are running out.
        countScreenTime(context)
    }

    fun useStamp() {
        // First, so that the stamp doesn't pay for screen time from before it.
        countScreenTime(context)
        val place = ledger.stamps.lastIndex
        val stamp = ledger.stamps.lastOrNull() ?: return
        change { old, now -> old.useStamp(now) }
        play(context, Sound.TEAR)
        if (moves) torn = Torn(stamp, place)
    }

    fun donate() {
        val place = ledger.stamps.lastIndex
        val stamp = ledger.stamps.lastOrNull() ?: return
        change { old, _ -> old.donateStamp() }
        play(context, Sound.TEAR)
        if (moves) torn = Torn(stamp, place)
        donated = true
    }

    fun attest(permit: Int) {
        // One at a time, and only for the rank that was attested to.
        if (verdict != null || permit != ledger.permit + 1) {
            applying = null
            return
        }
        var done = ledger.progress(clock(), ZoneId.systemDefault())
        change { old, at ->
            done = old.progress(at, ZoneId.systemDefault())
            old.applyForPermit(at, ZoneId.systemDefault())
        }
        val outcome = when {
            ledger.permit == permit -> Outcome.GRANTED
            ledger.notYet -> Outcome.NOT_YET
            else -> Outcome.DENIED
        }
        verdict = done?.let { Verdict(permit, outcome, it) }
    }

    // Where the new ration stamp flies from and to.
    var application by remember { mutableStateOf(Offset.Zero) }
    var stampsTab by remember { mutableStateOf(Offset.Zero) }

    Box {
        Scaffold(
            topBar = {
                Masthead(
                    Modifier.windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    ),
                )
            },
            bottomBar = {
                Tabs(tab, lit = Tab.STAMPS.takeIf { verdict?.lit == true }, placed = { stampsTab = it }) {
                    torn = null
                    tab = it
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
                            verdict,
                            moves,
                            ask = { asking = it },
                            seen = { change { old, _ -> old.seen() } },
                            apply = { if (verdict == null) applying = it },
                            start = { starting = it },
                            openRank = {
                                // The rank held is near the top, below the badges of those passed.
                                ranks.requestScrollToItem(0)
                                tab = Tab.PERMITS
                            },
                            openPledge = {
                                rations.requestScrollToItem(COMMONWEALTH)
                                tab = Tab.STAMPS
                            },
                            application = Modifier.onGloballyPositioned {
                                application = it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f)
                            },
                        )

                        Tab.PERMITS -> AllPermits(ledger, ranks, { honoring = it }) { showingVirtue = true }
                        Tab.STAMPS -> StampsScreen(
                            ledger,
                            rations,
                            now,
                            torn,
                            tornOff = { torn = null },
                            useStamp = { usingStamp = true },
                            donate = { donating = true },
                            start = { starting = it },
                            giveUp = { givingUp = true },
                            enforced = enforced,
                            rationed = rationed,
                            pledge = { free, length -> pledging = free to length },
                        )

                        Tab.WALKS -> Walks(ledger, older, steps, now) { deleting = it }
                        Tab.SETTINGS -> Settings(
                            store,
                            ledger.balance(now),
                            pledgedUntil = ledger.pledging(now)?.until,
                            sacrificedUntil = ledger.sacrificing(now)?.until,
                            rest = RestSetting(ledger.restOn, ledger.restAfter, ledger.resting(now)?.until, enforced),
                            setRest = { on, after -> change { old, at -> old.setRest(on, after, at) } },
                        )
                    }
                }
            }
        }
        verdict?.takeIf { it.flying }?.let { FlyingStamp(it, application, stampsTab) }
    }

    asking?.let { Disclosure(it, close = { asking = null }) }
    applying?.let { permit ->
        Affidavit(permit, withdraw = { applying = null }) { attest(permit) }
    }
    if (usingStamp && ledger.stamps.isNotEmpty()) {
        AskDialog(
            title = stringResource(R.string.use_stamp_title),
            text = stringResource(R.string.use_stamp_text, STAMP_MINUTES, lasting(ledger.permitNumbers.lasts)),
            confirm = stringResource(R.string.use_stamp),
            close = { usingStamp = false },
            act = ::useStamp,
        )
    }
    if (donating && ledger.stamps.isNotEmpty()) {
        AskDialog(
            title = stringResource(R.string.donate_title),
            text = stringResource(R.string.donate_text, DONATION_VIRTUE),
            confirm = stringResource(R.string.donate),
            close = { donating = false },
            destructive = true,
            act = ::donate,
        )
    }
    if (donated) DonationReceipt { donated = false }
    // After the stamp, and until it is closed, also if the app is left meanwhile.
    if (ledger.tellNotYet && verdict == null) NotYetDialog { change { old, _ -> old.toldNotYet() } }
    honoring?.let { PastRankDialog(it) { honoring = null } }
    if (showingVirtue) {
        VirtueDialog(rank(ledger.permit), ledger.virtue, moves) { showingVirtue = false }
    }
    deleting?.let { id -> ledger.allWalks(older.orEmpty()).find { it.id == id } }?.let { walk ->
        DeleteWalkDialog(walk, walk.left(now), walk.isGoingOn(now), { deleting = null }) {
            store.deleteWalk(walk.id)?.let { left ->
                ledger = left
                // A moved walk isn't in the ledger, so nothing else says that it is gone.
                older = older?.filterNot { it.id == walk.id }
            }
            deleting = null
        }
    }
    starting?.let { challenge ->
        StartChallengeDialog(challenge, { starting = null }) {
            change { old, at -> old.takeOn(challenge, at) }
        }
    }
    pledging?.takeIf { enforced && rationed }?.let { (free, length) ->
        PledgeDialog(ledger, free, length, now, { pledging = null }) { pledge(free, length) }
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

/** The bar at the bottom. [lit] stands out for a moment, for what has just arrived there. */
@Composable
private fun Tabs(chosen: Tab, lit: Tab?, placed: (Offset) -> Unit, choose: (Tab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surfaceContainer) {
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            DoubleRule()
            Row(Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 4.dp, vertical = 4.dp)) {
                Tab.entries.forEach { tab ->
                    val (paper, ink) = when {
                        tab == lit -> colors.tertiaryContainer to colors.onTertiaryContainer
                        tab == chosen -> colors.primary to colors.onPrimary
                        else -> Color.Transparent to colors.onSurfaceVariant
                    }
                    Column(
                        Modifier.weight(1f)
                            .testTag("tab ${tab.name}")
                            .onGloballyPositioned {
                                if (tab == Tab.STAMPS) {
                                    placed(it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f))
                                }
                            }
                            .background(paper)
                            .selectable(tab == chosen, role = Role.Tab) { choose(tab) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(painterResource(tab.icon), null, Modifier.size(24.dp), tint = ink)
                        Text(
                            stringResource(tab.title),
                            color = ink,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

/** The new ration stamp on its way from the application to the Stamps tab, in an arc. */
@Composable
private fun FlyingStamp(verdict: Verdict, from: Offset, to: Offset) {
    Icon(
        painterResource(R.drawable.ic_stamp),
        null,
        Modifier
            .offset {
                val along = verdict.flight.value
                val half = 32.dp.toPx()
                val arc = sin(along * PI).toFloat() * 80.dp.toPx()
                val at = from + (to - from) * along
                IntOffset((at.x - half - arc / 2).roundToInt(), (at.y - half - arc).roundToInt())
            }
            .size(64.dp)
            .testTag("flying"),
        tint = MaterialTheme.colorScheme.primary,
    )
}

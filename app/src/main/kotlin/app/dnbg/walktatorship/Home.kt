package app.dnbg.walktatorship

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.shut
import app.dnbg.walktatorship.counting.walking
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

/** The pin on Home, how far its laurel reaches into the margin, and the room beside it. */
private val HOME_PIN = 64.dp
private val BLEED = 8.dp
private val BESIDE_PIN = 9.dp

/** The room between the name of the rank and the icon of a pledge. */
private val BEFORE_RING = 2.dp

/** The room before the arrow after the rank, and before the words after the minutes. */
private val BEFORE_ARROW = 4.dp
private val BEFORE_UNIT = 8.dp

/** Where the minutes would have to be smaller than this beside their words, those go below. */
private val SMALLEST_BESIDE = 32.dp

/** The minutes there are, when they run out, today's walking, and the application for the next rank. */
@Composable
fun Home(
    ledger: Ledger,
    now: Instant,
    noticing: Noticing,
    countingScreenTime: Boolean,
    blocking: Boolean,
    verdict: Verdict?,
    moves: Boolean,
    ask: (Access) -> Unit,
    seen: () -> Unit,
    apply: (Int) -> Unit,
    start: (Challenge) -> Unit,
    openRank: () -> Unit,
    openPledge: () -> Unit,
    application: Modifier = Modifier,
) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("home"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        val card = Modifier.padding(bottom = 16.dp)
        if (noticing != Noticing.ON) {
            item { Box(card) { NoticingCard(noticing) } }
        }
        if (!countingScreenTime) {
            item { Box(card) { NotCountingCard { ask(Access.USAGE) } } }
        }
        // Last, as without the others it would block nothing.
        val othersDone = noticing == Noticing.ON || noticing == Noticing.NOTIFICATIONS_OFF
        if (othersDone && countingScreenTime && !blocking) {
            item { Box(card) { NotBlockingCard { ask(Access.BLOCKING) } } }
        }
        item {
            // Walks run out on whole minutes, so this is exact, and draws the timeline once a minute, not every second.
            val minute = now.truncatedTo(ChronoUnit.MINUTES)
            val zone = ZoneId.systemDefault()
            val today = now.atZone(zone).toLocalDate()
            // One form for both, so that all of it is in sight without scrolling.
            Form(card, spacing = 2.dp) {
                val balance = ledger.balance(now)
                // With no minutes, that is what blocks apps, and Home says so with its 0.
                val shut = ledger.shut(now)?.takeIf { balance > 0 }
                Stamped(ledger, shut, now) { faded, stamp ->
                    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
                        // The stamp says more than the icon, so the two are never both there.
                        val icon: (@Composable () -> Unit)? = if (shut == null && ledger.pledging(now) != null) {
                            { PledgeButton(ledger, now, openPledge) }
                        } else {
                            null
                        }
                        Standing(rank(ledger.permit), ledger.virtue.step, openRank, icon) { Balance(balance, faded) }
                        Box {
                            Box(faded) { WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) }) }
                            // Over the faded timeline, below the minutes, so that those stay readable.
                            Box(Modifier.align(Alignment.TopEnd)) { stamp() }
                        }
                    }
                }
                sacrificeStands(ledger, now)?.let {
                    Text(it, Modifier.testTag("sacrificed"), style = MaterialTheme.typography.bodyMedium)
                }
                DoubleRule(Modifier.padding(vertical = 6.dp))
                TodaysWalking(remember(ledger, today, zone) { ledger.walking(now, zone) })
            }
        }
        ledger.attempts.lastOrNull()?.takeIf { it.result != null && !it.seen }?.let { attempt ->
            item { Box(card) { OutcomeCard(attempt, seen) } }
        }
        item { NextUp(ledger, now, verdict, moves, apply, start, application) }
    }
}

/**
 * The pin of the rank held in its laurel, and beside it the rank's name over the
 * [minutes]. Where text is so large that a word of the name wouldn't fit beside
 * the pin, both go below it.
 *
 * The [corner] is laid over the top right, so that it takes no room of its own.
 * The name keeps clear of it by being smaller where it has to, on no more lines
 * than without, so that nothing moves when it comes or goes.
 *
 * A tap on the pin or the rank leads to the ranks. The name is a button, which
 * takes touches on more than its height, as Compose gives anything that can be
 * tapped at least 48 dp of them. A screen reader has that one button, and is told
 * of the laurel apart from it.
 */
@Composable
private fun Standing(
    rank: Rank,
    laurel: Int,
    open: () -> Unit,
    corner: (@Composable () -> Unit)?,
    minutes: @Composable () -> Unit,
) {
    val opens by rememberUpdatedState(open)
    val title = stringResource(rank.title)
    val name = MaterialTheme.typography.titleMedium
    val arrow = name.copy(fontSize = 20.sp)
    val measurer = rememberTextMeasurer()

    @Composable
    fun Pinned() =
        LaurelPin(rank, laurel, HOME_PIN, Modifier.bleed(BLEED).pointerInput(Unit) { detectTapGestures { opens() } })

    @Composable
    fun Words(modifier: Modifier, style: TextStyle, clear: Dp, widestLine: Dp, high: Dp) = Column(modifier, Arrangement.spacedBy(2.dp)) {
        Row(
            Modifier.padding(end = clear).testTag("rank")
                .clickable(onClickLabel = stringResource(R.string.open_ranks), role = Role.Button, onClick = open),
            horizontalArrangement = Arrangement.spacedBy(BEFORE_ARROW),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Leaves the arrow its room, also where large text has the name on two lines.
            Text(title, Modifier.weight(1f, fill = false).widthIn(max = widestLine).height(high), style = style)
            // Only for the eye, as a screen reader is told that this is a button. As high as the name's line.
            Text(
                "›",
                Modifier.clearAndSetSemantics {},
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = arrow,
            )
        }
        minutes()
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val beside = constraints.maxWidth - with(LocalDensity.current) {
            (laurelWidth(HOME_PIN) - BLEED + BESIDE_PIN + BEFORE_ARROW).roundToPx()
        }
        fun widest(style: TextStyle) =
            title.split(' ').maxOf { measurer.measure(it, style, softWrap = false).size.width }
        val pointer = measurer.measure("›", arrow).size.width
        // Decided without the corner, so that the pin stays where it is when that comes.
        if (widest(name) + pointer <= beside) {
            fun lines(style: TextStyle, room: Int) =
                measurer.measure(title, style, constraints = Constraints(maxWidth = room - pointer))
            val clear = if (corner == null) 0.dp else RING + BEFORE_RING
            val room = beside - with(LocalDensity.current) { clear.roundToPx() }
            val natural = lines(name, beside)
            val most = natural.lineCount
            // Kept as high as at full size, as large text also has a smaller line lower.
            val high = with(LocalDensity.current) { natural.size.height.toDp() }
            val fitted = generateSequence(name) { it.copy(fontSize = it.fontSize * 0.97f) }
                .first { widest(it) + pointer <= room && lines(it, room).lineCount <= most }
            // As wide as its longest line, so that the arrow stays by a name on two.
            val lines = lines(fitted, room)
            val longest = if (lines.lineCount == 1) {
                Dp.Infinity
            } else {
                val across = (0 until lines.lineCount).maxOf { ceil(lines.getLineRight(it)).toInt() }
                with(LocalDensity.current) { across.toDp() }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(BESIDE_PIN),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Pinned()
                Words(Modifier.weight(1f), fitted, clear, longest, high)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pinned()
                // Below the pin, the name is far enough down to be clear of the corner.
                Words(Modifier.fillMaxWidth(), name, 0.dp, Dp.Infinity, Dp.Unspecified)
            }
        }
        corner?.let { Box(Modifier.align(Alignment.TopEnd)) { it() } }
    }
}

/** Moves this [by] so much into the margin at its left, which leaves what is beside it more room. */
fun Modifier.bleed(by: Dp) = layout { measurable, constraints ->
    val placed = measurable.measure(constraints)
    layout(placed.width - by.roundToPx(), placed.height) { placed.place(-by.roundToPx(), 0) }
}

/**
 * The minutes, and to their right that they are minutes remaining, in two lines
 * as wide as each other. Where large text would leave the number too small beside
 * those, they go below it.
 */
@Composable
private fun Balance(balance: Int, modifier: Modifier) {
    val number = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp, lineHeight = 64.sp)
    val unit = MaterialTheme.typography.titleMedium.copy(lineHeight = 1.15.em)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    fun widthOf(words: String, style: TextStyle) = measurer.measure(words, style, softWrap = false).size.width
    // By "minutes" also for 1 minute, so that "remaining" doesn't change its size.
    val across = widthOf(pluralStringResource(R.plurals.minutes_unit, 2), unit)
    val remaining = stringResource(R.string.remaining)
    val smaller = with(density) { (unit.fontSize.toPx() * across / widthOf(remaining, unit)).toSp() }
    val said = pluralStringResource(R.plurals.minutes_remaining, balance, balance)

    @Composable
    fun Number(modifier: Modifier) = Text(
        "$balance",
        modifier.testTag("balance").semantics { contentDescription = said }.closeUp(),
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        softWrap = false,
        style = number,
        // However many minutes there are, they are all there to read.
        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = number.fontSize),
    )

    // Said with the number, so only for the eye.
    @Composable
    fun Words(modifier: Modifier) = Column(modifier.testTag("unit").clearAndSetSemantics {}) {
        Text(pluralStringResource(R.plurals.minutes_unit, balance), softWrap = false, style = unit)
        Text(remaining, softWrap = false, style = unit.copy(fontSize = smaller))
    }

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val left = constraints.maxWidth - across - with(density) { BEFORE_UNIT.roundToPx() }
        val fitting = with(density) { number.fontSize.toPx() } *
            minOf(1f, left.toFloat() / widthOf("$balance", number))
        if (fitting >= with(density) { maxOf(SMALLEST_BESIDE.toPx(), unit.fontSize.toPx()) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(BEFORE_UNIT)) {
                Number(Modifier.weight(1f, fill = false).alignByBaseline())
                // The lower line stands on the same line as the number.
                Words(Modifier.alignBy(LastBaseline))
            }
        } else {
            Column {
                Number(Modifier)
                Words(Modifier)
            }
        }
    }
}

/** Takes away some of the room a stencil leaves above and below its figures. */
private fun Modifier.closeUp() = layout { measurable, constraints ->
    val text = measurable.measure(constraints)
    val cut = text.height / 8
    layout(text.width, text.height - 2 * cut) { text.place(0, -cut) }
}

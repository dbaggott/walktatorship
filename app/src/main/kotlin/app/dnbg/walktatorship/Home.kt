package app.dnbg.walktatorship

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.shut
import app.dnbg.walktatorship.counting.walking
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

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
    seen: () -> Unit,
    apply: (Int) -> Unit,
    start: (Challenge) -> Unit,
    openRank: () -> Unit,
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
            item { Box(card) { NotCountingCard() } }
        }
        // Last, as at zero it blocks the settings that the others lead to.
        val othersDone = noticing == Noticing.ON || noticing == Noticing.NOTIFICATIONS_OFF
        if (othersDone && countingScreenTime && !blocking) {
            item { Box(card) { NotBlockingCard() } }
        }
        item {
            // Walks run out on whole minutes, so this is exact, and draws the timeline once a minute, not every second.
            val minute = now.truncatedTo(ChronoUnit.MINUTES)
            val zone = ZoneId.systemDefault()
            val today = now.atZone(zone).toLocalDate()
            // One form for both, so that all of it is in sight without scrolling.
            Form(card, spacing = 2.dp) {
                Allowance(rank(ledger.permit), ledger.virtue.step, openRank)
                val balance = ledger.balance(now)
                // With no minutes, that is what blocks apps, and Home says so with its 0.
                val shut = ledger.shut(now)?.takeIf { balance > 0 }
                Stamped(ledger, shut, now) { faded ->
                    Balance(balance, faded) { WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) }) }
                }
                pledgeStands(ledger, now)?.let {
                    Text(it, Modifier.testTag("pledged"), style = MaterialTheme.typography.bodyMedium)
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
 * The name of the form and of the rank held, and beside both the rank's pin in
 * its laurel. A tap on the pin or the rank leads to the ranks. The name is a
 * button, which takes touches on more than its height, as Compose gives anything
 * that can be tapped at least 48 dp of them. A screen reader has that one button,
 * and is told of the laurel apart from it.
 */
@Composable
private fun Allowance(rank: Rank, laurel: Int, open: () -> Unit) {
    val opens by rememberUpdatedState(open)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        LaurelPin(rank, laurel, 40.dp, Modifier.bleed(6.dp).pointerInput(Unit) { detectTapGestures { opens() } })
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.allowance), style = MaterialTheme.typography.titleLarge)
            Row(
                Modifier.testTag("rank")
                    .clickable(onClickLabel = stringResource(R.string.open_ranks), role = Role.Button, onClick = open),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val name = MaterialTheme.typography.titleMedium
                // Leaves the arrow its room, also where large text has the name on two lines.
                Text(stringResource(rank.title), Modifier.weight(1f, fill = false), style = name)
                // Only for the eye, as a screen reader is told that this is a button. As high as the name's line.
                Text(
                    "›",
                    Modifier.clearAndSetSemantics {},
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = name.copy(fontSize = 20.sp),
                )
            }
        }
    }
}

/** Moves this [by] so much into the margin at its left, which leaves the name of the form its line. */
private fun Modifier.bleed(by: Dp) = layout { measurable, constraints ->
    val placed = measurable.measure(constraints)
    layout(placed.width - by.roundToPx(), placed.height) { placed.place(-by.roundToPx(), 0) }
}

/** The minutes, and beside them, on half of the form, when they run out. */
@Composable
private fun Balance(balance: Int, modifier: Modifier, chart: @Composable () -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            val large = MaterialTheme.typography.displayLarge
            Text(
                "$balance",
                Modifier.testTag("balance").closeUp(),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                style = large,
                // Thousands of minutes are still to fit beside the chart.
                autoSize = TextAutoSize.StepBased(minFontSize = 32.sp, maxFontSize = large.fontSize),
            )
            Text(
                pluralStringResource(R.plurals.minutes_unit, balance),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Box(Modifier.weight(1f)) { chart() }
    }
}

/** Takes away some of the room a stencil leaves above and below its figures. */
private fun Modifier.closeUp() = layout { measurable, constraints ->
    val text = measurable.measure(constraints)
    val cut = text.height / 8
    layout(text.width, text.height - 2 * cut) { text.place(0, -cut) }
}

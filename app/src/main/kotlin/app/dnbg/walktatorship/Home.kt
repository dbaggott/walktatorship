package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.sacrificing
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
            Form(card, spacing = 14.dp) {
                Text(stringResource(R.string.allowance), style = MaterialTheme.typography.titleLarge)
                Balance(ledger.balance(now), rank(ledger.permit))
                ledger.sacrificing(now)?.let {
                    Text(
                        sacrificeStands(ledger, it.until, now),
                        Modifier.testTag("sacrificed"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                DoubleRule()
                WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) })
            }
        }
        ledger.attempts.lastOrNull()?.takeIf { it.result != null && !it.seen }?.let { attempt ->
            item { Box(card) { OutcomeCard(attempt, seen) } }
        }
        item {
            val zone = ZoneId.systemDefault()
            val today = now.atZone(zone).toLocalDate()
            WalkingCard(remember(ledger, today, zone) { ledger.walking(now, zone) }, card)
        }
        item { NextUp(ledger, now, verdict, moves, apply, start, application) }
    }
}

/** The minutes, beside the pin of the rank held, where a passport has its photo. */
@Composable
private fun Balance(balance: Int, rank: Rank) {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Pin(rank, Modifier.size(80.dp))
        Column {
            Text(stringResource(rank.title), Modifier.testTag("rank"), style = MaterialTheme.typography.titleMedium)
            val large = MaterialTheme.typography.displayLarge
            Text(
                "$balance",
                Modifier.testTag("balance").closeUp(),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                style = large,
                // Thousands of minutes are still to fit beside the pin.
                autoSize = TextAutoSize.StepBased(minFontSize = 32.sp, maxFontSize = large.fontSize),
            )
            Text(
                pluralStringResource(R.plurals.minutes_unit, balance),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

/** Takes away some of the room a stencil leaves above and below its figures. */
private fun Modifier.closeUp() = layout { measurable, constraints ->
    val text = measurable.measure(constraints)
    val cut = text.height / 8
    layout(text.width, text.height - 2 * cut) { text.place(0, -cut) }
}

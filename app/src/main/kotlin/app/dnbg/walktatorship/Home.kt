package app.dnbg.walktatorship

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import java.time.Instant
import java.time.temporal.ChronoUnit

/** The minutes there are, when they run out, and the application for the next permit. */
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
                Balance(ledger.balance(now))
                DoubleRule()
                WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) })
            }
        }
        ledger.attempts.lastOrNull()?.takeIf { it.result != null && !it.seen }?.let { attempt ->
            item { Box(card) { OutcomeCard(attempt, seen) } }
        }
        item { NextUp(ledger, now, verdict, moves, apply, start, application) }
    }
}

/** The minutes, beside the footprints where a passport has its photo. */
@Composable
private fun Balance(balance: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        val colors = MaterialTheme.colorScheme
        Box(Modifier.size(76.dp, 96.dp).border(1.dp, colors.outline), Alignment.Center) {
            Icon(painterResource(R.drawable.ic_walk), null, Modifier.size(56.dp), tint = colors.primary)
        }
        Column {
            val digits = "$balance"
            val large = MaterialTheme.typography.displayLarge
            Text(
                digits,
                Modifier.testTag("balance"),
                color = colors.primary,
                maxLines = 1,
                softWrap = false,
                // Thousands of minutes are still to fit beside the photo.
                style = if (digits.length > 4) large.copy(fontSize = 48.sp) else large,
            )
            Text(
                pluralStringResource(R.plurals.minutes_of_screen_time, balance),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

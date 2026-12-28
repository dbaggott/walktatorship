package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import java.time.Instant
import java.time.temporal.ChronoUnit

/** The minutes there are, when they run out, and what to aim for next. */
@Composable
fun Home(
    ledger: Ledger,
    now: Instant,
    noticing: Noticing,
    countingScreenTime: Boolean,
    blocking: Boolean,
    useCoupon: () -> Unit,
    seen: () -> Unit,
    moveUp: () -> Unit,
    start: (Challenge) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("home"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        val card = Modifier.padding(bottom = 16.dp)
        item {
            // As high without coupons, so that the rest stays where it is.
            Box(Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 48.dp), Alignment.CenterEnd) {
                if (ledger.coupons > 0) CouponButton(ledger.coupons, useCoupon)
            }
        }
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
        item { Balance(ledger.balance(now)) }
        item {
            // Walks run out on whole minutes, so this is exact, and draws the timeline once a minute, not every second.
            val minute = now.truncatedTo(ChronoUnit.MINUTES)
            Card(card, colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer)) {
                Box(Modifier.padding(16.dp)) {
                    WalkTimeline(remember(ledger, minute) { timeline(ledger, minute) })
                }
            }
        }
        ledger.attempts.lastOrNull()?.takeIf { it.result != null && !it.seen }?.let { attempt ->
            item { Box(card) { OutcomeCard(attempt, seen) } }
        }
        item { NextUp(ledger, now, moveUp, start) }
    }
}

@Composable
private fun CouponButton(coupons: Int, use: () -> Unit) {
    FilledTonalButton(use, Modifier.testTag("coupons")) {
        Icon(painterResource(R.drawable.ic_ticket), null, Modifier.padding(end = 8.dp).size(18.dp))
        Text(pluralStringResource(R.plurals.coupons, coupons, coupons))
    }
}

@Composable
private fun Balance(balance: Int) {
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
    }
}

package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.DONATION_VIRTUE
import app.dnbg.walktatorship.counting.LAUREL_STEPS
import app.dnbg.walktatorship.counting.PLEDGE_HOURS_A_VIRTUE
import app.dnbg.walktatorship.counting.PLEDGE_VIRTUE_A_WEEK
import app.dnbg.walktatorship.counting.VIRTUE_A_STEP
import app.dnbg.walktatorship.counting.Virtue
import java.time.Instant
import java.time.ZoneId

// What is said of virtue: among the ranks, and on the receipt for a donation.

/** How much virtue there is, what earned it and what earns more, on the form of the rank held. */
@Composable
fun VirtueRecord(virtue: Virtue, now: Instant) {
    Column(Modifier.fillMaxWidth().testTag("virtue"), Arrangement.spacedBy(4.dp)) {
        DoubleRule(Modifier.padding(vertical = 6.dp))
        Text(
            stringResource(R.string.virtue_total, virtue.total),
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleLarge,
        )
        Earned(stringResource(R.string.virtue_from_rations, virtue.donated), virtue.fromRations)
        Earned(stringResource(R.string.virtue_from_days, virtue.daysMet), virtue.daysMet)
        Earned(stringResource(R.string.virtue_from_pledges), virtue.fromPledges)
        Quiet(
            if (virtue.step < LAUREL_STEPS) {
                stringResource(R.string.virtue_next, (virtue.step + 1) * VIRTUE_A_STEP)
            } else {
                stringResource(R.string.virtue_full)
            },
        )
        val body = MaterialTheme.typography.bodyMedium
        Text(stringResource(R.string.virtue_earns), Modifier.padding(top = 6.dp), style = body)
        Text(stringResource(R.string.virtue_earn_donation, DONATION_VIRTUE), style = body)
        Text(stringResource(R.string.virtue_earn_day), style = body)
        Text(
            stringResource(R.string.virtue_earn_pledge, PLEDGE_HOURS_A_VIRTUE, PLEDGE_VIRTUE_A_WEEK),
            style = body,
        )
        val today = now.atZone(ZoneId.systemDefault()).toLocalDate()
        if (virtue.fromPledgesInWeek(today) >= PLEDGE_VIRTUE_A_WEEK) {
            Text(
                stringResource(R.string.virtue_week_full, PLEDGE_VIRTUE_A_WEEK),
                color = MaterialTheme.colorScheme.primary,
                style = body.typed(),
            )
        }
    }
}

/** One thing that virtue came from, and how much. */
@Composable
private fun Earned(from: String, amount: Int) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, Arrangement.spacedBy(12.dp)) {
        Text(from, Modifier.weight(1f).alignByBaseline(), style = MaterialTheme.typography.bodyMedium)
        Text(
            "$amount",
            Modifier.alignByBaseline(),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyLarge.typed(),
        )
    }
}

/** What is handed out for a donated ration. */
@Composable
fun DonationReceipt(close: () -> Unit) {
    PaperDialog(
        stringResource(R.string.receipt_title),
        close,
        buttons = { ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood"), act = close) },
    ) {
        Text(stringResource(R.string.receipt_text))
        Text(
            stringResource(R.string.receipt_virtue, DONATION_VIRTUE),
            style = MaterialTheme.typography.bodyMedium.typed(),
        )
        RubberStamp(
            stringResource(R.string.received),
            MaterialTheme.colorScheme.primary,
            Modifier.align(Alignment.End).padding(8.dp),
        )
    }
}

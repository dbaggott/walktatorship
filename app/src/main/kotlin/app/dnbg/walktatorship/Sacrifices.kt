package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.SACRIFICES
import app.dnbg.walktatorship.counting.sacrificeEnd
import app.dnbg.walktatorship.counting.sacrificing
import java.time.Duration
import java.time.Instant

// Giving up screen time, at the bottom of the Rations screen.

/** "30 minutes", "1 hour" or "2 days". */
@Composable
private fun length(length: Duration): String {
    val (unit, count) = when {
        length.toDays() > 0 -> R.plurals.days to length.toDays()
        length.toHours() > 0 -> R.plurals.hours to length.toHours()
        else -> R.plurals.lasting_minutes to length.toMinutes()
    }
    return pluralStringResource(unit, count.toInt(), count.toInt())
}

/** What is said of a sacrifice that is going on: until when, and what waits for its end. */
@Composable
fun sacrificeStands(ledger: Ledger, until: Instant, now: Instant): String {
    val kept = ledger.kept(now)
    val lasts = stringResource(R.string.sacrifice_until, dayAndTime(LocalContext.current, until, now))
    return if (kept == 0) lasts else "$lasts ${pluralStringResource(R.plurals.kept_for_you, kept, kept)}"
}

/**
 * How long to give up, and the button to do it, or how the sacrifice that is
 * going on stands. None is taken unless blocking would [enforce][enforced] it.
 */
@Composable
fun SacrificeCard(ledger: Ledger, now: Instant, enforced: Boolean, sacrifice: (Duration) -> Unit) {
    val going = ledger.sacrificing(now)
    var chosen by rememberSaveable { mutableIntStateOf(SACRIFICES.indexOf(Duration.ofHours(1))) }
    Form(Modifier.testTag("sacrifice"), spacing = 12.dp) {
        if (going != null) {
            Text(stringResource(R.string.sacrifice_noted), style = MaterialTheme.typography.titleMedium)
            Text(sacrificeStands(ledger, going.until, now), style = MaterialTheme.typography.bodyMedium)
            return@Form
        }
        Text(stringResource(R.string.sacrifice_asks), style = MaterialTheme.typography.bodyMedium)
        if (!enforced) {
            Quiet(stringResource(R.string.sacrifice_unenforced))
            return@Form
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            Step("−", stringResource(R.string.less), "less", chosen > 0) { chosen-- }
            Text(
                length(SACRIFICES[chosen]),
                Modifier.weight(1f).testTag("length"),
                style = MaterialTheme.typography.titleLarge.typed(),
                textAlign = TextAlign.Center,
            )
            Step("+", stringResource(R.string.more), "more", chosen < SACRIFICES.lastIndex) { chosen++ }
        }
        MainButton(stringResource(R.string.sacrifice), Modifier.fillMaxWidth().testTag("give")) {
            sacrifice(SACRIFICES[chosen])
        }
    }
}

@Composable
private fun Step(sign: String, label: String, tag: String, enabled: Boolean, act: () -> Unit) {
    MainButton(sign, Modifier.size(52.dp).testTag(tag).semantics { contentDescription = label }, enabled, act)
}

/** Asks before screen time is given up, which can't be taken back. */
@Composable
fun SacrificeDialog(length: Duration, now: Instant, close: () -> Unit, sacrifice: () -> Unit) {
    val context = LocalContext.current
    AskDialog(
        title = stringResource(R.string.sacrifice_title, length(length)),
        text = stringResource(R.string.sacrifice_text, dayAndTime(context, sacrificeEnd(now, length), now)),
        confirm = stringResource(R.string.sacrifice),
        close = close,
        destructive = true,
        act = sacrifice,
    )
}

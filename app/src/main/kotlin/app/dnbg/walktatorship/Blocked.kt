package app.dnbg.walktatorship

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Block
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Reason
import app.dnbg.walktatorship.counting.Shut
import java.time.Instant

// How it is said that apps are blocked while there are minutes, which is the
// same whatever the reason.

/** What blocking for these reasons is headed. */
@Composable
fun blockedTitle(shut: Shut): String = stringResource(
    when (shut.blocks.map { it.reason }.distinct().singleOrNull()) {
        Reason.WARNING -> R.string.rest_coming
        Reason.REST -> R.string.compulsory_rest
        Reason.PLEDGE -> R.string.pledge_noted
        Reason.HOUR -> R.string.pledge_hour_used
        Reason.SACRIFICE -> R.string.sacrifice_noted
        null -> R.string.apps_blocked
    },
)

private fun said(context: Context, ledger: Ledger, block: Block, now: Instant): String {
    val until = endTime(context, block.until, now)
    val after = ledger.rest?.after ?: ledger.restAfter
    return when (block.reason) {
        Reason.WARNING -> context.getString(R.string.reason_warning, after)
        Reason.REST -> if (block.from > now) {
            context.getString(R.string.reason_rest_later, after, endTime(context, block.from, now), until)
        } else {
            context.getString(R.string.reason_rest, after, until)
        }
        Reason.PLEDGE -> context.getString(R.string.reason_pledge, until)
        Reason.HOUR -> context.getString(R.string.reason_hour, until)
        Reason.SACRIFICE -> context.getString(R.string.reason_sacrifice, until)
    }
}

/** A line for each reason apps are blocked. */
@Composable
fun Reasons(ledger: Ledger, shut: Shut, now: Instant, textAlign: TextAlign? = null) {
    val context = LocalContext.current
    shut.blocks.forEach { Text(said(context, ledger, it, now), Modifier.fillMaxWidth(), textAlign = textAlign) }
}

/**
 * [content], of which with apps [shut] what takes the modifier is faded, under
 * the rubber stamp that says so, wherever [content] puts it. Below it is when
 * apps open, and a tap says why, except on what in [content] takes taps itself.
 */
@Composable
fun Stamped(
    ledger: Ledger,
    shut: Shut?,
    now: Instant,
    content: @Composable (faded: Modifier, stamp: @Composable () -> Unit) -> Unit,
) {
    var asked by rememberSaveable { mutableStateOf(false) }
    // So that it doesn't come up by itself the next time apps are blocked.
    LaunchedEffect(shut == null) { if (shut == null) asked = false }
    if (shut == null) return content(Modifier) {}
    val red = MaterialTheme.colorScheme.error
    val until = stringResource(R.string.blocked_until, endTime(LocalContext.current, shut.opens, now))
    val said = "${stringResource(R.string.blocked)} $until"
    val why = stringResource(R.string.why_blocked)
    Box(Modifier.fillMaxWidth()) {
        // Under all of it, so that the pin and the rank still take their own taps,
        // and a screen reader still finds the minutes.
        Box(
            Modifier.matchParentSize().testTag("blocked").semantics { contentDescription = said }
                .clickable(onClickLabel = why, role = Role.Button) { asked = true },
        )
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            content(Modifier.alpha(0.4f)) {
                RubberStamp(
                    stringResource(R.string.blocked),
                    red,
                    Modifier.padding(end = 2.dp).clearAndSetSemantics {},
                    large = true,
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            // Below the timeline's days, so that the two don't run into each other.
            Text(
                "$until ›",
                Modifier.padding(top = 4.dp).clearAndSetSemantics {},
                color = red,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
    if (asked) {
        PaperDialog(
            blockedTitle(shut),
            close = { asked = false },
            buttons = {
                ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood")) { asked = false }
            },
        ) {
            Reasons(ledger, shut, now)
            val opens = openingTime(LocalContext.current, shut.opens, now)
            Text(stringResource(R.string.apps_open_again, opens), Modifier.testTag("opens"))
            Text(stringResource(R.string.still_work))
        }
    }
}

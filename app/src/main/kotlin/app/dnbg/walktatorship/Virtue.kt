package app.dnbg.walktatorship

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.DONATION_VIRTUE
import app.dnbg.walktatorship.counting.LAUREL_STEPS
import app.dnbg.walktatorship.counting.Virtue
import kotlinx.coroutines.delay

// What is shown of virtue: when asked among the ranks, and on the receipt for a donation.

/** The pin in the box, which is shown large. */
internal val BOX_PIN = 144.dp

/** How long the laurel is shown complete before it rewinds. */
private const val COMPLETE_MILLIS = 1000L

/** How long a rewind of one step takes, and of all of them. */
private const val SHORTEST_REWIND_MILLIS = 1000
private const val LONGEST_REWIND_MILLIS = 2000

/** How long a glimmer takes to come or to go, and how much it shows of what is to come. */
private const val GLIMMER_MILLIS = 450
private const val GLIMMER = 0.65f

/** How much virtue there is, the laurel of the [rank] held, and what earned it. */
@Composable
fun VirtueDialog(rank: Rank, virtue: Virtue, moves: Boolean, close: () -> Unit) {
    PaperDialog(
        stringResource(R.string.virtue_total, virtue.total),
        close,
        buttons = { ConfirmButton(stringResource(R.string.ok), Modifier.testTag("understood"), act = close) },
    ) {
        RewindingLaurel(rank, virtue.step, moves, Modifier.align(Alignment.CenterHorizontally))
        VirtueRecord(virtue)
    }
}

/**
 * The laurel at [step], which it comes to from being complete: it rewinds, and
 * then what the next step brings glimmers twice, so that it ends on what is to
 * come. A tap plays it again. Unless it [moves], it shows [step] at once.
 */
@Composable
fun RewindingLaurel(rank: Rank, step: Int, moves: Boolean, modifier: Modifier = Modifier) {
    val plays = moves && step < LAUREL_STEPS
    var replays by remember { mutableIntStateOf(0) }
    // How many steps show, and how much of the one after [step].
    val level = remember(step, plays) { Animatable((if (plays) LAUREL_STEPS else step).toFloat()) }
    val glimmer = remember(step, plays) { Animatable(0f) }
    LaunchedEffect(level, replays) {
        if (!plays) return@LaunchedEffect
        glimmer.snapTo(0f)
        level.snapTo(LAUREL_STEPS.toFloat())
        delay(COMPLETE_MILLIS)
        val further = (LONGEST_REWIND_MILLIS - SHORTEST_REWIND_MILLIS) * (LAUREL_STEPS - step - 1) / (LAUREL_STEPS - 1)
        level.animateTo(step.toFloat(), tween(SHORTEST_REWIND_MILLIS + further, easing = FastOutSlowInEasing))
        repeat(2) {
            glimmer.animateTo(GLIMMER, tween(GLIMMER_MILLIS, easing = FastOutSlowInEasing))
            glimmer.animateTo(0f, tween(GLIMMER_MILLIS, easing = FastOutSlowInEasing))
        }
    }
    LaurelPin(rank, step, BOX_PIN, modifier.pointerInput(Unit) { detectTapGestures { replays++ } }) {
        maxOf((level.value - it).coerceIn(0f, 1f), if (it == step) glimmer.value else 0f)
    }
}

/** What the virtue came from. */
@Composable
private fun VirtueRecord(virtue: Virtue) {
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
        Earned(stringResource(R.string.virtue_from_rations, virtue.donated), virtue.fromRations)
        Earned(stringResource(R.string.virtue_from_days, virtue.daysMet), virtue.daysMet)
        Earned(stringResource(R.string.virtue_from_pledges), virtue.fromPledges)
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

package app.dnbg.walktatorship

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.PERMITS
import app.dnbg.walktatorship.counting.Permit
import app.dnbg.walktatorship.counting.Requirements
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.progress
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

// The application for the next rank, the affidavit that goes with it, and the
// screen with all the ranks. In the code a rank is a permit, and a ration is a
// stamp, as they were first called and are still saved.

/** What a minute earns: "4", or "1.5". */
fun rate(halves: Int): String = if (halves % 2 == 0) "${halves / 2}" else "${halves / 2}.5"

/** How long minutes last: "5 days", or "12 hours". */
@Composable
fun lasting(time: Duration): String {
    val hours = time.toHours().toInt()
    return if (hours % 24 == 0) {
        pluralStringResource(R.plurals.days, hours / 24, hours / 24)
    } else {
        pluralStringResource(R.plurals.hours, hours, hours)
    }
}

/** What is on the main screen below the minutes: an application for a permit, or past the last one. */
private data class Next(val permit: Int, val done: Requirements?, val verdict: Verdict?)

/**
 * The application for the next permit, and with the last one the challenges to
 * pick from, or how the one that is going on stands. While a [verdict] is shown,
 * its application stays, and then the next one slides in.
 */
@Composable
fun NextUp(
    ledger: Ledger,
    now: Instant,
    verdict: Verdict?,
    moves: Boolean,
    apply: (Int) -> Unit,
    start: (Challenge) -> Unit,
    modifier: Modifier = Modifier,
) {
    val next = if (verdict != null) {
        Next(verdict.permit, verdict.done, verdict)
    } else {
        Next(ledger.permit + 1, ledger.progress(now, ZoneId.systemDefault()), null)
    }
    AnimatedContent(
        next,
        modifier,
        transitionSpec = {
            if (moves) {
                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
            } else {
                EnterTransition.None togetherWith ExitTransition.None using null
            }
        },
        contentKey = { it.permit },
        label = "application",
    ) { shown ->
        val attempt = ledger.goingOn
        if (shown.done != null) {
            Application(shown.permit, shown.done, shown.verdict) { apply(shown.permit) }
        } else if (attempt != null) {
            StandingCard(ledger, attempt, now, Modifier.testTag("standing"))
        } else {
            Column(Modifier.testTag("pick")) {
                Heading(stringResource(R.string.challenges), top = 4.dp)
                Challenge.entries.forEach { ChallengeCard(ledger, it, now, { start(it) }) }
            }
        }
    }
}

@Composable
private fun Application(permit: Int, done: Requirements, verdict: Verdict?, apply: () -> Unit) {
    val asked = PERMITS[permit - 1].requires ?: return
    Box(Modifier.testTag("goals"), Alignment.BottomCenter) {
        Form {
            Text(stringResource(R.string.application, stringResource(rank(permit).title)), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.bearer_completed), style = MaterialTheme.typography.bodyMedium)
            val flash = verdict?.flash == true
            Requirement(
                pluralStringResource(R.plurals.required_walks, asked.walks, asked.walks),
                done.walks,
                asked.walks,
                flash,
            )
            // One walk that long or none: a shorter one is no progress.
            Requirement(
                stringResource(R.string.required_longest, asked.longest),
                if (done.longest >= asked.longest) 1 else 0,
                1,
                flash,
            )
            Requirement(stringResource(R.string.required_total, asked.total), done.total, asked.total, flash)
            // It makes way for the stamp, which needs bare paper to show on, and keeps its room.
            val button = Modifier.fillMaxWidth().testTag("apply")
            MainButton(
                stringResource(R.string.apply),
                if (verdict == null) button else button.alpha(0f).clearAndSetSemantics {},
                act = apply,
            )
        }
        // Low on the form, so that what flashes red stays in sight.
        if (verdict != null) Slam(verdict, Modifier.padding(bottom = 12.dp))
    }
}

/** One thing a permit requires, with a box that is checked once it is met, and how far along it is. */
@Composable
private fun Requirement(label: String, done: Int, asked: Int, flash: Boolean) {
    val met = done >= asked
    val colors = MaterialTheme.colorScheme
    val color = if (flash && !met) colors.error else colors.onSurface
    val state = stringResource(if (met) R.string.met else R.string.not_met)
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { stateDescription = state },
        Arrangement.spacedBy(12.dp),
        Alignment.CenterVertically,
    ) {
        CheckBoxMark(met, if (met) colors.primary else color)
        Text(label, Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodyMedium)
        Text(
            stringResource(R.string.of, done, asked),
            color = if (flash && !met) colors.error else colors.primary,
            style = MaterialTheme.typography.bodyLarge.typed(),
        )
    }
}

/** The stamp that comes down on an application. */
@Composable
private fun Slam(verdict: Verdict, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    RubberStamp(
        stringResource(if (verdict.granted) R.string.granted else R.string.denied),
        if (verdict.granted) colors.primary else colors.error,
        modifier.testTag("verdict").graphicsLayer {
            val above = 1f - verdict.press.value
            scaleX = 1f + above * 1.8f
            scaleY = 1f + above * 1.8f
            alpha = verdict.press.value * verdict.ink.value
        },
        large = true,
    )
}

/** What is attested to before an application is taken. */
@Composable
fun Affidavit(permit: Int, withdraw: () -> Unit, attest: () -> Unit) {
    val halves = PERMITS[permit - 1].numbers.halvesPerMinute
    AskDialog(
        title = stringResource(R.string.affidavit),
        text = stringResource(
            R.string.affidavit_text,
            if (halves == 2) stringResource(R.string.one_minute) else stringResource(R.string.minutes, rate(halves)),
        ),
        confirm = stringResource(R.string.attest),
        close = withdraw,
        dismiss = stringResource(R.string.withdraw),
        act = attest,
    )
}

/** The size of the pins among the ranks. */
private val RANK_PIN = 48.dp

/** All the ranks: those held, the current one, and those to come. */
@Composable
fun AllPermits(ledger: Ledger, now: Instant, scrolled: LazyListState) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("permits"),
        scrolled,
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        item { Title(stringResource(R.string.ranks)) }
        itemsIndexed(PERMITS) { index, permit -> PermitRow(index + 1, permit, ledger, now) }
    }
}

@Composable
private fun PermitRow(number: Int, permit: Permit, ledger: Ledger, now: Instant) {
    val held = number <= ledger.permit
    val current = number == ledger.permit
    val denied = number == ledger.denied && !held
    val colors = MaterialTheme.colorScheme
    val rank = rank(number)
    Form(Modifier.padding(bottom = 10.dp).testTag("permit $number"), spacing = 4.dp) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            // As wide for each, so that the names line up beside the one with the laurel.
            Box(Modifier.width(laurelWidth(RANK_PIN)), Alignment.Center) {
                if (current) {
                    LaurelPin(rank, ledger.virtue.step, RANK_PIN)
                } else {
                    Pin(rank, Modifier.size(RANK_PIN), faded = !held)
                }
            }
            Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                val title = MaterialTheme.typography.titleLarge
                // The name has a line to itself, and is smaller where that is too narrow.
                Text(
                    stringResource(rank.title),
                    maxLines = 1,
                    style = title,
                    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = title.fontSize),
                )
                // Below the name, so that the stamp takes no room from it. With large text, what
                // doesn't fit goes on a line of its own.
                FlowRow(
                    Modifier.heightIn(min = 30.dp).padding(start = 2.dp),
                    Arrangement.spacedBy(14.dp),
                    Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (held) RubberStamp(stringResource(R.string.granted), colors.primary)
                    if (denied) RubberStamp(stringResource(R.string.denied), colors.error)
                    if (!held) {
                        val locked = stringResource(R.string.locked)
                        Icon(
                            painterResource(R.drawable.ic_lock),
                            null,
                            Modifier.size(22.dp).semantics { contentDescription = locked },
                            tint = colors.onSurfaceVariant,
                        )
                    }
                    if (current) {
                        Text(
                            stringResource(R.string.current_rank),
                            color = colors.primary,
                            style = MaterialTheme.typography.bodyLarge.typed(),
                        )
                    }
                }
            }
        }
        Text(stringResource(rank.line), style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic))
        Text(
            stringResource(
                R.string.numbers_in_short,
                rate(permit.numbers.halvesPerMinute),
                lasting(permit.numbers.lasts),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        val requires = permit.requires
        if (!held && requires != null) {
            Quiet(
                stringResource(
                    R.string.requires_in_short,
                    pluralStringResource(R.plurals.required_walks, requires.walks, requires.walks),
                    requires.longest,
                    requires.total,
                ),
            )
        }
        if (number == PERMITS.size) Quiet(stringResource(R.string.last_rank))
        if (current) VirtueRecord(ledger.virtue, now)
    }
}

package app.dnbg.walktatorship

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.PERMITS
import app.dnbg.walktatorship.counting.Requirements
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.permit
import app.dnbg.walktatorship.counting.progress
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.math.max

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
    val (words, ink) = when (verdict.outcome) {
        Outcome.GRANTED -> R.string.granted to colors.primary
        Outcome.NOT_YET -> R.string.not_yet to colors.onSurfaceVariant
        Outcome.DENIED -> R.string.denied to colors.error
    }
    RubberStamp(
        stringResource(words),
        ink,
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

/** How far the laurel reaches into the margin of its form, and the room on each side of the name. */
private val BLEED = 8.dp
private val BESIDE = 8.dp

/** Between the foot of the virtue number and the top of the word below it. */
private val UNDER_NUMBER = 6.sp

/** How small a rank's name gets to stay on one line, with text of normal size. */
private val SMALLEST_NAME = 12.sp

/**
 * The ranks: those passed as a row of badges, then the current one, and those to
 * come. A tap on a passed badge asks to [honor] it, and one on the number of
 * virtue calls [openVirtue].
 */
@Composable
fun AllPermits(ledger: Ledger, scrolled: LazyListState, honor: (Int) -> Unit, openVirtue: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("permits"),
        scrolled,
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        item { Title(stringResource(R.string.ranks)) }
        if (ledger.permit > 1) item { PastRanks(ledger.permit - 1, honor) }
        item { CurrentRank(ledger, openVirtue) }
        items((ledger.permit + 1..PERMITS.size).toList()) { RankToCome(it, ledger) }
    }
}

/** The badges of the first [count] ranks, each checked. Each keeps its place as more join it. */
@Composable
private fun PastRanks(count: Int, honor: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val held = stringResource(R.string.held)
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("past")) {
        for (number in 1 until PERMITS.size) {
            if (number > count) {
                Spacer(Modifier.weight(1f))
                continue
            }
            val rank = rank(number)
            val name = stringResource(rank.title)
            Box(
                Modifier.weight(1f)
                    .height(52.dp)
                    .testTag("past $number")
                    .clickable(onClickLabel = stringResource(R.string.show_motto), role = Role.Button) { honor(number) }
                    .semantics {
                        contentDescription = name
                        stateDescription = held
                    },
                Alignment.Center,
            ) {
                Box {
                    Pin(rank, Modifier.size(40.dp))
                    Box(
                        Modifier.align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 4.dp)
                            .size(18.dp)
                            .background(colors.primary, CircleShape)
                            .border(1.dp, colors.background, CircleShape),
                        Alignment.Center,
                    ) {
                        Icon(painterResource(R.drawable.ic_check), null, Modifier.size(13.dp), tint = colors.onPrimary)
                    }
                }
            }
        }
    }
}

/** What a passed rank is called and what is said of it. */
@Composable
fun PastRankDialog(number: Int, close: () -> Unit) {
    val rank = rank(number)
    PaperDialog(
        stringResource(rank.title),
        close,
        buttons = { ConfirmButton(stringResource(R.string.ok), Modifier.testTag("understood"), act = close) },
    ) { Motto(rank) }
}

@Composable
private fun Motto(rank: Rank) {
    Text(stringResource(rank.line), style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic))
}

/** The form of the rank held: who the bearer is now. */
@Composable
private fun CurrentRank(ledger: Ledger, openVirtue: () -> Unit) {
    val number = ledger.permit
    val rank = rank(number)
    val colors = MaterialTheme.colorScheme
    val virtue = ledger.virtue
    RankForm(number, rank, { Bearer(rank, virtue.total, openVirtue) { LaurelPin(rank, virtue.step, RANK_PIN, it) } }) {
        Text(
            stringResource(R.string.current_rank),
            color = colors.primary,
            style = MaterialTheme.typography.bodyLarge.typed(),
        )
        RubberStamp(stringResource(R.string.granted), colors.primary)
    }
}

/** The form of a rank: whose it is at the top, what is said of it, and how it stands. */
@Composable
private fun RankForm(number: Int, rank: Rank, bearer: @Composable () -> Unit, standing: @Composable () -> Unit) {
    Form(Modifier.padding(bottom = 10.dp).testTag("permit $number"), spacing = 4.dp) {
        bearer()
        Motto(rank)
        // With large text, what doesn't fit goes on a line of its own.
        FlowRow(
            Modifier.padding(start = 2.dp, top = 4.dp).heightIn(min = 24.dp),
            Arrangement.spacedBy(14.dp),
            Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) { standing() }
    }
}

/**
 * The badge, the rank's name, and for the rank held the number of virtue, a tap
 * on which calls [openVirtue], all on one middle line. With text of normal size,
 * the name is smaller where that keeps it on one line. Where large text leaves no
 * room for a word of it beside the badge, it goes below.
 */
@Composable
private fun Bearer(rank: Rank, total: Int, openVirtue: (() -> Unit)?, badge: @Composable (Modifier) -> Unit) {
    val title = stringResource(rank.title)
    val style = MaterialTheme.typography.titleLarge
    val large = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp, lineHeight = 44.sp)
    val small = MaterialTheme.typography.bodyMedium
    val unit = stringResource(R.string.virtue_unit)
    val measurer = rememberTextMeasurer()
    fun sizeOf(words: String, style: TextStyle) = measurer.measure(words, style, softWrap = false).size
    fun widthOf(words: String, style: TextStyle) = sizeOf(words, style).width

    @Composable
    fun Badge() = badge(Modifier.bleed(BLEED))

    @Composable
    fun Name(modifier: Modifier, room: Int) {
        // Large text was asked for, so there the name keeps its size and takes the lines it needs.
        val smallest = if (LocalDensity.current.fontScale > 1f) style.fontSize else SMALLEST_NAME
        val oneLine = widthOf(title, style.copy(fontSize = smallest)) <= room
        Text(
            title,
            modifier.testTag("name"),
            maxLines = if (oneLine) 1 else Int.MAX_VALUE,
            style = style,
            autoSize = if (oneLine) TextAutoSize.StepBased(smallest, style.fontSize) else null,
        )
    }

    @Composable
    fun Number() {
        if (openVirtue != null) VirtueNumber(total, unit, large, small, openVirtue)
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val gap = with(density) { BESIDE.roundToPx() }
        val number = if (openVirtue == null) 0 else max(widthOf("$total", large), widthOf("$unit ›", small)) + gap
        val across = constraints.maxWidth
        val beside = across - number - gap -
            with(density) { (laurelWidth(RANK_PIN) - BLEED).roundToPx() }
        if (title.split(' ').maxOf { widthOf(it, style) } <= beside) {
            Row(
                Modifier.fillMaxWidth(),
                Arrangement.spacedBy(BESIDE),
                Alignment.CenterVertically,
            ) {
                Badge()
                Name(Modifier.weight(1f), beside)
                Number()
            }
        } else {
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Badge()
                    Number()
                }
                Name(Modifier, across)
            }
        }
    }
}

/** The virtue as a large number over its name, one button that opens what earned it. */
@Composable
private fun VirtueNumber(total: Int, unit: String, large: TextStyle, small: TextStyle, openVirtue: () -> Unit) {
    val said = stringResource(R.string.virtue_total, total)
    val colors = MaterialTheme.colorScheme
    // The arrow says that it opens, as the one beside the rank on Home does.
    val word = "$unit ›"
    val resources = LocalResources.current
    val density = LocalDensity.current
    /** How far above its baseline the ink of [text] reaches. */
    fun rise(text: String, face: Typeface, style: TextStyle): Int {
        val paint = Paint().apply {
            typeface = face
            textSize = with(density) { style.fontSize.toPx() }
        }
        return -Rect().also { paint.getTextBounds(text, 0, text.length, it) }.top
    }
    val numberRise = rise("$total", resources.getFont(R.font.stardos_stencil_bold), large)
    val wordRise = rise(word, Typeface.SERIF, small)
    Layout(
        content = {
            Text("$total", Modifier.clearAndSetSemantics {}, color = colors.primary, maxLines = 1, style = large)
            Text(word, Modifier.clearAndSetSemantics {}, color = colors.onSurfaceVariant, maxLines = 1, style = small)
        },
        modifier = Modifier.testTag("virtue")
            .clickable(onClickLabel = stringResource(R.string.open_virtue), role = Role.Button, onClick = openVirtue)
            .semantics { contentDescription = said },
    ) { measurables, constraints ->
        val (number, under) = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        // The lines of the two texts have room around their ink, so they are placed by the ink.
        val baseline = number[FirstBaseline]
        val wordBaseline = baseline + UNDER_NUMBER.roundToPx() + wordRise
        val wordTop = wordBaseline - under[FirstBaseline]
        // As much above the middle of the ink as below it, so that it is centered where this is.
        val middle = (baseline - numberRise + wordBaseline) / 2
        val half = max(middle, max(number.height, wordTop + under.height) - middle)
        val width = max(number.width, under.width)
        layout(width, 2 * half) {
            number.place((width - number.width) / 2, half - middle)
            under.place((width - under.width) / 2, half - middle + wordTop)
        }
    }
}

@Composable
private fun RankToCome(number: Int, ledger: Ledger) {
    val colors = MaterialTheme.colorScheme
    val rank = rank(number)
    val bearer = @Composable {
        Bearer(rank, ledger.virtue.total, openVirtue = null) {
            // As wide as the laurel, so that badge and name are as far from the left as those of the rank held.
            Box(it.size(laurelWidth(RANK_PIN), RANK_PIN), Alignment.Center) {
                Pin(rank, Modifier.size(RANK_PIN).testTag("badge"), faded = true)
            }
        }
    }
    RankForm(number, rank, bearer) {
        Row(Modifier.testTag("locked"), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            // The word beside it says what it shows.
            Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(22.dp), tint = colors.onSurfaceVariant)
            Text(
                stringResource(R.string.locked_rank),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.typed(),
            )
        }
        if (number == ledger.denied) {
            if (ledger.notYet) {
                RubberStamp(stringResource(R.string.not_yet), colors.onSurfaceVariant)
            } else {
                RubberStamp(stringResource(R.string.denied), colors.error)
            }
        }
    }
}

/** Why an application with everything on it in order wasn't granted. */
@Composable
fun NotYetDialog(close: () -> Unit) {
    PaperDialog(
        stringResource(R.string.not_yet_title),
        close,
        buttons = { ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood"), act = close) },
    ) { Text(stringResource(R.string.not_yet_text), style = MaterialTheme.typography.bodyMedium) }
}

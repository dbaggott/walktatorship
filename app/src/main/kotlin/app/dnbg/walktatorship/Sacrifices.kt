package app.dnbg.walktatorship

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.SACRIFICES
import app.dnbg.walktatorship.counting.Sacrifice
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
 * How long to give up, and the button to do it, or how long is left of the
 * sacrifice that is going on. None is taken unless blocking would
 * [enforce][enforced] it.
 */
@Composable
fun SacrificeCard(ledger: Ledger, now: Instant, enforced: Boolean, sacrifice: (Duration) -> Unit) {
    val going = ledger.sacrificing(now)
    var chosen by rememberSaveable { mutableIntStateOf(SACRIFICES.indexOf(Duration.ofHours(1))) }
    Form(Modifier.testTag("sacrifice"), spacing = 12.dp) {
        if (going != null) {
            GoingOn(going, now)
            Kept(ledger.kept(now))
            return@Form
        }
        if (!enforced) {
            Text(stringResource(R.string.sacrifice_asks), style = MaterialTheme.typography.bodyMedium)
            Quiet(stringResource(R.string.sacrifice_unenforced))
            return@Form
        }
        Text(stringResource(R.string.sacrifice_dial_asks), style = MaterialTheme.typography.bodyMedium)
        Dial(
            chosen,
            until(R.string.until_day_time, sacrificeEnd(now, SACRIFICES[chosen]), now),
            until(R.string.until_day_time, sacrificeEnd(now, SACRIFICES.last()), now),
            less = { chosen-- },
            more = { chosen++ },
        )
        Scale(chosen)
        val asked = stringResource(R.string.sacrifice_length, length(SACRIFICES[chosen]))
        MainButton(asked, Modifier.fillMaxWidth().testTag("give")) { sacrifice(SACRIFICES[chosen]) }
        Kept(ledger.kept(now))
    }
}

/** "until today, 5:30 PM", in [words]. The time of day is never split over two lines. */
@Composable
private fun until(@StringRes words: Int, end: Instant, now: Instant): String {
    val context = LocalContext.current
    return stringResource(words, day(context, end, now), clockTime(context, end).replace(' ', '\u00A0'))
}

/** The minutes that wait for the end of a sacrifice, if there are any. */
@Composable
private fun Kept(minutes: Int) {
    if (minutes == 0) return
    Quiet(
        pluralStringResource(R.plurals.kept_for_afterwards, minutes, minutes),
        Modifier.fillMaxWidth(),
        TextAlign.Center,
    )
}

/** The buttons of the dial, and the space between each and the length. */
private val STEP = 52.dp
private val BESIDE = 8.dp

/** Where it would have to be smaller than this, or than other words, the length is written on two lines. */
private val SMALLEST_ON_ONE_LINE = 26.dp

/** The large stencil figures of the card. */
@Composable
private fun figures() = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp, lineHeight = 60.sp)

/**
 * The chosen length, between the buttons that change it, and below it when it
 * would end. All lengths are written in the same size, one that fits each of
 * them, so that the buttons stay put as they are stepped through.
 */
@Composable
private fun Dial(chosen: Int, ends: String, latest: String, less: () -> Unit, more: () -> Unit) {
    val lengths = SACRIFICES.map { length(it) }
    val large = figures()
    val typed = MaterialTheme.typography.bodyMedium.typed()
    val words = MaterialTheme.typography.bodyLarge.fontSize
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val between = constraints.maxWidth - with(density) { ((STEP + BESIDE) * 2).roundToPx() }
        fun widest(words: List<String>, style: TextStyle) =
            words.maxOf { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width }
        // How much smaller than [large] the figures are to be for [words] to fit.
        fun fit(words: List<String>) = minOf(1f, between * 0.98f / widest(words, large))
        val oneLine = fit(lengths)
        val twoLines = with(density) {
            large.fontSize.toPx() * oneLine < maxOf(SMALLEST_ON_ONE_LINE.toPx(), words.toPx())
        }
        val scale = if (twoLines) fit(lengths.flatMap { it.split(' ') }) else oneLine
        // Where the latest end would take more than two lines between the buttons, or have a
        // word broken, the end goes below them, whichever length is chosen.
        val endsBelow = widest(latest.split(' '), typed) > between ||
            measurer.measure(latest, typed, constraints = Constraints(maxWidth = between)).lineCount > 2

        // Shrunk as it is drawn: with large text, a small sp is enlarged more than a large one.
        fun shrunk(size: TextUnit) = with(density) { (size.toPx() * scale).toSp() }

        @Composable
        fun Ends() = Text(ends, Modifier.fillMaxWidth().testTag("ends"), style = typed, textAlign = TextAlign.Center)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(BESIDE), Alignment.CenterVertically) {
                Step("−", stringResource(R.string.less), "less", chosen > 0, less)
                Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (twoLines) lengths[chosen].replace(' ', '\n') else lengths[chosen],
                        Modifier.fillMaxWidth().testTag("length").semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        softWrap = false,
                        style = large.copy(fontSize = shrunk(large.fontSize), lineHeight = shrunk(large.lineHeight)),
                    )
                    if (!endsBelow) Ends()
                }
                Step("+", stringResource(R.string.more), "more", chosen < SACRIFICES.lastIndex, more)
            }
            if (endsBelow) Ends()
        }
    }
}

/** Ruled and not filled, so that the button that sacrifices is the only solid one. */
@Composable
private fun Step(sign: String, label: String, tag: String, enabled: Boolean, act: () -> Unit) {
    val ink = MaterialTheme.colorScheme.primary
    OutlinedButton(
        act,
        Modifier.size(STEP).testTag(tag).semantics { contentDescription = label },
        enabled,
        shape = RectangleShape,
        border = BorderStroke(1.5.dp, if (enabled) ink else MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ink),
        contentPadding = PaddingValues(0.dp),
    ) {
        // As large as the button has room for, whatever the size of text on the phone.
        val size = with(LocalDensity.current) { 22.dp.toSp() }
        Text(sign, fontSize = size, lineHeight = size)
    }
}

/**
 * A mark for each length, those up to the [chosen] one inked, and that one
 * larger. It only shows where the dial is, so a screen reader passes it by.
 */
@Composable
private fun Scale(chosen: Int) {
    val ink = MaterialTheme.colorScheme.primary
    val faint = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(20.dp)) {
        val inset = 6.dp.toPx()
        val apart = (size.width - 2 * inset) / SACRIFICES.lastIndex
        for (mark in SACRIFICES.indices) {
            val width = (if (mark == chosen) 6.dp else 3.dp).toPx()
            val height = if (mark == chosen) size.height else 12.dp.toPx()
            drawRect(
                if (mark <= chosen) ink else faint,
                Offset(inset + apart * mark - width / 2, size.height - height),
                Size(width, height),
            )
        }
    }
}

/** How long is left of the sacrifice that is going on, and how much of it has passed. */
@Composable
private fun GoingOn(going: Sacrifice, now: Instant) {
    Text(
        stringResource(R.string.sacrifice_noted),
        Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    val large = figures().copy(fontSize = 56.sp)
    Text(
        timeLeft(Duration.between(now, going.until)),
        Modifier.fillMaxWidth().testTag("left"),
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        style = large,
        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = large.fontSize),
    )
    Text(
        until(R.string.left_until_day_time, going.until, now),
        Modifier.fillMaxWidth().testTag("ends"),
        style = MaterialTheme.typography.bodyMedium.typed(),
        textAlign = TextAlign.Center,
    )
    val passed = Duration.between(going.from, now).toMillis().toFloat() /
        Duration.between(going.from, going.until).toMillis()
    Passed(passed.coerceIn(0f, 1f))
}

/**
 * "6 d 23 h", "1 h 24 min" or "24 min". A minute that has begun counts whole,
 * so that there is never nothing left of a sacrifice that is going on.
 */
@Composable
private fun timeLeft(left: Duration): String {
    val minutes = (left.toMillis() + 59_999) / 60_000
    val hours = minutes / 60
    return when {
        hours >= 24 -> stringResource(R.string.left_days, hours / 24, hours % 24)
        hours > 0 -> stringResource(R.string.left_hours, hours, minutes % 60)
        else -> stringResource(R.string.left_minutes, minutes)
    }
}

/** A bar that is filled as far as the sacrifice has [passed]. */
@Composable
private fun Passed(passed: Float) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(10.dp).testTag("passed").progressSemantics(passed)) {
        drawRect(track)
        drawRect(fill, size = Size(size.width * passed, size.height))
    }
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

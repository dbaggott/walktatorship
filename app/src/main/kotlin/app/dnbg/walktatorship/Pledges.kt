package app.dnbg.walktatorship

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.PLEDGE_FREE
import app.dnbg.walktatorship.counting.PLEDGE_LENGTHS
import app.dnbg.walktatorship.counting.PLEDGE_VIRTUE_A_WEEK
import app.dnbg.walktatorship.counting.Pledge
import app.dnbg.walktatorship.counting.Sacrifice
import app.dnbg.walktatorship.counting.pledgeHour
import app.dnbg.walktatorship.counting.pledgeRations
import app.dnbg.walktatorship.counting.pledgeVirtue
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.sacrificeEnd
import app.dnbg.walktatorship.counting.sacrificing
import app.dnbg.walktatorship.counting.settlePledge
import app.dnbg.walktatorship.counting.shut
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

// Pledging screen time, on the Rations screen.

/** "20 minutes", of an hour. */
@Composable
private fun freeMinutes(minutes: Int): String = pluralStringResource(R.plurals.lasting_minutes, minutes, minutes)

/** "1 hour", "24 hours" or "2 days". */
@Composable
private fun length(length: Duration): String {
    val (unit, count) = if (length.toHours() > 24) {
        R.plurals.days to length.toDays()
    } else {
        R.plurals.hours to length.toHours()
    }
    return pluralStringResource(unit, count.toInt(), count.toInt())
}

/**
 * How things stand with a pledge that is going on, in a line or two, or with a
 * sacrifice made before there were pledges. Null with neither, and while apps
 * are blocked with minutes left, when the stamp on Home says so.
 */
@Composable
fun pledgeStands(ledger: Ledger, now: Instant): String? {
    val context = LocalContext.current
    if (ledger.shut(now) != null && ledger.balance(now) > 0) return null
    val going = ledger.pledging(now)
    if (going == null) {
        val until = ledger.sacrificing(now)?.until ?: return null
        return stringResource(R.string.sacrifice_until, dayAndTime(context, until, now))
    }
    val hour = ledger.pledgeHour(now)
        ?: return stringResource(R.string.pledge_home_whole, dayAndTime(context, going.until, now))
    val left = minOf(hour.left, ledger.balance(now))
    return when {
        hour.left == 0 -> stringResource(R.string.pledge_home_opens, clockTime(context, hour.ends))
        left == 0 -> stringResource(R.string.pledge_home_no_minutes)
        else -> stringResource(
            R.string.pledge_home_may_use,
            stringResource(R.string.left_minutes, left),
            clockTime(context, hour.ends),
        )
    }
}

/**
 * How much of every hour to pledge and for how long, and the button to do it, or
 * how the pledge that is going on stands. None is taken unless blocking would
 * [enforce][enforced] it.
 */
@Composable
fun PledgeCard(ledger: Ledger, now: Instant, enforced: Boolean, pledge: (Int, Duration) -> Unit) {
    val going = ledger.pledging(now)
    val sacrificed = ledger.sacrificing(now)
    var free by rememberSaveable { mutableIntStateOf(PLEDGE_FREE.indexOf(20)) }
    var lasting by rememberSaveable { mutableIntStateOf(PLEDGE_LENGTHS.indexOf(Duration.ofHours(24))) }
    Form(Modifier.testTag("pledge"), spacing = 12.dp) {
        if (going != null) {
            Standing(ledger, going, now)
            return@Form
        }
        if (sacrificed != null) {
            Sacrificed(sacrificed, now)
            return@Form
        }
        Asks(free)
        // Said until the next is made, so that nobody is left to wonder where the rations or the virtue are.
        ledger.pledge?.takeIf { it.broken }?.let {
            when {
                it.rations > 0 -> Quiet(stringResource(R.string.pledge_was_broken))
                lostVirtue(ledger, it) -> Quiet(stringResource(R.string.pledge_was_broken_virtue))
            }
        }
        if (!enforced) {
            Quiet(stringResource(R.string.pledge_unenforced))
            return@Form
        }
        val length = PLEDGE_LENGTHS[lasting]
        Dials(free, lasting, now, { free = it }, { lasting = it })
        Gives(gives(ledger, PLEDGE_FREE[free], length, now))
        val asked = stringResource(R.string.pledge_button, freeMinutes(PLEDGE_FREE[free]), length(length))
        MainButton(asked, Modifier.fillMaxWidth().testTag("give")) { pledge(PLEDGE_FREE[free], length) }
        Quiet(stringResource(R.string.pledge_final), Modifier.fillMaxWidth(), TextAlign.Center)
    }
}

/**
 * What the pledge at [free] on the dial asks and does. It is as tall as
 * the tallest that any choice makes it, so that the dials below stay put.
 */
@Composable
private fun Asks(free: Int) {
    Box {
        PLEDGE_FREE.forEach { minutes ->
            val does = if (minutes == PLEDGE_FREE.last()) {
                stringResource(R.string.pledge_asks_whole)
            } else {
                stringResource(R.string.pledge_asks_hour, minutes, 60 - minutes)
            }
            // The others only take up their room: neither seen nor read out.
            Text(
                "${stringResource(R.string.pledge_asks)} $does",
                if (minutes == PLEDGE_FREE[free]) Modifier.testTag("asks") else Modifier.alpha(0f).clearAndSetSemantics {},
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * What a pledge of [free] minutes of every hour for [length], made at [now],
 * gives, if it is too short to give rations. Null for one that gives them.
 */
@Composable
private fun givesShort(ledger: Ledger, free: Int, length: Duration, now: Instant): String? {
    if (pledgeRations(free, length) > 0) return null
    val zone = ZoneId.systemDefault()
    val earns = pledgeVirtue(free, length)
    // With what a pledge that has just ended gives, which counts toward the same week.
    val virtue = ledger.settlePledge(now, zone).virtue
    val given = virtue.pledgeWouldGive(earns, sacrificeEnd(now, length), zone)
    return when {
        earns == 0 -> stringResource(R.string.pledge_gives_neither)
        given == 0 -> stringResource(R.string.pledge_week_full, PLEDGE_VIRTUE_A_WEEK)
        given < earns -> stringResource(R.string.pledge_gives_rest, given, PLEDGE_VIRTUE_A_WEEK)
        else -> stringResource(R.string.pledge_gives_virtue, given)
    }
}

/** What the chosen pledge gives, as the card says it. */
@Composable
private fun gives(ledger: Ledger, free: Int, length: Duration, now: Instant): String {
    givesShort(ledger, free, length, now)?.let { return it }
    val rations = pledgeRations(free, length)
    return pluralStringResource(R.plurals.pledge_gives, rations, rations)
}

/** Whether [broken], which gives no rations anyway, would otherwise have given virtue. */
private fun lostVirtue(ledger: Ledger, broken: Pledge): Boolean =
    broken.rations == 0 && ledger.virtue.pledgeWouldGive(broken.virtue, broken.until, ZoneId.systemDefault()) > 0

/** What the chosen pledge gives, in a box ruled with dashes. */
@Composable
private fun Gives(words: String) {
    val ink = MaterialTheme.colorScheme.primary
    Text(
        words,
        Modifier.fillMaxWidth().testTag("gives").drawBehind {
            val dashes = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
            drawRect(ink, style = Stroke(2.dp.toPx(), pathEffect = dashes))
        }.padding(horizontal = 12.dp, vertical = 12.dp),
        color = ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
    )
}

/** "until today, 5:30 PM", in [words]. The time of day is never split over two lines. */
@Composable
private fun until(@StringRes words: Int, end: Instant, now: Instant): String {
    val context = LocalContext.current
    return stringResource(words, day(context, end, now), clockTime(context, end).replace(' ', '\u00A0'))
}

/** The buttons of the dial, and the space between each and the length. */
private val STEP = 52.dp
private val BESIDE = 8.dp

/** Where it would have to be smaller than this, or than other words, the length is written on two lines. */
private val SMALLEST_ON_ONE_LINE = 26.dp

/** The large stencil figures of the card. */
@Composable
fun figures() = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp, lineHeight = 60.sp)

/**
 * The two dials: the minutes without apps of every hour, and how long, with when that
 * would end. All that they can show is written in the same size, one that fits
 * each of it, so that the buttons stay put as they are stepped through.
 */
@Composable
private fun Dials(free: Int, lasting: Int, now: Instant, setFree: (Int) -> Unit, setLasting: (Int) -> Unit) {
    val minutes = PLEDGE_FREE.map { stringResource(R.string.left_minutes, it) }
    val lengths = PLEDGE_LENGTHS.map { length(it) }
    val everyHour = stringResource(R.string.pledge_of_every_hour)
    val ends = until(R.string.until_day_time, sacrificeEnd(now, PLEDGE_LENGTHS[lasting]), now)
    val latest = until(R.string.until_day_time, sacrificeEnd(now, PLEDGE_LENGTHS.last()), now)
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
        val all = minutes + lengths
        val oneLine = fit(all)
        val twoLines = with(density) {
            large.fontSize.toPx() * oneLine < maxOf(SMALLEST_ON_ONE_LINE.toPx(), words.toPx())
        }
        val scale = if (twoLines) fit(all.flatMap { it.split(' ') }) else oneLine
        // Where words would take more than two lines between the buttons, or have a
        // word broken, they go below them, whatever is chosen.
        fun goesBelow(words: String) = widest(words.split(' '), typed) > between ||
            measurer.measure(words, typed, constraints = Constraints(maxWidth = between)).lineCount > 2

        // Shrunk as it is drawn: with large text, a small sp is enlarged more than a large one.
        fun shrunk(size: TextUnit) = with(density) { (size.toPx() * scale).toSp() }
        val figures = large.copy(fontSize = shrunk(large.fontSize), lineHeight = shrunk(large.lineHeight))
        fun written(words: String) = if (twoLines) words.replace(' ', '\n') else words

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Dial(
                written(minutes[free]),
                figures,
                everyHour,
                goesBelow(everyHour),
                "free",
                stringResource(R.string.less_free) to stringResource(R.string.more_free),
                free,
                PLEDGE_FREE.lastIndex,
                setFree,
            )
            Dial(
                written(lengths[lasting]),
                figures,
                ends,
                goesBelow(latest),
                "length",
                stringResource(R.string.less_long) to stringResource(R.string.more_long),
                lasting,
                PLEDGE_LENGTHS.lastIndex,
                setLasting,
            )
        }
    }
}

/**
 * A choice between the buttons that change it, with [words] below it, or below
 * them all. [labels] are what the buttons are called, the one for less first.
 */
@Composable
fun Dial(
    chosen: String,
    style: TextStyle,
    words: String,
    wordsBelow: Boolean,
    tag: String,
    labels: Pair<String, String>,
    at: Int,
    last: Int,
    set: (Int) -> Unit,
    enabled: Boolean = true,
) {
    @Composable
    fun Words() = Text(
        words,
        Modifier.fillMaxWidth().testTag("$tag words"),
        style = MaterialTheme.typography.bodyMedium.typed(),
        textAlign = TextAlign.Center,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(BESIDE), Alignment.CenterVertically) {
            Step("−", labels.first, "less $tag", enabled && at > 0) { set(at - 1) }
            Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                Text(
                    chosen,
                    Modifier.fillMaxWidth().testTag(tag).semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    softWrap = false,
                    style = style,
                )
                if (!wordsBelow) Words()
            }
            Step("+", labels.second, "more $tag", enabled && at < last) { set(at + 1) }
        }
        if (wordsBelow) Words()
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
 * How much may still be used this hour, or when apps open again, how much of the
 * pledge has passed, and what it gives.
 */
@Composable
private fun Standing(ledger: Ledger, going: Pledge, now: Instant) {
    val context = LocalContext.current
    val hour = ledger.pledgeHour(now)
    val shut = hour != null && hour.left == 0
    Noted(stringResource(if (shut) R.string.pledge_hour_used else R.string.pledge_noted))
    when {
        hour == null -> {
            Large(timeLeft(Duration.between(now, going.until)))
            Typed(until(R.string.pledge_opens_day, going.until, now))
        }
        shut -> {
            Large(timeLeft(Duration.between(now, hour.ends)))
            Typed(stringResource(R.string.pledge_opens, clockTime(context, hour.ends)))
        }
        else -> {
            val left = minOf(hour.left, ledger.balance(now))
            Large(stringResource(R.string.left_minutes, left))
            Typed(
                if (left == 0) {
                    stringResource(R.string.pledge_no_minutes)
                } else {
                    stringResource(R.string.pledge_may_use, clockTime(context, hour.ends))
                },
            )
        }
    }
    Passed(going.from, going.until, now)
    val rations = going.rations
    val words = listOfNotNull(
        // Of a whole hour, the time left is what is written large.
        hour?.let { stringResource(R.string.pledge_time_left, timeLeft(Duration.between(now, going.until))) },
        when {
            going.broken && lostVirtue(ledger, going) -> stringResource(R.string.pledge_broken_virtue)
            rations == 0 -> null
            going.broken -> stringResource(R.string.pledge_broken)
            else -> pluralStringResource(R.plurals.pledge_at_end, rations, rations)
        },
    )
    if (words.isNotEmpty()) Quiet(words.joinToString(" "), Modifier.fillMaxWidth().testTag("standing words"), TextAlign.Center)
}

/** How long is left of the sacrifice that is going on, and how much of it has passed. */
@Composable
private fun Sacrificed(going: Sacrifice, now: Instant) {
    Noted(stringResource(R.string.sacrifice_noted))
    Large(timeLeft(Duration.between(now, going.until)))
    Typed(until(R.string.left_until_day_time, going.until, now))
    Passed(going.from, going.until, now)
}

@Composable
private fun Noted(words: String) {
    Text(words, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
}

/** A time, as large as the card has room for. */
@Composable
private fun Large(words: String) {
    val large = figures().copy(fontSize = 56.sp)
    Text(
        words,
        Modifier.fillMaxWidth().testTag("left"),
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        style = large,
        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = large.fontSize),
    )
}

/** What the large time is. */
@Composable
private fun Typed(words: String) {
    Text(
        words,
        Modifier.fillMaxWidth().testTag("ends"),
        style = MaterialTheme.typography.bodyMedium.typed(),
        textAlign = TextAlign.Center,
    )
}

/**
 * "6 d 23 h", "1 h 24 min" or "24 min". A minute that has begun counts whole,
 * so that there is never nothing left of a sacrifice that is going on.
 */
@Composable
fun timeLeft(left: Duration): String {
    val minutes = (left.toMillis() + 59_999) / 60_000
    val hours = minutes / 60
    return when {
        hours >= 24 -> stringResource(R.string.left_days, hours / 24, hours % 24)
        hours > 0 -> stringResource(R.string.left_hours, hours, minutes % 60)
        else -> stringResource(R.string.left_minutes, minutes)
    }
}

/** A bar that is filled as far as the time [from] then [until] then has passed. */
@Composable
private fun Passed(from: Instant, until: Instant, now: Instant) {
    val passed = (Duration.between(from, now).toMillis().toFloat() / Duration.between(from, until).toMillis())
        .coerceIn(0f, 1f)
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(10.dp).testTag("passed").progressSemantics(passed)) {
        drawRect(track)
        drawRect(fill, size = Size(size.width * passed, size.height))
    }
}

/** Asks before a pledge is made, which can't be taken back. */
@Composable
fun PledgeDialog(
    ledger: Ledger,
    free: Int,
    length: Duration,
    now: Instant,
    close: () -> Unit,
    pledge: () -> Unit,
) {
    val end = dayAndTime(LocalContext.current, sacrificeEnd(now, length), now)
    val does = if (free == PLEDGE_FREE.last()) {
        stringResource(R.string.pledge_text_whole, end)
    } else {
        stringResource(R.string.pledge_text, end, freeMinutes(60 - free))
    }
    val rations = pledgeRations(free, length)
    val gives = givesShort(ledger, free, length, now)
        ?: pluralStringResource(R.plurals.pledge_at_end, rations, rations)
    AskDialog(
        title = stringResource(R.string.pledge_title, freeMinutes(free), length(length)),
        text = "$does\n\n$gives ${stringResource(R.string.pledge_final)}",
        confirm = stringResource(R.string.pledge),
        close = close,
        destructive = true,
        act = pledge,
    )
}

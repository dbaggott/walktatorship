package app.dnbg.walktatorship

import android.graphics.Typeface
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import app.dnbg.walktatorship.counting.Stamp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Typeface as ComposeTypeface
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Pledge
import app.dnbg.walktatorship.counting.pledgeEnd
import app.dnbg.walktatorship.counting.PledgeHour
import app.dnbg.walktatorship.counting.pledgeHour
import app.dnbg.walktatorship.counting.pledgeRations
import app.dnbg.walktatorship.counting.pledgeVirtue
import app.dnbg.walktatorship.counting.PLEDGE_FREE
import app.dnbg.walktatorship.counting.PLEDGE_LENGTHS
import app.dnbg.walktatorship.counting.PLEDGE_VIRTUE_A_WEEK
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.Sacrifice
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
 * How things stand with a sacrifice made before there were pledges. Null with
 * none, and while apps are blocked with minutes left, when the stamp on Home
 * says so.
 */
@Composable
fun sacrificeStands(ledger: Ledger, now: Instant): String? {
    if (ledger.pledging(now) != null || ledger.shut(now) != null && ledger.balance(now) > 0) return null
    val until = ledger.sacrificing(now)?.until ?: return null
    return stringResource(R.string.sacrifice_until, dayAndTime(LocalContext.current, until, now))
}

/** The typewriter in bold, which its family in regular can't be made to write. */
private val TypedBold = FontFamily(ComposeTypeface(Typeface.create("serif-monospace", Typeface.BOLD)))

/** How tall the bar of an hour is, and how far apart and how wide its stripes are. */
private val BAR = 46.dp
private val STRIPES = 14.dp
private val STRIPE = 7.dp

/**
 * An hour as one bar: the minutes [used] filled from the left, and the [pledged]
 * ones striped at the right, with [first] and [last] written below its ends. Of
 * those in between, the ones [lacking] from the balance are gray, next to the
 * pledged ones. [said] is what a screen reader is told of the bar, if anything.
 */
@Composable
private fun HourBar(used: Int, pledged: Int, first: String, last: String, lacking: Int = 0, said: String? = null) {
    val ink = MaterialTheme.colorScheme.primary
    val paper = MaterialTheme.colorScheme.tertiaryContainer
    val stripe = goalColor()
    val gray = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
    val told = if (said == null) Modifier else Modifier.semantics { contentDescription = said }
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
        Canvas(Modifier.fillMaxWidth().height(BAR).testTag("hour").then(told)) {
            val minute = size.width / 60
            val zone = minute * (60 - pledged)
            clipRect(left = zone) {
                drawRect(paper)
                // Slanted at 45 degrees, so each starts as far to the left as the bar is high.
                var x = zone - size.height
                while (x < size.width + STRIPES.toPx()) {
                    drawLine(stripe, Offset(x, size.height), Offset(x + size.height, 0f), STRIPE.toPx())
                    x += STRIPES.toPx()
                }
            }
            drawRect(gray, Offset(zone - minute * lacking, 0f), Size(minute * lacking, size.height))
            drawRect(ink, size = Size(minute * used, size.height))
            if (pledged < 60) drawLine(ink, Offset(zone, 0f), Offset(zone, size.height), 3.dp.toPx())
            drawRect(ink, style = Stroke(1.dp.toPx()))
        }
        // The second goes below the first where large text leaves no room beside it.
        FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            val style = MaterialTheme.typography.bodyMedium.typed().copy(fontFamily = TypedBold)
            Text(first, Modifier.testTag("hour first"), style = style)
            Text(last, Modifier.testTag("hour last"), style = style)
        }
    }
}

/**
 * How much of every hour to pledge and for how long, and the button to do it, or
 * how the pledge that is going on stands. None is taken unless blocking would
 * [enforce][enforced] it, and an app on the phone is [rationed].
 */
@Composable
fun PledgeCard(ledger: Ledger, now: Instant, enforced: Boolean, rationed: Boolean, pledge: (Int, Duration) -> Unit) {
    val going = ledger.pledging(now)
    val sacrificed = ledger.sacrificing(now)
    var free by rememberSaveable { mutableIntStateOf(PLEDGE_FREE.indexOf(20)) }
    var lasting by rememberSaveable { mutableIntStateOf(PLEDGE_LENGTHS.indexOf(Duration.ofHours(24))) }
    // In the same corner as on Home, so that it is known when seen there. Not with
    // a sacrifice made before there were pledges.
    val icon = when {
        going != null -> ledger.usedOfPledge(now) to going.free
        sacrificed == null -> 0 to PLEDGE_FREE[free]
        else -> null
    }
    CornerRing(icon) {
        Form(Modifier.testTag("pledge"), spacing = 12.dp) {
            if (going != null) {
                Standing(ledger, going, now)
                return@Form
            }
            if (sacrificed != null) {
                Sacrificed(sacrificed, now)
                return@Form
            }
            Text(
                stringResource(R.string.pledge_asks),
                // Beside the icon, and no shorter than it, so that the bar is below it.
                Modifier.padding(end = CLEAR_OF_RING).heightIn(min = RING).testTag("asks"),
                style = MaterialTheme.typography.bodyMedium,
            )
            val chosen = PLEDGE_FREE[free]
            val forApps = if (chosen == PLEDGE_FREE.last()) {
                stringResource(R.string.pledge_no_apps)
            } else {
                stringResource(R.string.pledge_for_apps, 60 - chosen)
            }
            HourBar(0, chosen, forApps, stringResource(R.string.pledge_pledged, chosen))
            // Said until the next is made, so that nobody is left to wonder where the rations or the virtue are.
            ledger.pledge?.takeIf { it.broken }?.let {
                when {
                    it.rations > 0 -> Quiet(stringResource(R.string.pledge_was_broken))
                    lostVirtue(ledger, it) -> Quiet(stringResource(R.string.pledge_was_broken_virtue))
                }
            }
            if (!enforced || !rationed) {
                Quiet(stringResource(if (enforced) R.string.pledge_unrationed else R.string.pledge_unenforced))
                return@Form
            }
            val length = PLEDGE_LENGTHS[lasting]
            Dials(free, lasting, now, { free = it }, { lasting = it })
            Gives(reward(ledger, PLEDGE_FREE[free], length, now))
            val asked = stringResource(R.string.pledge_button, freeMinutes(PLEDGE_FREE[free]), length(length))
            MainButton(asked, Modifier.fillMaxWidth().testTag("give")) { pledge(PLEDGE_FREE[free], length) }
            Quiet(stringResource(R.string.pledge_final), Modifier.fillMaxWidth(), TextAlign.Center)
        }
    }
}

/**
 * What a pledge gives: so many [rations], or else the virtue it would add,
 * [given], to the [earned] that pledges have had in the week it ends in. [words]
 * say it to a screen reader.
 */
private class Reward(val rations: Int, val earned: Int, val given: Int, val words: String)

/** What a pledge of [free] minutes of every hour for [length], made at [now], gives. */
@Composable
private fun reward(ledger: Ledger, free: Int, length: Duration, now: Instant): Reward {
    val rations = pledgeRations(free, length)
    if (rations > 0) {
        return Reward(rations, 0, 0, pluralStringResource(R.plurals.pledge_gives, rations, rations))
    }
    val zone = ZoneId.systemDefault()
    val earns = pledgeVirtue(free, length)
    val end = pledgeEnd(free, length, now, zone)
    // With what a pledge that has just ended gives, which counts toward the same week.
    val virtue = ledger.settlePledge(now, zone).virtue
    val given = virtue.pledgeWouldGive(earns, end, zone)
    val words = when {
        earns == 0 -> stringResource(R.string.pledge_gives_neither)
        given == 0 -> stringResource(R.string.pledge_week_full, PLEDGE_VIRTUE_A_WEEK)
        given < earns -> stringResource(R.string.pledge_gives_rest, given, PLEDGE_VIRTUE_A_WEEK)
        else -> stringResource(R.string.pledge_gives_virtue, given)
    }
    return Reward(0, virtue.fromPledgesInWeek(end.atZone(zone).toLocalDate()), given, words)
}

/** Whether [broken], which gives no rations anyway, would otherwise have given virtue. */
private fun lostVirtue(ledger: Ledger, broken: Pledge): Boolean =
    broken.rations == 0 && ledger.virtue.pledgeWouldGive(broken.virtue, broken.until, ZoneId.systemDefault()) > 0

/** With more rations than this, their number is written beside them. */
private const val COUNTED_AT_A_GLANCE = 3

/** How wide a stamp of a reward is, where there is room. */
private val REWARD_STAMP = 30.dp

/** A [reward] as a picture, in a box ruled with dashes, which is as high for every reward. */
@Composable
private fun Gives(reward: Reward) {
    val ink = MaterialTheme.colorScheme.primary
    val number = figures().copy(fontSize = 32.sp, lineHeight = 40.sp)
    // As high as the number is with the size of text on the phone, and no lower than a stamp.
    val high = with(LocalDensity.current) { maxOf(40.dp, number.lineHeight.toDp()) }
    Row(
        Modifier.fillMaxWidth().testTag("gives").clearAndSetSemantics { contentDescription = reward.words }
            .drawBehind {
                val dashes = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
                drawRect(ink, style = Stroke(2.dp.toPx(), pathEffect = dashes))
            }.padding(horizontal = 8.dp, vertical = 12.dp).height(high),
        Arrangement.spacedBy(if (reward.rations > 0) 4.dp else 12.dp, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        @Composable
        fun Number(words: String) = Text(words, color = ink, maxLines = 1, softWrap = false, style = number)

        if (reward.rations > 0) {
            // They share what the number leaves them.
            repeat(reward.rations) {
                LooseStamp(Stamp.CHALLENGE, Modifier.weight(1f, fill = false).widthIn(max = REWARD_STAMP))
            }
            if (reward.rations > COUNTED_AT_A_GLANCE) Number("${reward.rations}")
        } else {
            // The most that pledges earn in a week, those earned first.
            repeat(PLEDGE_VIRTUE_A_WEEK) {
                LeafPair(
                    when {
                        it < reward.earned -> Leaves.EARNED
                        it < reward.earned + reward.given -> Leaves.GIVEN
                        else -> Leaves.TO_COME
                    },
                )
            }
            if (reward.given > 0) Number("+${reward.given}")
        }
    }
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
    val ends = until(R.string.until_day_time, pledgeEnd(PLEDGE_FREE[free], PLEDGE_LENGTHS[lasting], now), now)
    val latest = until(R.string.until_day_time, pledgeEnd(PLEDGE_FREE[free], PLEDGE_LENGTHS.last(), now), now)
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

/** How the pledge that is going on stands: this hour of it, or the time left of a whole one. */
@Composable
private fun Standing(ledger: Ledger, going: Pledge, now: Instant) {
    val hour = ledger.pledgeHour(now)
    val rations = going.rations
    val rewards = when {
        going.broken && lostVirtue(ledger, going) -> stringResource(R.string.pledge_broken_virtue)
        rations == 0 -> null
        going.broken -> stringResource(R.string.pledge_broken)
        else -> pluralStringResource(R.plurals.pledge_at_end, rations, rations)
    }
    if (hour == null) {
        // As much room on both sides, so that it stays in the middle.
        Noted(stringResource(R.string.pledge_noted), Modifier.padding(horizontal = CLEAR_OF_RING).heightIn(min = RING))
        Large(timeLeft(Duration.between(now, going.until)))
        Typed(until(R.string.pledge_opens_day, going.until, now))
        Passed(going.from, going.until, now)
        rewards?.let { Small(it) }
        return
    }
    ThisHour(ledger.balance(now), going, hour)
    // When it ends comes last, below what it gives.
    Small(listOfNotNull(rewards, until(R.string.pledge_ends, going.until, now)).joinToString("\n"))
}

/**
 * The minutes that can be used in this [hour] of a pledge, with a [balance] of so
 * many, or those that were once they are all used, and the hour as a bar.
 */
@Composable
private fun ThisHour(balance: Int, going: Pledge, hour: PledgeHour) {
    val context = LocalContext.current
    val used = going.limit - hour.left
    val left = minOf(hour.left, balance)
    // Clear of the icon on the right, and as far in on the left.
    val beside = Modifier.padding(horizontal = CLEAR_OF_RING)
    // What the balance is short of what the hour still allows.
    val lacking = hour.left - left
    Column(Modifier.fillMaxWidth()) {
        // With no minutes, apps stay blocked when the next hour begins, so nothing is said of it.
        if (hour.left == 0 && balance > 0) {
            Large(stringResource(R.string.pledge_min_used, used), beside, smallUnit = true)
            Under(stringResource(R.string.pledge_apps_open, clockTime(context, hour.ends)))
        } else {
            Large(stringResource(R.string.pledge_min_left, left), beside, smallUnit = true)
            if (balance > 0) {
                Under(
                    // A pledge made before hours began on the clock has to say when this one ends.
                    if (hour.ends.atZone(ZoneId.systemDefault()).minute != 0) {
                        stringResource(R.string.pledge_this_hour_until, clockTime(context, hour.ends))
                    } else {
                        stringResource(R.string.pledge_this_hour)
                    },
                )
            }
        }
    }
    HourBar(
        used,
        going.free,
        stringResource(R.string.pledge_used, used),
        stringResource(R.string.pledge_pledged, going.free),
        lacking,
        when {
            balance == 0 -> stringResource(R.string.pledge_no_minutes)
            lacking > 0 -> stringResource(R.string.pledge_all_minutes)
            else -> null
        },
    )
}

/** What the large number of this hour is. */
@Composable
private fun Under(words: String) {
    Text(
        words,
        Modifier.fillMaxWidth().testTag("ends"),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
}

/** What a pledge that is going on gives, and when it ends. */
@Composable
private fun Small(words: String) {
    Quiet(words, Modifier.fillMaxWidth().testTag("standing words"), TextAlign.Center)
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
private fun Noted(words: String, modifier: Modifier = Modifier) {
    Text(words, modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
}

/**
 * A time, as large as the card has room for. With [smallUnit], what follows its
 * number is written smaller.
 */
@Composable
private fun Large(words: String, modifier: Modifier = Modifier, smallUnit: Boolean = false) {
    val large = figures().copy(fontSize = 56.sp)
    val written = buildAnnotatedString {
        append(words)
        if (smallUnit) addStyle(SpanStyle(fontSize = 0.6.em), words.indexOf(' '), words.length)
    }
    Text(
        written,
        modifier.fillMaxWidth().testTag("left"),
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
    val end = dayAndTime(LocalContext.current, pledgeEnd(free, length, now), now)
    val does = if (free == PLEDGE_FREE.last()) {
        stringResource(R.string.pledge_text_whole, end)
    } else {
        stringResource(R.string.pledge_text, end, freeMinutes(60 - free))
    }
    val reward = reward(ledger, free, length, now)
    AskDialog(
        title = stringResource(R.string.pledge_title, freeMinutes(free), length(length)),
        confirm = stringResource(R.string.pledge),
        close = close,
        destructive = true,
        act = pledge,
    ) {
        Text(does)
        Gives(reward)
        Text(stringResource(R.string.pledge_final))
    }
}

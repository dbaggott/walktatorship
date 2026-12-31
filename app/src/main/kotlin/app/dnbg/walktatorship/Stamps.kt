package app.dnbg.walktatorship

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.PERMITS
import app.dnbg.walktatorship.counting.STAMP_MINUTES
import app.dnbg.walktatorship.counting.Stamp
import app.dnbg.walktatorship.counting.challengesAreOpen
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.resting
import app.dnbg.walktatorship.counting.sacrificing
import app.dnbg.walktatorship.counting.shutUntil
import java.time.Duration
import java.time.Instant

// The rations, on their sheet of stamps, and the challenges that issue some.

private const val IN_A_ROW = 6

/** A stamp is a little higher than it is wide. */
private const val SHAPE = 0.76f

/** A stamp that is on its way off the sheet, from the box at [place]. */
data class Torn(val stamp: Stamp, val place: Int)

/** The colors of printed stamps. At night the same paper is dimmer, and the inks stay. */
private class Print(val paper: Color, val green: Color, val black: Color, val holes: Color)

@Composable
private fun print(): Print {
    val night = LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return if (night == Configuration.UI_MODE_NIGHT_YES) {
        Print(Color(0xFFBCB294), Color(0xFF1F5233), Color(0xFF15130F), Color(0xFF0F1F17))
    } else {
        Print(Color(0xFFF7EFD6), Color(0xFF2A6441), Color(0xFF1F1D17), Color(0xFFCDBF98))
    }
}

/** Where on the screen the Commonwealth is headed, counted in items from the top. */
const val COMMONWEALTH = 3

/** The sheet of stamps, the button to use one, the challenges and the pledge. */
@Composable
fun StampsScreen(
    ledger: Ledger,
    list: LazyListState,
    now: Instant,
    torn: Torn?,
    tornOff: () -> Unit,
    useStamp: () -> Unit,
    donate: () -> Unit,
    start: (Challenge) -> Unit,
    giveUp: () -> Unit,
    enforced: Boolean,
    rationed: Boolean,
    pledge: (Int, Duration) -> Unit,
) {
    // Why rations aren't accepted now, if they aren't.
    val refused = when {
        ledger.resting(now) != null -> R.string.no_stamps_in_rest
        ledger.shutUntil(now) != null -> R.string.no_stamps_in_pledge
        ledger.sacrificing(now) == null -> null
        ledger.pledging(now) != null -> R.string.no_stamps_in_pledge
        else -> R.string.no_stamps_in_sacrifice
    }
    LazyColumn(
        Modifier.fillMaxSize().testTag("stamps"),
        state = list,
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        item { Title(stringResource(R.string.stamps)) }
        item { Sheet(ledger.stamps, torn, tornOff) }
        item {
            Column(Modifier.padding(top = 12.dp), Arrangement.spacedBy(8.dp)) {
                Quiet(
                    if (refused != null) {
                        stringResource(refused)
                    } else {
                        stringResource(R.string.stamp_gives, STAMP_MINUTES)
                    },
                    Modifier.padding(start = 4.dp),
                )
                MainButton(
                    stringResource(R.string.use_stamp),
                    Modifier.fillMaxWidth().testTag("use"),
                    enabled = ledger.stamps.isNotEmpty() && refused == null,
                    act = useStamp,
                )
                // Also during a pledge, as it gives no screen time.
                SecondButton(
                    stringResource(R.string.donate_stamp),
                    Modifier.fillMaxWidth().testTag("donate"),
                    enabled = ledger.stamps.isNotEmpty(),
                    act = donate,
                )
            }
        }
        item { Heading(stringResource(R.string.common_wealth)) }
        item { PledgeCard(ledger, now, enforced, rationed, pledge) }
        item { Heading(stringResource(R.string.challenges)) }
        if (!ledger.challengesAreOpen) {
            item {
                Quiet(
                    stringResource(R.string.challenges_locked, stringResource(rank(PERMITS.size).title)),
                    Modifier.padding(start = 4.dp, bottom = 12.dp),
                )
            }
        }
        Challenge.entries.forEach { challenge ->
            item(key = challenge.name) {
                ChallengeCard(ledger, challenge, now, { start(challenge) }, giveUp)
            }
        }
    }
}

/**
 * A perforated sheet of stamps, six to a row, with empty boxes to complete the
 * last row. [torn] is drawn over its old box as it comes off.
 */
@Composable
private fun Sheet(stamps: List<Stamp>, torn: Torn?, tornOff: () -> Unit) {
    val print = print()
    val count = stamps.size
    val label = pluralStringResource(R.plurals.stamps, count, count)
    val taken = maxOf(count, torn?.let { it.place + 1 } ?: 0)
    val rows = maxOf(1, (taken + IN_A_ROW - 1) / IN_A_ROW)
    Column(Modifier.fillMaxWidth().testTag("sheet").semantics { contentDescription = label }) {
        for (row in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (column in 0 until IN_A_ROW) {
                    val place = row * IN_A_ROW + column
                    Box(Modifier.weight(1f).aspectRatio(SHAPE)) {
                        Perforated(print) {
                            stamps.getOrNull(place)?.let { RationStamp(it, serial(place), print) }
                        }
                        if (torn?.place == place) Tearing(torn, print, tornOff)
                    }
                }
            }
        }
    }
}

/** The letter printed on a stamp: one for each row of the sheet. */
private fun serial(place: Int) = 'A' + place / IN_A_ROW % 26

/** A box of the sheet, with the row of holes around it. */
@Composable
private fun Perforated(print: Print, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(print.paper).drawWithContent {
            drawContent()
            // Holes along every side, half of each, so that two boxes make whole ones.
            val radius = 1.75.dp.toPx()
            for (i in 0..6) {
                val x = size.width * i / 6
                drawCircle(print.holes, radius, Offset(x, 0f))
                drawCircle(print.holes, radius, Offset(x, size.height))
            }
            for (i in 1..7) {
                val y = size.height * i / 8
                drawCircle(print.holes, radius, Offset(0f, y))
                drawCircle(print.holes, radius, Offset(size.width, y))
            }
        }.padding(3.dp),
    ) { content() }
}

/** A ration stamp by itself, off the sheet, on its paper. */
@Composable
fun LooseStamp(stamp: Stamp, modifier: Modifier = Modifier) {
    val print = print()
    Box(modifier.aspectRatio(SHAPE).background(print.paper).padding(1.5.dp)) { RationStamp(stamp, 'A', print) }
}

/** The stamp that was just used, falling off the sheet. */
@Composable
private fun Tearing(torn: Torn, print: Print, tornOff: () -> Unit) {
    val fall = remember(torn) { Animatable(0f) }
    LaunchedEffect(torn) {
        fall.animateTo(1f, tween(600, easing = FastOutLinearInEasing))
        tornOff()
    }
    Box(
        Modifier.fillMaxSize().testTag("torn").graphicsLayer {
            translationY = fall.value * size.height * 1.4f
            translationX = fall.value * size.width * 0.3f
            rotationZ = fall.value * 35f
            alpha = 1f - fall.value * fall.value
        },
    ) {
        Perforated(print) { RationStamp(torn.stamp, serial(torn.place), print) }
    }
}

/** Text on a stamp keeps its size relative to the stamp, whatever the size of text on the phone. */
@Composable
private fun Lettering(text: String, height: Dp, color: Color, font: FontFamily) {
    val size = with(LocalDensity.current) { height.toSp() }
    Text(
        text,
        color = color,
        maxLines = 1,
        softWrap = false,
        style = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = size, lineHeight = size * 1.1f),
    )
}

/**
 * Green for a permit: footprints between ruled edges, above a serial letter and
 * "30". Black for a challenge: "30" and "SCREEN" on their side.
 */
@Composable
private fun RationStamp(stamp: Stamp, serial: Char, print: Print) {
    val green = stamp == Stamp.PERMIT
    val ink = if (green) print.green else print.black
    val label = stringResource(if (green) R.string.green_stamp else R.string.black_stamp, STAMP_MINUTES)
    BoxWithConstraints(
        Modifier.fillMaxSize().testTag(if (green) "green stamp" else "black stamp")
            .clearAndSetSemantics { contentDescription = label }
            .border(1.5.dp, ink).padding(2.5.dp).border(0.75.dp, ink),
    ) {
        val wide = maxWidth
        val high = maxHeight
        if (green) {
            Column(
                Modifier.fillMaxSize().padding(vertical = high * 0.03f),
                Arrangement.SpaceEvenly,
                Alignment.CenterHorizontally,
            ) {
                Rules(ink)
                Icon(painterResource(R.drawable.ic_walk), null, Modifier.size(wide * 0.6f), tint = ink)
                Rules(ink)
                Row(horizontalArrangement = Arrangement.spacedBy(wide * 0.1f), verticalAlignment = Alignment.Bottom) {
                    Lettering("$serial", wide * 0.24f, ink, FontFamily.Serif)
                    Lettering("$STAMP_MINUTES", wide * 0.3f, ink, FontFamily.Serif)
                }
            }
        } else {
            // Laid out as wide as the stamp is high, and then turned.
            Column(
                Modifier.align(Alignment.Center).requiredWidth(high).rotate(-90f),
                Arrangement.Center,
                Alignment.CenterHorizontally,
            ) {
                Lettering("$STAMP_MINUTES", wide * 0.46f, ink, FontFamily.Serif)
                Lettering(stringResource(R.string.screen), wide * 0.22f, ink, FontFamily.SansSerif)
            }
        }
    }
}

@Composable
private fun Rules(ink: Color) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 3.dp), Arrangement.spacedBy(1.5.dp)) {
        repeat(2) { Box(Modifier.fillMaxWidth().height(0.75.dp).background(ink)) }
    }
}

package app.dnbg.walktatorship

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import app.dnbg.walktatorship.counting.LAUREL_STEPS

// The laurel of virtue around the pin of the rank held. It is drawn in the units
// of the pins, which are 48 wide, from the middle of the pin.

private const val PIN_UNITS = 48f
private const val WIDE = 74f
private const val HIGH = 68f

/** How wide the room of a pair of leaves on its own is, in the same units. */
private const val PAIR_WIDE = 36f

/** The leaves of the left side, from the bottom up: from the stalk to the tip. The right side mirrors them. */
private val LEAVES = listOf(
    Offset(-0.4f, 29f) to Offset(-18f, 31.2f),
    Offset(-12.6f, 26.2f) to Offset(-29.8f, 20f),
    Offset(-22f, 18.4f) to Offset(-35.8f, 6f),
    Offset(-27.8f, 7.2f) to Offset(-35.3f, -9.2f),
    Offset(-28.4f, -5.6f) to Offset(-27.8f, -23f),
    Offset(-23.6f, -16.6f) to Offset(-15.2f, -32.4f),
)

/** The colors of the leaves, of their edges while green and once brass, and of the outline of those to come. */
private class Leafage(val green: Color, val edge: Color, val brassEdge: Color, val toCome: Color)

private val GOLD = Color(0xFFF0C94F)
private val BRASS = Color(0xFFEFC958)
private val BRASS_VEIN = Color(0xFF8D6D25)

private val BY_DAY = Leafage(Color(0xFF33704A), Color(0xFF17402A), Color(0xFF23563A), Color(0xFFBCB18B))
private val BY_NIGHT = Leafage(Color(0xFF326F49), Color(0xFF9DC7A4), Color(0xFF4F9A6B), Color(0xFF567560))

/** How wide the room of a laurel is around a pin of [pin]. */
fun laurelWidth(pin: Dp): Dp = pin * (WIDE / PIN_UNITS)

/** And how high. */
fun laurelHeight(pin: Dp): Dp = pin * (HIGH / PIN_UNITS)

/**
 * The pin of [rank] with a laurel that has grown [step] of its steps. The leaves
 * still to grow are outlined, so that it has its full size from the start.
 *
 * What is [drawn] can differ for a while from the [step] that is said: it is how
 * much of each step shows, from 0 to 1, counted from 0. It is asked while drawing.
 */
@Composable
fun LaurelPin(
    rank: Rank,
    step: Int,
    pin: Dp,
    modifier: Modifier = Modifier,
    drawn: (Int) -> Float = { if (it < step) 1f else 0f },
) {
    val said = if (step == 0) {
        stringResource(R.string.laurel_none)
    } else {
        stringResource(R.string.laurel_grown, step, LAUREL_STEPS)
    }
    val colors = if (isSystemInDarkTheme()) BY_NIGHT else BY_DAY
    Box(
        modifier.size(laurelWidth(pin), laurelHeight(pin)).testTag("laurel")
            .semantics { contentDescription = said },
        Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) { laurel(drawn, colors) }
        Pin(rank, Modifier.size(pin))
    }
}

/** A pair of leaves of virtue: earned before now, about to be given, or neither. */
enum class Leaves { EARNED, GIVEN, TO_COME }

/** Two leaves of the laurel on their own, side by side. Those [earned][Leaves.EARNED] are faded, with a tick. */
@Composable
fun LeafPair(leaves: Leaves, modifier: Modifier = Modifier) {
    val colors = if (isSystemInDarkTheme()) BY_NIGHT else BY_DAY
    val faded = if (leaves == Leaves.EARNED) 0.5f else 1f
    Box(modifier.size(48.dp, 24.dp), Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val unit = size.width / PAIR_WIDE
            scale(unit, unit, center) {
                for (side in listOf(1f, -1f)) {
                    leaf(
                        center + Offset(0f, 2f),
                        center + Offset(17f * side, -2f),
                        fill = if (leaves == Leaves.TO_COME) Color.Transparent else colors.green.copy(alpha = faded),
                        edge = if (leaves == Leaves.TO_COME) colors.toCome else colors.edge.copy(alpha = faded),
                        border = if (leaves == Leaves.TO_COME) 1f else 0.7f,
                        vein = Color.Transparent,
                    )
                }
            }
        }
        if (leaves == Leaves.EARNED) {
            Icon(
                painterResource(R.drawable.ic_check),
                null,
                Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * A pair of leaves grows with each of the first steps, then gets its veins, and
 * then turns brass. Of a pair that is still to grow, only the outline shows. A
 * step that [shows] in part is between the two looks.
 */
private fun DrawScope.laurel(shows: (Int) -> Float, colors: Leafage) {
    val unit = size.width / WIDE
    val middle = center
    scale(unit, unit, middle) {
        LEAVES.forEachIndexed { pair, (stalk, tip) ->
            val grown = shows(pair)
            val veined = shows(LEAVES.size + pair)
            val brass = shows(2 * LEAVES.size + pair)
            for (side in listOf(1f, -1f)) {
                leaf(
                    middle + Offset(stalk.x * side, stalk.y),
                    middle + Offset(tip.x * side, tip.y),
                    fill = lerp(colors.green, BRASS, brass).copy(alpha = grown),
                    edge = lerp(lerp(colors.toCome, colors.edge, grown), colors.brassEdge, brass),
                    border = lerp(0.7f, 1.7f, brass),
                    vein = lerp(GOLD, BRASS_VEIN, brass).copy(alpha = maxOf(veined, brass)),
                )
            }
        }
    }
}

private fun DrawScope.leaf(stalk: Offset, tip: Offset, fill: Color, edge: Color, border: Float, vein: Color) {
    val along = tip - stalk
    val across = Offset(-along.y, along.x) / along.getDistance()
    // How far out the curves are pulled. A leaf is three quarters of this to each side.
    val bulge = across * 4.9f
    val first = stalk + along * 0.22f
    val second = tip - along * 0.28f
    val outline = Path().apply {
        moveTo(stalk.x, stalk.y)
        (first + bulge).let { a -> (second + bulge).let { b -> cubicTo(a.x, a.y, b.x, b.y, tip.x, tip.y) } }
        (second - bulge).let { a -> (first - bulge).let { b -> cubicTo(a.x, a.y, b.x, b.y, stalk.x, stalk.y) } }
        close()
    }
    if (fill.alpha > 0f) drawPath(outline, fill)
    drawPath(outline, edge, style = Stroke(border, join = StrokeJoin.Round))
    if (vein.alpha == 0f) return
    drawLine(vein, stalk + along * 0.08f, stalk + along * 0.9f, 1.1f, StrokeCap.Round)
    for (part in listOf(0.3f, 0.54f)) {
        val from = stalk + along * part
        for (side in listOf(1f, -1f)) {
            drawLine(vein, from, from + along * 0.15f + across * (2.3f * side), 0.8f, StrokeCap.Round)
        }
    }
}

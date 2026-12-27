package app.dnbg.walktatorship

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.Duration

/** The meter is full at this many minutes, always, so that a longer bar means more time. */
private const val FULL_METER = 120

private val BAR_WIDTH = 8.dp

/** The least height of the scale, so that one short walk doesn't fill the timeline. */
private const val LEAST_SCALE = 60

@Composable
fun Meter(balance: Int) {
    val full = (balance.toFloat() / FULL_METER).coerceAtMost(1f)
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().height(20.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .progressSemantics(full)
                .testTag("meter"),
        ) {
            Box(Modifier.fillMaxWidth(full).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
        }
        Text(
            stringResource(R.string.meter_full),
            Modifier.align(Alignment.End).padding(top = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun WalkTimeline(timeline: Timeline) {
    val live = MaterialTheme.colorScheme.primary
    val soon = if (isSystemInDarkTheme()) Color(0xFFFFA04D) else Color(0xFFE06C00)
    val gone = MaterialTheme.colorScheme.outline
    val words = MaterialTheme.colorScheme.onSurfaceVariant
    val small = MaterialTheme.typography.labelSmall
    val description = pluralStringResource(R.plurals.timeline_description, timeline.lost, timeline.lost)

    BoxWithConstraints(Modifier.fillMaxWidth().testTag("timeline").semantics { contentDescription = description }) {
        // A bar's left edge marks its place, so the last one still fits at "now".
        val lineAt = (maxWidth - BAR_WIDTH) * timeline.place(Duration.ZERO)
        Column {
            Box(Modifier.fillMaxWidth().height(120.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val width = BAR_WIDTH.toPx()
                    val lefts = timeline.bars.map { (size.width - width) * timeline.place(it.timeLeft) }
                    val bases = stack(lefts, timeline.bars.map { it.earned }, width)
                    val tallest = timeline.bars.indices.maxOfOrNull { bases[it] + timeline.bars[it].earned } ?: 0
                    // The top is left free for what was lost.
                    val perMinute = (size.height - 36.dp.toPx()) / maxOf(tallest, LEAST_SCALE)
                    val floor = size.height - 1.dp.toPx()

                    drawLine(gone, Offset(0f, floor), Offset(size.width, floor), 1.dp.toPx())
                    drawLine(words, Offset(lineAt.toPx(), 0f), Offset(lineAt.toPx(), size.height), 2.dp.toPx())

                    timeline.bars.forEachIndexed { i, bar ->
                        val color = when (bar.state) {
                            BarState.LIVE -> live
                            BarState.SOON -> soon
                            BarState.RAN_OUT -> gone
                        }
                        // A bar on top of another leaves a gap, so that they don't look like one walk.
                        val gap = if (bases[i] > 0) 2.dp.toPx() else 0f
                        val height = maxOf(bar.earned * perMinute - gap, 4.dp.toPx())
                        val bottom = floor - bases[i] * perMinute - 1.dp.toPx() - gap
                        val filled = height * bar.unused / bar.earned
                        drawRect(color, Offset(lefts[i], bottom - filled), Size(width, filled))
                        // The outline stays where minutes were used, hollow.
                        val edge = 1.5.dp.toPx()
                        drawRect(
                            color,
                            Offset(lefts[i] + edge / 2, bottom - height + edge / 2),
                            Size(width - edge, height - edge),
                            style = Stroke(edge),
                        )
                    }
                }
                if (timeline.lost > 0) {
                    Text(
                        stringResource(R.string.lost, timeline.lost),
                        Modifier.width(lineAt).testTag("lost"),
                        style = small,
                        color = words,
                        textAlign = TextAlign.Center,
                    )
                }
                if (timeline.bars.isEmpty()) {
                    Text(
                        stringResource(R.string.timeline_empty),
                        Modifier.align(Alignment.Center).padding(horizontal = 48.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = words,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Box(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                // Centred under the line.
                Box(Modifier.offset(x = lineAt - 32.dp).width(64.dp), Alignment.Center) {
                    Text(stringResource(R.string.runs_out), style = small, color = words)
                }
                Text(stringResource(R.string.now), Modifier.align(Alignment.CenterEnd), style = small, color = words)
            }
        }
    }
}

/**
 * How high above the floor each bar starts. Walks close in time would hide each
 * other, so such a bar goes on top of those it would cover.
 */
private fun stack(lefts: List<Float>, heights: List<Int>, width: Float): List<Int> {
    val bases = mutableListOf<Int>()
    for (i in lefts.indices) {
        var base = 0
        (0 until i).filter { lefts[i] - lefts[it] < width }.sortedBy { bases[it] }.forEach {
            if (base + heights[i] > bases[it]) base = maxOf(base, bases[it] + heights[it])
        }
        bases += base
    }
    return bases
}

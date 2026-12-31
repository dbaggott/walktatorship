package app.dnbg.walktatorship

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Source
import java.time.Duration
import kotlin.math.roundToInt

private val BAR_WIDTH = 5.dp

/** The least room between the numbers of two days. */
private val BETWEEN_DAYS = 6.dp

/** The height of the bars. */
private val HEIGHT = 64.dp

/** The least height of the scale, so that one short walk doesn't fill the timeline. */
private const val LEAST_SCALE = 60

@Composable
fun WalkTimeline(timeline: Timeline) {
    val color = MaterialTheme.colorScheme.primary
    val words = MaterialTheme.colorScheme.onSurfaceVariant
    val floorLine = MaterialTheme.colorScheme.outlineVariant
    val stamps = timeline.bars.count { it.source == Source.STAMP }
    val description = listOfNotNull(
        stringResource(R.string.timeline_description),
        stringResource(R.string.timeline_start).takeIf { timeline.bars.any { it.source == Source.START } },
        pluralStringResource(R.plurals.timeline_stamps, stamps, stamps).takeIf { stamps > 0 },
    ).joinToString(" ")

    Column(Modifier.fillMaxWidth().testTag("timeline").semantics { contentDescription = description }) {
        // Higher if the words for an empty one need it.
        Box(Modifier.fillMaxWidth().heightIn(min = HEIGHT)) {
            Canvas(Modifier.matchParentSize()) {
                val width = BAR_WIDTH.toPx()
                val bars = timeline.bars
                val lefts = bars.map { (size.width - width) * timeline.place(it.timeLeft) }
                val bases = stack(lefts, bars.map { it.earned }, width)
                val floor = size.height - 1.dp.toPx()
                val perMinute = bars.indices.minOfOrNull {
                    (floor - 4.dp.toPx()) / maxOf(bases[it] + bars[it].earned, LEAST_SCALE)
                } ?: 0f

                drawLine(floorLine, Offset(0f, floor), Offset(size.width, floor), 1.dp.toPx())

                bars.forEachIndexed { i, bar ->
                    // A bar on top of another leaves a gap, so that they don't look like one walk.
                    val gap = if (bases[i] > 0) 2.dp.toPx() else 0f
                    val height = maxOf(bar.earned * perMinute - gap, 4.dp.toPx())
                    val bottom = floor - bases[i] * perMinute - 1.dp.toPx() - gap
                    val filled = height * bar.unused / bar.earned
                    // Square, as everything on paper.
                    val corner = CornerRadius.Zero
                    val whole = Rect(Offset(lefts[i], bottom - height), Size(width, height))
                    clipPath(Path().apply { addRoundRect(RoundRect(whole, corner)) }) {
                        drawRect(color, Offset(lefts[i], bottom - filled), Size(width, filled))
                    }
                    // The outline stays where minutes were used, hollow.
                    val edge = 1.dp.toPx()
                    drawRoundRect(
                        color,
                        Offset(lefts[i] + edge / 2, bottom - height + edge / 2),
                        Size(width - edge, height - edge),
                        corner,
                        style = Stroke(edge),
                    )
                }
            }
            if (timeline.bars.isEmpty()) {
                Text(
                    stringResource(R.string.timeline_empty),
                    Modifier.align(Alignment.Center),
                    // Hyphenated, as larger text has words that are wider than half of the form.
                    style = MaterialTheme.typography.bodyMedium.copy(hyphens = Hyphens.Auto),
                    color = words,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Days(timeline)
    }
}

/**
 * "now", "1 day", "2", "3", "4 days", each under where a bar with that long left stands. Where they
 * would run into each other, only every second is there, or every third, and so on.
 */
@Composable
private fun Days(timeline: Timeline) {
    val last = timeline.ahead.toDays().toInt()
    Layout(
        content = {
            for (day in 0..last) {
                Text(
                    when (day) {
                        0 -> stringResource(R.string.now)
                        1, last -> pluralStringResource(R.plurals.days, day, day)
                        else -> "$day"
                    },
                    style = MaterialTheme.typography.labelSmall.typed(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    ) { labels, constraints ->
        val placed = labels.map { it.measure(constraints.copy(minWidth = 0)) }
        val width = constraints.maxWidth
        val bar = BAR_WIDTH.toPx()
        val lefts = placed.mapIndexed { day, label ->
            val middle = bar / 2 + (width - bar) * timeline.place(Duration.ofDays(day.toLong()))
            (middle - label.width / 2).roundToInt().coerceIn(0, maxOf(width - label.width, 0))
        }
        val gap = BETWEEN_DAYS.roundToPx()
        fun clear(a: Int, b: Int) = lefts[a] + placed[a].width + gap <= lefts[b]
        // The first and the last are always there, and of those between, the ones clear of the last.
        val named = (1..maxOf(last, 1)).asSequence()
            .map { step -> ((0 until last step step).filter { it == 0 || clear(it, last) } + last) }
            .first { days -> days.size <= 2 || days.zipWithNext().all { (a, b) -> clear(a, b) } }
        layout(width, placed.maxOf { it.height }) {
            named.forEach { placed[it].place(lefts[it], 0) }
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

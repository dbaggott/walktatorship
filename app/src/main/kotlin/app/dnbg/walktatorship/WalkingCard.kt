package app.dnbg.walktatorship

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.FEWEST_DAYS
import app.dnbg.walktatorship.counting.Meter
import app.dnbg.walktatorship.counting.Walking
import java.text.NumberFormat
import java.util.Locale

/** Today's walking on three meters, each with its goal and the past days that it is from. */
@Composable
fun WalkingCard(walking: Walking, modifier: Modifier = Modifier) {
    Form(modifier.testTag("walking"), spacing = 12.dp) {
        FlowRow(
            Modifier.fillMaxWidth(),
            Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.todays_walking),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            if (walking.allMet) {
                RubberStamp(
                    stringResource(R.string.exemplary),
                    MaterialTheme.colorScheme.primary,
                    Modifier.padding(end = 4.dp),
                )
            }
        }
        MeterView(R.string.meter_minutes, walking.minutes, "minutes")
        MeterView(R.string.meter_steps, walking.steps, "steps")
        MeterView(R.string.meter_longest, walking.longest, "longest")
        Key(goals = listOf(walking.minutes, walking.steps, walking.longest).any { it.goal != null })
        Text(line(walking.minutes), style = MaterialTheme.typography.bodyMedium)
    }
}

/** What is said below the meters, which goes by the minutes walked. */
@Composable
private fun line(minutes: Meter): String {
    val goal = minutes.goal
    return when {
        goal == null -> stringResource(R.string.goal_later, minutes.past.size, FEWEST_DAYS)
        minutes.beyond -> stringResource(R.string.walking_beyond)
        minutes.met -> stringResource(R.string.walking_met)
        minutes.today == 0 -> stringResource(R.string.walking_none)
        else -> (goal.from - minutes.today).let { pluralStringResource(R.plurals.walking_to_go, it, it) }
    }
}

private fun number(value: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(value)

/** The name, today's number and how it stands, above the bar and the dots. A screen reader says it in one. */
@Composable
private fun MeterView(name: Int, meter: Meter, tag: String) {
    val title = stringResource(name)
    val range = meter.goal?.let { stringResource(R.string.goal_range, number(it.from), number(it.to)) }
    val status = when {
        range == null -> stringResource(R.string.days_of, meter.past.size, FEWEST_DAYS)
        meter.beyond -> stringResource(R.string.goal_beyond)
        meter.met -> stringResource(R.string.goal_met)
        else -> range
    }
    val spoken = when {
        range == null -> stringResource(R.string.meter_no_goal, title, number(meter.today), meter.past.size, FEWEST_DAYS)
        meter.beyond -> stringResource(R.string.meter_beyond, title, number(meter.today), range)
        meter.met -> stringResource(R.string.meter_met, title, number(meter.today), range)
        else -> stringResource(R.string.meter_not_met, title, number(meter.today), range)
    }
    val colors = MaterialTheme.colorScheme
    Column(Modifier.testTag("meter $tag").clearAndSetSemantics { contentDescription = spoken }) {
        Ends({ Text(title, Modifier.padding(bottom = 3.dp), style = MaterialTheme.typography.titleMedium) }) {
            Row(verticalAlignment = Alignment.Bottom) {
                val ink = if (meter.met) colors.primary else colors.onSurfaceVariant
                if (meter.met) {
                    Icon(painterResource(R.drawable.ic_check), null, Modifier.padding(bottom = 5.dp).size(13.dp), ink)
                }
                val small = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp)
                Text(
                    status,
                    Modifier.padding(start = 2.dp, end = 5.dp, bottom = 4.dp),
                    color = ink,
                    style = if (meter.met) small.copy(fontWeight = FontWeight.Bold) else small,
                )
                Text(number(meter.today), color = colors.primary, style = MaterialTheme.typography.headlineSmall)
            }
        }
        Bar(meter)
        Dots(meter)
    }
}

/**
 * [start] at the left and [end] at the right, on one line if they fit, and
 * otherwise [end] below, so that no number is broken or cut off.
 */
@Composable
private fun Ends(start: @Composable () -> Unit, end: @Composable () -> Unit) {
    Layout(listOf(start, end), Modifier.fillMaxWidth()) { (starts, ends), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val first = starts.first().measure(loose)
        val last = ends.first().measure(loose)
        val width = constraints.maxWidth
        val oneLine = first.width + 6.dp.roundToPx() + last.width <= width
        val height = if (oneLine) maxOf(first.height, last.height) else first.height + last.height
        layout(width, height) {
            first.place(0, if (oneLine) height - first.height else 0)
            last.place(width - last.width, height - last.height)
        }
    }
}

/** The track, the goal as a zone on it, and today over both, thinner so that the zone shows around it. */
@Composable
private fun Bar(meter: Meter) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    val zone = goalColor()
    Canvas(Modifier.fillMaxWidth().padding(top = 2.dp).height(26.dp)) {
        fun across(value: Int) = (value / meter.scale).coerceAtMost(1f) * size.width
        fun strip(from: Float, to: Float, height: Float, color: Color) =
            drawRect(color, Offset(from, (size.height - height) / 2), Size(to - from, height))
        strip(0f, size.width, 16.dp.toPx(), track)
        meter.goal?.let { strip(across(it.from), across(it.to), size.height, zone) }
        strip(0f, across(meter.today), 10.dp.toPx(), fill)
    }
}

/** A dot for each past day, and an arrow at the end for those that are past the scale. */
@Composable
private fun Dots(meter: Meter) {
    val ink = pastColor()
    Canvas(Modifier.fillMaxWidth().padding(top = 3.dp).height(8.dp)) {
        val radius = 3.5.dp.toPx()
        meter.past.filter { it <= meter.scale }.forEach {
            val x = (it / meter.scale * size.width).coerceIn(radius, size.width - radius)
            drawCircle(ink, radius, Offset(x, size.height / 2))
        }
        if (meter.past.any { it > meter.scale }) arrow(ink)
    }
}

private fun DrawScope.arrow(ink: Color) {
    val path = Path().apply {
        moveTo(size.width - 6.dp.toPx(), 0f)
        lineTo(size.width, size.height / 2)
        lineTo(size.width - 6.dp.toPx(), size.height)
        close()
    }
    drawPath(path, ink)
}

/** Faint, so that days on top of each other show as darker. */
@Composable
private fun pastColor() = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)

/** What the colors stand for. A screen reader has no use for it. */
@Composable
private fun Key(goals: Boolean) {
    FlowRow(Modifier.fillMaxWidth().clearAndSetSemantics {}, Arrangement.spacedBy(14.dp)) {
        KeyEntry(R.string.key_today, MaterialTheme.colorScheme.primary, RectangleShape)
        if (goals) KeyEntry(R.string.key_goal, goalColor(), RectangleShape)
        KeyEntry(R.string.key_past, pastColor(), CircleShape)
    }
}

@Composable
private fun KeyEntry(name: Int, color: Color, shape: Shape) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.padding(end = 6.dp).size(12.dp).background(color, shape))
        Quiet(stringResource(name))
    }
}

package app.dnbg.walktatorship

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.ATTENDANCE_WEEKS
import app.dnbg.walktatorship.counting.Outing
import app.dnbg.walktatorship.counting.Period
import app.dnbg.walktatorship.counting.Record
import app.dnbg.walktatorship.counting.Span
import app.dnbg.walktatorship.counting.average
import app.dnbg.walktatorship.counting.beforeNoon
import app.dnbg.walktatorship.counting.calendar
import app.dnbg.walktatorship.counting.hoursShown
import app.dnbg.walktatorship.counting.minutesIn
import app.dnbg.walktatorship.counting.on
import app.dnbg.walktatorship.counting.onTheClock
import app.dnbg.walktatorship.counting.shade
import app.dnbg.walktatorship.counting.tenures
import app.dnbg.walktatorship.counting.timed
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as NameStyle
import java.util.Locale
import kotlin.math.ceil

// The six reports.

private fun written(pattern: String, day: LocalDate): String =
    DateTimeFormatter.ofPattern(pattern, Locale.US).format(day)

/** "12 Oct", with the year if it isn't this one. */
private fun short(day: LocalDate, today: LocalDate): String =
    written(if (day.year == today.year) "d MMM" else "d MMM yyyy", day)

private fun DayOfWeek.called(style: NameStyle = NameStyle.FULL): String = getDisplayName(style, Locale.US)

@Composable
private fun labelStyle(): TextStyle =
    MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)

/** Where [text] goes with its middle at [x], kept within the sides. */
private fun DrawScope.placed(measurer: TextMeasurer, text: String, style: TextStyle, x: Float, y: Float): Rect {
    val measured = measurer.measure(text, style).size
    val left = (x - measured.width / 2f).coerceIn(0f, maxOf(0f, size.width - measured.width))
    return Rect(Offset(left, y), Size(measured.width.toFloat(), measured.height.toFloat()))
}

/** Writes each of these that doesn't run into one written before it, so put the ones that matter first. */
private fun DrawScope.writeApart(
    measurer: TextMeasurer,
    style: TextStyle,
    y: Float,
    texts: List<Pair<String, Float>>,
) {
    val taken = mutableListOf<Rect>()
    texts.forEach { (text, x) ->
        val place = placed(measurer, text, style, x, y)
        if (taken.none { it.inflate(3.dp.toPx()).overlaps(place) }) {
            drawText(measurer, text, place.topLeft, style, softWrap = false)
            taken += place
        }
    }
}

// Upright bars and dots.

/** How high the tallest bar or dot can be. */
private val PLOT = 130.dp
private val PIN = 22.dp
private val DOT = 6.dp

/** A round number to rule lines at, so that there are at most 3 up to [most]. */
private fun ruledEvery(most: Int): Int {
    var tens = 10
    while (true) {
        for (step in listOf(tens, 2 * tens, 5 * tens)) if (most <= 3 * step) return step
        tens *= 10
    }
}

/**
 * A bar, or with [dots] a dot, for each of [values], with its [labels] below:
 * every [every]th, counted from the first with [fromFirst] and otherwise from
 * the last. [spoken] says each in words. [ruled] draws lines with their numbers.
 * [over] has words to write above some, and [pins] drawables to put there.
 */
@Composable
private fun Columns(
    values: List<Int>,
    labels: List<String>,
    spoken: List<String>,
    picked: Int?,
    pick: (Int) -> Unit,
    every: Int,
    fromFirst: Boolean = false,
    dots: Boolean = false,
    ruled: Boolean = false,
    over: Map<Int, String> = emptyMap(),
    pins: Map<Int, List<Int>> = emptyMap(),
) {
    val colors = MaterialTheme.colorScheme
    val style = labelStyle()
    val measurer = rememberTextMeasurer()
    val painters = pins.values.flatten().distinct().associateWith { painterResource(it) }
    val density = LocalDensity.current
    val line = with(density) { measurer.measure("0", style).size.height.toDp() }
    val most = values.maxOrNull() ?: 0
    val step = ruledEvery(most)
    val top = if (ruled) step * maxOf(2, ceil(most / step.toDouble()).toInt()) else maxOf(most, 1)
    val axis = if (ruled) with(density) { measurer.measure("$top", style).size.width.toDp() } + 6.dp else 0.dp
    val stack = pins.values.maxOfOrNull { it.size } ?: 0
    val above = maxOf(PIN * stack + 2.dp, if (over.isEmpty()) 0.dp else line + 2.dp, line / 2) +
        (if (dots) DOT else 0.dp)
    val height = above + PLOT + 6.dp + line
    Box(Modifier.fillMaxWidth().height(height)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val plotWidth = size.width - axis.toPx()
            val floor = (above + PLOT).toPx()
            val slot = plotWidth / values.size
            fun middle(index: Int) = slot * (index + 0.5f)
            fun level(value: Int) = floor - PLOT.toPx() * value / top
            val rules = if (ruled) (0..top step step).toList() else listOf(0)
            rules.forEach { value ->
                drawLine(colors.outlineVariant, Offset(0f, level(value)), Offset(plotWidth, level(value)), 1.dp.toPx())
                if (ruled) {
                    val text = measurer.measure("$value", style)
                    drawText(text, topLeft = Offset(plotWidth + 6.dp.toPx(), level(value) - text.size.height / 2f))
                }
            }
            values.forEachIndexed { index, value ->
                val ink = if (picked == null || picked == index) colors.primary else colors.primary.copy(alpha = 0.35f)
                if (value > 0 && dots) {
                    val dot = Offset(middle(index), level(value))
                    drawLine(colors.outlineVariant, dot, Offset(dot.x, floor), 1.dp.toPx())
                    drawCircle(ink, DOT.toPx(), dot)
                } else if (value > 0) {
                    val at = Offset(middle(index) - slot * 0.4f, level(value))
                    drawRect(ink, at, Size(slot * 0.8f, floor - level(value)))
                }
                val tip = level(value) - if (dots) DOT.toPx() else 0f
                over[index]?.let { text ->
                    val place = placed(measurer, text, style, middle(index), tip - line.toPx() - 2.dp.toPx())
                    drawText(measurer, text, place.topLeft, style, softWrap = false)
                }
                // No wider than a bar's place, so that neighbors stay apart.
                val pin = minOf(PIN.toPx(), slot)
                pins[index].orEmpty().forEachIndexed { number, drawable ->
                    translate(middle(index) - pin / 2, tip - 2.dp.toPx() - pin * (number + 1)) {
                        with(painters.getValue(drawable)) { draw(Size(pin, pin)) }
                    }
                }
            }
            val named = labels.indices.filter { (if (fromFirst) it else labels.lastIndex - it) % every == 0 }
            writeApart(
                measurer,
                style,
                floor + 6.dp.toPx(),
                (if (fromFirst) named else named.reversed()).map { labels[it] to middle(it) },
            )
        }
        // Over each, what is tapped, and what a screen reader reads.
        Row(Modifier.fillMaxWidth().height(height).padding(end = axis)) {
            values.indices.forEach { index ->
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .testTag("column $index")
                        .selectable(picked == index, role = Role.Button) { pick(index) }
                        .semantics { contentDescription = spoken[index] },
                )
            }
        }
    }
}

private fun DrawScope.smallBars(values: List<Int>, ink: Color) {
    val most = maxOf(values.maxOrNull() ?: 0, 1)
    val slot = size.width / values.size
    values.forEachIndexed { index, value ->
        val high = size.height * value / most
        drawRect(ink, Offset(slot * index + slot * 0.1f, size.height - high), Size(slot * 0.8f, high))
    }
}

/** The index of the span that starts on the day that was picked. */
private fun List<Span>.pickedBy(key: Long?): Int? =
    indexOfFirst { it.start.toEpochDay() == key }.takeIf { it >= 0 }

@Composable
private fun spanName(span: Span, period: Period, today: LocalDate): String = when (period) {
    Period.DAY -> stringResource(R.string.on_day, written("EEE d MMM", span.start))
    Period.WEEK -> stringResource(R.string.in_week, short(span.start, today))
    Period.MONTH -> stringResource(R.string.in_month, written("MMMM", span.start))
}

private fun Record.pickOf(span: Span, name: String) =
    Pick(name, between(span.start, span.end), promotedIn(span.start, span.end))

@Composable
private fun spanPick(record: Record, period: Period, key: Long): Pick? {
    val spans = period.spans(record.today)
    val span = spans.pickedBy(key)?.let { spans[it] } ?: return null
    return record.pickOf(span, spanName(span, period, record.today))
}

internal object MinutesReport : Report("minutes", R.string.report_minutes, R.string.meter_minutes) {
    override fun DrawScope.picture(record: Record, period: Period, ink: Color) =
        smallBars(record.minutesIn(period.spans(record.today)), ink)

    @Composable
    override fun headline(shown: Shown): Headline {
        val record = shown.record
        val average = record.average(shown.period)
        if (average == null) {
            val walks = record.outings.size + record.older.sumOf { it.walks }
            val minutes = record.outings.sumOf { it.minutes } + record.older.sumOf { it.walkedMinutes }
            val steps = record.outings.mapNotNull { it.steps } + record.older.mapNotNull { it.steps }
            return Headline(
                stringResource(R.string.minutes_short, number(minutes)),
                stringResource(R.string.on_record),
                walksAndSteps(walks, steps.takeIf { it.isNotEmpty() }?.sum()),
            )
        }
        val (words, detail) = when (shown.period) {
            Period.DAY -> R.string.a_day_on_average to R.string.last_days
            Period.WEEK -> R.string.a_week_on_average to R.string.last_weeks
            Period.MONTH -> R.string.a_month_on_average to R.string.last_months
        }
        return Headline(
            stringResource(R.string.minutes_short, number(average)),
            stringResource(words),
            stringResource(detail, shown.period.shown),
        )
    }

    @Composable
    override fun Chart(shown: Shown) {
        val record = shown.record
        val period = shown.period
        val spans = period.spans(record.today)
        val values = record.minutesIn(spans)
        val promoted = spans.map { record.promotedIn(it.start, it.end) }
        val spoken = spans.mapIndexed { index, span ->
            val walked = stringResource(R.string.spoken_minutes, spanName(span, period, record.today), values[index])
            val ranks = promoted[index].map { stringResource(R.string.promoted_to, stringResource(rank(it).title)) }
            (listOf(walked) + ranks).joinToString(". ")
        }
        Columns(
            values = values,
            labels = spans.map {
                when (period) {
                    Period.DAY -> written("d", it.start)
                    Period.WEEK -> written("d MMM", it.start)
                    Period.MONTH -> written("MMM", it.start)
                }
            },
            spoken = spoken,
            picked = spans.pickedBy(shown.picked),
            pick = { shown.tap(spans[it].start.toEpochDay()) },
            every = when (period) {
                Period.DAY -> 2
                Period.WEEK -> 3
                Period.MONTH -> 1
            },
            fromFirst = period == Period.WEEK,
            ruled = true,
            pins = promoted.withIndex().filter { it.value.isNotEmpty() }
                .associate { (index, ranks) -> index to ranks.map { rank(it).pin } },
        )
        // What the minutes are added up by.
        FlowRow(Modifier.fillMaxWidth(), Arrangement.Center) {
            Period.entries.forEach { choice ->
                val selected = choice == period
                val colors = MaterialTheme.colorScheme
                Box(
                    Modifier.heightIn(min = 48.dp)
                        .testTag("by ${choice.name}")
                        .selectable(selected, role = Role.RadioButton) { shown.choose(choice) }
                        .padding(horizontal = 14.dp),
                    Alignment.Center,
                ) {
                    val word = when (choice) {
                        Period.DAY -> R.string.by_day
                        Period.WEEK -> R.string.by_week
                        Period.MONTH -> R.string.by_month
                    }
                    Text(
                        stringResource(word),
                        color = if (selected) colors.primary else colors.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else null,
                        textDecoration = if (selected) TextDecoration.Underline else null,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }

    @Composable
    override fun pick(shown: Shown, key: Long): Pick? = spanPick(shown.record, shown.period, key)
}

/** The shades of the calendar, from no walk to the longest. */
@Composable
private fun shades(): List<Color> {
    val colors = MaterialTheme.colorScheme
    val none = colors.surfaceContainerHighest
    return listOf(none) + listOf(0.3f, 0.52f, 0.76f, 1f).map { lerp(none, colors.primary, it) }
}

/** Where the squares of the calendar are, beside letters as wide as [letter] and below words as high as [line]. */
private class Calendar(density: Density, width: Float, letter: Int, line: Int) {
    val left = with(density) { letter + 6.dp.toPx() }
    val top = with(density) { line + 4.dp.toPx() }
    val across = (width - left) / ATTENDANCE_WEEKS

    // Taller with larger text, so that the days of the week don't run into each other.
    val down = maxOf(across, line / 2f + with(density) { 1.dp.toPx() })
    val height = top + down * 7

    fun middle(day: Int) = Offset(left + across * (day / 7 + 0.5f), top + down * (day % 7 + 0.5f))

    fun nearest(to: Offset, days: Int) = (0 until days).minBy { (middle(it) - to).getDistanceSquared() }
}

/** The minutes walked on each day that had a walk, of the last so many weeks. */
private fun Record.walkedDays(weeks: Int = ATTENDANCE_WEEKS): Map<LocalDate, Int> {
    val days = calendar(weeks)
    return between(days.first(), days.last()).groupBy { it.date }
        .mapValues { (_, walks) -> walks.sumOf { it.minutes } }
}

/** Fewer weeks than in the chart, so that the squares of the small picture can be seen. */
private const val PICTURED_WEEKS = 12

internal object AttendanceReport : Report("attendance", R.string.report_attendance, R.string.report_attendance) {
    override fun DrawScope.picture(record: Record, period: Period, ink: Color) {
        val across = size.width / PICTURED_WEEKS
        val down = size.height / 7
        val walked = record.walkedDays(PICTURED_WEEKS)
        record.calendar(PICTURED_WEEKS).forEachIndexed { index, day ->
            val strength = 0.25f + 0.75f * shade(walked[day] ?: 0) / 4
            drawRect(
                ink.copy(alpha = ink.alpha * strength),
                Offset(across * (index / 7), down * (index % 7)),
                Size(across * 0.82f, down * 0.82f),
            )
        }
    }

    @Composable
    override fun headline(shown: Shown): Headline {
        val days = shown.record.walkedDays().size
        return Headline(
            pluralStringResource(R.plurals.days, days, days),
            stringResource(R.string.with_a_walk),
            stringResource(R.string.last_months, Period.MONTH.shown),
        )
    }

    @Composable
    override fun Chart(shown: Shown) {
        val days = shown.record.calendar()
        val walked = shown.record.walkedDays()
        val shades = shades()
        val style = labelStyle()
        val measurer = rememberTextMeasurer()
        val outline = MaterialTheme.colorScheme.onSurface
        val tap by rememberUpdatedState<(LocalDate) -> Unit> { shown.tap(it.toEpochDay()) }
        val letters = listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY)
            .map { it to it.called(NameStyle.NARROW) }
        val letter = letters.maxOf { measurer.measure(it.second, style).size.width }
        val line = measurer.measure("M", style).size.height
        val months = walked.keys.groupBy { it.withDayOfMonth(1) }.toSortedMap()
            .map { (month, those) -> "${written("MMMM", month)} ${those.size}" }
        val spoken = if (months.isEmpty()) {
            stringResource(R.string.spoken_calendar_empty)
        } else {
            stringResource(R.string.spoken_calendar, months.joinToString(", "))
        }
        Canvas(
            Modifier.fillMaxWidth()
                .layout { measurable, constraints ->
                    val height = Calendar(this, constraints.maxWidth.toFloat(), letter, line).height.toInt()
                    val placeable = measurable.measure(Constraints.fixed(constraints.maxWidth, height))
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
                .testTag("calendar")
                .semantics { contentDescription = spoken }
                .pointerInput(days, letter, line) {
                    detectTapGestures { at ->
                        val calendar = Calendar(this, size.width.toFloat(), letter, line)
                        tap(days[calendar.nearest(at, days.size)])
                    }
                },
        ) {
            val calendar = Calendar(this, size.width, letter, line)
            val square = Size(calendar.across * 0.84f, calendar.down * 0.84f)
            days.forEachIndexed { index, day ->
                val corner = calendar.middle(index) - Offset(square.width / 2, square.height / 2)
                drawRect(shades[shade(walked[day] ?: 0)], corner, square)
                if (shown.picked == day.toEpochDay()) drawRect(outline, corner, square, style = Stroke(2.dp.toPx()))
            }
            letters.forEach { (day, text) ->
                val y = calendar.top + calendar.down * (day.ordinal + 0.5f) - line / 2f
                drawText(measurer, text, Offset(0f, y), style)
            }
            // Over the first week of each month. The latest are the ones that matter.
            val starts = days.indices.step(7).filter { it == 0 || days[it].month != days[it - 7].month }
            writeApart(
                measurer,
                style,
                0f,
                starts.reversed().map {
                    val text = written("MMM", days[it])
                    val left = calendar.middle(it).x - calendar.across / 2
                    text to left + measurer.measure(text, style).size.width / 2f
                },
            )
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            Arrangement.spacedBy(4.dp, Alignment.End),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Quiet("0")
            shades.forEach { Box(Modifier.size(14.dp).background(it)) }
            Quiet(stringResource(R.string.most_shade))
        }
    }

    @Composable
    override fun pick(shown: Shown, key: Long): Pick? {
        val day = shown.record.calendar().find { it.toEpochDay() == key } ?: return null
        val span = Span(day, day)
        return shown.record.pickOf(span, spanName(span, Period.DAY, shown.record.today))
    }
}

/** Faint, so that walks at the same time of day show as darker. */
private const val LAID_OVER = 0.55f

/** A walk on a row from [hours]' first to its last, in two parts if it goes on past midnight. */
private fun DrawScope.walkOnRow(walk: Outing, hours: IntRange, ink: Color) {
    val times = walk.onTheClock()
    val day = 24 * 60
    val parts = if (times.last > day) listOf(times.first..day, 0..times.last - day) else listOf(times)
    val minute = size.width / ((hours.last - hours.first) * 60)
    parts.forEach {
        val left = (it.first - hours.first * 60) * minute
        // Wide enough to be seen.
        val width = maxOf((it.last - it.first) * minute, 2.dp.toPx())
        drawRect(ink, Offset(left, 0f), Size(width, size.height))
    }
}

internal object HoursReport : Report("hours", R.string.report_hours, R.string.report_hours) {
    override fun DrawScope.picture(record: Record, period: Period, ink: Color) {
        val hours = hoursShown(record.timed)
        val row = size.height / 7
        DayOfWeek.entries.forEachIndexed { index, day ->
            inset(0f, row * index, 0f, row * (6 - index) + row * 0.25f) {
                drawRect(ink.copy(alpha = ink.alpha * 0.25f))
                record.on(day).forEach { walkOnRow(it, hours, ink) }
            }
        }
    }

    @Composable
    override fun headline(shown: Shown): Headline {
        val percent = shown.record.beforeNoon ?: return Headline("", stringResource(R.string.no_timed_walks))
        val walks = shown.record.timed.size
        return Headline(
            stringResource(R.string.percent, percent),
            stringResource(R.string.before_noon),
            pluralStringResource(R.plurals.last_weeks_walks, walks, walks),
        )
    }

    @Composable
    override fun Chart(shown: Shown) {
        val context = LocalContext.current
        val record = shown.record
        val hours = hoursShown(record.timed)
        val colors = MaterialTheme.colorScheme
        val style = labelStyle()
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val names = DayOfWeek.entries.associateWith { it.called(NameStyle.SHORT) }
        val label = with(density) { names.values.maxOf { measurer.measure(it, style).size.width }.toDp() } + 8.dp
        val marked = listOf(6, 12, 18)
        fun DrawScope.across(hour: Int) = size.width * (hour - hours.first) / (hours.last - hours.first)
        DayOfWeek.entries.forEach { day ->
            val walks = record.on(day).sortedBy { it.onTheClock().first }
            val spoken = if (walks.isEmpty()) {
                stringResource(R.string.spoken_no_walks, day.called())
            } else {
                stringResource(
                    R.string.spoken_starts,
                    day.called(),
                    walks.joinToString(", ") { clockTime(context, it.at) },
                )
            }
            val selected = shown.picked == day.value.toLong()
            Row(
                Modifier.fillMaxWidth()
                    .testTag("row ${day.name}")
                    .background(if (selected) colors.primaryContainer else Color.Transparent)
                    .selectable(selected, role = Role.Button) { shown.tap(day.value.toLong()) }
                    .semantics(mergeDescendants = true) { contentDescription = spoken }
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(names.getValue(day), Modifier.width(label), style = style, maxLines = 1)
                Canvas(Modifier.weight(1f).height(20.dp)) {
                    drawRect(colors.surfaceContainerHighest.copy(alpha = 0.6f))
                    marked.forEach {
                        val x = across(it)
                        drawLine(colors.outlineVariant, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    }
                    walks.forEach { walkOnRow(it, hours, colors.primary.copy(alpha = LAID_OVER)) }
                }
            }
        }
        val full = shows24Hours(context)
        val times = listOf(
            stringResource(if (full) R.string.six_24 else R.string.six_am),
            stringResource(if (full) R.string.noon_24 else R.string.noon),
            stringResource(if (full) R.string.eighteen_24 else R.string.six_pm),
        )
        val line = with(density) { measurer.measure("0", style).size.height.toDp() }
        Canvas(Modifier.fillMaxWidth().padding(start = label, top = 2.dp).height(line)) {
            // Noon first, which stays when there isn't room for all.
            writeApart(measurer, style, 0f, listOf(1, 0, 2).map { times[it] to across(marked[it]) })
        }
    }

    @Composable
    override fun pick(shown: Shown, key: Long): Pick? {
        val day = DayOfWeek.entries.find { it.value.toLong() == key } ?: return null
        return Pick(stringResource(R.string.on_weekdays, day.called()), shown.record.on(day))
    }
}

/** The steps of each span, of the walks whose steps were kept. */
private fun Record.stepsIn(spans: List<Span>): List<Int> =
    spans.map { span -> between(span.start, span.end).sumOf { it.steps ?: 0 } }

private fun Record.longestIn(spans: List<Span>): List<Int> =
    spans.map { span -> between(span.start, span.end).maxOfOrNull { it.minutes } ?: 0 }

internal object StepsReport : Report("steps", R.string.report_steps, R.string.meter_steps) {
    override fun DrawScope.picture(record: Record, period: Period, ink: Color) =
        smallBars(record.stepsIn(Period.WEEK.spans(record.today)), ink)

    @Composable
    override fun headline(shown: Shown): Headline {
        val best = shown.record.stepsIn(Period.WEEK.spans(shown.record.today)).max()
        val detail = stringResource(R.string.last_weeks, Period.WEEK.shown)
        if (best == 0) return Headline("", stringResource(R.string.no_steps), detail)
        return Headline(number(best), pluralStringResource(R.plurals.steps_in_best_week, best), detail)
    }

    @Composable
    override fun Chart(shown: Shown) {
        val record = shown.record
        val spans = Period.WEEK.spans(record.today)
        val values = record.stepsIn(spans)
        val best = values.max()
        Columns(
            values = values,
            labels = spans.map { written("d MMM", it.start) },
            spoken = spans.mapIndexed { index, span ->
                stringResource(
                    R.string.spoken_steps,
                    spanName(span, Period.WEEK, record.today),
                    pluralStringResource(R.plurals.steps, values[index], number(values[index])),
                )
            },
            picked = spans.pickedBy(shown.picked),
            pick = { shown.tap(spans[it].start.toEpochDay()) },
            every = 3,
            over = if (best > 0) mapOf(values.indexOf(best) to number(best)) else emptyMap(),
        )
    }

    @Composable
    override fun pick(shown: Shown, key: Long): Pick? = spanPick(shown.record, Period.WEEK, key)
        // As on the chart, without the walks whose steps weren't kept.
        ?.let { pick -> Pick(pick.name, pick.walks.filter { it.steps != null }, pick.promotions) }
}

internal object LongestReport : Report("longest", R.string.report_longest, R.string.meter_longest) {
    override fun DrawScope.picture(record: Record, period: Period, ink: Color) {
        val values = record.longestIn(Period.WEEK.spans(record.today))
        val most = maxOf(values.max(), 1)
        val slot = size.width / values.size
        val radius = slot * 0.36f
        values.forEachIndexed { index, value ->
            if (value > 0) {
                val y = radius + (size.height - 2 * radius) * (most - value) / most
                drawCircle(ink, radius, Offset(slot * (index + 0.5f), y))
            }
        }
    }

    @Composable
    override fun headline(shown: Shown): Headline {
        val longest = shown.record.longestIn(Period.WEEK.spans(shown.record.today)).max()
        val detail = stringResource(R.string.last_weeks, Period.WEEK.shown)
        if (longest == 0) return Headline("", stringResource(R.string.no_recent_walks), detail)
        return Headline(
            stringResource(R.string.minutes_short, number(longest)),
            stringResource(R.string.is_longest),
            detail,
        )
    }

    @Composable
    override fun Chart(shown: Shown) {
        val record = shown.record
        val spans = Period.WEEK.spans(record.today)
        val values = record.longestIn(spans)
        val longest = values.max()
        Columns(
            values = values,
            labels = spans.map { written("d MMM", it.start) },
            spoken = spans.mapIndexed { index, span ->
                stringResource(R.string.spoken_longest, spanName(span, Period.WEEK, record.today), values[index])
            },
            picked = spans.pickedBy(shown.picked),
            pick = { shown.tap(spans[it].start.toEpochDay()) },
            every = 3,
            dots = true,
            over = if (longest > 0) {
                mapOf(values.indexOf(longest) to stringResource(R.string.minutes_short, number(longest)))
            } else {
                emptyMap()
            },
        )
    }

    @Composable
    override fun pick(shown: Shown, key: Long): Pick? = spanPick(shown.record, Period.WEEK, key)
}

internal object RanksReport : Report("ranks", R.string.ranks, R.string.time_in_each_rank) {
    override val promotionsOnly: Boolean get() = true

    override fun ready(record: Record): Boolean = record.promotions > 0

    override fun DrawScope.picture(record: Record, period: Period, ink: Color) {
        val held = record.tenures()
        val most = maxOf(held.maxOfOrNull { it.days } ?: 0, 1)
        // As high as with 5 ranks while there are fewer.
        val row = size.height / maxOf(held.size, 5)
        held.forEachIndexed { index, tenure ->
            val width = maxOf(size.width * tenure.days / most, 2.dp.toPx())
            drawRect(ink, Offset(0f, row * index + row * 0.12f), Size(width, row * 0.76f))
        }
    }

    @Composable
    override fun headline(shown: Shown): Headline {
        val record = shown.record
        val since = record.ranked.firstOrNull()?.let {
            stringResource(R.string.since, short(record.dateOf(it), record.today))
        }
        return Headline(
            pluralStringResource(R.plurals.promotions, record.promotions, record.promotions),
            "",
            since.orEmpty(),
        )
    }

    @Composable
    override fun Chart(shown: Shown) {
        val held = shown.record.tenures()
        val most = maxOf(held.maxOfOrNull { it.days } ?: 0, 1)
        val colors = MaterialTheme.colorScheme
        Column {
            held.forEach { tenure ->
                val rank = rank(tenure.rank)
                val selected = shown.picked == tenure.rank.toLong()
                Row(
                    Modifier.fillMaxWidth()
                        .testTag("tenure ${tenure.rank}")
                        .selectable(selected, role = Role.Button) { shown.tap(tenure.rank.toLong()) }
                        .alpha(if (selected || shown.picked == null) 1f else 0.45f)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Pin(rank, Modifier.padding(end = 10.dp).size(34.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(rank.title), style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // The days are measured first, and the longest bar gets the rest.
                            val part = maxOf(tenure.days.toFloat() / most, 0.01f)
                            Box(Modifier.weight(part).height(14.dp).drawBehind { drawRect(colors.primary) })
                            Text(
                                pluralStringResource(R.plurals.days, tenure.days, tenure.days),
                                Modifier.padding(start = 6.dp),
                                style = labelStyle(),
                            )
                            if (part < 1f) Spacer(Modifier.weight(1f - part))
                        }
                    }
                }
            }
        }
    }

    @Composable
    override fun pick(shown: Shown, key: Long): Pick? {
        val record = shown.record
        val tenure = record.tenures().find { it.rank.toLong() == key } ?: return null
        fun held(walk: Outing) = walk.at >= tenure.since && (tenure.until == null || walk.at < tenure.until)
        val from = record.dateOf(tenure.since)
        val to = tenure.until?.let(record::dateOf)
        return Pick(
            stringResource(R.string.as_rank, stringResource(rank(tenure.rank).title)),
            record.outings.filter(::held),
            // Everyone starts in the first rank, so it is no promotion.
            listOfNotNull(tenure.rank.takeIf { it > 1 }),
            // The first rank also has the totals dated before it, as a week's can be by its Monday.
            record.older.filter { (tenure.rank == 1 || it.from >= from) && (to == null || it.from < to) },
        )
    }
}

package app.dnbg.walktatorship

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.Outing
import app.dnbg.walktatorship.counting.Period
import app.dnbg.walktatorship.counting.Record
import app.dnbg.walktatorship.counting.Summary
import app.dnbg.walktatorship.counting.periodAtFirst
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

// The charts of the reports and the strip of small pictures that switches
// between them.

/**
 * A chart of the reports. To add one, make one of these and put it in [REPORTS].
 * [key] is what it is remembered by.
 */
abstract class Report(val key: String, @param:StringRes val name: Int, @param:StringRes val title: Int) {
    /** Whether the list below has only the promotions. */
    open val promotionsOnly: Boolean get() = false

    /** Whether there is enough to draw its small picture from. Until then it is drawn from made-up walks. */
    open fun ready(record: Record): Boolean = record.older.isNotEmpty() || record.days >= DAYS_FOR_PICTURES

    /** A tiny version of the chart. */
    abstract fun DrawScope.picture(record: Record, period: Period, ink: Color)

    /** The line above the chart while nothing is picked. */
    @Composable
    abstract fun headline(shown: Shown): Headline

    @Composable
    abstract fun Chart(shown: Shown)

    /** What [key], as picked on the chart, stands for, or null if the chart no longer has it. */
    @Composable
    abstract fun pick(shown: Shown, key: Long): Pick?
}

private const val DAYS_FOR_PICTURES = 7

/** In the order of the strip. */
val REPORTS: List<Report> =
    listOf(MinutesReport, AttendanceReport, HoursReport, StepsReport, LongestReport, RanksReport)

/** What a chart shows, and what is picked on it. [choose] is for what the minutes are added up by. */
class Shown(
    val record: Record,
    val period: Period,
    val choose: (Period) -> Unit,
    val picked: Long?,
    private val setPicked: (Long?) -> Unit,
) {
    /** A second tap shows everything again. */
    fun tap(key: Long) = setPicked(key.takeIf { it != picked })
}

/** A line above a chart: a [figure] in bold, the [words] after it, and a [detail] below. */
class Headline(val figure: String, val words: String, val detail: String = "")

/**
 * What the list is narrowed to: these walks and the promotions to these ranks.
 * [name] says which part of the chart it is, and [older] are totals in it that
 * have no walks to list.
 */
class Pick(
    val name: String,
    val walks: List<Outing>,
    val promotions: List<Int> = emptyList(),
    private val older: List<Summary> = emptyList(),
) {
    val minutes: Int get() = walks.sumOf { it.minutes } + older.sumOf { it.walkedMinutes }
    val count: Int get() = walks.size + older.sumOf { it.walks }

    /** Those that were kept, or null if there are walks and none were. */
    val steps: Int?
        get() {
            val known = walks.mapNotNull { it.steps } + older.mapNotNull { it.steps }
            return if (known.isEmpty() && count > 0) null else known.sum()
        }
}

fun number(value: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(value)

/** "5 walks · 10,417 steps". */
@Composable
fun walksAndSteps(walks: Int, steps: Int?): String {
    val counted = pluralStringResource(R.plurals.walk_count, walks, walks)
    if (steps == null) return counted
    return stringResource(R.string.and, counted, pluralStringResource(R.plurals.steps, steps, number(steps)))
}

private fun preferences(context: Context) = context.getSharedPreferences("reports", Context.MODE_PRIVATE)

/** The report looked at last, and the first one before there is such a thing. */
fun lastReport(context: Context): Report {
    val key = preferences(context).getString("report", null)
    return REPORTS.find { it.key == key } ?: REPORTS.first()
}

fun keepReport(context: Context, report: Report) = preferences(context).edit().putString("report", report.key).apply()

/** What was chosen to add the minutes up by, or null if nothing was. */
fun chosenPeriod(context: Context): Period? {
    val name = preferences(context).getString("period", null)
    return Period.entries.find { it.name == name }
}

fun keepPeriod(context: Context, period: Period) =
    preferences(context).edit().putString("period", period.name).apply()

/** The space between two small pictures. */
private val BETWEEN = 10.dp

/** How many small pictures fit across, so that the last one is cut off and shows that there are more. */
private const val ACROSS = 3.4f

/** A small picture of each report, with its name. The open one is filled in. */
@Composable
fun ReportStrip(record: Record, chosen: Period?, open: Report, choose: (Report) -> Unit) {
    val scroll = rememberScrollState()
    // Where each picture starts and ends.
    val places = remember { mutableStateMapOf<String, IntRange>() }
    var placedBefore by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = (maxWidth - SCREEN_EDGE - BETWEEN * 3) / ACROSS
        val width = constraints.maxWidth
        // Brings the open one into sight, with a bit of those beside it.
        LaunchedEffect(open.key, width) {
            val place = snapshotFlow { places[open.key] }.filterNotNull().first()
            val beside = width / 8
            val to = when {
                place.last + beside > scroll.value + width -> place.last + beside - width
                place.first - beside < scroll.value -> place.first - beside
                else -> null
            }
            if (to != null) {
                val within = to.coerceIn(0, scroll.maxValue)
                if (placedBefore) scroll.animateScrollTo(within) else scroll.scrollTo(within)
            }
            placedBefore = true
        }
        Row(
            Modifier.testTag("strip").selectableGroup().horizontalScroll(scroll)
                .padding(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 12.dp),
            Arrangement.spacedBy(BETWEEN),
        ) {
            REPORTS.forEach { report ->
                val selected = report == open
                val colors = MaterialTheme.colorScheme
                val paper = if (selected) colors.primary else colors.surfaceContainer
                val edge = if (selected) colors.primary else colors.outline
                val ink = if (selected) colors.onPrimary else colors.primary.copy(alpha = 0.55f)
                val drawn = if (report.ready(record)) record else SAMPLE
                val period = chosen ?: drawn.periodAtFirst
                Column(
                    Modifier.widthIn(min = wide)
                        .onPlaced {
                            val left = it.positionInParent().x.toInt()
                            places[report.key] = left..left + it.size.width
                        }
                        .testTag("report ${report.key}")
                        .selectable(selected, role = Role.Tab) { choose(report) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.size(wide, wide * 0.64f)
                            .background(paper)
                            .border(1.dp, edge)
                            .drawBehind {
                                inset(7.dp.toPx()) { with(report) { picture(drawn, period, ink) } }
                            },
                    )
                    Text(
                        stringResource(report.name),
                        Modifier.padding(top = 3.dp),
                        color = if (selected) colors.primary else colors.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else null,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    )
                }
            }
        }
    }
}

/** The form with the open report: its name, the line above the chart and the chart. */
@Composable
fun ReportForm(report: Report, shown: Shown, pick: Pick?, modifier: Modifier = Modifier) {
    Form(modifier.testTag("chart"), spacing = 4.dp) {
        Text(
            stringResource(report.title),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        val headline = if (pick == null) {
            report.headline(shown)
        } else {
            Headline(
                stringResource(R.string.minutes_short, number(pick.minutes)),
                pick.name,
                walksAndSteps(pick.count, pick.steps),
            )
        }
        val colors = MaterialTheme.colorScheme
        Column(Modifier.testTag("headline").semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
            Text(
                buildAnnotatedString {
                    if (headline.figure.isNotEmpty()) {
                        withStyle(SpanStyle(color = colors.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)) {
                            append(headline.figure)
                        }
                        if (headline.words.isNotEmpty()) append(" ")
                    }
                    append(headline.words)
                },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (headline.detail.isNotEmpty()) Quiet(headline.detail)
        }
        Column(Modifier.padding(top = 10.dp)) { report.Chart(shown) }
    }
}

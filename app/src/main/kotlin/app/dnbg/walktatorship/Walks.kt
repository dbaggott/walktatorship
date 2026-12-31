package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.SHORTEST_WALK
import app.dnbg.walktatorship.counting.Steps
import app.dnbg.walktatorship.counting.Stretch
import app.dnbg.walktatorship.counting.Summary
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.allWalks
import app.dnbg.walktatorship.counting.isGoingOn
import app.dnbg.walktatorship.counting.listing
import app.dnbg.walktatorship.counting.periodAtFirst
import app.dnbg.walktatorship.counting.record
import app.dnbg.walktatorship.counting.startingWalk
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale

/** A row of the reports, dated [on], which is where promotions go by. */
private class Entry(val key: Any, val on: LocalDate, val row: @Composable (Modifier) -> Unit)

/** The key of the row for the promotion to the rank with [number]. */
private fun promotion(number: Int) = "promotion $number"

/**
 * The reports: a chart, chosen from a strip of small pictures, above a list,
 * newest first: the walk that is starting, then each walk, then the weeks and
 * the months of the old ones, with each promotion among them by its date. A tap
 * on the chart narrows the list. In the code this is still the walks, as the tab
 * was first called.
 *
 * [older] are the walks that were moved out of the ledger, or null while they
 * are being read.
 */
@Composable
fun Walks(ledger: Ledger, older: List<Walk>?, steps: Steps, now: Instant, delete: (Long) -> Unit) {
    val starting = ledger.startingWalk(steps, now)
    val zone = ZoneId.systemDefault()
    fun dateOf(time: Instant) = time.atZone(zone).toLocalDate()
    val today = dateOf(now)
    // These go through every walk, so not every second.
    val record = remember(ledger, older, today, zone) { ledger.record(now, zone, older.orEmpty()) }
    val listing = remember(record) { record.listing() }
    val walks = remember(record) {
        ledger.allWalks(older.orEmpty()).filter { it.id in listing.single }
            .sortedWith(compareBy<Walk> { it.endedAt }.thenBy { it.id }).reversed()
    }
    val ended = remember(walks) { walks.associate { it.id as Any to it.endedAt } }
    val records = buildList {
        walks.forEach { walk ->
            add(Entry(walk.id, dateOf(walk.endedAt)) { modifier -> WalkRow(walk, now, modifier) { delete(walk.id) } })
        }
        listing.summaries.forEach {
            add(Entry("${it.monthly} ${it.from}", it.from) { modifier -> SummaryRow(it, modifier) })
        }
    }.toMutableList()
    // The first rank is where everyone starts, so it is no promotion. Oldest
    // first, so that of two on one day the later one ends up above.
    ledger.permitsSince.withIndex().drop(1).forEach { (index, since) ->
        val number = index + 1
        val on = dateOf(since)
        // Above what is older: a walk that ended by then, or a week or month begun by then.
        val place = records.indexOfFirst { entry ->
            ended[entry.key]?.let { it <= since } ?: (entry.on <= on)
        }
        val entry = Entry(promotion(number), on) { modifier -> PromotionRow(number, since, now, modifier) }
        records.add(if (place < 0) records.size else place, entry)
    }
    val all = listOfNotNull(
        starting?.let { Entry("starting", dateOf(it.first)) { modifier -> StartingRow(it, now, modifier) } },
    ) + records

    val context = LocalContext.current
    var report by remember { mutableStateOf(lastReport(context)) }
    var chosen by remember { mutableStateOf(chosenPeriod(context)) }
    var picked by rememberSaveable { mutableStateOf<Long?>(null) }
    val shown = Shown(
        record,
        chosen ?: record.periodAtFirst,
        choose = {
            chosen = it
            picked = null
            keepPeriod(context, it)
        },
        picked,
    ) { picked = it }
    // Without any walks there is nothing to report.
    val pick = if (record.isEmpty) null else picked?.let { report.pick(shown, it) }

    fun promotions(numbers: Iterable<Int>): Set<Any> = numbers.map(::promotion).toSet()
    val rows = when {
        record.isEmpty -> all.filter { it.key == "starting" }
        pick != null -> {
            val walked: Set<Any> = if (report.promotionsOnly) emptySet() else pick.walks.map { it.id }.toSet()
            val keys = walked + promotions(pick.promotions)
            all.filter { it.key in keys }
        }
        report.promotionsOnly -> promotions(2..record.ranked.size).let { keys -> all.filter { it.key in keys } }
        else -> all
    }
    val inset = Modifier.padding(horizontal = SCREEN_EDGE)
    LazyColumn(Modifier.fillMaxSize().testTag("walks"), contentPadding = PaddingValues(bottom = 24.dp)) {
        item(key = "title") { Box(inset) { Title(stringResource(R.string.walks)) } }
        if (!record.isEmpty) {
            item(key = "strip") {
                ReportStrip(record, chosen, report) {
                    if (it != report) picked = null
                    report = it
                    keepReport(context, it)
                }
            }
            item(key = "report") { ReportForm(report, shown, pick, inset.padding(bottom = 16.dp)) }
        } else if (rows.isEmpty() && older != null) {
            item(key = "none") {
                Text(
                    stringResource(R.string.no_walks),
                    inset.padding(start = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(rows, key = { _, entry -> entry.key }) { index, entry ->
            entry.row(inset.listRow(index, rows.size))
        }
    }
}

/** The day the rank with [number] was granted, with its pin. */
@Composable
private fun PromotionRow(number: Int, since: Instant, now: Instant, modifier: Modifier) {
    val rank = rank(number)
    val on = day(LocalContext.current, since, now).replaceFirstChar { it.uppercase() }
    Row(
        modifier.testTag("promotion $number").semantics(mergeDescendants = true) {}
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.promoted_to, stringResource(rank.title)),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium.typed(),
            )
            Text(on, style = MaterialTheme.typography.bodyMedium.typed(), color = MaterialTheme.colorScheme.onSurface)
        }
        Pin(rank, Modifier.padding(start = 8.dp).size(44.dp))
    }
}

/** A walk that is too short to count yet, so it has earned nothing and can't be deleted. */
@Composable
private fun StartingRow(walk: Stretch, now: Instant, modifier: Modifier) {
    val context = LocalContext.current
    val zone = walk.zone ?: ZoneId.systemDefault()
    val on = day(context, walk.first, now, zone).replaceFirstChar { it.uppercase() }
    Column(
        modifier.testTag("starting").fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        Arrangement.spacedBy(2.dp),
    ) {
        Text(stringResource(R.string.walk_title, on, walk.minutes), style = MaterialTheme.typography.titleMedium.typed())
        Text(
            stringResource(R.string.from_to, clockTime(context, walk.first, zone), stringResource(R.string.now)),
            style = MaterialTheme.typography.bodyMedium.typed(),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Quiet(stringResource(R.string.walk_counts_from, SHORTEST_WALK))
    }
}

/** The walks of a week or a month, added up. */
@Composable
private fun SummaryRow(summary: Summary, modifier: Modifier) {
    val title = if (summary.monthly) month(summary.from) else stringResource(R.string.week_of, date(summary.from))
    Beside(modifier.testTag("summary ${summary.from}").padding(horizontal = 20.dp, vertical = 14.dp), {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.typed())
            val ink = MaterialTheme.colorScheme.onSurface
            Text(
                pluralStringResource(R.plurals.walks_walked, summary.walks, summary.walks, summary.walkedMinutes),
                style = MaterialTheme.typography.bodyMedium.typed(),
                color = ink,
            )
            summary.steps?.let { Text(steps(it), style = MaterialTheme.typography.bodyMedium.typed(), color = ink) }
        }
    }) {
        Text(
            stringResource(R.string.walk_earned, summary.earned),
            Modifier.padding(start = 8.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium.typed(),
        )
    }
}

@Composable
private fun steps(count: Int): String =
    pluralStringResource(R.plurals.steps, count, NumberFormat.getIntegerInstance(Locale.US).format(count))

@Composable
private fun WalkRow(walk: Walk, now: Instant, modifier: Modifier, delete: () -> Unit) {
    val context = LocalContext.current
    val goingOn = walk.isGoingOn(now)
    val zone = walk.zone ?: ZoneId.systemDefault()
    // A walk added by hand has only its end.
    val on = day(context, walk.startedAt ?: walk.endedAt, now, zone).replaceFirstChar { it.uppercase() }
    // A noticed walk's last minute is walked too, so it ends a minute after that one starts.
    val end = if (walk.startedAt == null) walk.endedAt else walk.endedAt.plus(1, ChronoUnit.MINUTES)
    val times = when {
        walk.startedAt == null -> clockTime(context, end, zone)
        goingOn ->
            stringResource(R.string.from_to, clockTime(context, walk.startedAt, zone), stringResource(R.string.now))
        else -> timeSpan(context, walk.startedAt, end, zone)
    }
    val place = modifier.testTag("walk ${walk.id}").padding(start = 20.dp, top = 14.dp, end = 8.dp, bottom = 14.dp)
    Beside(place, {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.walk_title, on, walk.walkedMinutes),
                style = MaterialTheme.typography.titleMedium.typed(),
            )
            // Typed letters are thin, so they are in full ink.
            val ink = MaterialTheme.colorScheme.onSurface
            Text(times, style = MaterialTheme.typography.bodyMedium.typed(), color = ink)
            walk.steps?.let { Text(steps(it), style = MaterialTheme.typography.bodyMedium.typed(), color = ink) }
        }
    }) {
        Text(
            stringResource(R.string.walk_earned, walk.earned),
            Modifier.padding(horizontal = 8.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium.typed(),
        )
        val ended = dayAndTime(context, end, now, zone)
        IconAction(
            R.drawable.ic_delete,
            if (goingOn) {
                stringResource(R.string.delete_walk_going_on, walk.walkedMinutes)
            } else {
                stringResource(R.string.delete_walk, walk.walkedMinutes, ended)
            },
            act = delete,
        )
    }
}

/**
 * [start] with [end] at its right. With text so large that a word of [start]
 * would be broken there, [end] goes below instead.
 */
@Composable
private fun Beside(modifier: Modifier, start: @Composable () -> Unit, end: @Composable RowScope.() -> Unit) {
    val last: @Composable () -> Unit = { Row(verticalAlignment = Alignment.CenterVertically, content = end) }
    Layout(listOf(start, last), modifier.fillMaxWidth()) { (starts, ends), constraints ->
        val width = constraints.maxWidth
        val after = ends.first().measure(Constraints(maxWidth = width))
        val below = starts.first().minIntrinsicWidth(Constraints.Infinity) > width - after.width
        val before = starts.first().measure(Constraints.fixedWidth(if (below) width else width - after.width))
        val height = if (below) before.height + after.height else maxOf(before.height, after.height)
        layout(width, height) {
            before.place(0, if (below) 0 else (height - before.height) / 2)
            after.place(width - after.width, if (below) before.height else (height - after.height) / 2)
        }
    }
}

package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.SHORTEST_WALK
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Steps
import app.dnbg.walktatorship.counting.Stretch
import app.dnbg.walktatorship.counting.Summary
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.isGoingOn
import app.dnbg.walktatorship.counting.startingWalk
import app.dnbg.walktatorship.counting.total
import app.dnbg.walktatorship.counting.weekOf
import java.text.NumberFormat
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The walks, newest first: the one that is starting, then each walk, then the
 * weeks and the months of the old ones.
 */
@Composable
fun Walks(ledger: Ledger, steps: Steps, now: Instant, delete: (Long) -> Unit) {
    val starting = ledger.startingWalk(steps, now)
    val walks = ledger.shownWalks.filter { it.source == Source.WALK }
        .sortedWith(compareBy<Walk> { it.endedAt }.thenBy { it.id }).reversed()
    val (months, weeks) = ledger.summaries.partition { it.monthly }
    // The two parts of a week that is in two months are shown as one.
    // It is named after its Monday, also when only its later part has walks.
    val summaries = weeks.groupBy { weekOf(it.from) }.map { (monday, parts) -> parts.total().copy(from = monday) }
        .sortedByDescending { it.from } + months.sortedByDescending { it.from }
    val rows: List<Pair<Any, @Composable (Modifier) -> Unit>> = buildList {
        starting?.let { add("starting" to { modifier -> StartingRow(it, now, modifier) }) }
        walks.forEach { walk -> add(walk.id to { modifier -> WalkRow(walk, now, modifier) { delete(walk.id) } }) }
        summaries.forEach { add("${it.monthly} ${it.from}" to { modifier -> SummaryRow(it, modifier) }) }
    }
    LazyColumn(
        Modifier.fillMaxSize().testTag("walks"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        item { Title(stringResource(R.string.record_of_walks)) }
        if (rows.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.no_walks),
                    Modifier.padding(start = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(rows, key = { _, row -> row.first }) { index, row ->
            row.second(Modifier.listRow(index, rows.size))
        }
    }
}

/** A walk that is too short to count yet, so it has earned nothing and can't be deleted. */
@Composable
private fun StartingRow(walk: Stretch, now: Instant, modifier: Modifier) {
    val context = LocalContext.current
    val on = day(context, walk.first, now).replaceFirstChar { it.uppercase() }
    Column(
        modifier.testTag("starting").fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        Arrangement.spacedBy(2.dp),
    ) {
        Text(stringResource(R.string.walk_title, on, walk.minutes), style = MaterialTheme.typography.titleMedium.typed())
        Text(
            stringResource(R.string.from_to, clockTime(context, walk.first), stringResource(R.string.now)),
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
    Row(
        modifier.testTag("summary ${summary.from}").padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.typed())
            val ink = MaterialTheme.colorScheme.onSurface
            Text(
                pluralStringResource(R.plurals.walks_walked, summary.walks, summary.walks, summary.walkedMinutes),
                style = MaterialTheme.typography.bodyMedium.typed(),
                color = ink,
            )
            summary.steps?.let { Text(steps(it), style = MaterialTheme.typography.bodyMedium.typed(), color = ink) }
        }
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
    // A walk added by hand has only its end.
    val on = day(context, walk.startedAt ?: walk.endedAt, now).replaceFirstChar { it.uppercase() }
    // A noticed walk's last minute is walked too, so it ends a minute after that one starts.
    val end = if (walk.startedAt == null) walk.endedAt else walk.endedAt.plus(1, ChronoUnit.MINUTES)
    val times = when {
        walk.startedAt == null -> clockTime(context, end)
        goingOn -> stringResource(R.string.from_to, clockTime(context, walk.startedAt), stringResource(R.string.now))
        else -> timeSpan(context, walk.startedAt, end)
    }
    Row(
        modifier.testTag("walk ${walk.id}").padding(start = 20.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.walk_title, on, walk.walkedMinutes),
                style = MaterialTheme.typography.titleMedium.typed(),
            )
            // Typed letters are thin, so they are in full ink.
            val ink = MaterialTheme.colorScheme.onSurface
            Text(times, style = MaterialTheme.typography.bodyMedium.typed(), color = ink)
            walk.steps?.let { Text(steps(it), style = MaterialTheme.typography.bodyMedium.typed(), color = ink) }
        }
        Text(
            stringResource(R.string.walk_earned, walk.earned),
            Modifier.padding(horizontal = 8.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium.typed(),
        )
        val ended = dayAndTime(context, end, now)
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

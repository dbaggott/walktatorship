package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.isGoingOn
import java.text.NumberFormat
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale

/** The walks, newest first. */
@Composable
fun Walks(ledger: Ledger, now: Instant, delete: (Long) -> Unit) {
    val walks = ledger.shownWalks.filter { it.source == Source.WALK }
        .sortedWith(compareBy<Walk> { it.endedAt }.thenBy { it.id }).reversed()
    LazyColumn(
        Modifier.fillMaxSize().testTag("walks"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        item { Title(stringResource(R.string.record_of_walks)) }
        if (walks.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.no_walks),
                    Modifier.padding(start = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(walks, key = { _, walk -> walk.id }) { index, walk ->
            WalkRow(walk, now, Modifier.listRow(index, walks.size)) { delete(walk.id) }
        }
    }
}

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
            walk.steps?.let {
                Text(
                    pluralStringResource(R.plurals.steps, it, NumberFormat.getIntegerInstance(Locale.US).format(it)),
                    style = MaterialTheme.typography.bodyMedium.typed(),
                    color = ink,
                )
            }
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

package app.dnbg.walktatorship

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.FreeChoices
import app.dnbg.walktatorship.counting.MINUTES_TO_ADD_APPS
import app.dnbg.walktatorship.counting.Numbers
import app.dnbg.walktatorship.counting.mayAddFreeApps
import java.time.Instant

/** The numbers that count now, to look at, and the apps that use no minutes. */
@Composable
fun Settings(store: LedgerStore, numbers: Numbers, balance: Int) {
    val context = LocalContext.current
    val apps = remember { installedApps(context) }
    val freeApps = remember { FreeAppsStore(context) }
    var choices by remember { mutableStateOf(freeApps.load()) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }

    // Those that are always free are in neither list.
    val (using, free) = remember(choices) {
        val always = alwaysFree(context)
        val uses = usesMinutes(context)
        apps.filterNot { always(it.id) }.partition { uses(it.id) }
    }
    val mayAdd = mayAddFreeApps(balance)

    fun change(changed: (FreeChoices) -> FreeChoices) {
        // First, so that the time until now counts as it was.
        countScreenTime(context)
        choices = changed(freeApps.load()).also(freeApps::save)
    }

    fun add(app: String) {
        countScreenTime(context)
        // The minutes may have gone down since the list came up.
        if (mayAddFreeApps(store.load().balance(Instant.now()))) change { it.add(app) }
        adding = false
    }

    LazyColumn(
        Modifier.fillMaxSize().testTag("settings"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 32.dp),
    ) {
        item { Title(stringResource(R.string.settings)) }
        item { Heading(stringResource(R.string.times)) }
        item { TimeFormat() }
        item { Heading(stringResource(R.string.walking)) }
        item {
            Card(colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp)) {
                    Setting(stringResource(R.string.rate_label), rate(numbers.halvesPerMinute))
                    HorizontalDivider()
                    Setting(stringResource(R.string.lasts_label), lasting(numbers.lasts))
                    Text(
                        stringResource(R.string.numbers_follow_level),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item { Heading(stringResource(R.string.free_apps)) }
        item {
            Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 16.dp), Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.always_free),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button({ adding = true }, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = mayAdd) {
                    Icon(painterResource(R.drawable.ic_add), null, Modifier.padding(end = 8.dp).size(18.dp))
                    Text(stringResource(R.string.add_app))
                }
                if (!mayAdd) {
                    Text(
                        stringResource(R.string.add_locked, MINUTES_TO_ADD_APPS, balance),
                        Modifier.testTag("addLocked"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        itemsIndexed(free, key = { _, app -> app.id }) { index, app ->
            Row(
                Modifier.listRow(index, free.size).padding(start = 20.dp, top = 6.dp, end = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(app.name, Modifier.weight(1f))
                IconAction(
                    R.drawable.ic_delete,
                    stringResource(R.string.remove_app, app.name),
                    Modifier.testTag("remove ${app.id}"),
                ) {
                    // Ask first when it couldn't be added back right away.
                    if (mayAdd) change { it.remove(app.id) } else removing = app.id
                }
            }
        }
    }

    if (adding && mayAdd) {
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text(stringResource(R.string.add_app)) },
            text = {
                LazyColumn {
                    items(using, key = { it.id }) { app ->
                        Text(
                            app.name,
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable { add(app.id) }
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                        )
                    }
                }
            },
            confirmButton = { TextButton({ adding = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    free.find { it.id == removing }?.let { app ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(stringResource(R.string.remove_title, app.name)) },
            text = { Text(stringResource(R.string.remove_text, MINUTES_TO_ADD_APPS)) },
            confirmButton = {
                ConfirmButton(stringResource(R.string.remove), Modifier.testTag("confirm"), destructive = true) {
                    change { it.remove(app.id) }
                    removing = null
                }
            },
            dismissButton = { TextButton({ removing = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** AM and PM, or 24 hours, for every time the app shows. */
@Composable
private fun TimeFormat() {
    val context = LocalContext.current
    var full by remember { mutableStateOf(shows24Hours(context)) }
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        listOf(false to R.string.am_pm, true to R.string.hours_24).forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = full == value,
                onClick = {
                    full = value
                    show24Hours(context, value)
                },
                shape = SegmentedButtonDefaults.itemShape(index, 2),
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = 28.dp, bottom = 12.dp),
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun Setting(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
    }
}

package app.dnbg.walktatorship

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.FreeChoices
import app.dnbg.walktatorship.counting.MINUTES_TO_ADD_APPS
import app.dnbg.walktatorship.counting.Rules
import app.dnbg.walktatorship.counting.mayAddFreeApps
import java.time.Instant

/** The numbers a person can change, and the apps that use no minutes. */
@Composable
fun Settings(store: LedgerStore, rules: Rules, balance: Int, changeNumbers: () -> Unit, back: () -> Unit) {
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

    BackHandler(onBack = back)
    LazyColumn(
        Modifier.fillMaxSize().safeDrawingPadding().testTag("settings"),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column {
                TextButton(back) { Text(stringResource(R.string.back)) }
                Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
            }
        }
        item {
            val rate = rules.screenMinutesPerMinuteWalked
            val hours = rules.hoursToUse
            Column(Modifier.padding(top = 16.dp)) {
                Text(stringResource(R.string.walking), style = MaterialTheme.typography.titleMedium)
                Setting(stringResource(R.string.rate_label), pluralStringResource(R.plurals.minutes, rate, rate))
                Setting(stringResource(R.string.lasts_label), pluralStringResource(R.plurals.hours, hours, hours))
                TextButton(changeNumbers) { Text(stringResource(R.string.change_numbers)) }
            }
        }
        item {
            Column(Modifier.padding(top = 16.dp), Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.free_apps), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.always_free), style = MaterialTheme.typography.bodyMedium)
                Button({ adding = true }, enabled = mayAdd) { Text(stringResource(R.string.add_app)) }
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
        items(free, key = { it.id }) { app ->
            Column {
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(app.name, Modifier.weight(1f))
                    TextButton(
                        // Ask first when it couldn't be added back right away.
                        { if (mayAdd) change { it.remove(app.id) } else removing = app.id },
                        Modifier.testTag("remove ${app.id}"),
                    ) { Text(stringResource(R.string.remove)) }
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
                        Text(app.name, Modifier.fillMaxWidth().clickable { add(app.id) }.padding(vertical = 14.dp))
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
                TextButton(
                    {
                        change { it.remove(app.id) }
                        removing = null
                    },
                    Modifier.testTag("confirm"),
                ) { Text(stringResource(R.string.remove)) }
            },
            dismissButton = { TextButton({ removing = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Setting(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.spacedBy(16.dp)) {
        Text(label, Modifier.weight(1f))
        Text(value)
    }
}

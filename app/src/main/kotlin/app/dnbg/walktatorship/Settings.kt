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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.FreeChoices
import app.dnbg.walktatorship.counting.MINUTES_TO_ADD_APPS
import app.dnbg.walktatorship.counting.mayAddFreeApps
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.resting
import app.dnbg.walktatorship.counting.sacrificing
import java.time.Instant

/** How times are written, light or dark, the apps that use no minutes, privacy, and the app's version. */
@Composable
fun Settings(
    store: LedgerStore,
    balance: Int,
    pledgedUntil: Instant?,
    sacrificedUntil: Instant?,
    rest: RestSetting,
    setRest: (Boolean, Int) -> Unit,
) {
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
    val mayAdd = pledgedUntil == null && sacrificedUntil == null && rest.lockedUntil == null &&
        mayAddFreeApps(balance)
    // Whether to say why an app can't be added, which pressing the button asks.
    var refused by remember { mutableStateOf(false) }
    LaunchedEffect(mayAdd) { if (mayAdd) refused = false }
    val locked = stringResource(R.string.locked)

    fun change(changed: (FreeChoices) -> FreeChoices) {
        // First, so that the time until now counts as it was.
        countScreenTime(context)
        choices = changed(freeApps.load()).also(freeApps::save)
    }

    fun add(app: String) {
        countScreenTime(context)
        // The minutes may have gone down since the list came up.
        val ledger = store.load()
        val now = Instant.now()
        val blocked = ledger.pledging(now) != null || ledger.sacrificing(now) != null || ledger.resting(now) != null
        if (!blocked && mayAddFreeApps(ledger.balance(now))) change { it.add(app) }
        adding = false
    }

    LazyColumn(
        Modifier.fillMaxSize().testTag("settings"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 32.dp),
    ) {
        item { Title(stringResource(R.string.settings)) }
        item { Heading(stringResource(R.string.times)) }
        item { TimeFormat() }
        item { Heading(stringResource(R.string.theme)) }
        item { Theme() }
        item { Heading(stringResource(R.string.public_health)) }
        item { RestCard(rest, setRest) }
        item { Heading(stringResource(R.string.free_apps)) }
        item {
            Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 16.dp), Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.always_free),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    { if (mayAdd) adding = true else refused = true },
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("add")
                        .semantics { if (!mayAdd) stateDescription = locked },
                    shape = RectangleShape,
                    // Locked, it can still be pressed, so it looks neither on nor off.
                    colors = if (mayAdd) {
                        ButtonDefaults.buttonColors()
                    } else {
                        ButtonDefaults.buttonColors(
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                ) {
                    Icon(painterResource(R.drawable.ic_add), null, Modifier.padding(end = 8.dp).size(18.dp))
                    Text(stringResource(R.string.add_app))
                }
            }
        }
        itemsIndexed(free, key = { _, app -> app.id }) { index, app ->
            Row(
                Modifier.listRow(index, free.size).padding(start = 20.dp, top = 6.dp, end = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(app.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.typed())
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
        item { Privacy() }
        item { Version() }
    }

    if (adding && mayAdd) {
        PaperDialog(
            stringResource(R.string.add_app),
            close = { adding = false },
            buttons = { QuietButton(stringResource(R.string.cancel)) { adding = false } },
            scrolls = false,
        ) {
            LazyColumn {
                items(using, key = { it.id }) { app ->
                    Text(
                        app.name,
                        Modifier.fillMaxWidth().clickable { add(app.id) }.padding(horizontal = 8.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyLarge.typed(),
                    )
                }
            }
        }
    }
    if (refused && !mayAdd) {
        ExemptionDenied(balance, pledgedUntil, sacrificedUntil, rest.lockedUntil) { refused = false }
    }
    free.find { it.id == removing }?.let { app ->
        AskDialog(
            title = stringResource(R.string.remove_title, app.name),
            text = stringResource(R.string.remove_text, MINUTES_TO_ADD_APPS),
            confirm = stringResource(R.string.remove),
            close = { removing = null },
            destructive = true,
        ) {
            change { it.remove(app.id) }
            removing = null
        }
    }
}

/** The button for the paper that says how the Walktatorship treats privacy. */
@Composable
private fun Privacy() {
    var reading by rememberSaveable { mutableStateOf(false) }
    SecondButton(stringResource(R.string.privacy), Modifier.fillMaxWidth().padding(top = 24.dp).testTag("privacy")) {
        reading = true
    }
    if (reading) PrivacyPaper { reading = false }
}

/** How the Walktatorship treats privacy. */
@Composable
private fun PrivacyPaper(close: () -> Unit) {
    PaperDialog(
        stringResource(R.string.privacy),
        close,
        buttons = { ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood"), act = close) },
    ) {
        Text(stringResource(R.string.privacy_vigilant))
        Text(stringResource(R.string.privacy_recorded))
        Text(stringResource(R.string.privacy_network))
        Text(stringResource(R.string.privacy_health))
        // The punchline, apart from the rest.
        DoubleRule(Modifier.padding(top = 12.dp))
        Text(
            stringResource(R.string.privacy_secret),
            Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontStyle = FontStyle.Italic,
        )
    }
}

/** Which version of the app this is. */
@Composable
private fun Version() {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    Quiet(stringResource(R.string.version, version), Modifier.fillMaxWidth().padding(top = 24.dp), TextAlign.Center)
}

/** Why an app can't be added now. */
@Composable
private fun ExemptionDenied(
    balance: Int,
    pledgedUntil: Instant?,
    sacrificedUntil: Instant?,
    restingUntil: Instant?,
    close: () -> Unit,
) {
    PaperDialog(
        stringResource(R.string.exemption_title),
        close,
        buttons = { ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood"), act = close) },
    ) {
        if (restingUntil != null && pledgedUntil == null) {
            val until = endTime(LocalContext.current, restingUntil, Instant.now())
            Text(stringResource(R.string.exemption_rest, until), Modifier.testTag("addLocked"))
        } else if (pledgedUntil != null) {
            val until = dayAndTime(LocalContext.current, pledgedUntil, Instant.now())
            Text(stringResource(R.string.exemption_pledge, until), Modifier.testTag("addLocked"))
        } else if (sacrificedUntil == null) {
            Text(stringResource(R.string.exemption_text, MINUTES_TO_ADD_APPS, balance), Modifier.testTag("addLocked"))
            Text(stringResource(R.string.exemption_walk))
        } else {
            val until = dayAndTime(LocalContext.current, sacrificedUntil, Instant.now())
            Text(stringResource(R.string.exemption_sacrifice, until), Modifier.testTag("addLocked"))
        }
        RubberStamp(
            stringResource(R.string.denied),
            MaterialTheme.colorScheme.error,
            // Room for its corners, which stick out as it is askew.
            Modifier.align(Alignment.CenterHorizontally).padding(vertical = 20.dp),
            large = true,
        )
    }
}

/** AM and PM, or 24 hours, for every time the app shows. */
@Composable
private fun TimeFormat() {
    val context = LocalContext.current
    var full by remember { mutableStateOf(shows24Hours(context)) }
    Choice(listOf(false to R.string.am_pm, true to R.string.hours_24), full) {
        full = it
        show24Hours(context, it)
    }
}

/** Light, dark, or as the phone is. */
@Composable
private fun Theme() {
    val context = LocalContext.current
    var chosen by remember { mutableStateOf(themeChoice(context)) }
    val options = listOf(
        ThemeChoice.LIGHT to R.string.theme_light,
        ThemeChoice.DARK to R.string.theme_dark,
        ThemeChoice.SYSTEM to R.string.theme_system,
    )
    Choice(options, chosen) {
        chosen = it
        chooseTheme(context, it)
    }
}

/** A row of buttons, of which the one for [chosen] is selected. */
@Composable
private fun <T> Choice(options: List<Pair<T, Int>>, chosen: T, choose: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = chosen == value,
                onClick = { choose(value) },
                shape = RectangleShape,
            ) { Text(stringResource(label)) }
        }
    }
}

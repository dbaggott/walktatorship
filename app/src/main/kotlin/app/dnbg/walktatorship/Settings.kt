package app.dnbg.walktatorship

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.MINUTES_TO_REMOVE_APPS
import app.dnbg.walktatorship.counting.mayRemoveRationedApps
import app.dnbg.walktatorship.counting.pledging
import app.dnbg.walktatorship.counting.resting
import app.dnbg.walktatorship.counting.sacrificing
import java.time.Instant

/** Where the privacy policy is, which Google Play asks the app to link to. */
const val PRIVACY_POLICY = "https://walktatorship.dnbg.app/privacy"

/** Opens the policy in the browser, which takes no permission to use the internet. */
private fun openPrivacyPolicy(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY)))
    } catch (_: ActivityNotFoundException) {
        // A phone without a browser can only be told where it is.
        Toast.makeText(context, PRIVACY_POLICY, Toast.LENGTH_LONG).show()
    }
}

/** How times are written, light or dark, the rationed apps, privacy, and the app's version. */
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
    val apps = remember { rationableApps(context) }
    val rationedApps = remember { RationedAppsStore(context) }
    var chosen by remember { mutableStateOf(rationedApps.load()) }
    var adding by rememberSaveable { mutableStateOf(false) }
    // The app that is about to be added, and couldn't be taken off right away.
    var asking by rememberSaveable { mutableStateOf<String?>(null) }

    val (rationed, others) = remember(chosen) { apps.partition { it.id in chosen } }
    // The list is never left without an app that is on the phone.
    val last = rationed.size <= 1
    val mayRemove = pledgedUntil == null && sacrificedUntil == null && rest.lockedUntil == null &&
        mayRemoveRationedApps(balance)
    // Whether to say why an app can't be taken off, which pressing its button asks.
    var refused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(mayRemove, last) { if (mayRemove && !last) refused = false }
    val locked = stringResource(R.string.locked)

    fun change(changed: (Set<String>) -> Set<String>) {
        // First, so that the time until now counts as it was.
        countScreenTime(context)
        chosen = changed(rationedApps.load()).also(rationedApps::save)
    }

    fun remove(app: String) {
        countScreenTime(context)
        // The minutes may have gone down since the screen was drawn.
        val ledger = store.load()
        val now = Instant.now()
        val blocked = ledger.pledging(now) != null || ledger.sacrificing(now) != null || ledger.resting(now) != null
        if (!last && !blocked && mayRemoveRationedApps(ledger.balance(now))) change { it - app } else refused = true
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
        item { Heading(stringResource(R.string.rationed_apps)) }
        item {
            Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 16.dp), Arrangement.spacedBy(12.dp)) {
                Quiet(stringResource(R.string.rationed_explained))
                MainButton(stringResource(R.string.add_app), Modifier.fillMaxWidth().testTag("add")) { adding = true }
            }
        }
        itemsIndexed(rationed, key = { _, app -> app.id }) { index, app ->
            Row(
                Modifier.listRow(index, rationed.size).padding(start = 20.dp, top = 6.dp, end = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(app.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.typed())
                val open = mayRemove && !last
                // Locked, it can still be pressed, to say why.
                IconAction(
                    if (open) R.drawable.ic_delete else R.drawable.ic_lock,
                    stringResource(R.string.remove_app, app.name),
                    Modifier.testTag("remove ${app.id}").semantics { if (!open) stateDescription = locked },
                ) { remove(app.id) }
            }
        }
        item { Privacy() }
        item { Version() }
    }

    if (adding) {
        PaperDialog(
            stringResource(R.string.add_app),
            close = { adding = false },
            buttons = { QuietButton(stringResource(R.string.cancel)) { adding = false } },
            scrolls = false,
        ) {
            LazyColumn {
                items(others, key = { it.id }) { app ->
                    Text(
                        app.name,
                        Modifier.fillMaxWidth()
                            .clickable {
                                // Ask first when it couldn't be taken off right away.
                                if (mayRemove) change { it + app.id } else asking = app.id
                                adding = false
                            }
                            .padding(horizontal = 8.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyLarge.typed(),
                    )
                }
            }
        }
    }
    others.find { it.id == asking }?.let { app ->
        AskDialog(
            title = stringResource(R.string.add_title, app.name),
            text = stringResource(R.string.add_text, MINUTES_TO_REMOVE_APPS),
            confirm = stringResource(R.string.add),
            close = { asking = null },
            destructive = true,
        ) {
            change { it + app.id }
            asking = null
        }
    }
    if (refused && (last || !mayRemove)) {
        RemovalDenied(last, balance, pledgedUntil, sacrificedUntil, rest.lockedUntil) { refused = false }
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
    val context = LocalContext.current
    PaperDialog(
        stringResource(R.string.privacy),
        close,
        buttons = {
            QuietButton(stringResource(R.string.privacy_policy), Modifier.testTag("policy")) {
                openPrivacyPolicy(context)
            }
            ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood"), act = close)
        },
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

/** Why an app can't be taken off the list now. */
@Composable
private fun RemovalDenied(
    last: Boolean,
    balance: Int,
    pledgedUntil: Instant?,
    sacrificedUntil: Instant?,
    restingUntil: Instant?,
    close: () -> Unit,
) {
    PaperDialog(
        stringResource(R.string.removal_title),
        close,
        buttons = { ConfirmButton(stringResource(R.string.understood), Modifier.testTag("understood"), act = close) },
    ) {
        val tagged = Modifier.testTag("removeLocked")
        if (last) {
            Text(stringResource(R.string.removal_last), tagged)
        } else if (restingUntil != null && pledgedUntil == null) {
            val until = endTime(LocalContext.current, restingUntil, Instant.now())
            Text(stringResource(R.string.removal_rest, until), tagged)
        } else if (pledgedUntil != null) {
            val until = dayAndTime(LocalContext.current, pledgedUntil, Instant.now())
            Text(stringResource(R.string.removal_pledge, until), tagged)
        } else if (sacrificedUntil == null) {
            Text(stringResource(R.string.removal_text, MINUTES_TO_REMOVE_APPS, balance), tagged)
            Text(stringResource(R.string.walk_suggested))
        } else {
            val until = dayAndTime(LocalContext.current, sacrificedUntil, Instant.now())
            Text(stringResource(R.string.removal_sacrifice, until), tagged)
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

package app.dnbg.walktatorship

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.MINUTES_TO_REMOVE_APPS
import app.dnbg.walktatorship.counting.PERMITS
import app.dnbg.walktatorship.counting.REST_LENGTH
import app.dnbg.walktatorship.counting.STAMP_MINUTES
import app.dnbg.walktatorship.counting.STARTING_MINUTES
import kotlinx.coroutines.delay

/** The intro's pages, in their order. Blocking is asked for last. */
private enum class Step { WELCOME, HOW, CHOOSE, WALKS, USAGE, BLOCKING }

private val PERMISSIONS = listOf(Step.WALKS, Step.USAGE, Step.BLOCKING)

/** The apps that most often harm those who use them too much. Browsers are asked of the phone. */
private val SOCIAL = setOf(
    "com.facebook.katana",
    "com.facebook.lite",
    "com.instagram.android",
    "com.instagram.barcelona",
    "com.zhiliaoapp.musically",
    "com.ss.android.ugc.trill",
    "com.twitter.android",
    "com.snapchat.android",
    "com.linkedin.android",
    "com.pinterest",
    "com.tumblr",
    "com.bereal.ft",
    "xyz.blueskyweb.app",
    "org.joinmastodon.android",
    "com.truthsocial.android.app",
    "com.vkontakte.android",
    "com.sina.weibo",
    "com.discord",
)

private val VIDEO = setOf(
    "com.google.android.youtube",
    "com.reddit.frontpage",
    "tv.twitch.android.app",
    "com.kick.mobile",
    "com.netflix.mediaclient",
    "com.amazon.avod.thirdpartyclient",
    "com.disney.disneyplus",
    "com.hulu.plus",
    "com.wbd.stream",
    "com.hbo.hbonow",
    "com.peacocktv.peacockandroid",
    "com.cbs.app",
    "com.apple.atve.androidtv.appletv",
    "com.crunchyroll.crunchyroid",
    "com.plexapp.android",
    "com.ninegag.android.app",
    "com.quora.android",
)

private fun preferences(context: Context) = context.getSharedPreferences("intro", Context.MODE_PRIVATE)

/** Whether a person has been through the intro. */
fun introDone(context: Context) = preferences(context).getBoolean("done", false)

fun finishIntro(context: Context) {
    preferences(context).edit().putBoolean("done", true).apply()
}

/** Where the intro was left, which is no further than the apps while none is chosen. */
private fun leftAt(context: Context): Step {
    val name = preferences(context).getString("step", null)
    val step = Step.entries.find { it.name == name } ?: Step.WELCOME
    return if (step > Step.CHOOSE && !rationsSomething(context)) Step.CHOOSE else step
}

/** What someone new to the app is told and asked before anything else. [done] is called at its end. */
@Composable
fun Intro(done: () -> Unit) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(leftAt(context)) }

    fun go(to: Step) {
        step = to
        preferences(context).edit().putString("step", to.name).apply()
    }

    fun next() {
        if (step == Step.entries.last()) {
            finishIntro(context)
            done()
        } else {
            go(Step.entries[step.ordinal + 1])
        }
    }

    BackHandler(step != Step.WELCOME) { go(Step.entries[step.ordinal - 1]) }
    Column(Modifier.fillMaxSize().safeDrawingPadding().testTag("intro")) {
        Masthead()
        when (step) {
            Step.WELCOME -> Welcome(::next)
            Step.HOW -> How(::next)
            Step.CHOOSE -> Choose(::next)
            else -> Permission(step, ::next)
        }
    }
}

/** A page of the intro: what is on it scrolls, and [buttons] stay below. */
@Composable
private fun ColumnScope.Page(buttons: @Composable ColumnScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    // Its own for each page, so that each starts at the top.
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(SCREEN_EDGE),
        Arrangement.spacedBy(16.dp),
        content = content,
    )
    Buttons(buttons)
}

@Composable
private fun Buttons(buttons: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = SCREEN_EDGE, end = SCREEN_EDGE, top = 8.dp, bottom = 12.dp),
        Arrangement.spacedBy(8.dp),
        content = buttons,
    )
}

@Composable
private fun Next(@StringRes text: Int, enabled: Boolean = true, act: () -> Unit) {
    MainButton(stringResource(text), Modifier.fillMaxWidth().testTag("next"), enabled, act)
}

@Composable
private fun PageTitle(@StringRes text: Int) {
    Text(
        stringResource(text),
        Modifier.fillMaxWidth().semantics { heading() },
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineMedium,
    )
}

@Composable
private fun ColumnScope.Welcome(next: () -> Unit) {
    Page({ Next(R.string.intro_ready, act = next) }) {
        Form(spacing = 16.dp) {
            PageTitle(R.string.intro_welcome_title)
            DoubleRule()
            Text(stringResource(R.string.intro_welcome), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.intro_truth), style = MaterialTheme.typography.bodyLarge)
            RubberStamp(
                stringResource(R.string.intro_reborn),
                MaterialTheme.colorScheme.error,
                Modifier.align(Alignment.CenterHorizontally).padding(vertical = 24.dp),
                large = true,
            )
        }
    }
}

@Composable
private fun ColumnScope.How(next: () -> Unit) {
    // What a new person gets, and the rest as it is from the start.
    val rest = Ledger().restAfter
    Page({ Next(R.string.understood, act = next) }) {
        Form(spacing = 14.dp) {
            PageTitle(R.string.intro_how_title)
            DoubleRule()
            Text(stringResource(R.string.intro_how), style = MaterialTheme.typography.bodyLarge)
            val earns = PERMITS.first().numbers.halvesPerMinute / 2
            Fact(R.string.intro_earns, stringResource(R.string.intro_earns_value, earns))
            Fact(R.string.intro_starts, stringResource(R.string.intro_starts_value, STARTING_MINUTES))
            Quiet(stringResource(R.string.intro_ration, STAMP_MINUTES))
            DoubleRule()
            Text(stringResource(R.string.compulsory_rest), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.intro_rest, rest, REST_LENGTH.toMinutes().toInt()),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** A line of a form: what it is about, and typed below it, how much. */
@Composable
private fun Fact(@StringRes label: Int, value: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Quiet(stringResource(label))
        Text(
            value,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleLarge.typed(),
        )
    }
}

/** A part of the list of apps, under its name. */
private class Group(@param:StringRes val title: Int, val apps: List<App>)

/** All apps that can be rationed, the usual suspects first. None is ticked for anyone. */
@Composable
private fun ColumnScope.Choose(next: () -> Unit) {
    val context = LocalContext.current
    val store = remember { RationedAppsStore(context) }
    var chosen by remember { mutableStateOf(store.load()) }
    val (suspects, others) = remember {
        val apps = rationableApps(context)
        val browsers = browsers(context)
        val social = apps.filter { it.id in SOCIAL }
        val video = apps.filter { it.id in VIDEO }
        val web = apps.filter { it.id in browsers && it.id !in SOCIAL && it.id !in VIDEO }
        val suspects = listOf(
            Group(R.string.intro_social, social),
            Group(R.string.intro_video, video),
            Group(R.string.intro_browsers, web),
        ).filter { it.apps.isNotEmpty() }
        val listed = (social + video + web).toSet()
        suspects to Group(R.string.intro_others, apps - listed)
    }
    val count = (suspects + others).sumOf { group -> group.apps.count { it.id in chosen } }

    fun toggle(app: String) {
        // First, so that the time until now counts as it was.
        countScreenTime(context)
        chosen = store.load().let { if (app in it) it - app else it + app }.also(store::save)
    }

    LazyColumn(
        Modifier.weight(1f).fillMaxWidth().testTag("apps"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 16.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 4.dp, vertical = 4.dp), Arrangement.spacedBy(8.dp)) {
                PageTitle(R.string.rationed_apps)
                Text(stringResource(R.string.intro_choose), style = MaterialTheme.typography.bodyLarge)
                Quiet(stringResource(R.string.intro_choose_later, MINUTES_TO_REMOVE_APPS))
            }
        }

        fun group(group: Group, heading: @Composable () -> Unit) {
            item(key = group.title) { heading() }
            itemsIndexed(group.apps, key = { _, app -> app.id }) { index, app ->
                AppRow(app, app.id in chosen, index, group.apps.size) { toggle(app.id) }
            }
        }
        if (suspects.isNotEmpty()) {
            item { Heading(stringResource(R.string.intro_suspects), top = 16.dp) }
            suspects.forEach { suspect ->
                group(suspect) {
                    Quiet(stringResource(suspect.title), Modifier.padding(start = 4.dp, top = 8.dp, bottom = 6.dp))
                }
            }
        }
        if (others.apps.isNotEmpty()) group(others) { Heading(stringResource(others.title)) }
    }
    DoubleRule(Modifier.padding(horizontal = SCREEN_EDGE))
    Buttons {
        Quiet(
            if (count == 0) {
                stringResource(R.string.intro_none)
            } else {
                pluralStringResource(R.plurals.intro_chosen, count, count)
            },
            Modifier.fillMaxWidth(),
            TextAlign.Center,
        )
        Next(R.string.intro_next, enabled = count > 0, act = next)
    }
}

@Composable
private fun AppRow(app: App, ticked: Boolean, index: Int, count: Int, toggle: () -> Unit) {
    Row(
        Modifier.listRow(index, count)
            .testTag("app ${app.id}")
            .toggleable(ticked, role = Role.Checkbox) { toggle() }
            .heightIn(min = 52.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically,
    ) {
        CheckBoxMark(ticked, MaterialTheme.colorScheme.primary)
        Text(app.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.typed())
    }
}

/** One thing the app needs, on the card that Home asks for it with. It can be skipped. */
@Composable
private fun ColumnScope.Permission(step: Step, next: () -> Unit) {
    val context = LocalContext.current
    fun granted() = when (step) {
        Step.WALKS -> noticing(context).let { it == Noticing.ON || it == Noticing.NOTIFICATIONS_OFF }
        Step.USAGE -> maySeeUsage(context)
        else -> blockingIsOn(context)
    }

    // Given in the phone's dialogs and settings, so it is looked for while the app is in front.
    var looks by remember { mutableIntStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                looks++
                delay(500)
            }
        }
    }
    val noticing = remember(looks) { noticing(context) }
    val given = remember(looks, step) { granted() }
    val last = step == PERMISSIONS.last()
    var asking by rememberSaveable { mutableStateOf<Access?>(null) }

    Page({
        if (given) {
            Next(if (last) R.string.intro_enter else R.string.intro_next, act = next)
        } else {
            SecondButton(
                stringResource(if (last) R.string.intro_skip_enter else R.string.intro_skip),
                Modifier.fillMaxWidth().testTag("skip"),
                act = next,
            )
            Quiet(stringResource(R.string.intro_skipped_later), Modifier.fillMaxWidth(), TextAlign.Center)
        }
    }) {
        Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
            PageTitle(R.string.intro_papers)
            Quiet(
                stringResource(R.string.intro_permission, PERMISSIONS.indexOf(step) + 1, PERMISSIONS.size),
                Modifier.fillMaxWidth(),
                TextAlign.Center,
            )
        }
        when (step) {
            // Says nothing once walks are noticed and the notification shows.
            Step.WALKS -> NoticingCard(noticing)
            Step.USAGE -> if (!given) NotCountingCard { asking = Access.USAGE }
            else -> if (!given) NotBlockingCard { asking = Access.BLOCKING }
        }
        // Declining what is asked for goes on, as skipping does.
        asking?.let { Disclosure(it, close = { asking = null }, declined = next) }
        if (given) {
            Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), Alignment.Center) {
                RubberStamp(stringResource(R.string.granted), MaterialTheme.colorScheme.primary, large = true)
            }
        }
    }
}

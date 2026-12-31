package app.dnbg.walktatorship

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telecom.TelecomManager

// Which apps use minutes: those a person has rationed. All others are free.

/** Free whatever a person chooses, as are home screens, so that the phone can always be used to call for help. */
private val ALWAYS_FREE = setOf(
    // Walktatorship, also the development build beside a released one.
    "app.dnbg.walktatorship",
    "app.dnbg.walktatorship.debug",
    // Phone calls.
    "com.google.android.dialer",
    "com.android.dialer",
    "com.samsung.android.dialer",
    "com.samsung.android.incallui",
    "com.android.incallui",
    "com.android.phone",
    "com.android.server.telecom",
    // Emergencies: calling for help, and the warnings sent to everyone nearby.
    "com.android.emergency",
    "com.google.android.apps.safetyhub",
    "com.android.cellbroadcastreceiver",
    "com.android.cellbroadcastreceiver.module",
    "com.google.android.cellbroadcastreceiver",
    // Parts of the phone itself, which come up over other apps.
    "android",
    "com.android.systemui",
    "com.android.intentresolver",
    "com.android.permissioncontroller",
    "com.google.android.permissioncontroller",
    "com.google.android.providers.media.module",
)

/** An app as a person knows it. */
data class App(val id: String, val name: String)

/** The apps with an icon on the phone, by name. */
fun installedApps(context: Context): List<App> = context.packageManager
    .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL)
    .distinctBy { it.activityInfo.packageName }
    .map {
        val info = it.activityInfo.applicationInfo
        App(it.activityInfo.packageName, info.loadLabel(context.packageManager).toString())
    }
    .sortedBy { it.name.lowercase() }

private fun appsFor(context: Context, category: String) = context.packageManager
    .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category), PackageManager.MATCH_ALL)
    .map { it.activityInfo.packageName }

/** Says of an app whether it is free whatever a person chooses. */
fun alwaysFree(context: Context): (String) -> Boolean {
    val free = buildSet {
        addAll(ALWAYS_FREE)
        add(context.packageName)
        // The settings have a stand-in home screen for while the phone starts.
        addAll(appsFor(context, Intent.CATEGORY_HOME) - "com.android.settings")
        // The app the phone calls with.
        callsWith(context)?.let(::add)
    }
    return { it in free }
}

/**
 * The app the phone calls with. A person can pick another, which changes what
 * [usesMinutes] says with nothing installed or saved.
 */
fun callsWith(context: Context): String? = context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage

/** Says of an app whether it uses minutes. */
fun usesMinutes(context: Context): (String) -> Boolean {
    val always = alwaysFree(context)
    val rationed = RationedAppsStore(context).load()
    return { it in rationed && !always(it) }
}

/** The apps on the phone that can be rationed, by name. */
fun rationableApps(context: Context): List<App> {
    val always = alwaysFree(context)
    return installedApps(context).filterNot { always(it.id) }
}

/** Whether an app on the phone is rationed. Without one, a pledge would give up nothing. */
fun rationsSomething(context: Context): Boolean {
    val uses = usesMinutes(context)
    return RationedAppsStore(context).load().any {
        uses(it) && try {
            context.packageManager.getApplicationInfo(it, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}

/** The web browsers on the phone, in which social media works too. */
fun browsers(context: Context): Set<String> = context.packageManager
    .queryIntentActivities(
        Intent(Intent.ACTION_VIEW, Uri.parse("https://")).addCategory(Intent.CATEGORY_BROWSABLE),
        PackageManager.MATCH_ALL,
    )
    .map { it.activityInfo.packageName }
    .toSet()

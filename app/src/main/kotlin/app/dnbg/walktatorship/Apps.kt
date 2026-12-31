package app.dnbg.walktatorship

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.telecom.TelecomManager

// Which apps use minutes: those a person has rationed. All others are free.

private const val APK = "application/vnd.android.package-archive"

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

/**
 * The phone's settings and what installs and uninstalls apps, as most phones
 * name them, and the Play Store. [settingsAndInstallers] also asks the phone.
 */
private val SETTINGS_AND_INSTALLERS = setOf(
    "com.android.settings",
    "com.android.vending",
    "com.android.packageinstaller",
    "com.google.android.packageinstaller",
    "com.samsung.android.packageinstaller",
    "com.miui.packageinstaller",
)

/**
 * The parts of the phone where a person turns an app off or removes it, which
 * are never blocked: Google Play forbids using an accessibility service to keep
 * anyone from that. Of those the phone names, only what came with it counts, so
 * that another app can't get out of being rationed by offering to do the same.
 */
private fun settingsAndInstallers(context: Context): Set<String> {
    val ours = Uri.fromParts("package", context.packageName, null)
    @Suppress("DEPRECATION")
    val install = Intent(Intent.ACTION_INSTALL_PACKAGE).setDataAndType(Uri.parse("content://apk"), APK)
    val asked = listOf(
        Intent(Settings.ACTION_SETTINGS),
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, ours),
        Intent(Intent.ACTION_DELETE, ours),
        install,
        // An app store, which can uninstall what it shows.
        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")),
    )
    return SETTINGS_AND_INSTALLERS + asked
        .flatMap { context.packageManager.queryIntentActivities(it, PackageManager.MATCH_ALL) }
        .map { it.activityInfo }
        .filter { it.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0 }
        .map { it.packageName }
}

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
        addAll(appsFor(context, Intent.CATEGORY_HOME))
        addAll(settingsAndInstallers(context))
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

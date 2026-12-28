package app.dnbg.walktatorship

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.Telephony
import android.telecom.TelecomManager

// Which apps use no minutes. All others do.

private val ALWAYS_FREE = setOf(
    // Walktatorship, also the development build beside a released one.
    "app.dnbg.walktatorship",
    "app.dnbg.walktatorship.debug",
    // Maps and navigation, for those that don't say that is what they are.
    "com.google.android.apps.maps",
    "com.google.android.apps.mapslite",
    "com.google.android.apps.navlite",
    "com.waze",
    "net.osmand",
    "net.osmand.plus",
    "app.organicmaps",
    "app.comaps",
    "com.here.app.maps",
    "com.mapswithme.maps.pro",
    "com.sygic.aura",
    "com.tomtom.gplay.navapp",
    "com.citymapper.app.release",
    // Music, likewise. YouTube itself isn't here.
    "com.google.android.apps.youtube.music",
    "com.spotify.music",
    "com.apple.android.music",
    "com.amazon.mp3",
    "deezer.android.app",
    "com.aspiro.tidal",
    "com.soundcloud.android",
    "com.pandora.android",
    "com.sec.android.app.music",
    // Signal.
    "org.thoughtcrime.securesms",
    // Texting.
    "com.google.android.apps.messaging",
    "com.samsung.android.messaging",
    "com.android.messaging",
    "com.android.mms",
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

/** Says of an app whether it uses minutes. */
fun usesMinutes(context: Context): (String) -> Boolean {
    val packages = context.packageManager

    fun appsFor(category: String) = packages
        .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category), PackageManager.MATCH_ALL)
        .map { it.activityInfo.packageName }

    val free = buildSet {
        addAll(ALWAYS_FREE)
        add(context.packageName)
        // The settings have a stand-in home screen for while the phone starts.
        addAll(appsFor(Intent.CATEGORY_HOME) - "com.android.settings")
        addAll(appsFor(Intent.CATEGORY_APP_MAPS))
        addAll(appsFor(Intent.CATEGORY_APP_MUSIC))
        // The apps the phone texts and calls with.
        Telephony.Sms.getDefaultSmsPackage(context)?.let(::add)
        context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage?.let(::add)
    }
    val known = mutableMapOf<String, Boolean>()
    return { app ->
        known.getOrPut(app) {
            val category = try {
                packages.getApplicationInfo(app, 0).category
            } catch (_: PackageManager.NameNotFoundException) {
                ApplicationInfo.CATEGORY_UNDEFINED
            }
            app !in free && category != ApplicationInfo.CATEGORY_MAPS && category != ApplicationInfo.CATEGORY_AUDIO
        }
    }
}

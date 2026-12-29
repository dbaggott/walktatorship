package app.dnbg.walktatorship

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.MediaStore
import android.provider.Telephony
import android.telecom.TelecomManager

// Which apps use no minutes. All others do.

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

/** Free from the start. A person can take these off the list. */
private val FREE_FROM_START = setOf(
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
    // Signal and WhatsApp. Other personal messengers aren't here.
    "org.thoughtcrime.securesms",
    "com.whatsapp",
    "com.whatsapp.w4b",
    // Meetings and work chat, so that work can always get through. Email isn't here.
    "us.zoom.videomeetings",
    "com.google.android.apps.tachyon",
    "com.google.android.apps.dynamite",
    "com.Slack",
    "com.microsoft.teams",
    "com.cisco.wx2.android",
    "com.logmein.gotoconnect",
    "com.glip.mobile",
    "com.zoho.meeting",
    "com.zoho.chat",
    "org.jitsi.meet",
    "com.mattermost.rn",
    "chat.rocket.android",
    "com.zulipmobile",
    // Texting.
    "com.google.android.apps.messaging",
    "com.samsung.android.messaging",
    "com.android.messaging",
    "com.android.mms",
    // Cameras, for those the phone didn't come with.
    "com.google.android.GoogleCamera",
    "com.sec.android.app.camera",
    "com.android.camera",
    "com.android.camera2",
    "com.oneplus.camera",
    "com.oplus.camera",
    "com.motorola.camera3",
    "com.huawei.camera",
    "com.hihonor.camera",
    "com.sonyericsson.android.camera",
    "net.sourceforge.opencamera",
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

/**
 * The cameras the phone came with. Any app can say it is a camera, so one
 * installed later isn't free for saying so.
 */
private fun cameras(context: Context) = context.packageManager
    .queryIntentActivities(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA), PackageManager.MATCH_ALL)
    .filter { it.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0 }
    .map { it.activityInfo.packageName }

/** Says of an app whether it is free whatever a person chooses. */
fun alwaysFree(context: Context): (String) -> Boolean {
    val free = buildSet {
        addAll(ALWAYS_FREE)
        add(context.packageName)
        // The settings have a stand-in home screen for while the phone starts.
        addAll(appsFor(context, Intent.CATEGORY_HOME) - "com.android.settings")
        // The app the phone calls with.
        context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage?.let(::add)
    }
    return { it in free }
}

/**
 * The apps the phone calls and texts with. A person can pick others, which
 * changes what [usesMinutes] says with nothing installed or saved.
 */
fun callsAndTextsWith(context: Context): Pair<String?, String?> =
    context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage to
        Telephony.Sms.getDefaultSmsPackage(context)

/** Says of an app whether it uses minutes. */
fun usesMinutes(context: Context): (String) -> Boolean {
    val packages = context.packageManager
    val always = alwaysFree(context)
    val choices = FreeAppsStore(context).load()
    val fromStart = buildSet {
        addAll(FREE_FROM_START)
        addAll(appsFor(context, Intent.CATEGORY_APP_MAPS))
        addAll(appsFor(context, Intent.CATEGORY_APP_MUSIC))
        addAll(cameras(context))
        // The app the phone texts with.
        Telephony.Sms.getDefaultSmsPackage(context)?.let(::add)
    }
    val known = mutableMapOf<String, Boolean>()
    return { app ->
        known.getOrPut(app) {
            val category = try {
                packages.getApplicationInfo(app, 0).category
            } catch (_: PackageManager.NameNotFoundException) {
                ApplicationInfo.CATEGORY_UNDEFINED
            }
            val free = app in fromStart || category == ApplicationInfo.CATEGORY_MAPS ||
                category == ApplicationInfo.CATEGORY_AUDIO
            !always(app) && !choices.isFree(app, free)
        }
    }
}

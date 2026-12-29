package app.dnbg.walktatorship

import android.app.AppOpsManager
import android.app.Application
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.os.Process
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.counting.FreeChoices
import app.dnbg.walktatorship.counting.STARTING_MINUTES
import app.dnbg.walktatorship.counting.Stretch
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowUsageStatsManager

fun allowUsageAccess(context: Context, mode: Int = AppOpsManager.MODE_ALLOWED) {
    shadowOf(context.getSystemService(AppOpsManager::class.java))
        .setMode(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName, mode)
}

@RunWith(RobolectricTestRunner::class)
class ScreenTimeTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val start = Instant.now().truncatedTo(ChronoUnit.MINUTES)

    private fun at(minutes: Long) = start.plusSeconds(minutes * 60)

    /** 10 minutes walked, which earn 40, and none of those a person starts with. */
    private fun walked() {
        LedgerStore(app).update { it.use(STARTING_MINUTES, Instant.now()).count(Stretch(at(-30), at(-21), 10)) }
    }

    private fun opened(name: String, minute: Long) {
        shadowOf(app.getSystemService(UsageStatsManager::class.java)).addEvent(
            ShadowUsageStatsManager.EventBuilder.buildEvent()
                .setEventType(UsageEvents.Event.ACTIVITY_RESUMED)
                .setPackage(name)
                .setClass("$name.Main")
                .setTimeStamp(at(minute).toEpochMilli())
                .build(),
        )
    }

    private fun count(minute: Long) = countScreenTime(app, at(minute).plusSeconds(2))

    private fun balance(minute: Long) = LedgerStore(app).load().balance(at(minute))

    @Test
    fun anAppUsesMinutesAndZeroIsTheEnd() {
        allowUsageAccess(app)
        walked()
        count(0)
        opened("com.google.android.youtube", 0)
        count(5)
        assertEquals(35, balance(5))
        count(5)
        assertEquals(35, balance(5))
        count(90)
        assertEquals(0, balance(90))

        LedgerStore(app).update { it.count(Stretch(at(91), at(100), 10)) }
        assertEquals(40, balance(100))
    }

    @Test
    fun timeWithoutThePermissionIsNotCounted() {
        walked()
        allowUsageAccess(app, AppOpsManager.MODE_IGNORED)
        opened("com.google.android.youtube", 0)
        count(1)
        allowUsageAccess(app)
        count(5)
        assertEquals(40, balance(5))

        allowUsageAccess(app, AppOpsManager.MODE_IGNORED)
        count(6)
        allowUsageAccess(app)
        count(9)
        assertEquals(40, balance(9))
    }

    @Test
    fun theListedAppsAreFreeAndOthersAreNot() {
        val packages = shadowOf(app.packageManager)
        fun install(name: String, kind: Int) = packages.installPackage(
            PackageInfo().apply {
                packageName = name
                applicationInfo = ApplicationInfo().apply {
                    packageName = name
                    category = kind
                }
            },
        )
        fun handles(name: String, category: String) {
            val activity = ComponentName(name, "$name.Main")
            packages.addActivityIfNotPresent(activity)
            packages.addIntentFilterForActivity(
                activity,
                IntentFilter(Intent.ACTION_MAIN).apply { addCategory(category) },
            )
        }
        install("some.navigation", ApplicationInfo.CATEGORY_MAPS)
        install("some.player", ApplicationInfo.CATEGORY_AUDIO)
        install("some.game", ApplicationInfo.CATEGORY_GAME)
        handles("some.launcher", Intent.CATEGORY_HOME)
        handles("com.android.settings", Intent.CATEGORY_HOME)
        fun camera(name: String, installedWith: Int) {
            packages.installPackage(
                PackageInfo().apply {
                    packageName = name
                    applicationInfo = ApplicationInfo().apply {
                        packageName = name
                        flags = installedWith
                    }
                },
            )
            val activity = ComponentName(name, "$name.Main")
            packages.addActivityIfNotPresent(activity)
            packages.addIntentFilterForActivity(activity, IntentFilter(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
        }
        camera("some.camera", ApplicationInfo.FLAG_SYSTEM)
        camera("some.filters", 0)

        val uses = usesMinutes(app)

        val free = listOf(
            app.packageName,
            "com.google.android.apps.maps",
            "com.google.android.apps.youtube.music",
            "org.thoughtcrime.securesms",
            "com.whatsapp",
            "com.whatsapp.w4b",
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
            "com.google.android.apps.messaging",
            "com.google.android.dialer",
            "some.navigation",
            "some.player",
            "some.launcher",
            "some.camera",
            "com.google.android.GoogleCamera",
        )
        assertEquals(emptyList<String>(), free.filter(uses))
        val others = listOf("com.google.android.youtube", "some.game", "com.android.settings", "some.filters") +
            listOf("org.telegram.messenger", "com.facebook.orca", "com.discord", "com.google.android.gm")
        assertEquals(others, others.filter(uses))

        // An app that a person took off the list stays off.
        FreeAppsStore(app).save(FreeChoices().remove("com.Slack"))
        assertEquals(listOf("com.Slack"), listOf("com.Slack", "com.whatsapp").filter(usesMinutes(app)))

        // What a person chose counts, but not against what is always free.
        FreeAppsStore(app).save(
            FreeChoices().add("some.game").remove("some.camera").remove("some.player").remove("some.launcher"),
        )
        val changed = listOf("some.game", "some.camera", "some.player", "some.launcher")
        assertEquals(listOf("some.camera", "some.player"), changed.filter(usesMinutes(app)))
    }
}

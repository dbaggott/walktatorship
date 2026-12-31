package app.dnbg.walktatorship

import android.app.AppOpsManager
import android.app.Application
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Process
import androidx.test.core.app.ApplicationProvider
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
        ration("com.google.android.youtube")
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
    fun onlyRationedAppsUseMinutesAndNeverThoseAlwaysFree() {
        val packages = shadowOf(app.packageManager)
        val home = ComponentName("some.launcher", "some.launcher.Main")
        packages.addActivityIfNotPresent(home)
        packages.addIntentFilterForActivity(
            home,
            IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) },
        )
        val always = listOf(app.packageName, "com.google.android.dialer", "some.launcher")
        ration("some.feed", *always.toTypedArray())

        val uses = usesMinutes(app)

        assertEquals(emptyList<String>(), always.filter(uses))
        val apps = listOf("some.feed", "some.game", "com.android.settings", "com.google.android.youtube")
        assertEquals(listOf("some.feed"), apps.filter(uses))
    }
}

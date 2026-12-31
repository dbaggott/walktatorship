package app.dnbg.walktatorship

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.counting.STARTING_MINUTES
import app.dnbg.walktatorship.counting.Screen
import app.dnbg.walktatorship.counting.Stretch
import app.dnbg.walktatorship.counting.makePledge
import app.dnbg.walktatorship.counting.sacrificeFor
import app.dnbg.walktatorship.counting.setRest
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSensor
import org.robolectric.shadows.ShadowUsageStatsManager

@RunWith(RobolectricTestRunner::class)
class BlockingTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val now = Instant.now()

    @Before
    fun aPhoneThatCanEarnAndCount() {
        shadowOf(app.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        shadowOf(app).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        allowUsageAccess(app)
        ration("com.google.android.youtube")
        ScreenStore(app).save(Screen(now.minusSeconds(30)))
        // Without the minutes a person starts with.
        LedgerStore(app).update { it.use(STARTING_MINUTES, Instant.now()) }
    }

    private fun noted(type: Int, name: String = "", secondsAgo: Long = 10) {
        shadowOf(app.getSystemService(UsageStatsManager::class.java)).addEvent(
            ShadowUsageStatsManager.EventBuilder.buildEvent()
                .setEventType(type)
                .setPackage(name)
                .setClass("$name.Main")
                .setTimeStamp(now.minusSeconds(secondsAgo).toEpochMilli())
                .build(),
        )
    }

    private fun opened(name: String) = noted(UsageEvents.Event.ACTIVITY_RESUMED, name)

    /** The app the block screen came up for, after a window changed. */
    private fun blocked(): String? {
        val service = Robolectric.buildService(BlockService::class.java).create().get()
        service.onAccessibilityEvent(AccessibilityEvent())
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        val started = shadowOf(app).nextStartedActivity ?: return null
        assertEquals(BlockedActivity::class.java.name, started.component?.className)
        return started.getStringExtra(BlockedActivity.APP)
    }

    private fun walked(minutes: Int) {
        val last = now.minusSeconds(3600)
        LedgerStore(app).update {
            it.count(Stretch(last.minusSeconds(60L * (minutes - 1)), last, minutes))
        }
    }

    @Test
    fun withNoMinutesAnAppThatUsesThemIsBlocked() {
        opened("com.google.android.youtube")
        assertEquals("com.google.android.youtube", blocked())
    }

    @Test
    fun appsThatAreNotRationedStayOpen() {
        opened("org.thoughtcrime.securesms")
        assertNull(blocked())
    }

    @Test
    fun theSettingsStayOpenWithNoMinutesAndInAPledge() {
        ration("com.android.settings", "com.google.android.youtube")
        opened("com.android.settings")
        assertNull(blocked())

        walked(10)
        LedgerStore(app).update { it.makePledge(60, Duration.ofDays(1), Instant.now()) }
        assertNull(blocked())
    }

    @Test
    fun withMinutesLeftNothingIsBlocked() {
        walked(10)
        opened("com.google.android.youtube")
        assertNull(blocked())
    }

    @Test
    fun nothingIsBlockedOnALockedPhone() {
        opened("com.google.android.youtube")
        noted(UsageEvents.Event.KEYGUARD_SHOWN, secondsAgo = 5)
        assertNull(blocked())
    }

    @Test
    fun nothingIsBlockedWithoutAWayToEarn() {
        shadowOf(app).denyPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        opened("com.google.android.youtube")
        assertNull(blocked())
    }

    @Test
    fun aStampUnblocks() {
        opened("com.google.android.youtube")
        LedgerStore(app).update { it.useStamp(Instant.now()) }
        assertNull(blocked())
    }

    @Test
    fun aSacrificeBlocksAlsoWithMinutesKept() {
        walked(10)
        LedgerStore(app).update { it.sacrificeFor(Duration.ofHours(1), Instant.now()) }
        opened("com.google.android.youtube")
        assertEquals("com.google.android.youtube", blocked())
    }

    @Test
    fun aPledgeBlocksOnceTheHoursLimitIsUsed() {
        walked(10)
        LedgerStore(app).update { it.makePledge(45, Duration.ofDays(1), Instant.now()) }
        LedgerStore(app).update { it.use(14, Instant.now()) }
        opened("com.google.android.youtube")
        assertNull(blocked())

        LedgerStore(app).update { it.use(1, Instant.now()) }
        assertEquals("com.google.android.youtube", blocked())
    }

    private val main get() = shadowOf(Looper.getMainLooper())

    /** The service as the phone starts it, once it has had its first look. */
    private fun connected() {
        Robolectric.buildService(BlockService::class.java).create().get().onServiceConnected()
        main.idle()
    }

    private fun cameUp(): String? {
        main.idle()
        return shadowOf(app).nextStartedActivity?.getStringExtra(BlockedActivity.APP)
    }

    private fun screen(on: Boolean) {
        shadowOf(app.getSystemService(PowerManager::class.java)).turnScreenOn(on)
        app.sendBroadcast(Intent(if (on) Intent.ACTION_SCREEN_ON else Intent.ACTION_SCREEN_OFF))
        main.idle()
    }

    @Test
    fun aSacrificeBlocksAtOnce() {
        walked(10)
        opened("com.google.android.youtube")
        connected()
        assertNull(cameUp())
        LedgerStore(app).update { it.sacrificeFor(Duration.ofHours(1), Instant.now()) }
        assertEquals("com.google.android.youtube", cameUp())
    }

    @Test
    fun aChangeToTheRationedAppsCountsAtOnce() {
        opened("com.google.android.youtube")
        ration()
        connected()
        assertNull(cameUp())
        ration("com.google.android.youtube")
        assertEquals("com.google.android.youtube", cameUp())
    }

    @Test
    fun withNoMinutesItLooksEverySecondButNotWhileTheScreenIsOff() {
        opened("com.google.android.youtube")
        connected()
        assertEquals("com.google.android.youtube", cameUp())
        main.idleFor(Duration.ofMillis(1100))
        assertEquals("com.google.android.youtube", cameUp())

        screen(on = false)
        assertEquals(Duration.ZERO, main.nextScheduledTaskTime)
        screen(on = true)
        assertEquals("com.google.android.youtube", cameUp())
    }

    @Test
    fun withPlentyOfMinutesItWaits() {
        walked(60)
        connected()
        val wait = main.nextScheduledTaskTime.toMillis() - SystemClock.uptimeMillis()
        assertTrue("$wait", wait in 29_000..30_001)
    }

    private fun warnings() = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications
        .map { it.extras.getString(Notification.EXTRA_TITLE) }

    private fun use(minutes: Int) {
        LedgerStore(app).update { it.use(minutes, now) }
        warnWhenLow(app, now)
    }

    @Test
    fun itWarnsAsTheMinutesGoDown() {
        walked(10)
        warnWhenLow(app, now)
        assertEquals(emptyList<String>(), warnings())

        use(10)
        assertEquals(listOf("30 minutes of screen time left"), warnings())
        use(29)
        assertEquals(listOf("1 minute of screen time left"), warnings())
        use(1)
        assertEquals(emptyList<String>(), warnings())
    }

    /** Switches the rest on, after so long on a video app without a break. */
    private fun onAppsFor(minutes: Long) {
        walked(60)
        LedgerStore(app).update { it.setRest(true, 30, Instant.now()) }
        ScreenStore(app).save(Screen(now.minusSeconds(30), stretch = Duration.ofMinutes(minutes)))
        allowBlocking()
        opened("com.google.android.youtube")
    }

    private fun allowBlocking() = Settings.Secure.putString(
        app.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ComponentName(app, BlockService::class.java).flattenToString(),
    )

    @Test
    fun afterTooLongOnAppsARestIsWarnedOf() {
        onAppsFor(30)
        connected()
        assertEquals("com.google.android.youtube", cameUp())
        val rest = LedgerStore(app).load().rest
        assertTrue("$rest", rest != null && rest.after == 30)
    }

    @Test
    fun beforeThenNothingComesUp() {
        onAppsFor(28)
        connected()

        assertNull(cameUp())
        assertNull(LedgerStore(app).load().rest)
    }
}

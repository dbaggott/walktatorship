package app.dnbg.walktatorship

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.counting.Source
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.SensorEventBuilder
import org.robolectric.shadows.ShadowSensor
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
class WalkServiceTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val sensors = app.getSystemService(SensorManager::class.java)
    private val counter = ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER)

    @Before
    fun aPhoneThatMayCountSteps() {
        shadowOf(sensors).addSensor(counter)
        shadowOf(app).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        ShadowSystemClock.advanceBy(Duration.ofHours(2))
    }

    private fun read(steps: Int, minutesAgo: Long) {
        val event = SensorEventBuilder.newBuilder()
            .setSensor(counter)
            .setValues(floatArrayOf(steps.toFloat()))
            .setTimestamp(SystemClock.elapsedRealtimeNanos() - Duration.ofMinutes(minutesAgo).toNanos())
            .build()
        shadowOf(sensors).sendSensorEventToListeners(event)
    }

    private fun says() = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications
        .single().extras.getString(Notification.EXTRA_TITLE)

    @Test
    fun walksAreCountedAndTheNotificationSaysSo() {
        val service = Robolectric.buildService(WalkService::class.java).create().startCommand(0, 1)
        assertEquals("Watching for walks", says())

        read(0, minutesAgo = 6)
        for (minute in 1..6) read(minute * 100, minutesAgo = 6L - minute)

        assertEquals(6, LedgerStore(app).load().walks.single { it.source == Source.WALK }.walkedMinutes)
        assertEquals("Walking for 6 min", says())
        service.destroy()
    }

    @Test
    fun itStartsAgainAfterTheAppIsStopped() {
        val first = Robolectric.buildService(WalkService::class.java).create().startCommand(0, 1)
        read(0, minutesAgo = 9)
        for (minute in 1..3) read(minute * 100, minutesAgo = 9L - minute)
        first.destroy()

        val second = Robolectric.buildService(WalkService::class.java).create().startCommand(0, 2)
        for (minute in 4..6) read(minute * 100, minutesAgo = 9L - minute)

        assertEquals(6, LedgerStore(app).load().walks.single { it.source == Source.WALK }.walkedMinutes)
        second.destroy()
    }

    @Test
    fun aRestartOfThePhoneStartsItAgain() {
        StartReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertEquals(WalkService::class.java.name, shadowOf(app).nextStartedService.component?.className)
    }

    @Test
    fun withoutThePermissionNothingStarts() {
        shadowOf(app).denyPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        StartReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertNull(shadowOf(app).nextStartedService)
    }
}

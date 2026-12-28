package app.dnbg.walktatorship

import android.Manifest
import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import app.dnbg.walktatorship.counting.Stretch
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSensor

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int) = compose.activity.getString(id)

    private fun tap(id: Int) = compose.onNodeWithText(text(id)).performClick()

    /** Taps what may be further down than a small screen shows. */
    private fun scrollAndTap(id: Int) {
        compose.onNodeWithTag("home").performScrollToNode(hasText(text(id)))
        tap(id)
    }

    private fun scrollTo(tag: String) = compose.onNodeWithTag("home").performScrollToNode(hasTestTag(tag))

    private fun confirm() = compose.onNodeWithTag("confirm").performClick()

    /** Saves a walk of the hour before, as the app does when it notices one. */
    private fun walk(minutes: Int) {
        val last = Instant.now().minus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES)
        LedgerStore(compose.activity).update {
            it.count(Stretch(last.minus(minutes - 1L, ChronoUnit.MINUTES), last, minutes))
        }
        compose.waitForIdle()
    }

    private fun balanceIs(minutes: Int) {
        scrollTo("balance")
        compose.onNodeWithTag("balance").assertTextEquals("$minutes")
    }

    private fun meterIs(full: Float) {
        scrollTo("meter")
        compose.onNodeWithTag("meter").assertRangeInfoEquals(ProgressBarRangeInfo(full, 0f..1f))
    }

    @Test
    fun opensWithNothingToUse() {
        balanceIs(0)
        meterIs(0f)
        scrollTo("timeline")
        compose.onNodeWithText(text(R.string.timeline_empty)).assertExists()
        scrollTo("next")
        compose.onNodeWithText(text(R.string.tagline)).assertIsDisplayed()
    }

    @Test
    fun aNoticedWalkShowsUpAndCanBeUsedAndDeleted() {
        walk(30)
        balanceIs(60)
        meterIs(0.5f)
        compose.onNodeWithText(text(R.string.timeline_empty)).assertDoesNotExist()
        scrollTo("next")
        compose.onNodeWithTag("next").assertTextContains("60 minutes run out next", substring = true)

        LedgerStore(compose.activity).update { it.use(25, Instant.now()) }
        compose.waitForIdle()
        balanceIs(35)
        meterIs(35 / 120f)

        scrollAndTap(R.string.delete)
        confirm()
        balanceIs(0)
        compose.onNodeWithText(text(R.string.delete)).assertDoesNotExist()
        assertEquals(true, LedgerStore(compose.activity).load().walks.single().deleted)
    }

    @Test
    fun withoutUsageAccessItSaysThatNothingIsCounted() {
        // Robolectric allows it unless told otherwise.
        allowUsageAccess(compose.activity, AppOpsManager.MODE_IGNORED)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notCounting")
        compose.onNodeWithText(text(R.string.not_counting)).assertIsDisplayed()

        allowUsageAccess(compose.activity)
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithText(text(R.string.not_counting)).assertDoesNotExist()
    }

    @Test
    fun itAsksToBlockAppsOnceTheRestIsSetUp() {
        compose.onNodeWithText(text(R.string.not_blocking)).assertDoesNotExist()
        val context = compose.activity
        shadowOf(context.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        shadowOf(context.application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
        compose.mainClock.advanceTimeBy(1500)
        scrollTo("notBlocking")
        compose.onNodeWithText(text(R.string.not_blocking)).assertIsDisplayed()

        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ComponentName(context, BlockService::class.java).flattenToString(),
        )
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithText(text(R.string.not_blocking)).assertDoesNotExist()
    }

    @Test
    fun aPhoneWithoutAStepCounterSaysSo() {
        compose.onNodeWithText(text(R.string.no_step_counter)).assertIsDisplayed()
    }

    @Test
    fun theAppSaysWhyItAsksAndWhatToDoWhenRefused() {
        shadowOf(compose.activity.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText(text(R.string.why_permissions)).assertIsDisplayed()

        tap(R.string.allow)
        val asked = shadowOf(compose.activity).lastRequestedPermission
        compose.activity.onRequestPermissionsResult(
            asked.requestCode,
            asked.requestedPermissions,
            IntArray(asked.requestedPermissions.size) { PackageManager.PERMISSION_DENIED },
        )
        compose.mainClock.advanceTimeBy(1500)

        compose.onNodeWithText(text(R.string.refused)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.open_settings)).assertExists()
    }

    private fun install(id: String) {
        val activity = ComponentName(id, "$id.Main")
        val packages = shadowOf(compose.activity.packageManager)
        packages.addActivityIfNotPresent(activity)
        packages.addIntentFilterForActivity(
            activity,
            IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) },
        )
    }

    private fun scrollSettingsTo(matcher: SemanticsMatcher) =
        compose.onNodeWithTag("settings").performScrollToNode(matcher)

    @Test
    fun appsCanOnlyBeAddedWithMoreThanAnHourLeft() {
        install("some.game")
        walk(30)
        scrollAndTap(R.string.settings)

        scrollSettingsTo(hasTestTag("addLocked"))
        compose.onNodeWithText(text(R.string.add_app)).assertIsNotEnabled()

        walk(40)
        scrollSettingsTo(hasText(text(R.string.add_app)))
        tap(R.string.add_app)
        compose.onNodeWithText("some.game").performClick()

        assertEquals(false, usesMinutes(compose.activity)("some.game"))
        scrollSettingsTo(hasTestTag("remove some.game"))
        compose.onNodeWithTag("remove some.game").performClick()
        assertEquals(true, usesMinutes(compose.activity)("some.game"))
    }

    @Test
    fun removingAnAppThatCouldNotBeAddedBackAsksFirst() {
        install("org.thoughtcrime.securesms")
        scrollAndTap(R.string.settings)
        scrollSettingsTo(hasTestTag("remove org.thoughtcrime.securesms"))
        compose.onNodeWithTag("remove org.thoughtcrime.securesms").performClick()
        assertEquals(false, usesMinutes(compose.activity)("org.thoughtcrime.securesms"))

        confirm()

        assertEquals(true, usesMinutes(compose.activity)("org.thoughtcrime.securesms"))
    }

    @Test
    fun everythingIsStillThereAfterTheAppIsOpenedAgain() {
        scrollAndTap(R.string.settings)
        tap(R.string.change_numbers)
        compose.onNodeWithTag("rate").performTextReplacement("3")
        compose.onNodeWithTag("hours").performTextReplacement("24")
        confirm()
        walk(10)
        val saved = LedgerStore(compose.activity).load()

        compose.activityRule.scenario.recreate()

        // It opens on the settings again.
        tap(R.string.back)
        balanceIs(30)
        assertEquals(3, saved.rules.screenMinutesPerMinuteWalked)
        assertEquals(24, saved.rules.hoursToUse)
        assertEquals(saved, LedgerStore(compose.activity).load())
    }
}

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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Stretch
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.takeOn
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    private fun openSettings() = compose.onNodeWithContentDescription(text(R.string.settings)).performClick()

    private fun scrollTo(tag: String) = compose.onNodeWithTag("home").performScrollToNode(hasTestTag(tag))

    private fun confirm() = compose.onNodeWithTag("confirm").performClick()

    /** Saves a walk of the hour before, as the app does when it notices one. */
    private fun walk(minutes: Int, daysAgo: Long = 0) {
        val last = Instant.now().minus(daysAgo * 24 + 1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES)
        LedgerStore(compose.activity).update {
            it.count(Stretch(last.minus(minutes - 1L, ChronoUnit.MINUTES), last, minutes))
        }
        compose.waitForIdle()
    }

    private fun balanceIs(minutes: Int) {
        scrollTo("balance")
        compose.onNodeWithTag("balance").assertTextEquals("$minutes")
    }

    @Test
    fun opensAtLevelOneWithAnHourAndACoupon() {
        balanceIs(60)
        scrollTo("level")
        compose.onNodeWithText("Level 1").assertExists()
        scrollTo("coupons")
        compose.onNodeWithText("1 coupon").assertExists()
    }

    @Test
    fun aCouponCanBeUsed() {
        scrollTo("coupons")
        tap(R.string.use_coupon)
        confirm()
        balanceIs(90)
        compose.onNodeWithTag("coupons").assertDoesNotExist()
    }

    @Test
    fun withTheGoalsReachedAButtonMovesUp() {
        // As if level 1 began a few days ago, so that walks of two days count.
        LedgerStore(compose.activity).update {
            it.copy(levelsSince = listOf(Instant.now().minus(3, ChronoUnit.DAYS)))
        }
        walk(20, daysAgo = 1)
        walk(20)
        scrollTo("level")
        compose.onNodeWithText("Move up to level 2").performClick()
        compose.onNodeWithTag("movedUp").assertExists()
        compose.onNodeWithText(text(R.string.use_now)).performScrollTo().performClick()

        // 60 to start with, two walks of 80, and the coupon.
        balanceIs(250)
        scrollTo("level")
        compose.onNodeWithText("Level 2").assertExists()
        scrollTo("coupons")
        compose.onNodeWithText("1 coupon").assertExists()
    }

    @Test
    fun theLevelLeadsToAllOfThemAndTheChallengesOpenAtTheTop() {
        scrollTo("level")
        compose.onNodeWithTag("level").performClick()
        compose.onNodeWithText("Level 1 · you are here").assertExists()
        compose.onNodeWithTag("start HALF_PAY").assertDoesNotExist()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()

        LedgerStore(compose.activity).update { it.copy(levelsSince = List(8) { Instant.now() }) }
        compose.waitForIdle()
        scrollTo("level")
        compose.onNodeWithTag("level").performClick()
        compose.onNodeWithTag("start HALF_PAY").performClick()
        confirm()

        assertEquals(Challenge.HALF_PAY, LedgerStore(compose.activity).load().goingOn?.challenge)
        compose.onNodeWithText(text(R.string.give_up)).performClick()
        confirm()
        assertNull(LedgerStore(compose.activity).load().goingOn)
    }

    @Test
    fun aNoticedWalkShowsUpAndCanBeUsedAndDeleted() {
        walk(30)
        balanceIs(180)
        scrollTo("next")
        // The walk, an hour ago, runs out before the minutes to start with.
        compose.onNodeWithTag("next").assertTextContains("120 minutes run out next", substring = true)

        LedgerStore(compose.activity).update { it.use(25, Instant.now()) }
        compose.waitForIdle()
        balanceIs(155)

        val delete = hasContentDescription("Delete the 30 min walk, ended", substring = true)
        compose.onNodeWithTag("home").performScrollToNode(delete)
        compose.onNode(delete).performClick()
        confirm()
        balanceIs(60)
        compose.onNode(delete).assertDoesNotExist()
        assertEquals(true, LedgerStore(compose.activity).load().walks.single { it.source == Source.WALK }.deleted)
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
        // The minutes to start with are not more than an hour.
        openSettings()

        scrollSettingsTo(hasTestTag("addLocked"))
        compose.onNodeWithText(text(R.string.add_app)).assertIsNotEnabled()

        walk(10)
        scrollSettingsTo(hasText(text(R.string.add_app)))
        tap(R.string.add_app)
        compose.onNodeWithText("some.game").performClick()

        assertEquals(false, usesMinutes(compose.activity)("some.game"))
        scrollSettingsTo(hasTestTag("remove some.game"))
        compose.onNodeWithTag("remove some.game").assertContentDescriptionEquals("Remove some.game").performClick()
        assertEquals(true, usesMinutes(compose.activity)("some.game"))
    }

    @Test
    fun removingAnAppThatCouldNotBeAddedBackAsksFirst() {
        install("org.thoughtcrime.securesms")
        openSettings()
        scrollSettingsTo(hasTestTag("remove org.thoughtcrime.securesms"))
        compose.onNodeWithTag("remove org.thoughtcrime.securesms").performClick()
        assertEquals(false, usesMinutes(compose.activity)("org.thoughtcrime.securesms"))

        confirm()

        assertEquals(true, usesMinutes(compose.activity)("org.thoughtcrime.securesms"))
    }

    @Test
    fun everythingIsStillThereAfterTheAppIsOpenedAgain() {
        LedgerStore(compose.activity).update {
            it.copy(levelsSince = List(8) { _ -> Instant.now().minus(1, ChronoUnit.DAYS) }).takeOn(Challenge.EVERY_DAY, Instant.now())
        }
        walk(10)
        val saved = LedgerStore(compose.activity).load()
        openSettings()

        compose.activityRule.scenario.recreate()

        // It opens on the settings again.
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        balanceIs(70)
        assertEquals(saved, LedgerStore(compose.activity).load())
    }

    @Test
    fun whatWasSavedBeforeThereWereLevelsStays() {
        val ends = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MINUTES).toEpochMilli()
        val walk = """{"id":1,"walked":10,"endedAt":${ends - 86_400_000},"earned":30,""" +
            """"runsOutAt":$ends,"used":5}"""
        compose.activity.getSharedPreferences("ledger", 0).edit()
            .putString("ledger", """{"rate":3,"hours":48,"walks":[$walk]}""").commit()

        val ledger = LedgerStore(compose.activity).load()

        assertEquals(85, ledger.balance(Instant.now()))
        assertEquals(6, ledger.walks.first().halvesPerMinute)
        assertEquals(1, ledger.coupons)
        assertEquals(ledger, LedgerStore(compose.activity).load())
    }
}

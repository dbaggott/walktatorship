package app.dnbg.walktatorship

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSensor

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w390dp-h1600dp")
class IntroTest {
    @get:Rule(order = 0)
    val phone = object : ExternalResource() {
        override fun before() {
            listOf("com.google.android.youtube", "com.instagram.android", "some.game", "some.browser").forEach {
                install(it)
            }
            val packages = shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>().packageManager)
            val web = ComponentName("some.browser", "some.browser.Web")
            packages.addActivityIfNotPresent(web)
            packages.addIntentFilterForActivity(
                web,
                IntentFilter(Intent.ACTION_VIEW).apply {
                    addCategory(Intent.CATEGORY_DEFAULT)
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addDataScheme("https")
                },
            )
        }
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int) = compose.activity.getString(id)

    private fun next() = compose.onNodeWithTag("next").performClick()

    private fun toApps() {
        next()
        next()
    }

    private fun tick(app: String) {
        compose.onNodeWithTag("apps").performScrollToNode(hasTestTag("app $app"))
        compose.onNodeWithTag("app $app").performClick()
    }

    @Test
    fun itComesFirstAndSaysWhatANewSubjectGets() {
        compose.onNodeWithText(text(R.string.intro_truth)).assertExists()
        compose.onNodeWithTag("tab HOME").assertDoesNotExist()
        next()
        compose.onNodeWithText("4 minutes").assertExists()
        compose.onNodeWithText("60 minutes and 1 ration").assertExists()
        compose.onNodeWithText("After 45 minutes on those apps", substring = true).assertExists()
    }

    @Test
    fun theSuspectsComeFirstNoneIsTickedAndOneHasToBe() {
        toApps()
        listOf("com.instagram.android", "com.google.android.youtube", "some.browser", "some.game").forEach {
            compose.onNodeWithTag("app $it").assertIsOff()
        }
        fun top(app: String) = compose.onNodeWithTag("app $app").fetchSemanticsNode().positionInRoot.y
        val order = listOf("com.instagram.android", "com.google.android.youtube", "some.browser", "some.game")
        assertEquals(order, order.sortedBy(::top))
        compose.onNodeWithTag("app ${compose.activity.packageName}").assertDoesNotExist()
        compose.onNodeWithTag("next").assertIsNotEnabled()

        tick("some.game")
        next()

        assertEquals(setOf("some.game"), RationedAppsStore(compose.activity).load())
    }

    @Test
    fun leftHalfwayItGoesOnWhereItWas() {
        toApps()
        tick("some.game")

        compose.activityRule.scenario.recreate()

        compose.onNodeWithTag("app some.game").assertIsOn()
    }

    @Test
    fun eachPermissionCanBeSkippedAndHomeStillAsks() {
        allowUsageAccess(compose.activity, AppOpsManager.MODE_IGNORED)
        shadowOf(compose.activity.getSystemService(SensorManager::class.java))
            .addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        toApps()
        tick("some.game")
        next()
        compose.onNodeWithTag("noticing").assertExists()
        compose.onNodeWithTag("skip").performClick()
        compose.onNodeWithTag("notCounting").assertExists()
        compose.onNodeWithTag("skip").performClick()
        compose.onNodeWithTag("notBlocking").assertExists()
        compose.onNodeWithTag("skip").performClick()

        compose.onNodeWithTag("intro").assertDoesNotExist()
        compose.onNodeWithTag("home").performScrollToNode(hasText(text(R.string.not_counting)))
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("intro").assertDoesNotExist()
    }

    @Test
    fun decliningGoesOnAndOpensNoSettings() {
        allowUsageAccess(compose.activity, AppOpsManager.MODE_IGNORED)
        toApps()
        tick("some.game")
        next()
        compose.onNodeWithTag("skip").performClick()
        while (shadowOf(compose.activity.application).nextStartedActivity != null) Unit

        compose.onNodeWithText(text(R.string.allow_usage)).performScrollTo().performClick()
        compose.onNodeWithTag("decline").performClick()

        compose.onNodeWithText(text(R.string.turn_on_blocking)).performScrollTo().performClick()
        compose.onNodeWithTag("decline").performClick()

        compose.onNodeWithTag("home").assertExists()
        assertNull(shadowOf(compose.activity.application).nextStartedActivity)
    }

    @Test
    fun aPermissionThatIsGivenIsStamped() {
        toApps()
        tick("some.game")
        next()
        // A phone without a step counter has nothing to give.
        compose.onNodeWithTag("skip").performClick()

        // Robolectric allows usage access unless told otherwise.
        compose.onNodeWithText("GRANTED").assertExists()
        compose.onNodeWithTag("skip").assertDoesNotExist()
    }
}

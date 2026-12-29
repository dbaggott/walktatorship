package app.dnbg.walktatorship

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.counting.setRest
import app.dnbg.walktatorship.counting.startRest
import java.time.Instant
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BlockedActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    /** The screen over a blocked app, so many seconds after a rest was warned of. */
    private fun warnedSince(seconds: Long): ActivityScenario<BlockedActivity> {
        LedgerStore(app).update {
            it.setRest(true, 30, Instant.now()).startRest(Instant.now().minusSeconds(seconds))
        }
        return ActivityScenario.launch(Intent(app, BlockedActivity::class.java))
    }

    @Test
    fun theWarningClosesByItself() {
        warnedSince(28).use { screen ->
            compose.onNodeWithText("Rest is coming").assertExists()
            compose.onNodeWithTag("countdown").assertExists()
            lateinit var activity: BlockedActivity
            screen.onActivity { activity = it }

            Thread.sleep(2500)
            compose.mainClock.advanceTimeBy(1000)
            compose.waitForIdle()

            assertTrue(activity.isFinishing)
        }
    }

    @Test
    fun theRestHasNoRationToUse() {
        warnedSince(300).use {
            compose.onNodeWithText("Compulsory rest").assertExists()
            compose.onNodeWithText("Use a ration for 30 minutes").assertDoesNotExist()
        }
    }
}

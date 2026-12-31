package app.dnbg.walktatorship

import android.app.Application
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.counting.Requirements
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SoundsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun aSilencedPhoneHearsNothing() {
        val audio = app.getSystemService(AudioManager::class.java)
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
        assertTrue(maySound(app))
        for (mode in listOf(AudioManager.RINGER_MODE_SILENT, AudioManager.RINGER_MODE_VIBRATE)) {
            audio.ringerMode = mode
            assertFalse(maySound(app))
        }
    }

    @Test
    fun everySoundCanBeHeard() {
        for (sound in Sound.entries) assertTrue(sound.name, sound.samples().any { it > 1000 })
    }

    @Test
    fun withAnimationsOffNothingMovesAndTheSoundsStay() = runBlocking {
        val verdict = Verdict(2, Outcome.GRANTED, Requirements(2, 10, 40))
        val heard = mutableListOf<Sound>()

        verdict.show(moves = false) { heard += it }

        assertEquals(listOf(Sound.GRANTED, Sound.DING), heard)
        assertEquals(1f, verdict.press.value)
        assertEquals(0f, verdict.flight.value)
        assertFalse(verdict.flying)
        assertTrue(verdict.lit)
    }
}

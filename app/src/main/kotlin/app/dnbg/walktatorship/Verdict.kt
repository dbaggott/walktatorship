package app.dnbg.walktatorship

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.dnbg.walktatorship.counting.Requirements
import kotlinx.coroutines.delay

/** What an application is stamped. */
enum class Outcome { GRANTED, NOT_YET, DENIED }

/**
 * How an application for [permit] went, while it is being shown. [done] is how
 * far along the requirements were when it was made. The ledger already has the
 * outcome: this is only the show.
 */
class Verdict(val permit: Int, val outcome: Outcome, val done: Requirements) {
    /** The stamp on its way down, from 0, high above the paper, to 1, on it. */
    val press = Animatable(0f)

    /** How much is left of the stamp's ink, which fades when denied. */
    val ink = Animatable(1f)

    /** The new ration stamp on its way, from 0, on the application, to 1, at the Stamps tab. */
    val flight = Animatable(0f)
    var flying by mutableStateOf(false)
        private set

    /** Whether what isn't met shows red just now. */
    var flash by mutableStateOf(false)
        private set

    /** Whether the Stamps tab is lit up, with the new stamp arrived. */
    var lit by mutableStateOf(false)
        private set

    /** Shows it from start to end. Nothing [moves] with the phone's animations off. */
    suspend fun show(moves: Boolean, sound: (Sound) -> Unit) {
        if (moves) press.animateTo(1f, tween(220, easing = FastOutLinearInEasing)) else press.snapTo(1f)
        when (outcome) {
            Outcome.GRANTED -> grant(moves, sound)
            Outcome.NOT_YET -> putOff(moves, sound)
            Outcome.DENIED -> deny(moves, sound)
        }
    }

    private suspend fun grant(moves: Boolean, sound: (Sound) -> Unit) {
        sound(Sound.GRANTED)
        delay(1400)
        if (moves) {
            flying = true
            flight.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            flying = false
        }
        lit = true
        sound(Sound.DING)
        delay(800)
    }

    /** As [deny], with nothing to flash, as everything on the form is met. */
    private suspend fun putOff(moves: Boolean, sound: (Sound) -> Unit) {
        sound(Sound.DENIED)
        if (moves) {
            delay(1400)
            ink.animateTo(0f, tween(600))
        } else {
            delay(2400)
        }
    }

    private suspend fun deny(moves: Boolean, sound: (Sound) -> Unit) {
        sound(Sound.DENIED)
        if (moves) {
            repeat(3) {
                flash = true
                delay(250)
                flash = false
                delay(150)
            }
            flash = true
            delay(600)
            ink.animateTo(0f, tween(600))
        } else {
            flash = true
            delay(2400)
        }
    }
}

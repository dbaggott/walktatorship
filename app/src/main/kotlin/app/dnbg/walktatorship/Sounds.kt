package app.dnbg.walktatorship

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

// The app's own sounds, worked out here, so that there are no sound files.

private const val RATE = 22_050

/** A part of a sound: what it sounds like so many seconds into it, from [at] for [length] seconds. */
private class Part(val at: Double, val length: Double, val wave: (Double) -> Double)

/** A note that dies away. [ring] is how fast, the higher the faster. */
private fun note(at: Double, hertz: Double, length: Double, ring: Double = 4.0) = Part(at, length) { t ->
    val tone = sin(2 * PI * hertz * t) + 0.3 * sin(4 * PI * hertz * t)
    0.35 * tone * exp(-ring * t) * minOf(1.0, t * 200, (length - t) * 100)
}

/** A stamp hitting a desk. */
private fun thud() = listOf(
    Part(0.0, 0.25) { t -> 0.9 * sin(2 * PI * (90 - 160 * t) * t) * exp(-18 * t) },
    Part(0.0, 0.05) { t -> 0.4 * (Random.nextDouble() * 2 - 1) * exp(-90 * t) },
)

enum class Sound(private val parts: () -> List<Part>) {
    /** A thud and two low notes. */
    DENIED({ thud() + note(0.3, 196.0, 0.3, ring = 3.0) + note(0.6, 147.0, 0.55, ring = 3.0) }),

    /** A thud and a short fanfare. */
    GRANTED({
        thud() + note(0.25, 523.25, 0.14) + note(0.39, 659.25, 0.14) + note(0.53, 783.99, 0.14) +
            note(0.67, 1046.5, 0.55, ring = 3.0)
    }),

    DING({ listOf(note(0.0, 1568.0, 0.6, ring = 6.0)) }),

    /** Paper coming apart along its holes. */
    TEAR({
        listOf(
            Part(0.0, 0.32) { t ->
                // One crackle for each hole that gives way.
                val crackle = exp(-12 * (t * 45 % 1.0))
                0.6 * (Random.nextDouble() * 2 - 1) * crackle * minOf(1.0, t * 40, (0.32 - t) * 12)
            },
        )
    }),
    ;

    fun samples(): ShortArray {
        val all = parts()
        val samples = DoubleArray((all.maxOf { it.at + it.length } * RATE).toInt())
        for (part in all) {
            val first = (part.at * RATE).toInt()
            for (i in 0 until (part.length * RATE).toInt()) {
                if (first + i < samples.size) samples[first + i] += part.wave(i.toDouble() / RATE)
            }
        }
        return ShortArray(samples.size) { (samples[it].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort() }
    }
}

/** Whether the phone is neither silenced nor on vibrate. */
fun maySound(context: Context): Boolean =
    context.getSystemService(AudioManager::class.java).ringerMode == AudioManager.RINGER_MODE_NORMAL

/** Plays a sound, unless the phone is silenced. */
fun play(context: Context, sound: Sound) {
    if (!maySound(context)) return
    val samples = sound.samples()
    val track = try {
        AudioTrack.Builder()
            // As the phone's own taps and clicks.
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
    } catch (_: UnsupportedOperationException) {
        // A phone that can't make the sound does without it.
        return
    }
    if (track.write(samples, 0, samples.size) != samples.size) return track.release()
    track.play()
    Handler(Looper.getMainLooper()).postDelayed(track::release, samples.size * 1000L / RATE + 500)
}

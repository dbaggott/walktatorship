// Put into the app's unit tests by the probe `blocking-check`, only while it measures. It isn't part of the app.
package factoryprobe

import android.app.Application
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.LedgerStore
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Walk
import java.io.File
import java.time.Duration
import java.time.Instant
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val WARM_UP = 5_000
private const val RUNS = 3_001

/** Two years at two walks a day. */
private const val LONG = 2 * 365 * 2

@RunWith(RobolectricTestRunner::class)
class BlockingCheckProbe {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val now = Instant.parse("2026-06-15T18:00:00Z")

    /** Walks of half an hour, two a day up to [now]. Those of the last days still have minutes left. */
    private fun ledger(walks: Int) = Ledger(
        walks = List(walks) { i ->
            val end = now - Duration.ofHours(12L * (walks - i - 1) + 1)
            Walk(
                id = i + 1L,
                walkedMinutes = 30,
                endedAt = end,
                earned = 60,
                runsOutAt = end + Duration.ofDays(2),
                used = 20,
                startedAt = end - Duration.ofMinutes(30),
                halvesPerMinute = 4,
                steps = 3_000,
            )
        },
        permitsSince = listOf(now - Duration.ofDays(800)),
    )

    /** The check on a ledger of so many walks, which is kept under a name of its own. */
    private fun check(walks: Int): () -> Int {
        val context = object : ContextWrapper(app) {
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
                super.getSharedPreferences("$name-$walks", mode)
        }
        LedgerStore(context).save(ledger(walks))
        assertEquals(walks, LedgerStore(context).load().walks.size)
        // A new store each time, as the service makes one.
        return { LedgerStore(context).load().balance(now) }
    }

    /** The median time of one check, in milliseconds. */
    private fun median(check: () -> Int): Double {
        val expected = check()
        val took = LongArray(RUNS) {
            val start = System.nanoTime()
            val balance = check()
            val end = System.nanoTime()
            // Using the result also keeps the work from being left out.
            assertEquals(expected, balance)
            end - start
        }
        took.sort()
        return took[RUNS / 2] / 1e6
    }

    private fun line(walks: String, ms: Double, noise: Double) =
        """{"name": "blocking check, $walks (on a computer)", "value": ${"%.4f".format(Locale.ROOT, ms)}, """ +
            """"unit": "ms", "better": "lower", "noise": $noise, "group": "Speed on a computer, not a phone"}"""

    @Test
    fun time() {
        val short = check(10)
        val long = check(LONG)
        // The noise is a little more than the medians of 10 runs of this probe differed: 0.0017 and 0.19 ms.
        // Both are warmed up before either is timed, so that each is timed on code that has seen both.
        repeat(WARM_UP) {
            short()
            long()
        }
        val lines = listOf(line("10 walks", median(short), 0.003), line("2 years of walks", median(long), 0.25))
        File("build/factory-probe-blocking-check.jsonl").writeText(lines.joinToString("\n", postfix = "\n"))
    }
}

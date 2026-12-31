package app.dnbg.walktatorship

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Steps
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.allWalks
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ArchiveStoreTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val store = LedgerStore(app)
    private val now = Instant.now().truncatedTo(ChronoUnit.MINUTES)
    private val long = now.minus(200, ChronoUnit.DAYS)
    private val old = Walk(
        7,
        20,
        long,
        40,
        long.plus(2, ChronoUnit.DAYS),
        used = 3,
        startedAt = long.minus(19, ChronoUnit.MINUTES),
        halvesPerMinute = 4,
        steps = 2000,
        held = Duration.ofHours(1),
        zone = ZoneId.of("Asia/Tokyo"),
    )

    private fun saved() = Ledger(listOf(old), permitsSince = listOf(long)).also(store::save)

    private fun all() = store.load().allWalks(store.olderWalks().orEmpty()).filter { it.source == Source.WALK }

    @Test
    fun aMovedWalkKeepsAllOfItAndItsNumberStaysUsed() {
        saved()

        store.moveOldWalks(now)

        assertEquals(emptyList<Walk>(), store.load().walks)
        assertEquals(listOf(old), store.olderWalks())
        assertEquals(7L, store.load().highestId)
    }

    @Test
    fun aMoveThatStoppedHalfwayLosesAndDoublesNothing() {
        saved()
        // In the database, and still in the ledger.
        Archive(app).add(listOf(old))
        assertEquals(listOf(old), all())

        store.moveOldWalks(now)

        assertEquals(listOf(old), all())
    }

    @Test
    fun aDeletedWalkIsGoneFromBothPlaces() {
        saved()
        Archive(app).add(listOf(old))

        store.deleteWalk(7)

        assertEquals(emptyList<Walk>(), all())
        assertEquals(emptyList<Walk>(), store.olderWalks())
    }

    @Test
    fun aDaysStepsGoToTheDatabaseAfterAWhileAndStayThere() {
        val steps = StepStore(app)
        val zone = ZoneId.of("UTC")
        val today = now.atZone(zone).toLocalDate()
        val days = mapOf(today.minusDays(5) to 800, today to 100)

        steps.save(Steps(boot = 1, byDay = days), now, zone)

        assertEquals(mapOf(today to 100), steps.load(now, zone).byDay)
        assertEquals(800, steps.stepsOn(today.minusDays(5)))
        assertEquals(days, steps.days())
        assertEquals(0, steps.stepsOn(LocalDate.parse("2000-01-01")))
    }

    @Test
    fun whatWasSavedBeforeKeepsTodaysStepsAndItsWalks() {
        val zone = ZoneId.of("UTC")
        val noon = Instant.parse("2026-12-29T12:00:00Z")
        val minute = noon.epochSecond / 60
        app.getSharedPreferences("steps", Context.MODE_PRIVATE).edit()
            .putString("steps", """{"minutes":{"${minute - 1}":90,"${minute - 1000}":70},"boot":1,"counter":5}""")
            .commit()
        app.getSharedPreferences("ledger", Context.MODE_PRIVATE).edit().putString(
            "ledger",
            """{"walks":[{"id":4,"walked":10,"endedAt":0,"earned":20,"runsOutAt":0,"used":0}],"levels":[0]}""",
        ).commit()

        assertEquals(mapOf(LocalDate.parse("2026-12-29") to 90), StepStore(app).load(noon, zone).byDay)
        assertEquals(4L, store.load().highestId)
        assertEquals(null, store.load().walks.single().zone)
    }
}

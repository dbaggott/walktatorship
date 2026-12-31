package app.dnbg.walktatorship.counting

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ZonesTest {
    private val tokyo = ZoneId.of("Asia/Tokyo")
    private val losAngeles = ZoneId.of("America/Los_Angeles")

    // 8 AM on 2 March in Tokyo, which is still 1 March in Los Angeles.
    private val start = Instant.parse("2030-03-01T23:00:00Z")
    private val now = Instant.parse("2030-03-05T20:00:00Z")

    private fun walked(zone: ZoneId?) =
        Ledger().count(Stretch(start, start.plusSeconds(540), 10, zone = zone))

    @Test
    fun aWalkStaysAtTheDayAndTimeItWasWalked() {
        val outing = walked(tokyo).record(now, losAngeles).outings.single()

        assertEquals(LocalDate.parse("2030-03-02"), outing.date)
        assertEquals(LocalDateTime.parse("2030-03-02T08:00"), outing.from)
        assertEquals(LocalDateTime.parse("2030-03-02T08:10"), outing.to)
    }

    @Test
    fun aWalkWithoutAZoneGoesByThePhones() {
        val outing = walked(null).record(now, losAngeles).outings.single()

        assertEquals(LocalDateTime.parse("2030-03-01T15:00"), outing.from)
    }

    @Test
    fun todaysMetersCountByTheWalksDay() {
        // In Los Angeles, a little after the walk, on 1 March.
        val later = start.plusSeconds(3600)

        assertEquals(0, walked(tokyo).walking(later, losAngeles).minutes.today)
        assertEquals(10, walked(null).walking(later, losAngeles).minutes.today)
    }

    @Test
    fun stepsGoToTheDayItWasWhereTheyWereTaken() {
        val before = start.minusSeconds(60)
        var steps = Steps().read(1, 0, before, before, tokyo)
        // Reported after landing, where the zone changed before they arrived.
        steps = steps.inZone(start.plusSeconds(300), losAngeles)
        steps = steps.read(1, 100, start, start.plusSeconds(600), losAngeles)
        steps = steps.read(1, 130, start.plusSeconds(600), start.plusSeconds(600), losAngeles)

        assertEquals(mapOf(LocalDate.parse("2030-03-02") to 100, LocalDate.parse("2030-03-01") to 30), steps.byDay)
        assertEquals(losAngeles, steps.zones.values.last())
    }

    @Test
    fun aDaysStepsGoUpAlsoWithThoseReportedDaysLateOnce() {
        val first = Steps().read(1, 0, start, start, tokyo)
        val late = start.plusSeconds(3 * 86_400L)
        val steps = first.read(1, 40, start, late, tokyo, stepsOn = { 500 })

        assertEquals(mapOf(LocalDate.parse("2030-03-02") to 540), steps.byDay)
        assertEquals(steps, steps.read(1, 40, start, late, tokyo, stepsOn = { 500 }))
        // Left alone when what it had can't be read.
        assertEquals(emptyMap<LocalDate, Int>(), first.read(1, 40, start, late, tokyo, stepsOn = { null }).byDay)
    }

    @Test
    fun stepsSinceThePhoneStartedCountForThatDay() {
        val before = Steps().read(1, 5000, start, start, tokyo)
        val later = start.plusSeconds(3600)

        val sameDay = before.read(2, 30, later, later, tokyo, bootedAt = start.plusSeconds(600))
        assertEquals(30, sameDay.byDay.values.single())
        assertNull(sameDay.byMinute[later.epochSecond / 60])
        // Started the day before, so nobody knows which day they were.
        val earlier = before.read(2, 30, later, later, tokyo, bootedAt = start.minusSeconds(86_400))
        assertEquals(emptyMap<LocalDate, Int>(), earlier.byDay)
    }
}

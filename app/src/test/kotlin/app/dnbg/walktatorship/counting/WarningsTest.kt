package app.dnbg.walktatorship.counting

import org.junit.Assert.assertEquals
import org.junit.Test

class WarningsTest {
    @Test
    fun aWarningComesAt30And15And5And1() {
        assertEquals(listOf(30, 15, 5, 1), (60 downTo 0).filter { callsForWarning(it + 1, it) })
    }

    @Test
    fun oneThatWasSkippedStillComesAndNoneOnTheWayUp() {
        assertEquals(true, callsForWarning(40, 12))
        assertEquals(false, callsForWarning(12, 40))
        assertEquals(false, callsForWarning(14, 12))
    }
}

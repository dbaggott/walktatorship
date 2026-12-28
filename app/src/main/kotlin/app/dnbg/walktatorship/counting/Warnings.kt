package app.dnbg.walktatorship.counting

/** A warning comes when the minutes left go down to one of these. */
private val WARN_AT = listOf(30, 15, 5, 1)

/** Whether going from [before] minutes left to [left] calls for a warning. At zero it is too late for one. */
fun callsForWarning(before: Int, left: Int): Boolean = left > 0 && WARN_AT.any { it in left..<before }

package app.dnbg.walktatorship.counting

import java.time.Duration
import java.time.Instant

// Old walks are moved out of the ledger, which is read when the app opens and
// written for every minute of screen time used. Nothing that is counted looks
// at them again.

/** Walks stay in the ledger at least this long. Home looks back 90 days. */
val KEPT_IN_LEDGER: Duration = Duration.ofDays(100)

private fun Walk.isOld(now: Instant) = hasRunOut(now) && endedAt < now - KEPT_IN_LEDGER

/** The walks that are to be moved. */
fun Ledger.walksToMove(now: Instant): List<Walk> =
    walks.filter { it.source == Source.WALK && !it.deleted && it.isOld(now) }

/**
 * The ledger without the walks of [walksToMove], and without the minutes from
 * rations that are as old, which nothing shows.
 */
fun Ledger.withoutOld(now: Instant): Ledger =
    keeping { !it.isOld(now) || (it.source == Source.WALK && it.deleted) }

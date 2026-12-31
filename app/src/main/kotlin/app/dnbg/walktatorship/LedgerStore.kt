package app.dnbg.walktatorship

import android.content.Context
import app.dnbg.walktatorship.counting.Attempt
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Hold
import app.dnbg.walktatorship.counting.Rest
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Pledge
import app.dnbg.walktatorship.counting.Result
import app.dnbg.walktatorship.counting.Sacrifice
import app.dnbg.walktatorship.counting.Source
import app.dnbg.walktatorship.counting.Stamp
import app.dnbg.walktatorship.counting.Virtue
import app.dnbg.walktatorship.counting.Walk
import app.dnbg.walktatorship.counting.walksToMove
import app.dnbg.walktatorship.counting.withoutOld
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** Keeps the ledger on the phone, and moves its old walks to the [Archive]. */
class LedgerStore(context: Context) {
    private val archive = Archive(context)
    private val preferences = context.getSharedPreferences("ledger", Context.MODE_PRIVATE)

    /** What is saved, which starts with permit 1 the first time. */
    fun load(): Ledger {
        val saved = read()
        if (saved.permitsSince.isNotEmpty() && saved.shortAt != null) return saved
        // What was saved before the balance was kept track of does so from now.
        val now = Instant.now()
        val started = saved.start(now)
        return started.copy(shortAt = started.shortAt ?: now).also(::save)
    }

    /** What is saved, which is only read through again once it has changed. */
    private fun read(): Ledger {
        val text = preferences.getString(KEY, null) ?: return Ledger()
        // Android hands out the very same text until another is saved.
        lastRead?.let { (read, ledger) -> if (read === text) return ledger }
        return parse(text).also { lastRead = text to it }
    }

    private fun parse(text: String): Ledger {
        val json = JSONObject(text)
        // What was saved before there were permits has neither these nor stamps. The
        // permits were saved as levels, and the stamps before them as a number of coupons.
        val levels = json.optJSONArray("levels") ?: JSONArray()
        val attempts = json.optJSONArray("attempts") ?: JSONArray()
        val walks = json.getJSONArray("walks")
        val sacrifice = json.optJSONObject("sacrifice")?.run {
            Sacrifice(Instant.ofEpochMilli(getLong("from")), Instant.ofEpochMilli(getLong("until")))
        }
        val holds = json.optJSONArray("holds")
        val ledger = Ledger(
            walks = List(walks.length()) { i ->
                walks.getJSONObject(i).run {
                    val walked = getInt("walked")
                    val earned = getInt("earned")
                    Walk(
                        id = getLong("id"),
                        walkedMinutes = walked,
                        endedAt = Instant.ofEpochMilli(getLong("endedAt")),
                        earned = earned,
                        runsOutAt = Instant.ofEpochMilli(getLong("runsOutAt")),
                        used = getInt("used"),
                        // Walks added by hand have neither of these.
                        startedAt = if (has("startedAt")) Instant.ofEpochMilli(getLong("startedAt")) else null,
                        deleted = optBoolean("deleted"),
                        // Before there were levels, a minute earned a whole number.
                        halvesPerMinute = if (has("halves")) getInt("halves") else 2 * earned / walked,
                        source = optString("source", Source.WALK.name)
                            .let { if (it == "COUPON") Source.STAMP else Source.valueOf(it) },
                        steps = if (has("steps")) getInt("steps") else null,
                        held = Duration.ofMillis(optLong("held")),
                        zone = if (has("zone")) zoneCalled(getString("zone")) else null,
                    )
                }
            },
            permitsSince = List(levels.length()) { Instant.ofEpochMilli(levels.getLong(it)) },
            attempts = List(attempts.length()) { i ->
                attempts.getJSONObject(i).run {
                    Attempt(
                        Challenge.valueOf(getString("challenge")),
                        Instant.ofEpochMilli(getLong("from")),
                        Instant.ofEpochMilli(getLong("until")),
                        if (has("result")) Result.valueOf(getString("result")) else null,
                        getBoolean("seen"),
                    )
                }
            },
            // Coupons people had are stamps for permits now.
            stamps = json.optJSONArray("stamps")
                ?.let { stamps -> List(stamps.length()) { Stamp.valueOf(stamps.getString(it)) } }
                ?: List(json.optInt("coupons")) { Stamp.PERMIT },
            denied = if (json.has("denied")) json.getInt("denied") else null,
            notYet = json.optBoolean("notYet"),
            tellNotYet = json.optBoolean("tellNotYet"),
            shortAt = if (json.has("shortAt")) Instant.ofEpochMilli(json.getLong("shortAt")) else null,
            virtue = json.optJSONObject("virtue")?.run {
                val days = getJSONArray("recentDays")
                Virtue(
                    getInt("donated"),
                    getInt("daysMet"),
                    List(days.length()) { LocalDate.parse(days.getString(it)) }.toSet(),
                    getInt("fromPledges"),
                    if (has("pledgeWeek")) LocalDate.parse(getString("pledgeWeek")) else null,
                    getInt("inPledgeWeek"),
                )
            } ?: Virtue(),
            pledge = json.optJSONObject("pledge")?.run {
                Pledge(
                    Instant.ofEpochMilli(getLong("from")),
                    Instant.ofEpochMilli(getLong("until")),
                    getInt("free"),
                    getLong("hour"),
                    getInt("used"),
                    getBoolean("broken"),
                    getBoolean("settled"),
                    // One made before hours began on the clock counts from when it was made.
                    Instant.ofEpochMilli(optLong("starts", getLong("from"))),
                )
            },
            sacrifice = sacrifice,
            // Before these were saved, only a sacrifice held minutes.
            holds = if (holds == null) {
                listOfNotNull(sacrifice?.let { Hold(it.from, it.until) })
            } else {
                List(holds.length()) { i ->
                    holds.getJSONObject(i).run {
                        Hold(Instant.ofEpochMilli(getLong("from")), Instant.ofEpochMilli(getLong("until")))
                    }
                }
            },
            restOn = json.optBoolean("restOn", true),
            restAfter = json.optInt("restAfter", 45),
            rest = json.optJSONObject("rest")?.run {
                Rest(
                    Instant.ofEpochMilli(getLong("from")),
                    getInt("after"),
                    Instant.ofEpochMilli(getLong("until")),
                    getBoolean("settled"),
                )
            },
        )
        // What was saved before this was kept has only the numbers of its walks.
        return ledger.copy(lastId = maxOf(json.optLong("lastId"), ledger.highestId))
    }

    fun save(ledger: Ledger) {
        val walks = ledger.walks.map {
            JSONObject()
                .put("id", it.id)
                .put("walked", it.walkedMinutes)
                .put("endedAt", it.endedAt.toEpochMilli())
                .put("earned", it.earned)
                .put("runsOutAt", it.runsOutAt.toEpochMilli())
                .put("used", it.used)
                .putOpt("startedAt", it.startedAt?.toEpochMilli())
                .put("deleted", it.deleted)
                .put("halves", it.halvesPerMinute)
                .put("source", it.source.name)
                .putOpt("steps", it.steps)
                .put("held", it.held.toMillis())
                .putOpt("zone", it.zone?.id)
        }
        val attempts = ledger.attempts.map {
            JSONObject()
                .put("challenge", it.challenge.name)
                .put("from", it.from.toEpochMilli())
                .put("until", it.until.toEpochMilli())
                .putOpt("result", it.result?.name)
                .put("seen", it.seen)
        }
        val json = JSONObject()
            .put("walks", JSONArray(walks))
            .put("levels", JSONArray(ledger.permitsSince.map { it.toEpochMilli() }))
            .put("attempts", JSONArray(attempts))
            .put("stamps", JSONArray(ledger.stamps.map { it.name }))
            .putOpt("denied", ledger.denied)
            .put("notYet", ledger.notYet)
            .put("tellNotYet", ledger.tellNotYet)
            .putOpt("shortAt", ledger.shortAt?.toEpochMilli())
            .put("lastId", ledger.highestId)
            .putOpt(
                "sacrifice",
                ledger.sacrifice?.let {
                    JSONObject().put("from", it.from.toEpochMilli()).put("until", it.until.toEpochMilli())
                },
            )
        val holds = ledger.holds.map {
            JSONObject().put("from", it.from.toEpochMilli()).put("until", it.until.toEpochMilli())
        }
        json.put("holds", JSONArray(holds)).put("restOn", ledger.restOn).put("restAfter", ledger.restAfter)
        ledger.rest?.let {
            json.put(
                "rest",
                JSONObject()
                    .put("from", it.from.toEpochMilli())
                    .put("after", it.after)
                    .put("until", it.until.toEpochMilli())
                    .put("settled", it.settled),
            )
        }
        ledger.pledge?.let {
            json.put(
                "pledge",
                JSONObject()
                    .put("from", it.from.toEpochMilli())
                    .put("until", it.until.toEpochMilli())
                    .put("starts", it.starts.toEpochMilli())
                    .put("free", it.free)
                    .put("hour", it.hour)
                    .put("used", it.used)
                    .put("broken", it.broken)
                    .put("settled", it.settled),
            )
        }
        ledger.virtue.let {
            json.put(
                "virtue",
                JSONObject()
                    .put("donated", it.donated)
                    .put("daysMet", it.daysMet)
                    .put("recentDays", JSONArray(it.recentDays.map(LocalDate::toString)))
                    .put("fromPledges", it.fromPledges)
                    .putOpt("pledgeWeek", it.pledgeWeek?.toString())
                    .put("inPledgeWeek", it.inPledgeWeek),
            )
        }
        // Written before returning, so that closing the app right after loses nothing.
        preferences.edit().putString(KEY, json.toString()).commit()
    }

    /** Changes what is saved, and returns it. Only for the main thread, so that no change is lost. */
    fun update(change: (Ledger) -> Ledger): Ledger {
        val old = load()
        return change(old).also { if (it != old) save(it) }
    }

    /**
     * Moves the walks that are old to the database. They are there before they
     * are taken out here, so that stopping in between loses none. Only for the
     * main thread, as [update] is.
     */
    fun moveOldWalks(now: Instant) {
        val old = load().walksToMove(now)
        if (old.isNotEmpty() && !archive.add(old)) return
        update { it.withoutOld(now) }
    }

    /** The walks that were moved, or null if they can't be read. This takes a while with years of them. */
    fun olderWalks(): List<Walk>? = archive.walks()

    /**
     * Deletes a walk, wherever it is, and returns the ledger. If the database
     * fails, nothing is deleted, so that a moved walk isn't half gone, and this
     * is null.
     */
    fun deleteWalk(id: Long): Ledger? = if (archive.delete(id)) update { it.deleteWalk(id) } else null

    /** Calls [changed] whenever the ledger is saved, until the returned function is called. */
    fun watch(changed: () -> Unit): () -> Unit = preferences.watch(changed)

    private companion object {
        const val KEY = "ledger"

        @Volatile
        var lastRead: Pair<String, Ledger>? = null
    }
}

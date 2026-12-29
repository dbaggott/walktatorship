package app.dnbg.walktatorship

import android.content.Context
import android.content.SharedPreferences
import app.dnbg.walktatorship.counting.Steps
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.json.JSONObject

/** A day's steps stay with the recent ones this many days after it, while more are likely. */
private const val DAYS_AT_HAND = 2L

/**
 * Keeps the recent steps on the phone, so that a walk outlives the app being
 * stopped, and the steps of each day, which go to the [Archive] after a while.
 */
class StepStore(context: Context) {
    private val preferences = context.getSharedPreferences("steps", Context.MODE_PRIVATE)
    private val archive = Archive(context)

    fun load(now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()): Steps {
        val json = JSONObject(preferences.getString(KEY, null) ?: return Steps())
        val minutes = json.getJSONObject("minutes")
        val byMinute = minutes.keys().asSequence().associate { it.toLong() to minutes.getInt(it) }
        val days = json.optJSONObject("days")
        val zones = json.optJSONObject("zones") ?: JSONObject()
        return Steps(
            byMinute,
            json.getInt("boot"),
            json.getLong("counter"),
            days?.keys()?.asSequence()?.associate { LocalDate.parse(it) to days.getInt(it) }
                ?: today(byMinute, now, zone),
            zones.keys().asSequence()
                .mapNotNull { minute -> zoneCalled(zones.getString(minute))?.let { minute.toLong() to it } }
                .toMap(),
        )
    }

    /**
     * What was saved before days were kept still has all of today's steps, but
     * only a part of yesterday's, which is left unknown.
     */
    private fun today(byMinute: Map<Long, Int>, now: Instant, zone: ZoneId): Map<LocalDate, Int> {
        val today = now.atZone(zone).toLocalDate()
        val steps = byMinute.filterKeys { Instant.ofEpochSecond(it * 60).atZone(zone).toLocalDate() == today }
        return if (steps.isEmpty()) emptyMap() else mapOf(today to steps.values.sum())
    }

    fun save(steps: Steps, now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()) {
        val old = steps.byDay.filterKeys { it < now.atZone(zone).toLocalDate().minusDays(DAYS_AT_HAND) }
        if (old.isEmpty()) return write(steps).apply()
        // Here first, then in the database, and only then gone from here: stopping
        // anywhere in between loses no day, and counts no step twice.
        if (write(steps).commit() && archive.keepSteps(old)) write(steps.copy(byDay = steps.byDay - old.keys)).apply()
    }

    private fun write(steps: Steps): SharedPreferences.Editor {
        val json = JSONObject()
            .put("minutes", JSONObject(steps.byMinute.mapKeys { it.key.toString() }))
            .put("boot", steps.boot)
            .put("counter", steps.counter)
            .put("days", JSONObject(steps.byDay.mapKeys { it.key.toString() }))
            .put("zones", JSONObject(steps.zones.entries.associate { it.key.toString() to it.value.id }))
        return preferences.edit().putString(KEY, json.toString())
    }

    /** The steps of a [date] that is no longer at hand, as [Steps.read] asks for them. */
    fun stepsOn(date: LocalDate): Int? = archive.stepsOn(date)

    /** All the steps of each day. A day that isn't here is unknown. */
    fun days(): Map<LocalDate, Int> = archive.days() + load().byDay

    /** Calls [changed] whenever the steps are saved, until the returned function is called. */
    fun watch(changed: () -> Unit): () -> Unit {
        // Android holds listeners weakly; the returned function keeps this one.
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> changed() }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        return { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        const val KEY = "steps"
    }
}

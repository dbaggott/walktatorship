package app.dnbg.walktatorship

import android.content.Context
import android.content.SharedPreferences
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Rules
import app.dnbg.walktatorship.counting.Walk
import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject

/** Keeps the ledger on the phone. */
class LedgerStore(context: Context) {
    private val preferences = context.getSharedPreferences("ledger", Context.MODE_PRIVATE)

    fun load(): Ledger {
        val json = JSONObject(preferences.getString(KEY, null) ?: return Ledger())
        val walks = json.getJSONArray("walks")
        return Ledger(
            Rules(json.getInt("rate"), json.getInt("hours")),
            List(walks.length()) { i ->
                walks.getJSONObject(i).run {
                    Walk(
                        id = getLong("id"),
                        walkedMinutes = getInt("walked"),
                        endedAt = Instant.ofEpochMilli(getLong("endedAt")),
                        earned = getInt("earned"),
                        runsOutAt = Instant.ofEpochMilli(getLong("runsOutAt")),
                        used = getInt("used"),
                        // Walks added by hand have neither of these.
                        startedAt = if (has("startedAt")) Instant.ofEpochMilli(getLong("startedAt")) else null,
                        deleted = optBoolean("deleted"),
                    )
                }
            },
        )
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
        }
        val json = JSONObject()
            .put("rate", ledger.rules.screenMinutesPerMinuteWalked)
            .put("hours", ledger.rules.hoursToUse)
            .put("walks", JSONArray(walks))
        // Written before returning, so that closing the app right after loses nothing.
        preferences.edit().putString(KEY, json.toString()).commit()
    }

    /** Changes what is saved, and returns it. Only for the main thread, so that no change is lost. */
    fun update(change: (Ledger) -> Ledger): Ledger {
        val old = load()
        return change(old).also { if (it != old) save(it) }
    }

    /** Calls [changed] whenever the ledger is saved, until the returned function is called. */
    fun watch(changed: () -> Unit): () -> Unit {
        // Android holds listeners weakly; the returned function keeps this one.
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> changed() }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        return { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        const val KEY = "ledger"
    }
}

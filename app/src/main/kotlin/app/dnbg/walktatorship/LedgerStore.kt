package app.dnbg.walktatorship

import android.content.Context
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
        }
        val json = JSONObject()
            .put("rate", ledger.rules.screenMinutesPerMinuteWalked)
            .put("hours", ledger.rules.hoursToUse)
            .put("walks", JSONArray(walks))
        // Written before returning, so that closing the app right after loses nothing.
        preferences.edit().putString(KEY, json.toString()).commit()
    }

    private companion object {
        const val KEY = "ledger"
    }
}

package app.dnbg.walktatorship

import android.content.Context
import app.dnbg.walktatorship.counting.Steps
import org.json.JSONObject

/** Keeps the recent steps on the phone, so that a walk outlives the app being stopped. */
class StepStore(context: Context) {
    private val preferences = context.getSharedPreferences("steps", Context.MODE_PRIVATE)

    fun load(): Steps {
        val json = JSONObject(preferences.getString(KEY, null) ?: return Steps())
        val minutes = json.getJSONObject("minutes")
        return Steps(
            minutes.keys().asSequence().associate { it.toLong() to minutes.getInt(it) },
            json.getInt("boot"),
            json.getLong("counter"),
        )
    }

    fun save(steps: Steps) {
        val json = JSONObject()
            .put("minutes", JSONObject(steps.byMinute.mapKeys { it.key.toString() }))
            .put("boot", steps.boot)
            .put("counter", steps.counter)
        preferences.edit().putString(KEY, json.toString()).apply()
    }

    private companion object {
        const val KEY = "steps"
    }
}

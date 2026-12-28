package app.dnbg.walktatorship

import android.content.Context
import android.content.SharedPreferences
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

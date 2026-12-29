package app.dnbg.walktatorship

import android.content.Context
import android.content.SharedPreferences
import app.dnbg.walktatorship.counting.FreeChoices

/** Keeps on the phone what a person changed about which apps use no minutes. */
class FreeAppsStore(context: Context) {
    private val preferences = context.getSharedPreferences("freeApps", Context.MODE_PRIVATE)

    fun load() = FreeChoices(
        preferences.getStringSet("added", null).orEmpty().toSet(),
        preferences.getStringSet("removed", null).orEmpty().toSet(),
    )

    fun save(choices: FreeChoices) {
        preferences.edit().putStringSet("added", choices.added).putStringSet("removed", choices.removed).commit()
    }

    /** Calls [changed] whenever the choices are saved, until the returned function is called. */
    fun watch(changed: () -> Unit): () -> Unit {
        // Android holds listeners weakly; the returned function keeps this one.
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> changed() }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        return { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
}

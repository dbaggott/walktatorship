package app.dnbg.walktatorship

import android.content.SharedPreferences

/** Calls [changed] whenever something is saved in these, until the returned function is called. */
fun SharedPreferences.watch(changed: () -> Unit): () -> Unit {
    // Android holds listeners weakly; the returned function keeps this one.
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> changed() }
    registerOnSharedPreferenceChangeListener(listener)
    return { unregisterOnSharedPreferenceChangeListener(listener) }
}

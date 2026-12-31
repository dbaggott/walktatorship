package app.dnbg.walktatorship

import android.content.Context

/**
 * Keeps on the phone which apps a person has rationed. One that is uninstalled
 * stays, so that installing it again doesn't free it.
 */
class RationedAppsStore(context: Context) {
    private val preferences = context.getSharedPreferences("rationedApps", Context.MODE_PRIVATE)

    fun load(): Set<String> = preferences.getStringSet("apps", null).orEmpty().toSet()

    fun save(apps: Set<String>) {
        preferences.edit().putStringSet("apps", apps).commit()
    }

    /** Calls [changed] whenever the apps are saved, until the returned function is called. */
    fun watch(changed: () -> Unit): () -> Unit = preferences.watch(changed)
}

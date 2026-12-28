package app.dnbg.walktatorship

import android.app.UiModeManager
import android.content.Context

/** Light or dark, or whichever the phone is in. */
enum class ThemeChoice(val nightMode: Int) {
    LIGHT(UiModeManager.MODE_NIGHT_NO),
    DARK(UiModeManager.MODE_NIGHT_YES),

    // For an app's own night mode, this leaves it to the phone.
    SYSTEM(UiModeManager.MODE_NIGHT_AUTO),
}

private const val KEY = "theme"

private fun preferences(context: Context) = context.getSharedPreferences("display", Context.MODE_PRIVATE)

fun themeChoice(context: Context): ThemeChoice =
    ThemeChoice.entries.find { it.name == preferences(context).getString(KEY, null) } ?: ThemeChoice.SYSTEM

/**
 * Android keeps the app's night mode, and goes by it for all of the app, also
 * for the window that shows while it opens. It opens the screen anew in it.
 */
fun chooseTheme(context: Context, choice: ThemeChoice) {
    preferences(context).edit().putString(KEY, choice.name).apply()
    context.getSystemService(UiModeManager::class.java).setApplicationNightMode(choice.nightMode)
}

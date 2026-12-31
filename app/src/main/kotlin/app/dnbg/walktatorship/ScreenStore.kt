package app.dnbg.walktatorship

import android.content.Context
import app.dnbg.walktatorship.counting.Screen
import java.time.Duration
import java.time.Instant
import org.json.JSONObject

/** Keeps on the phone how far screen time is counted, and what was on the screen then. */
class ScreenStore(context: Context) {
    private val preferences = context.getSharedPreferences("screen", Context.MODE_PRIVATE)

    fun load(): Screen? {
        val json = JSONObject(preferences.getString(KEY, null) ?: return null)
        val open = json.getJSONObject("open")
        val toClose = json.getJSONObject("toClose")
        return Screen(
            Instant.ofEpochMilli(json.getLong("until")),
            json.getBoolean("on"),
            json.getBoolean("locked"),
            open.keys().asSequence().associateWith { open.getString(it) },
            toClose.keys().asSequence().associateWith { toClose.getInt(it) },
            Duration.ofMillis(json.getLong("unbilled")),
            // Neither was kept before there were rests.
            Duration.ofMillis(json.optLong("stretch")),
            if (json.has("awaySince")) Instant.ofEpochMilli(json.getLong("awaySince")) else null,
        )
    }

    fun save(screen: Screen) {
        val json = JSONObject()
            .put("until", screen.until.toEpochMilli())
            .put("on", screen.on)
            .put("locked", screen.locked)
            .put("open", JSONObject(screen.open))
            .put("toClose", JSONObject(screen.toClose))
            .put("unbilled", screen.unbilled.toMillis())
            .put("stretch", screen.stretch.toMillis())
            .putOpt("awaySince", screen.awaySince?.toEpochMilli())
        // Written before returning, so that the same time isn't counted twice.
        preferences.edit().putString(KEY, json.toString()).commit()
    }

    fun clear() {
        if (preferences.contains(KEY)) preferences.edit().remove(KEY).commit()
    }

    private companion object {
        const val KEY = "screen"
    }
}

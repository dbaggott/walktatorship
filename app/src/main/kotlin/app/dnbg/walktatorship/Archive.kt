package app.dnbg.walktatorship

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import app.dnbg.walktatorship.counting.Walk
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val WALKS = "walks"
private const val DAYS = "days"

/**
 * What is kept for good and isn't needed when the app opens, in a database on the
 * phone: the old walks, and the steps of each day. A failure is said in what is
 * returned, so that nothing is taken from elsewhere before it is here.
 */
class Archive(context: Context) {
    private val app = context.applicationContext

    /** Puts these in, over any with the same numbers, all or none of them. */
    fun add(walks: List<Walk>): Boolean = write { database ->
        walks.forEach { database.replaceOrThrow(WALKS, null, row(it)) }
    }

    /** Every walk that was moved here, or null if they can't be read. */
    fun walks(): List<Walk>? = attempt {
        database().query(WALKS, null, null, null, null, null, null).use { rows ->
            buildList { while (rows.moveToNext()) add(walk(rows)) }
        }
    }

    fun delete(id: Long): Boolean = write { it.delete(WALKS, "id = ?", arrayOf(id.toString())) }

    /** The steps of [date], 0 if none are here, or null if they can't be read. */
    fun stepsOn(date: LocalDate): Int? = attempt {
        database().query(DAYS, arrayOf("steps"), "date = ?", arrayOf(date.toString()), null, null, null)
            .use { if (it.moveToNext()) it.getInt(0) else 0 }
    }

    /** Sets the steps of these days. */
    fun keepSteps(days: Map<LocalDate, Int>): Boolean = write { database ->
        days.forEach { (date, steps) ->
            val row = ContentValues().apply {
                put("date", date.toString())
                put("steps", steps)
            }
            database.replaceOrThrow(DAYS, null, row)
        }
    }

    /** The steps of each day that is here. */
    fun days(): Map<LocalDate, Int> =
        database().query(DAYS, arrayOf("date", "steps"), null, null, null, null, null).use { rows ->
            buildMap { while (rows.moveToNext()) put(LocalDate.parse(rows.getString(0)), rows.getInt(1)) }
        }

    private fun write(work: (SQLiteDatabase) -> Unit): Boolean = attempt {
        val database = database()
        database.beginTransaction()
        try {
            work(database)
            database.setTransactionSuccessful()
        } finally {
            database.endTransaction()
        }
        true
    } ?: false

    private fun <T> attempt(work: () -> T): T? = try {
        work()
    } catch (e: SQLiteException) {
        Log.w("Walktatorship", "The database failed", e)
        null
    }

    private fun database(): SQLiteDatabase = helper(app).writableDatabase

    private fun row(walk: Walk) = ContentValues().apply {
        put("id", walk.id)
        put("walked", walk.walkedMinutes)
        put("endedAt", walk.endedAt.toEpochMilli())
        put("earned", walk.earned)
        put("runsOutAt", walk.runsOutAt.toEpochMilli())
        put("used", walk.used)
        put("startedAt", walk.startedAt?.toEpochMilli())
        put("halves", walk.halvesPerMinute)
        put("steps", walk.steps)
        put("held", walk.held.toMillis())
        put("zone", walk.zone?.id)
    }

    private fun walk(row: Cursor): Walk {
        fun column(name: String) = row.getColumnIndexOrThrow(name)
        fun long(name: String) = row.getLong(column(name))
        fun int(name: String) = row.getInt(column(name))
        fun has(name: String) = !row.isNull(column(name))
        return Walk(
            id = long("id"),
            walkedMinutes = int("walked"),
            endedAt = Instant.ofEpochMilli(long("endedAt")),
            earned = int("earned"),
            runsOutAt = Instant.ofEpochMilli(long("runsOutAt")),
            used = int("used"),
            startedAt = if (has("startedAt")) Instant.ofEpochMilli(long("startedAt")) else null,
            halvesPerMinute = int("halves"),
            steps = if (has("steps")) int("steps") else null,
            held = Duration.ofMillis(long("held")),
            zone = if (has("zone")) zoneCalled(row.getString(column("zone"))) else null,
        )
    }

    private class Helper(val context: Context) : SQLiteOpenHelper(
        context,
        "records.db",
        null,
        1,
        // Android's own handling deletes a damaged database. This one is left
        // as it is, as it can't be made again.
        DatabaseErrorHandler { },
    ) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE $WALKS (id INTEGER PRIMARY KEY, walked INTEGER NOT NULL, " +
                    "endedAt INTEGER NOT NULL, earned INTEGER NOT NULL, runsOutAt INTEGER NOT NULL, " +
                    "used INTEGER NOT NULL, startedAt INTEGER, halves INTEGER NOT NULL, steps INTEGER, " +
                    "held INTEGER NOT NULL, zone TEXT)",
            )
            db.execSQL("CREATE TABLE $DAYS (date TEXT PRIMARY KEY, steps INTEGER NOT NULL)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    }

    private companion object {
        // It holds only the app's context, which lasts as long as the process.
        @SuppressLint("StaticFieldLeak")
        private var open: Helper? = null

        /** One for the process, so that reading and writing don't lock each other out. */
        @Synchronized
        fun helper(app: Context): Helper =
            open?.takeIf { it.context === app } ?: Helper(app).also { open = it }
    }
}

/** The time zone with this id, or null if the phone no longer knows it. */
fun zoneCalled(id: String): ZoneId? = runCatching { ZoneId.of(id) }.getOrNull()

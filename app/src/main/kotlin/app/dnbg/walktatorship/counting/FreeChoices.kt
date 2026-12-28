package app.dnbg.walktatorship.counting

/** Apps can only be added to those that use no minutes with more than this many minutes left. */
const val MINUTES_TO_ADD_APPS = 60

fun mayAddFreeApps(balance: Int) = balance > MINUTES_TO_ADD_APPS

/**
 * What a person changed about which apps use no minutes: those [added], and
 * those [removed] of the ones that are free from the start.
 */
data class FreeChoices(val added: Set<String> = emptySet(), val removed: Set<String> = emptySet()) {
    fun add(app: String) = FreeChoices(added + app, removed - app)

    fun remove(app: String) = FreeChoices(added - app, removed + app)

    /** Whether [app] is free, which [fromStart] says it is without any change. */
    fun isFree(app: String, fromStart: Boolean) = app in added || (fromStart && app !in removed)
}

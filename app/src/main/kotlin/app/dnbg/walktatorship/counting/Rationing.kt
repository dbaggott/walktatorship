package app.dnbg.walktatorship.counting

/** Apps can only be taken off the rationed ones with more than this many minutes left. */
const val MINUTES_TO_REMOVE_APPS = 60

fun mayRemoveRationedApps(balance: Int) = balance > MINUTES_TO_REMOVE_APPS

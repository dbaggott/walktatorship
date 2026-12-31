package app.dnbg.walktatorship

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf

/** Puts an app with an icon on the phone. */
fun install(id: String, context: Context = ApplicationProvider.getApplicationContext()) {
    val packages = shadowOf(context.packageManager)
    packages.installPackage(
        PackageInfo().apply {
            packageName = id
            applicationInfo = ApplicationInfo().apply { packageName = id }
        },
    )
    val activity = ComponentName(id, "$id.Main")
    packages.addActivityIfNotPresent(activity)
    packages.addIntentFilterForActivity(
        activity,
        IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) },
    )
}

fun ration(vararg apps: String) {
    RationedAppsStore(ApplicationProvider.getApplicationContext()).save(apps.toSet())
}

/**
 * Someone who has been through the intro, and rationed an app that is on the
 * phone. As a rule, it comes before the one that opens the app.
 */
class Introduced : ExternalResource() {
    override fun before() {
        install("some.feed")
        ration("some.feed")
        finishIntro(ApplicationProvider.getApplicationContext())
    }
}

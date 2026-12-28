package app.dnbg.walktatorship

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Whether walks are noticed, and if not or not fully, what is in the way. */
enum class Noticing { ON, NO_STEP_COUNTER, NOT_ASKED, REFUSED, NOTIFICATIONS_NOT_ASKED, NOTIFICATIONS_OFF }

fun mayReadSteps(context: Context) =
    context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

private fun preferences(context: Context) = context.getSharedPreferences("permissions", Context.MODE_PRIVATE)

fun noticing(context: Context): Noticing {
    val asked = preferences(context).getBoolean("asked", false)
    return when {
        stepCounter(context) == null -> Noticing.NO_STEP_COUNTER
        !mayReadSteps(context) -> if (asked) Noticing.REFUSED else Noticing.NOT_ASKED
        context.getSystemService(NotificationManager::class.java).areNotificationsEnabled() -> Noticing.ON
        // Before Android 13 there is nothing to ask for.
        !asked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> Noticing.NOTIFICATIONS_NOT_ASKED
        else -> Noticing.NOTIFICATIONS_OFF
    }
}

/** Says why walks aren't noticed, or their notification isn't shown, and what can be done. */
@Composable
fun NoticingCard(noticing: Noticing) {
    val context = LocalContext.current
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        preferences(context).edit().putBoolean("asked", true).apply()
        WalkService.start(context)
    }
    val (title, text) = when (noticing) {
        Noticing.ON -> return
        Noticing.NO_STEP_COUNTER -> R.string.not_noticed to R.string.no_step_counter
        Noticing.NOT_ASKED -> R.string.not_noticed to R.string.why_permissions
        Noticing.REFUSED -> R.string.not_noticed to R.string.refused
        Noticing.NOTIFICATIONS_NOT_ASKED, Noticing.NOTIFICATIONS_OFF ->
            R.string.notifications_off_title to R.string.notifications_off
    }
    Card(Modifier.fillMaxWidth().testTag("noticing")) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(text), style = MaterialTheme.typography.bodyMedium)
            when (noticing) {
                Noticing.NOT_ASKED, Noticing.NOTIFICATIONS_NOT_ASKED -> Button({
                    val permissions = buildList {
                        add(Manifest.permission.ACTIVITY_RECOGNITION)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    ask.launch(permissions.toTypedArray())
                }) { Text(stringResource(R.string.allow)) }

                Noticing.REFUSED, Noticing.NOTIFICATIONS_OFF -> Button({
                    val app = Uri.fromParts("package", context.packageName, null)
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
                }) { Text(stringResource(R.string.open_settings)) }

                else -> {}
            }
        }
    }
}

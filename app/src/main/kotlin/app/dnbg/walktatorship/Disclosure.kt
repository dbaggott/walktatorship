package app.dnbg.walktatorship

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource

/** What the app asks for in the phone's settings, and the [words] that say what it does with it. */
enum class Access(@StringRes val title: Int, val words: List<Int>, val openSettings: (Context) -> Unit) {
    USAGE(
        R.string.usage_title,
        listOf(R.string.usage_sees, R.string.usage_does, R.string.stays_on_phone),
        ::openUsageSettings,
    ),
    BLOCKING(
        R.string.accessibility_title,
        listOf(
            R.string.accessibility_why,
            R.string.accessibility_sees,
            R.string.accessibility_does,
            R.string.stays_on_phone,
        ),
        { it.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
    ),
}

/**
 * What an access lets the app see and what it does with that, to agree to or
 * decline before the phone's settings are opened for it. Google Play asks for
 * this, so it is in plain words, and each access has its own. Only the button
 * to agree is a yes: going back or tapping beside it answers nothing. Each of
 * these calls [close], and declining then [declined].
 */
@Composable
fun Disclosure(access: Access, close: () -> Unit, declined: () -> Unit = {}) {
    val context = LocalContext.current
    PaperDialog(
        stringResource(access.title),
        close,
        buttons = {
            SecondButton(stringResource(R.string.decline), Modifier.testTag("decline")) {
                close()
                declined()
            }
            MainButton(stringResource(R.string.agree), Modifier.testTag("agree")) {
                close()
                access.openSettings(context)
            }
        },
    ) {
        access.words.forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
    }
}

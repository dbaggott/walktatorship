package app.dnbg.walktatorship

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource

/**
 * What an access lets the app see and what it does with that, to agree to or
 * decline before the phone's settings are opened for it. Google Play asks for
 * this, so it is in plain words, and each access has its own. Only [agree] is
 * a yes: [close], by going back or tapping beside it, answers nothing.
 */
@Composable
fun Disclosure(
    @StringRes title: Int,
    words: List<Int>,
    agree: () -> Unit,
    decline: () -> Unit,
    close: () -> Unit,
) {
    PaperDialog(
        stringResource(title),
        close,
        buttons = {
            SecondButton(stringResource(R.string.decline), Modifier.testTag("decline"), act = decline)
            MainButton(stringResource(R.string.agree), Modifier.testTag("agree"), act = agree)
        },
    ) {
        words.forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
    }
}

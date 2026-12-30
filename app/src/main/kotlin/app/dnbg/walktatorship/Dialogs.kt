package app.dnbg.walktatorship

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.dnbg.walktatorship.counting.Walk

@Composable
fun DeleteWalkDialog(walk: Walk, left: Int, goingOn: Boolean, close: () -> Unit, delete: () -> Unit) {
    val gone = pluralStringResource(R.plurals.delete_text, left, walk.walkedMinutes, left)
    AskDialog(
        title = stringResource(R.string.delete_title),
        text = if (goingOn) "$gone ${stringResource(R.string.delete_going_on)}" else gone,
        confirm = stringResource(R.string.delete),
        close = close,
        destructive = true,
        act = delete,
    )
}

/** Asks before doing something that can't be undone. */
@Composable
fun AskDialog(
    title: String,
    text: String,
    confirm: String,
    close: () -> Unit,
    destructive: Boolean = false,
    dismiss: String = stringResource(R.string.cancel),
    act: () -> Unit,
) {
    AskDialog(title, confirm, close, destructive, dismiss, act) { Text(text) }
}

/** The same, asked with more than words. */
@Composable
fun AskDialog(
    title: String,
    confirm: String,
    close: () -> Unit,
    destructive: Boolean = false,
    dismiss: String = stringResource(R.string.cancel),
    act: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    PaperDialog(
        title,
        close,
        buttons = {
            QuietButton(dismiss, act = close)
            ConfirmButton(confirm, Modifier.testTag("confirm"), destructive, act)
        },
        content = content,
    )
}

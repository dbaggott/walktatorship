package app.dnbg.walktatorship

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.dnbg.walktatorship.counting.Walk

@Composable
fun DeleteWalkDialog(walk: Walk, left: Int, goingOn: Boolean, close: () -> Unit, delete: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.delete_title)) },
        text = {
            val gone = pluralStringResource(R.plurals.delete_text, left, walk.walkedMinutes, left)
            Text(if (goingOn) "$gone ${stringResource(R.string.delete_going_on)}" else gone)
        },
        confirmButton = {
            ConfirmButton(stringResource(R.string.delete), Modifier.testTag("confirm"), destructive = true, act = delete)
        },
        dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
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
    act: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { ConfirmButton(confirm, Modifier.testTag("confirm"), destructive = destructive, act = act) },
        dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
    )
}

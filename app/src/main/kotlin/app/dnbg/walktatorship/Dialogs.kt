package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Rules
import app.dnbg.walktatorship.counting.Walk

@Composable
fun UseMinutesDialog(balance: Int, close: () -> Unit, use: (Int) -> Unit) {
    var typed by rememberSaveable { mutableStateOf("") }
    val minutes = typed.toIntOrNull()?.takeIf { it in 1..balance }
    FormDialog(
        title = stringResource(R.string.use_minutes),
        confirm = stringResource(R.string.use),
        enabled = minutes != null,
        close = close,
        onConfirm = { use(minutes!!) },
    ) {
        NumberField(typed, { typed = it }, stringResource(R.string.minutes_to_use), 1..balance, "use")
        Text(pluralStringResource(R.plurals.you_have, balance, balance))
    }
}

@Composable
fun NumbersDialog(rules: Rules, close: () -> Unit, save: (Rules) -> Unit) {
    var rate by rememberSaveable { mutableStateOf(rules.screenMinutesPerMinuteWalked.toString()) }
    var hours by rememberSaveable { mutableStateOf(rules.hoursToUse.toString()) }
    val newRate = rate.toIntOrNull()?.takeIf { it in Rules.RATE }
    val newHours = hours.toIntOrNull()?.takeIf { it in Rules.HOURS }
    FormDialog(
        title = stringResource(R.string.change_numbers),
        confirm = stringResource(R.string.save),
        enabled = newRate != null && newHours != null,
        close = close,
        onConfirm = { save(Rules(newRate!!, newHours!!)) },
    ) {
        NumberField(rate, { rate = it }, stringResource(R.string.rate_label), Rules.RATE, "rate")
        NumberField(hours, { hours = it }, stringResource(R.string.hours_label), Rules.HOURS, "hours")
        Text(stringResource(R.string.numbers_note), style = MaterialTheme.typography.bodyMedium)
    }
}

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
            TextButton(delete, Modifier.testTag("confirm")) { Text(stringResource(R.string.delete)) }
        },
        dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun FormDialog(
    title: String,
    confirm: String,
    enabled: Boolean,
    close: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) { content() }
        },
        confirmButton = {
            TextButton(onConfirm, Modifier.testTag("confirm"), enabled) { Text(confirm) }
        },
        dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
    )
}

/** A field for a whole number. It shows the [allowed] ones as an error when it holds another. */
@Composable
private fun NumberField(value: String, change: (String) -> Unit, label: String, allowed: IntRange, tag: String) {
    val wrong = value.isNotEmpty() && value.toIntOrNull()?.let { it in allowed } != true
    OutlinedTextField(
        value,
        { typed -> change(typed.filter { it in '0'..'9' }.take(6)) },
        Modifier.fillMaxWidth().testTag(tag),
        label = { Text(label) },
        supportingText = if (wrong) {
            { Text(stringResource(R.string.between, allowed.first, allowed.last)) }
        } else {
            null
        },
        isError = wrong,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
}

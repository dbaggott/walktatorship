package app.dnbg.walktatorship

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Rules
import app.dnbg.walktatorship.counting.WALK_MINUTES
import app.dnbg.walktatorship.counting.Walk
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

@Composable
fun AddWalkDialog(rules: Rules, clock: () -> Instant, close: () -> Unit, add: (Int, Instant) -> Unit) {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
    var length by rememberSaveable { mutableStateOf("") }
    var endedMillis by rememberSaveable {
        mutableLongStateOf(clock().truncatedTo(ChronoUnit.MINUTES).toEpochMilli())
    }
    var picking by rememberSaveable { mutableStateOf<String?>(null) }

    val now = clock()
    val endedAt = Instant.ofEpochMilli(endedMillis)
    val ended = LocalDateTime.ofInstant(endedAt, zone)
    val minutes = length.toIntOrNull()?.takeIf { it in WALK_MINUTES }
    val inFuture = endedAt > now
    val alreadyRunOut = endedAt + Duration.ofHours(rules.hoursToUse.toLong()) <= now
    fun endedOn(time: LocalDateTime) {
        endedMillis = time.atZone(zone).toInstant().toEpochMilli()
        picking = null
    }

    FormDialog(
        title = stringResource(R.string.add_walk),
        confirm = stringResource(R.string.add),
        enabled = minutes != null && !inFuture,
        close = close,
        onConfirm = { add(minutes!!, endedAt) },
    ) {
        NumberField(length, { length = it }, stringResource(R.string.walk_length), WALK_MINUTES, "length")
        Text(stringResource(R.string.ended), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ picking = "day" }, Modifier.testTag("day")) {
                Text(day(context, endedAt, now))
            }
            OutlinedButton({ picking = "time" }, Modifier.testTag("time")) {
                Text(clockTime(context, endedAt))
            }
        }
        when {
            inFuture -> Text(stringResource(R.string.in_future), color = MaterialTheme.colorScheme.error)
            alreadyRunOut -> Text(stringResource(R.string.already_run_out), color = MaterialTheme.colorScheme.error)
            minutes != null -> {
                val earned = minutes * rules.screenMinutesPerMinuteWalked
                Text(pluralStringResource(R.plurals.earns, earned, earned))
            }
        }
    }

    when (picking) {
        "day" -> PickDay(ended.toLocalDate(), now.atZone(zone).toLocalDate(), { picking = null }) {
            endedOn(it.atTime(ended.toLocalTime()))
        }
        "time" -> PickTime(ended, { picking = null }) { hour, minute ->
            endedOn(ended.toLocalDate().atTime(hour, minute))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickDay(day: LocalDate, today: LocalDate, close: () -> Unit, pick: (LocalDate) -> Unit) {
    // The picker counts days as midnights in UTC.
    val latest = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= latest

            override fun isSelectableYear(year: Int) = year <= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = close,
        confirmButton = {
            TextButton({
                val millis = state.selectedDateMillis
                if (millis == null) close() else pick(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
            }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
    ) {
        DatePicker(state, Modifier.verticalScroll(rememberScrollState()))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickTime(time: LocalDateTime, close: () -> Unit, pick: (Int, Int) -> Unit) {
    val state = rememberTimePickerState(time.hour, time.minute, DateFormat.is24HourFormat(LocalContext.current))
    AlertDialog(
        onDismissRequest = close,
        confirmButton = {
            TextButton({ pick(state.hour, state.minute) }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
        text = { TimeInput(state) },
    )
}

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
fun DeleteWalkDialog(walk: Walk, left: Int, close: () -> Unit, delete: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.delete_title)) },
        text = { Text(pluralStringResource(R.plurals.delete_text, left, walk.walkedMinutes, left)) },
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

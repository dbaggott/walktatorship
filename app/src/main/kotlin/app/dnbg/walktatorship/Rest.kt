package app.dnbg.walktatorship

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dnbg.walktatorship.counting.REST_AFTER
import java.time.Instant

/**
 * How the compulsory rest is set. It is [lockedUntil] a time while one is on its
 * way, and only works where blocking is [enforced].
 */
data class RestSetting(val on: Boolean, val after: Int, val lockedUntil: Instant?, val enforced: Boolean)

/** The compulsory rest in the settings: whether there is one, and after how long. */
@Composable
fun RestCard(rest: RestSetting, set: (Boolean, Int) -> Unit) {
    val free = rest.lockedUntil == null
    // Without what it needs it can't be switched on, but can still be switched off.
    val switchable = free && (rest.enforced || rest.on)
    Form(Modifier.testTag("rest"), spacing = 12.dp) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("rest switch")
                .toggleable(rest.on, switchable, Role.Switch) { set(it, rest.after) },
            Arrangement.SpaceBetween,
            Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.compulsory_rest), style = MaterialTheme.typography.titleMedium)
            Switch(rest.on, null, enabled = switchable)
        }
        Text(stringResource(R.string.rest_explained), style = MaterialTheme.typography.bodyMedium)
        Dial(
            stringResource(R.string.left_minutes, rest.after),
            figures().copy(fontSize = 44.sp, lineHeight = 52.sp),
            stringResource(R.string.without_a_rest),
            wordsBelow = false,
            tag = "rest after",
            labels = stringResource(R.string.less_before_rest) to stringResource(R.string.more_before_rest),
            at = REST_AFTER.indexOf(rest.after),
            last = REST_AFTER.lastIndex,
            set = { set(rest.on, REST_AFTER[it]) },
            enabled = free,
        )
        if (!free) {
            Quiet(stringResource(R.string.rest_locked))
        } else if (!rest.enforced) {
            Quiet(stringResource(R.string.rest_unenforced))
        }
    }
}

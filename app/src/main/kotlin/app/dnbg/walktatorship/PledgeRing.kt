package app.dnbg.walktatorship

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.pledgeHour
import app.dnbg.walktatorship.counting.pledging
import java.time.Instant

// The icon of a pledge: a raised hand in a ring that shows the hour.

/** How wide and high the icon is, whatever the size of text on the phone. */
val RING = 40.dp

/** The room that what is beside the icon on the pledge card leaves it. */
val CLEAR_OF_RING = RING + 4.dp

/** How broad the used and the pledged part of the ring are, and the rest of it. */
private val TAKEN = 4.5.dp
private val FREE = 2.dp

/** The minutes used of this hour of the pledge at [now]. None of a whole hour's, which has none to use. */
fun Ledger.usedOfPledge(now: Instant): Int {
    val going = pledging(now) ?: return 0
    return pledgeHour(now)?.let { going.limit - it.left } ?: 0
}

/**
 * The bar of an hour bent into a circle, clockwise from the top: the minutes
 * [used] from the start and the [pledged] ones at the end, in the colors of the
 * bar. What may still be used between them is a thin line, so that it is told
 * apart by more than its color.
 */
@Composable
fun PledgeRing(used: Int, pledged: Int, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    val stripe = goalColor()
    val pale = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    Box(modifier.size(RING), Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val broad = TAKEN.toPx()
            val corner = Offset(broad / 2, broad / 2)
            val around = Size(size.width - broad, size.height - broad)
            fun part(from: Int, minutes: Int, color: Color) =
                drawArc(color, -90f + from * 6f, minutes * 6f, false, corner, around, style = Stroke(broad))
            drawArc(pale, 0f, 360f, false, corner, around, style = Stroke(FREE.toPx()))
            part(60 - pledged, pledged, stripe)
            part(0, used, ink)
        }
        Icon(painterResource(R.drawable.ic_hand), null, Modifier.size(RING / 2), tint = ink)
    }
}

/** [content], a form, with the icon for a [ring] of used and pledged minutes in its top right corner. */
@Composable
fun CornerRing(ring: Pair<Int, Int>?, content: @Composable () -> Unit) {
    Box {
        content()
        ring?.let { (used, pledged) ->
            // As far in as what is on a form is.
            PledgeRing(used, pledged, Modifier.align(Alignment.TopEnd).padding(FORM_EDGE).testTag("card ring"))
        }
    }
}

/** The icon of the pledge that is going on, which a tap on [open]s. */
@Composable
fun PledgeButton(ledger: Ledger, now: Instant, open: () -> Unit) {
    val going = ledger.pledging(now) ?: return
    val hour = ledger.pledgeHour(now)
    val left = minOf(hour?.left ?: 0, ledger.balance(now))
    val said = if (hour == null || left == 0) {
        stringResource(R.string.pledge_home_no_minutes)
    } else {
        pluralStringResource(R.plurals.pledge_home_may_use, left, left, clockTime(LocalContext.current, hour.ends))
    }
    PledgeRing(
        ledger.usedOfPledge(now),
        going.free,
        Modifier.testTag("pledged")
            .semantics { contentDescription = said }
            .clip(CircleShape)
            .clickable(onClickLabel = stringResource(R.string.open_pledge), role = Role.Button, onClick = open),
    )
}

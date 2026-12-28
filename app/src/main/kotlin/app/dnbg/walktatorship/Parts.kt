package app.dnbg.walktatorship

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

// What the screens are built of.

/** The space beside what is on a screen. */
val SCREEN_EDGE = 20.dp

/** A button that is only an icon, with [label] for screen readers. */
@Composable
fun IconAction(@DrawableRes icon: Int, label: String, modifier: Modifier = Modifier, act: () -> Unit) {
    IconButton(
        act,
        modifier,
        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
    ) { Icon(painterResource(icon), label) }
}

/** The button for what a screen or a card is mostly there for. */
@Composable
fun MainButton(text: String, modifier: Modifier = Modifier, act: () -> Unit) {
    Button(act, modifier.heightIn(min = 52.dp)) { Text(text) }
}

/** The button that does what a dialog asks about. One that takes something away is red. */
@Composable
fun ConfirmButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    act: () -> Unit,
) {
    val colors = if (destructive) {
        ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
    } else {
        ButtonDefaults.buttonColors()
    }
    Button(act, modifier, enabled, colors = colors) { Text(text) }
}

/** The name of a screen, at the top of it. */
@Composable
fun Title(text: String) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = 24.dp, bottom = 12.dp),
        style = MaterialTheme.typography.headlineLarge,
    )
}

/** A card that asks for something the app needs. */
@Composable
fun AskCard(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    ) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

/**
 * One of [count] rows that make up a list, a hair apart: the list is round at
 * its ends and nearly square between its rows.
 */
@Composable
fun Modifier.listRow(index: Int, count: Int): Modifier {
    val top = if (index == 0) 24.dp else 6.dp
    val bottom = if (index == count - 1) 24.dp else 6.dp
    return fillMaxWidth()
        .padding(top = if (index == 0) 0.dp else 3.dp)
        .clip(RoundedCornerShape(top, top, bottom, bottom))
        .background(MaterialTheme.colorScheme.surfaceContainer)
}

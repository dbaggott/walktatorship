package app.dnbg.walktatorship

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.window.Dialog

// What the screens are built of.

/** The space beside what is on a screen. */
val SCREEN_EDGE = 16.dp

/** The outer and the inner line of a double rule, and how far in the inner one is. */
private val THICK = 2.dp
private val THIN = 1.dp
private val APART = 4.dp

/** A double-ruled line across, as under the name of the app. */
@Composable
fun DoubleRule(modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.outline
    Box(
        modifier.fillMaxWidth().heightIn(min = APART + THIN).drawBehind {
            drawLine(ink, Offset(0f, THICK.toPx() / 2), Offset(size.width, THICK.toPx() / 2), THICK.toPx())
            val y = APART.toPx() + THIN.toPx() / 2
            drawLine(ink, Offset(0f, y), Offset(size.width, y), THIN.toPx())
        },
    )
}

/**
 * The double-ruled border around a form. A form that is split into rows leaves
 * out the lines between them: only the first has the [top], the last the [bottom].
 */
private fun DrawScope.ruled(ink: Color, top: Boolean, bottom: Boolean) {
    for ((inset, width) in listOf(0.dp to THICK, APART to THIN)) {
        val x = inset.toPx() + width.toPx() / 2
        val half = width.toPx() / 2
        val from = if (top) x else 0f
        val to = if (bottom) size.height - x else size.height
        drawLine(ink, Offset(x, from), Offset(x, to), width.toPx())
        drawLine(ink, Offset(size.width - x, from), Offset(size.width - x, to), width.toPx())
        if (top) drawLine(ink, Offset(x - half, from), Offset(size.width - x + half, from), width.toPx())
        if (bottom) drawLine(ink, Offset(x - half, to), Offset(size.width - x + half, to), width.toPx())
    }
}

/** How far in from the edges of a form what is on it is. */
val FORM_EDGE = 18.dp

/** A form on its own paper. */
@Composable
fun Form(
    modifier: Modifier = Modifier,
    paper: Color = MaterialTheme.colorScheme.surfaceContainer,
    spacing: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ink = MaterialTheme.colorScheme.outline
    Surface(modifier.fillMaxWidth(), color = paper, contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(
            Modifier.drawBehind { ruled(ink, top = true, bottom = true) }.padding(FORM_EDGE),
            Arrangement.spacedBy(spacing),
            content = content,
        )
    }
}

/** One of [count] rows that make up a form, with a line between each. */
@Composable
fun Modifier.listRow(index: Int, count: Int): Modifier {
    val ink = MaterialTheme.colorScheme.outline
    val line = MaterialTheme.colorScheme.outlineVariant
    return fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .drawBehind {
            ruled(ink, index == 0, index == count - 1)
            if (index > 0) {
                drawLine(line, Offset(12.dp.toPx(), 0f), Offset(size.width - 12.dp.toPx(), 0f), THIN.toPx())
            }
        }
        .padding(top = if (index == 0) APART else 0.dp, bottom = if (index == count - 1) APART else 0.dp)
}

/** The name of the app and its footprints, at the top of every screen. */
@Composable
fun Masthead(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(start = SCREEN_EDGE, end = SCREEN_EDGE, top = 8.dp, bottom = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            Alignment.CenterVertically,
        ) {
            val ink = MaterialTheme.colorScheme.primary
            Icon(painterResource(R.drawable.ic_walk), null, Modifier.size(24.dp), tint = ink)
            Text(
                stringResource(R.string.masthead),
                color = ink,
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.04.em),
            )
        }
        DoubleRule()
    }
}

/** A button that is only an icon, with [label] for screen readers. */
@Composable
fun IconAction(@DrawableRes icon: Int, label: String, modifier: Modifier = Modifier, act: () -> Unit) {
    IconButton(
        act,
        modifier,
        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
    ) { Icon(painterResource(icon), label) }
}

/** The button for what a screen or a form is mostly there for. */
@Composable
fun MainButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, act: () -> Unit) {
    Button(act, modifier.heightIn(min = 52.dp), enabled, shape = RectangleShape) {
        Text(text, textAlign = TextAlign.Center)
    }
}

/** A button beside the main one, ruled and not filled. */
@Composable
fun SecondButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, act: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        act,
        modifier.heightIn(min = 52.dp),
        enabled,
        shape = RectangleShape,
        // Ruled in ink, so that it doesn't look switched off.
        border = BorderStroke(1.5.dp, if (enabled) colors.primary else colors.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) {
        Text(text, textAlign = TextAlign.Center)
    }
}

/** A button that is only words. */
@Composable
fun QuietButton(text: String, modifier: Modifier = Modifier, act: () -> Unit) {
    TextButton(act, modifier, shape = RectangleShape) { Text(text) }
}

/** The button that does what a dialog asks about. One that takes something away is red. */
@Composable
fun ConfirmButton(text: String, modifier: Modifier = Modifier, destructive: Boolean = false, act: () -> Unit) {
    val colors = if (destructive) {
        ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
    } else {
        ButtonDefaults.buttonColors()
    }
    Button(act, modifier, shape = RectangleShape, colors = colors) { Text(text) }
}

/**
 * A dialog on a form of its own. What is in [content] scrolls if [scrolls], and
 * otherwise has to do that itself.
 */
@Composable
fun PaperDialog(
    title: String,
    close: () -> Unit,
    buttons: @Composable () -> Unit,
    scrolls: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(close) {
        Form(Modifier.widthIn(max = 420.dp), spacing = 12.dp) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            val body = Modifier.weight(1f, fill = false)
            Column(
                if (scrolls) body.verticalScroll(rememberScrollState()) else body,
                Arrangement.spacedBy(12.dp),
                content = content,
            )
            FlowRow(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp, Alignment.End)) { buttons() }
        }
    }
}

/** A rubber stamp, such as "Granted", a little askew. */
@Composable
fun RubberStamp(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    style: TextStyle = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleSmall,
) {
    val line = if (large) 4.dp else 2.dp
    Box(modifier.rotate(-9f).border(line, color).padding(line + 2.dp).border(1.dp, color)) {
        Text(
            text.uppercase(),
            Modifier.padding(horizontal = if (large) 16.dp else 6.dp, vertical = if (large) 4.dp else 1.dp),
            color = color,
            style = style.copy(fontWeight = FontWeight.Black, letterSpacing = 0.1.em),
        )
    }
}

/** A square box, checked or not. */
@Composable
fun CheckBoxMark(checked: Boolean, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.size(20.dp).drawBehind {
            val width = 1.5.dp.toPx()
            val inside = Size(size.width - width, size.height - width)
            drawRect(color, Offset(width / 2, width / 2), inside, style = Stroke(width))
        },
        Alignment.Center,
    ) {
        if (checked) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp), tint = color)
    }
}

/** The name of a screen, at the top of it. */
@Composable
fun Title(text: String) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = 4.dp, bottom = 12.dp).semantics { heading() },
        style = MaterialTheme.typography.headlineMedium,
    )
}

/** The name of a part of a screen. */
@Composable
fun Heading(text: String, top: Dp = 24.dp) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = top, bottom = 10.dp).semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

/** Less important words. */
@Composable
fun Quiet(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text,
        modifier,
        textAlign = textAlign,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A form that asks for something the app needs, or says what happened. */
@Composable
fun AskCard(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Form(modifier, MaterialTheme.colorScheme.tertiaryContainer) {
        Text(title, color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.titleLarge)
        content()
    }
}

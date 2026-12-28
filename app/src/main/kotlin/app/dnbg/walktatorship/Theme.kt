package app.dnbg.walktatorship

import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.Typeface as ComposeTypeface

// Official papers: cream forms with green ink, or the same papers at night. The
// window background in res/values matches.

private val Light = lightColorScheme(
    primary = Color(0xFF23563A),
    onPrimary = Color(0xFFFBF5E4),
    primaryContainer = Color(0xFFD9DFC0),
    onPrimaryContainer = Color(0xFF12331F),
    secondaryContainer = Color(0xFFE3E0C3),
    onSecondaryContainer = Color(0xFF17402A),
    tertiaryContainer = Color(0xFFF3E3B5),
    onTertiaryContainer = Color(0xFF3F2E05),
    background = Color(0xFFEFE5CC),
    onBackground = Color(0xFF26231A),
    surface = Color(0xFFEFE5CC),
    onSurface = Color(0xFF26231A),
    surfaceVariant = Color(0xFFE4D9BC),
    onSurfaceVariant = Color(0xFF5C553F),
    surfaceContainerLowest = Color(0xFFFBF5E4),
    surfaceContainerLow = Color(0xFFFBF5E4),
    surfaceContainer = Color(0xFFFBF5E4),
    surfaceContainerHigh = Color(0xFFFBF5E4),
    surfaceContainerHighest = Color(0xFFE7DDC1),
    outline = Color(0xFF6F7A5C),
    outlineVariant = Color(0xFFCDC19E),
    error = Color(0xFFA8271C),
    onError = Color(0xFFFFF6EC),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF93C9A0),
    onPrimary = Color(0xFF0C2A18),
    primaryContainer = Color(0xFF2A4330),
    onPrimaryContainer = Color(0xFFCDE8CF),
    secondaryContainer = Color(0xFF333A28),
    onSecondaryContainer = Color(0xFFD5E5C8),
    tertiaryContainer = Color(0xFF3B3117),
    onTertiaryContainer = Color(0xFFF3DDA5),
    background = Color(0xFF17150F),
    onBackground = Color(0xFFE9E0C8),
    surface = Color(0xFF17150F),
    onSurface = Color(0xFFE9E0C8),
    surfaceVariant = Color(0xFF38342A),
    onSurfaceVariant = Color(0xFFB5AC92),
    surfaceContainerLowest = Color(0xFF222017),
    surfaceContainerLow = Color(0xFF222017),
    surfaceContainer = Color(0xFF222017),
    surfaceContainerHigh = Color(0xFF222017),
    surfaceContainerHighest = Color(0xFF2F2C21),
    outline = Color(0xFF7F8F6C),
    outlineVariant = Color(0xFF423E2F),
    error = Color(0xFFF09284),
    onError = Color(0xFF45100A),
)

/** For numbers and filled-in details, as if typed onto the form. */
val Typewriter = FontFamily(ComposeTypeface(Typeface.create("serif-monospace", Typeface.NORMAL)))

/** This style, typed. */
fun TextStyle.typed() = copy(fontFamily = Typewriter, letterSpacing = 0.sp)

private val Base = Typography()

private fun TextStyle.printed() = copy(fontFamily = FontFamily.Serif)

private fun TextStyle.heading() = printed().copy(fontWeight = FontWeight.Bold)

/** Printed matter is in serif. */
private val Type = Base.copy(
    displayLarge = Base.displayLarge.typed().copy(
        fontSize = 72.sp,
        lineHeight = 80.sp,
        fontWeight = FontWeight.Bold,
        // A typewriter's figures stand far apart at this size.
        letterSpacing = (-0.08).em,
    ),
    headlineLarge = Base.headlineLarge.heading(),
    headlineMedium = Base.headlineMedium.heading().copy(lineBreak = LineBreak.Heading),
    headlineSmall = Base.headlineSmall.heading(),
    titleLarge = Base.titleLarge.heading().copy(fontSize = 20.sp),
    titleMedium = Base.titleMedium.heading(),
    titleSmall = Base.titleSmall.heading(),
    bodyLarge = Base.bodyLarge.printed(),
    bodyMedium = Base.bodyMedium.printed(),
    bodySmall = Base.bodySmall.printed(),
    labelLarge = Base.labelLarge.heading(),
    labelMedium = Base.labelMedium.printed(),
    labelSmall = Base.labelSmall.printed(),
)

/** Paper has square corners. */
private val Square = RoundedCornerShape(0.dp)

private val Corners = Shapes(Square, Square, Square, Square, Square)

/** Light or dark, as the phone is, or as chosen in the settings, which [chooseTheme] tells Android. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        shapes = Corners,
        typography = Type,
        content = content,
    )
}

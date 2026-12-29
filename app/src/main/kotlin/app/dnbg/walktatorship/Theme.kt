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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.Typeface as ComposeTypeface

// Official papers: cream forms with green ink, or dark green forms with cream
// text and brass for the green. The window background in res/values matches.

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
    primary = Color(0xFFD9B45B),
    onPrimary = Color(0xFF211A04),
    primaryContainer = Color(0xFF4A4320),
    onPrimaryContainer = Color(0xFFF5E2AE),
    secondaryContainer = Color(0xFF45461F),
    onSecondaryContainer = Color(0xFFF5E2AE),
    tertiaryContainer = Color(0xFF443A17),
    onTertiaryContainer = Color(0xFFF5E2AE),
    background = Color(0xFF0F1F17),
    onBackground = Color(0xFFEFE5CC),
    surface = Color(0xFF0F1F17),
    onSurface = Color(0xFFEFE5CC),
    surfaceVariant = Color(0xFF2A4636),
    onSurfaceVariant = Color(0xFFC2BC9F),
    surfaceContainerLowest = Color(0xFF1B3528),
    surfaceContainerLow = Color(0xFF1B3528),
    surfaceContainer = Color(0xFF1B3528),
    surfaceContainerHigh = Color(0xFF1B3528),
    surfaceContainerHighest = Color(0xFF264434),
    outline = Color(0xFF9C8748),
    outlineVariant = Color(0xFF3E5640),
    error = Color(0xFFFF9C8C),
    onError = Color(0xFF45100A),
)

/** The zone of a goal on a meter, which today's bar in the primary color crosses. */
@Composable
fun goalColor() = if (isSystemInDarkTheme()) Color(0xFF6FA287) else Color(0xFFD9B45B)

/** For numbers and filled-in details, as if typed onto the form. */
val Typewriter = FontFamily(ComposeTypeface(Typeface.create("serif-monospace", Typeface.NORMAL)))

/** This style, typed. */
fun TextStyle.typed() = copy(fontFamily = Typewriter, letterSpacing = 0.sp)

/** For the minutes, which are ordered and not asked for. */
private val Stencil = FontFamily(Font(R.font.stardos_stencil_bold, FontWeight.Bold))

private val Base = Typography()

private fun TextStyle.printed() = copy(fontFamily = FontFamily.Serif)

private fun TextStyle.heading() = printed().copy(fontWeight = FontWeight.Bold)

/** Printed matter is in serif. */
private val Type = Base.copy(
    displayLarge = Base.displayLarge.copy(
        fontFamily = Stencil,
        fontSize = 72.sp,
        lineHeight = 80.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp,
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

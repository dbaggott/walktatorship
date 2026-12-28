package app.dnbg.walktatorship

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Forest green on warm paper, or on the dark of a forest at night. The window
// background in res/values matches.

private val Light = lightColorScheme(
    primary = Color(0xFF1F5C41),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3EADC),
    onPrimaryContainer = Color(0xFF0B3522),
    secondaryContainer = Color(0xFFE3EDE5),
    onSecondaryContainer = Color(0xFF17402D),
    tertiaryContainer = Color(0xFFF8E9CF),
    onTertiaryContainer = Color(0xFF4A3000),
    background = Color(0xFFF6F5EF),
    onBackground = Color(0xFF18201B),
    surface = Color(0xFFF6F5EF),
    onSurface = Color(0xFF18201B),
    surfaceVariant = Color(0xFFE6E8E0),
    onSurfaceVariant = Color(0xFF58635B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFCFBF7),
    surfaceContainerHighest = Color(0xFFEDEDE5),
    outline = Color(0xFF8B958D),
    outlineVariant = Color(0xFFDDE0D7),
    error = Color(0xFFA93A2C),
    onError = Color(0xFFFFFFFF),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF93D5AF),
    onPrimary = Color(0xFF05301C),
    primaryContainer = Color(0xFF1F4A35),
    onPrimaryContainer = Color(0xFFC4EED5),
    secondaryContainer = Color(0xFF26382E),
    onSecondaryContainer = Color(0xFFCBE5D5),
    tertiaryContainer = Color(0xFF3B2F17),
    onTertiaryContainer = Color(0xFFF7DFAE),
    background = Color(0xFF0E1411),
    onBackground = Color(0xFFE5EAE4),
    surface = Color(0xFF0E1411),
    onSurface = Color(0xFFE5EAE4),
    surfaceVariant = Color(0xFF2A332D),
    onSurfaceVariant = Color(0xFFA7B3AA),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171F1A),
    surfaceContainer = Color(0xFF171F1A),
    surfaceContainerHigh = Color(0xFF1F2823),
    surfaceContainerHighest = Color(0xFF29332D),
    outline = Color(0xFF6E7A72),
    outlineVariant = Color(0xFF2A342E),
    error = Color(0xFFF2A99C),
    onError = Color(0xFF4A0F08),
)

private val Base = Typography()

private fun TextStyle.serif() = copy(fontFamily = FontFamily.Serif)

/** Serif for the big numbers and headings, the phone's own font for the rest. */
private val Type = Base.copy(
    displayLarge = Base.displayLarge.serif().copy(fontSize = 104.sp, lineHeight = 112.sp, letterSpacing = (-0.03).em),
    headlineLarge = Base.headlineLarge.serif(),
    headlineMedium = Base.headlineMedium.serif(),
    headlineSmall = Base.headlineSmall.serif(),
    titleLarge = Base.titleLarge.serif(),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelSmall = Base.labelSmall.copy(letterSpacing = 0.03.em),
)

private val Corners = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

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

package dev.theoretischer.style

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.theoretischer.style.resources.Res
import dev.theoretischer.style.resources.figtree
import org.jetbrains.compose.resources.Font

/** Das gemeinsame Farbsystem: ein blauer Akzent, sonst Grautöne, Rot nur zum Löschen. */
private val LightColors = lightColorScheme(
    primary = Color(0xFF2F5FC4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBE5FB),
    onPrimaryContainer = Color(0xFF1B2A4A),
    secondary = Color(0xFF2F5FC4),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDBE5FB),
    onSecondaryContainer = Color(0xFF1B2A4A),
    tertiary = Color(0xFF2F5FC4),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDBE5FB),
    onTertiaryContainer = Color(0xFF1B2A4A),
    background = Color(0xFFF4F4F7),
    onBackground = Color(0xFF1C1D21),
    surface = Color(0xFFFFFFFF),            // Karte
    onSurface = Color(0xFF1C1D21),
    surfaceVariant = Color(0xFFECECF0),
    onSurfaceVariant = Color(0xFF63666F),   // gedämpfter Text
    surfaceContainerLow = Color(0xFFFAFAFC), // Seitenleiste
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFECECF0),
    surfaceContainerHighest = Color(0xFFECECF0),
    outline = Color(0xFFC9CBD1),
    outlineVariant = Color(0xFFE4E5EA),     // Trennlinie
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFBE0DD),
    onErrorContainer = Color(0xFF6E1712),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF12203C),
    primaryContainer = Color(0xFF2C3D66),
    onPrimaryContainer = Color(0xFFE4ECFD),
    secondary = Color(0xFF8AB4FF),
    onSecondary = Color(0xFF12203C),
    secondaryContainer = Color(0xFF2C3D66),
    onSecondaryContainer = Color(0xFFE4ECFD),
    tertiary = Color(0xFF8AB4FF),
    onTertiary = Color(0xFF12203C),
    tertiaryContainer = Color(0xFF2C3D66),
    onTertiaryContainer = Color(0xFFE4ECFD),
    background = Color(0xFF1C1D21),
    onBackground = Color(0xFFECEDF0),
    surface = Color(0xFF2A2B30),            // Karte
    onSurface = Color(0xFFECEDF0),
    surfaceVariant = Color(0xFF34363D),
    onSurfaceVariant = Color(0xFF9C9FA8),   // gedämpfter Text
    surfaceContainerLow = Color(0xFF232429), // Seitenleiste
    surfaceContainer = Color(0xFF2A2B30),
    surfaceContainerHigh = Color(0xFF34363D),
    surfaceContainerHighest = Color(0xFF34363D),
    outline = Color(0xFF4A4C55),
    outlineVariant = Color(0xFF3A3C43),     // Trennlinie
    error = Color(0xFFFF8A80),              // hell genug, um auf Karten lesbar zu sein
    onError = Color(0xFF3B0A07),
    errorContainer = Color(0xFF5A2320),
    onErrorContainer = Color(0xFFFFDAD6),
)

/** Runde Ecken: Karten und Fenster groß, Zeilen und Felder etwas kleiner. */
object Corners {
    val dialog = RoundedCornerShape(28.dp)
    val card = RoundedCornerShape(22.dp)
    val row = RoundedCornerShape(18.dp)
    val field = RoundedCornerShape(20.dp)
    val tile = RoundedCornerShape(14.dp)
}

private val StyleShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(14.dp),
    medium = Corners.row,
    large = Corners.card,
    extraLarge = Corners.dialog,
)

@Composable
private fun figtree(): FontFamily {
    @Composable
    fun font(weight: FontWeight) =
        Font(Res.font.figtree, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

    val fonts = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { font(it) }
    return remember(fonts) { FontFamily(fonts) }
}

@Composable
private fun styleTypography(): Typography {
    val family = figtree()
    return remember(family) {
        val base = Typography()
        fun TextStyle.own(size: Int, line: Int, weight: FontWeight, spacing: Double = 0.0) =
            copy(fontFamily = family, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = spacing.sp)
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = family),
            displayMedium = base.displayMedium.copy(fontFamily = family),
            displaySmall = base.displaySmall.copy(fontFamily = family),
            headlineLarge = base.headlineLarge.own(32, 40, FontWeight.Bold),
            headlineMedium = base.headlineMedium.own(28, 36, FontWeight.Bold),
            headlineSmall = base.headlineSmall.own(24, 32, FontWeight.Bold),
            titleLarge = base.titleLarge.own(21, 28, FontWeight.SemiBold),
            titleMedium = base.titleMedium.own(17, 24, FontWeight.SemiBold),
            titleSmall = base.titleSmall.own(15, 20, FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.own(16, 24, FontWeight.Normal),
            bodyMedium = base.bodyMedium.own(15, 21, FontWeight.Normal),
            bodySmall = base.bodySmall.own(13, 18, FontWeight.Normal),
            labelLarge = base.labelLarge.own(15, 20, FontWeight.SemiBold),
            labelMedium = base.labelMedium.own(13, 18, FontWeight.SemiBold),
            labelSmall = base.labelSmall.own(12, 16, FontWeight.Medium),
        )
    }
}

private val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun StyleTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = styleTypography(),
            shapes = StyleShapes,
            content = content,
        )
    }
}

/** Eingabefelder und graue Knöpfe: ein Ton kräftiger als die Karten. */
@Composable
fun inputFillColor(): Color = if (LocalDarkTheme.current) Color(0xFF3E4048) else Color(0xFFE6E7EC)

@Composable
fun filledTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = inputFillColor(),
    unfocusedContainerColor = inputFillColor(),
    disabledContainerColor = inputFillColor(),
    errorContainerColor = inputFillColor(),
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    errorIndicatorColor = Color.Transparent,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

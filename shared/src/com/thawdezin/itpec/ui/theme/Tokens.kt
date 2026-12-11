/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Design tokens — frozen in docs/UI_CONTRACT.md §2. Feature code must use these, never a raw hex.
 */
package com.thawdezin.itpec.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private object Palette {
    // Light — warm paper, easy on long reading sessions
    val lightBg = Color(0xFFFBFAF7)
    val lightSurface = Color(0xFFFFFFFF)
    val lightSurfaceVariant = Color(0xFFF2EFE8)
    val lightOutline = Color(0xFFD9D4C9)
    val lightOnBg = Color(0xFF1A1A1A)
    val lightOnSurfaceVariant = Color(0xFF55504A)
    val lightPrimary = Color(0xFF0F5C54)
    val lightOnPrimary = Color(0xFFFFFFFF)
    val lightPrimaryContainer = Color(0xFFCFE8E2)
    val lightOnPrimaryContainer = Color(0xFF073B36)
    val lightAccent = Color(0xFF9A4E06)
    val lightSuccess = Color(0xFF14663B)
    val lightDanger = Color(0xFFA11B1B)
    val lightCodeBg = Color(0xFFF4F1EA)
    val lightCodeHighlight = Color(0xFFE6EFEC)

    // Dark — true dark, not inverted light
    val darkBg = Color(0xFF0F1211)
    val darkSurface = Color(0xFF171B1A)
    val darkSurfaceVariant = Color(0xFF212725)
    val darkOutline = Color(0xFF39423F)
    val darkOnBg = Color(0xFFEDEAE3)
    val darkOnSurfaceVariant = Color(0xFFB3BAB6)
    val darkPrimary = Color(0xFF6FD3C4)
    val darkOnPrimary = Color(0xFF05201C)
    val darkPrimaryContainer = Color(0xFF17322D)
    val darkOnPrimaryContainer = Color(0xFFA8E6DC)
    val darkAccent = Color(0xFFE0A45C)
    val darkSuccess = Color(0xFF6FCF97)
    val darkDanger = Color(0xFFF08A8A)
    val darkCodeBg = Color(0xFF121615)
    val darkCodeHighlight = Color(0xFF1D2A27)
}

/** Roles Material 3 does not model: high-yield marks, correct/wrong, pseudocode surfaces. */
@Immutable
data class AppPalette(
    val accent: Color,
    val success: Color,
    val danger: Color,
    val codeBackground: Color,
    val codeHighlight: Color,
)

val LightAppPalette = AppPalette(
    accent = Palette.lightAccent,
    success = Palette.lightSuccess,
    danger = Palette.lightDanger,
    codeBackground = Palette.lightCodeBg,
    codeHighlight = Palette.lightCodeHighlight,
)

val DarkAppPalette = AppPalette(
    accent = Palette.darkAccent,
    success = Palette.darkSuccess,
    danger = Palette.darkDanger,
    codeBackground = Palette.darkCodeBg,
    codeHighlight = Palette.darkCodeHighlight,
)

val LightScheme = lightColorScheme(
    primary = Palette.lightPrimary,
    onPrimary = Palette.lightOnPrimary,
    primaryContainer = Palette.lightPrimaryContainer,
    onPrimaryContainer = Palette.lightOnPrimaryContainer,
    background = Palette.lightBg,
    onBackground = Palette.lightOnBg,
    surface = Palette.lightSurface,
    onSurface = Palette.lightOnBg,
    surfaceVariant = Palette.lightSurfaceVariant,
    onSurfaceVariant = Palette.lightOnSurfaceVariant,
    outline = Palette.lightOutline,
    error = Palette.lightDanger,
    onError = Color(0xFFFFFFFF),
)

val DarkScheme = darkColorScheme(
    primary = Palette.darkPrimary,
    onPrimary = Palette.darkOnPrimary,
    primaryContainer = Palette.darkPrimaryContainer,
    onPrimaryContainer = Palette.darkOnPrimaryContainer,
    background = Palette.darkBg,
    onBackground = Palette.darkOnBg,
    surface = Palette.darkSurface,
    onSurface = Palette.darkOnBg,
    surfaceVariant = Palette.darkSurfaceVariant,
    onSurfaceVariant = Palette.darkOnSurfaceVariant,
    outline = Palette.darkOutline,
    error = Palette.darkDanger,
    onError = Color(0xFF2A0A0A),
)

val LocalAppPalette = staticCompositionLocalOf { LightAppPalette }

/** Spacing scale — no arbitrary values. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
}

object Radius {
    val button = 12.dp
    val card = 14.dp
    val sheet = 20.dp
}

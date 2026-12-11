/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 */
package com.thawdezin.itpec.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.thawdezin.itpec.resources.Res
import com.thawdezin.itpec.resources.padauk
import org.jetbrains.compose.resources.Font

/**
 * Single app font (PROJECT.md D-06). Padauk covers Burmese and Latin, so every style uses it —
 * including pseudocode, which is laid out with line numbers and indent levels rather than
 * column alignment.
 */
@Composable
fun appFontFamily(): FontFamily = FontFamily(
    Font(Res.font.padauk, FontWeight.Normal),
    Font(Res.font.padauk, FontWeight.Medium),
    Font(Res.font.padauk, FontWeight.SemiBold),
    Font(Res.font.padauk, FontWeight.Bold),
)

@Composable
fun appTypography(): Typography {
    val font = appFontFamily()
    fun style(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
        fontFamily = font,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
    )
    return Typography(
        displayLarge = style(34, 42, FontWeight.Bold),
        headlineLarge = style(28, 36, FontWeight.Bold),
        headlineMedium = style(22, 30, FontWeight.SemiBold),
        titleLarge = style(18, 26, FontWeight.SemiBold),
        bodyLarge = style(16, 26, FontWeight.Normal),
        bodyMedium = style(14, 22, FontWeight.Normal),
        labelLarge = style(13, 18, FontWeight.SemiBold),
        labelSmall = style(12, 18, FontWeight.Normal),
    )
}

@Composable
fun AppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val palette = if (darkTheme) DarkAppPalette else LightAppPalette
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = appTypography(),
            content = content,
        )
    }
}

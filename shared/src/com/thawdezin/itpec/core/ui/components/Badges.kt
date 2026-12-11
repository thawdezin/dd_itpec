/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * High-yield marks and mastery. docs/UI_CONTRACT.md §6 lists `StarBadge` and `StatBar`; stars are
 * drawn as paths rather than "★" text because the app ships a single font (D-06) that has no
 * glyph for U+2605, and a tofu box would be the first thing a learner sees.
 */
package com.thawdezin.itpec.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.thawdezin.itpec.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 1–5 filled stars. Always rendered next to [com.thawdezin.itpec.core.i18n.UiStrings.starCaption]:
 * stars say "this comes up a lot", never "this is worth N marks".
 */
@Composable
fun StarBadge(
    stars: Int,
    modifier: Modifier = Modifier,
) {
    val filled = stars.coerceIn(0, MAX_STARS)
    val on = MaterialTheme.colorScheme.primary
    val off = MaterialTheme.colorScheme.outline
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$filled/$MAX_STARS" },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(MAX_STARS) { index ->
            val isOn = index < filled
            Canvas(modifier = Modifier.size(11.dp)) {
                val path = starPath(size)
                if (isOn) {
                    drawPath(path, color = on)
                } else {
                    drawPath(path, color = off, style = Stroke(width = 1.dp.toPx()))
                }
            }
        }
    }
}

/** 0–100 mastery. `null` means "no practice data yet" and draws an empty track, never 0%. */
@Composable
fun MasteryBar(
    percent: Int?,
    modifier: Modifier = Modifier,
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val fill = LocalAppPalette.current.success
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(track),
    ) {
        if (percent != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                    .fillMaxHeight()
                    .background(fill),
            )
        }
    }
}

private const val MAX_STARS = 5

/** A five-point star inscribed in [size]. Pure geometry, so it renders on every platform. */
private fun starPath(size: Size): Path {
    val outer = min(size.width, size.height) / 2f
    val inner = outer * 0.42f
    val cx = size.width / 2f
    val cy = size.height / 2f
    return Path().apply {
        repeat(10) { i ->
            val radius = if (i % 2 == 0) outer else inner
            val angle = (-90f + i * 36f) * PI.toFloat() / 180f
            val x = cx + radius * cos(angle)
            val y = cy + radius * sin(angle)
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

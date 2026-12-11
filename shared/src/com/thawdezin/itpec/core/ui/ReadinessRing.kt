/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * ReadinessRing (docs/UI_CONTRACT.md §6): `(percent, band, label, modifier)`.
 *
 * A ring alone would be colour-only meaning, which §9 forbids, so the percentage is printed in the
 * centre and the band name sits underneath. The ring is decorative once that text exists, so it is
 * excluded from the accessibility tree and the text carries the whole message.
 */
package com.thawdezin.itpec.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.thawdezin.itpec.core.model.ReadinessBand
import com.thawdezin.itpec.ui.theme.Spacing

private val RingSize = 96.dp
private val RingStroke = 10.dp

@Composable
fun ReadinessRing(
    percent: Int,
    band: ReadinessBand,
    label: String,
    modifier: Modifier = Modifier,
) {
    val clamped = percent.coerceIn(0, 100)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = when (band) {
        ReadinessBand.NotReady -> MaterialTheme.colorScheme.error
        ReadinessBand.Borderline -> MaterialTheme.colorScheme.onSurfaceVariant
        ReadinessBand.LikelyPass -> MaterialTheme.colorScheme.primary
        ReadinessBand.Safe -> androidx.compose.material3.MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = "$label: $clamped%. ${band.name}"
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(RingSize)) {
                val stroke = RingStroke.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * (clamped / 100f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
    }
}

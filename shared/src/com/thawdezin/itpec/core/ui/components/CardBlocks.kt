/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * The two blocks a rule card is built from (UI_CONTRACT.md §6). Both are plain text surfaces with no
 * icons and no fixed height, because every string here is Burmese and may wrap to three lines.
 *
 * `trap` is tinted with the accent role and `example` with `surfaceVariant`: the trap must be
 * visually distinct from the rule, but colour alone never carries the meaning — each block is
 * preceded by its own label in the card reader.
 */
package com.thawdezin.itpec.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.thawdezin.itpec.ui.theme.LocalAppPalette
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

/** Accent-tinted callout for the mistake most learners make. Single block, no icon-only meaning. */
@Composable
fun TrapCallout(
    text: String,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAppPalette.current.accent
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.button))
            .background(accent.copy(alpha = 0.12f))
            .padding(Spacing.md),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Concrete example. Uses `surfaceVariant` rather than a code surface: most examples are one
 * Burmese sentence about a schema, not pseudocode, and the tracer owns the code surface.
 */
@Composable
fun ExampleBlock(
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.button))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(Spacing.md),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** A labelled group: small caps label, then the block. Keeps label/block pairing in one place. */
@Composable
fun LabelledBlock(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 2.dp),
        )
        content()
    }
}

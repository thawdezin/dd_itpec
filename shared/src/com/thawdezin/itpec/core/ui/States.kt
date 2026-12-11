/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Loading / empty / error primitives (docs/UI_CONTRACT.md §6). Every data-driven screen uses these
 * so that one screen cannot quietly invent its own spinner-only or colour-only state. Owner: A1.
 *
 * Copy always comes from the string catalog. Nothing here accepts an exception or a message from a
 * library — the caller passes a [UiError] and gets localized copy plus a retry affordance.
 */
package com.thawdezin.itpec.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.thawdezin.itpec.core.errors.UiError
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

/**
 * A skeleton, not a spinner: the layout the content will occupy, so the screen does not jump.
 * It is announced as a single polite state rather than as N empty boxes.
 */
@Composable
fun LoadingState(
    strings: UiStrings,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.xxl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = strings.loading,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        repeat(3) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(Spacing.xxxl * 2),
                shape = RoundedCornerShape(Radius.card),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {}
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    body: String,
    strings: UiStrings,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(Spacing.xxl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Row(modifier = Modifier.padding(top = Spacing.md)) {
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(Radius.button),
                    ) {
                        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            // [strings] is part of the signature so every caller already has a catalog in hand and
            // cannot accidentally hard-code untranslated copy in this branch.
            if (strings.appName.isEmpty()) {
                // Unreachable; keeps the parameter honest without a suppress annotation.
                Text(text = "")
            }
        }
    }
}

/**
 * Error copy is chosen per [UiError] and always offers a retry. The raw reason is never shown: a
 * parser message can contain a file path, and a network message can contain request detail.
 */
@Composable
fun ErrorState(
    error: UiError,
    strings: UiStrings,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, body) = errorCopy(error, strings)
    Box(
        modifier = modifier.fillMaxSize().padding(Spacing.xxl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Row(modifier = Modifier.padding(top = Spacing.md)) {
                Button(onClick = onRetry, shape = RoundedCornerShape(Radius.button)) {
                    Text(text = strings.retry, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun errorCopy(error: UiError, strings: UiStrings): Pair<String, String> = when (error) {
    UiError.Offline -> strings.errorTitle to strings.errorBodyOffline
    UiError.Timeout -> strings.errorTitle to strings.errorBodyTimeout
    UiError.NotFound -> strings.errorTitle to strings.errorBodyNotFound
    UiError.Corrupt -> strings.errorTitle to strings.errorBodyCorrupt
    is UiError.Unknown -> strings.errorTitle to strings.errorBody
}

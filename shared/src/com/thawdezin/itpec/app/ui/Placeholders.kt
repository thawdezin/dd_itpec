/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * W0 scaffolding: the pushed-route stand-in, the root exit confirmation, and a temporary probe that
 * makes the back behaviour testable before any feature screen exists.
 */
package com.thawdezin.itpec.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.thawdezin.itpec.core.i18n.UiStrings
import com.thawdezin.itpec.navigation.RootConfig
import com.thawdezin.itpec.ui.theme.Spacing

/**
 * Stand-in for a root route whose feature has not shipped. It exists so that the navigation
 * contract is enforced from day one: a pushed route always shows a visible back affordance in its
 * own top bar (docs/UI_CONTRACT.md §4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingScreen(
    configuration: RootConfig,
    strings: UiStrings,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = routeName(configuration),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = strings.back, style = MaterialTheme.typography.labelLarge)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.xxl),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = strings.inProgress,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Route names are developer-facing placeholders only; real screens supply their own titles. */
private fun routeName(configuration: RootConfig): String = configuration::class.simpleName ?: "Route"

@Composable
fun ExitConfirmationDialog(
    strings: UiStrings,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = strings.exitTitle, style = MaterialTheme.typography.headlineMedium) },
        text = { Text(text = strings.exitBody, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = strings.exitConfirm, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = strings.cancel, style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

/**
 * Temporary. Pushes two routes so that "visible back affordance" and "back pops exactly one level"
 * can be verified on both platforms before any feature screen exists. Deleted in W1.
 */
@Composable
fun NavigationProbe(onNavigate: (RootConfig) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        OutlinedButton(
            onClick = { onNavigate(RootConfig.About) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "W0 probe · push route", style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
            onClick = { onNavigate(RootConfig.FormulaSheet) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "W0 probe · push second route", style = MaterialTheme.typography.labelLarge)
        }
    }
}

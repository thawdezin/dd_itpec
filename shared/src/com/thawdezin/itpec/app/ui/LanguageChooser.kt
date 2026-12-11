/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * First-launch language chooser. docs/UI_CONTRACT.md §8.1: blocking, not dismissible, preference
 * written on tap, changeable later in Settings.
 *
 * It cannot read `UiStrings` — there is no language yet, that is the whole point. So the heading
 * is printed in both languages and the two choices are the §8.3 compliance labels, verbatim.
 */
package com.thawdezin.itpec.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.thawdezin.itpec.core.i18n.AppLanguage
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

@Composable
fun LanguageChooser(
    onChoose: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.xxl, vertical = Spacing.xxxl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "ITPEC Pass",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = "ITPEC အောင်မြင်ရေး",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(Spacing.xxxl))

        Text(
            text = "Choose your language",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "ဘာသာစကား ရွေးပါ",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(Spacing.xxxl))

        Button(
            onClick = { onChoose(AppLanguage.English) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radius.button),
        ) {
            Text(text = "English", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(Spacing.md))

        OutlinedButton(
            onClick = { onChoose(AppLanguage.Burmese) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radius.button),
        ) {
            Text(text = "မြန်မာ (Burmese)", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(Spacing.xxl))

        Text(
            text = "You can change this later in Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "နောက်မှ ဆက်တင်မှာ ပြောင်းလို့ရပါတယ်။",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

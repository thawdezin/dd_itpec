/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * docs/UI_CONTRACT.md §6 `DomainTile`, extended with the topic rows it contains.
 *
 * Why the tile holds the topics: the contract's Learn row is "domain list with stars and per-domain
 * progress", but its only forward route is `TopicDetail` — there is no domain route. So the card is
 * a summary that does not navigate, and each topic row inside it is the tap target. That keeps the
 * route table unchanged and still gets a learner from "what is worth studying" to a card in two taps.
 *
 * No fixed heights anywhere: a Burmese title may wrap, and §8.1 forbids clipping it.
 */
package com.thawdezin.itpec.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.thawdezin.itpec.ui.theme.Radius
import com.thawdezin.itpec.ui.theme.Spacing

/** One topic row inside a domain card. A plain view model — no content model leaks into the UI. */
data class DomainTileTopic(
    val id: String,
    val title: String,
    val stars: Int,
    val meta: String,
)

@Composable
fun DomainTile(
    title: String,
    blurb: String,
    stars: Int,
    starCaption: String,
    meta: String,
    progressPercent: Int?,
    progressLabel: String,
    topics: List<DomainTileTopic>,
    onOpenTopic: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(MaterialTheme.colorScheme.surface)
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StarBadge(
                stars = stars,
                modifier = Modifier.padding(start = Spacing.sm, top = Spacing.xs),
            )
        }
        Text(
            text = blurb,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = meta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // The caption is part of the tile, not a tooltip: stars must never be read as marks.
        Text(
            text = starCaption,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasteryBar(percent = progressPercent, modifier = Modifier.weight(1f))
            Text(
                text = progressLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (topics.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(top = Spacing.xs),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                topics.forEach { topic ->
                    TopicRow(topic = topic, onClick = { onOpenTopic(topic.id) })
                }
            }
        }
    }
}

@Composable
private fun TopicRow(
    topic: DomainTileTopic,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.button))
            .background(MaterialTheme.colorScheme.background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.md, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StarBadge(
                stars = topic.stars,
                modifier = Modifier.padding(start = Spacing.sm, top = Spacing.xs),
            )
        }
        Text(
            text = topic.meta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

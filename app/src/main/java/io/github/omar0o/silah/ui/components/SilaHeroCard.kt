package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers

/**
 * Figma v2.1 HeroCard ("أولوية اليوم" / Today's Suggestion).
 * Prioritizes 1-tap Call (ACTION_DIAL), WhatsApp, Quick Message, Not Now, and Remind Tomorrow.
 */
@Composable
fun SilaHeroCard(
    relative: Relative,
    eyebrowText: String,
    subtitleText: String,
    callLabel: String,
    whatsAppLabel: String,
    quickMessageLabel: String,
    notNowLabel: String,
    remindTomorrowLabel: String,
    noteText: String?,
    onCardClick: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onQuickMessage: () -> Unit,
    onNotNow: () -> Unit,
    onRemindTomorrow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = SilaTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = SilaTheme.spacing.xl,
                    end = SilaTheme.spacing.xl,
                    top = SilaTheme.spacing.xl,
                    bottom = SilaTheme.spacing.lg
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
        ) {
            // Tappable identity header opens RelativeDetailScreen
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SilaTheme.shapes.medium)
                    .clickable(onClick = onCardClick)
                    .padding(vertical = SilaTheme.spacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
            ) {
                // Eyebrow indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs + 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = eyebrowText,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(SilaTheme.spacing.xxs))

                SilaAvatar(
                    name = relative.name,
                    photoUri = relative.photoUri,
                    size = SilaAvatarSize.Large
                )

                Text(
                    text = relative.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Optional warm note callout
            if (!noteText.isNullOrBlank()) {
                Surface(
                    shape = SilaTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = noteText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(SilaTheme.spacing.md)
                    )
                }
            }

            // Primary 1-tap actions: Call & WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
            ) {
                SilaButton(
                    text = callLabel,
                    onClick = onCall,
                    style = SilaButtonStyle.Primary,
                    size = SilaButtonSize.Large,
                    leadingIcon = SilaIcons.Call,
                    modifier = Modifier.weight(1f)
                )
                SilaButton(
                    text = whatsAppLabel,
                    onClick = onWhatsApp,
                    style = SilaButtonStyle.Tonal,
                    size = SilaButtonSize.Large,
                    leadingIcon = SilaIcons.Chat,
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick Message shortcut
            SilaButton(
                text = quickMessageLabel,
                onClick = onQuickMessage,
                style = SilaButtonStyle.Outlined,
                size = SilaButtonSize.Small,
                leadingIcon = SilaIcons.Sparkles,
                modifier = Modifier.fillMaxWidth()
            )

            // Secondary gentle actions: Not Now | Remind Tomorrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SilaButton(
                    text = notNowLabel,
                    onClick = onNotNow,
                    style = SilaButtonStyle.Text,
                    size = SilaButtonSize.Small
                )
                Spacer(modifier = Modifier.width(SilaTheme.spacing.xs))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Spacer(modifier = Modifier.width(SilaTheme.spacing.xs))
                SilaButton(
                    text = remindTomorrowLabel,
                    onClick = onRemindTomorrow,
                    style = SilaButtonStyle.Text,
                    size = SilaButtonSize.Small,
                    leadingIcon = SilaIcons.Schedule
                )
            }
        }
    }
}

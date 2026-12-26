package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.ui.theme.SilaTheme

/**
 * Warm, encouraging empty-state component (Design System v2.1).
 */
@Composable
fun SilaEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = SilaIcons.Leaf,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    SilaCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = SilaTheme.spacing.lg, horizontal = SilaTheme.spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (!primaryActionLabel.isNullOrBlank() && onPrimaryAction != null) {
                Spacer(modifier = Modifier.height(SilaTheme.spacing.xs))
                SilaButton(
                    text = primaryActionLabel,
                    onClick = onPrimaryAction,
                    style = SilaButtonStyle.Primary,
                    size = SilaButtonSize.Large,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!secondaryActionLabel.isNullOrBlank() && onSecondaryAction != null) {
                SilaButton(
                    text = secondaryActionLabel,
                    onClick = onSecondaryAction,
                    style = SilaButtonStyle.Tonal,
                    size = SilaButtonSize.Small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

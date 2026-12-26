package io.github.omar0o.silah.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.ui.theme.SilaTheme

/**
 * Figma v2.1 PersonCard with RTL-safe snap-back SwipeToDismissBox:
 * - StartToEnd swipe → Call (ACTION_DIAL)
 * - EndToStart swipe → Mark Connected (with Undo Snackbar handled by caller)
 * `confirmValueChange` always returns `false` so the row snaps back and is never removed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SilaRelativeCard(
    relative: Relative,
    status: RelativeStatus,
    statusLabel: String,
    callLabel: String,
    swipeCallLabel: String,
    swipeDoneLabel: String,
    onClick: () -> Unit,
    onCall: () -> Unit,
    onMarkConnected: () -> Unit,
    modifier: Modifier = Modifier,
    subtitleOverride: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val extended = SilaTheme.extendedColors

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCall()
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onMarkConnected()
                }
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false // Always snap back; never remove item from list
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.4f }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .fillMaxWidth()
            .clip(SilaTheme.shapes.medium),
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                    SwipeToDismissBoxValue.EndToStart -> extended.statusGoodContainer
                    SwipeToDismissBoxValue.Settled -> MaterialTheme.colorScheme.surfaceContainerLow
                },
                label = "swipe_bg_color"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = SilaTheme.spacing.xl),
                contentAlignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    SwipeToDismissBoxValue.Settled -> Alignment.Center
                }
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = SilaIcons.Call,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = swipeCallLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = swipeDoneLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = extended.statusGood
                            )
                            Icon(
                                imageVector = SilaIcons.Check,
                                contentDescription = null,
                                tint = extended.statusGood,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        }
    ) {
        Surface(
            onClick = onClick,
            shape = SilaTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp)
                    .padding(SilaTheme.spacing.cardPadding),
                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SilaAvatar(
                    name = relative.name,
                    photoUri = relative.photoUri,
                    size = SilaAvatarSize.Medium
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs)
                ) {
                    Text(
                        text = if (!subtitleOverride.isNullOrBlank()) {
                            "${relative.name} · $subtitleOverride"
                        } else {
                            relative.name
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    SilaStatusBadge(
                        status = status,
                        label = statusLabel
                    )
                }

                SilaButton(
                    text = callLabel,
                    onClick = onCall,
                    style = SilaButtonStyle.Tonal,
                    size = SilaButtonSize.Small,
                    leadingIcon = SilaIcons.Call
                )
            }
        }
    }
}

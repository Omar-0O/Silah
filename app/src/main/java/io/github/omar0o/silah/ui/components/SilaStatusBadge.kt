package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers

/**
 * Figma v2.1 StatusBadge component.
 * Always pairs a 6dp semantic dot with clear localized text — never color alone.
 */
@Composable
fun SilaStatusBadge(
    status: RelativeStatus,
    label: String,
    modifier: Modifier = Modifier
) {
    val extended = SilaTheme.extendedColors
    val spacing = SilaTheme.spacing
    val (containerColor, contentColor) = when (status) {
        RelativeStatus.GOOD -> extended.statusGoodContainer to extended.statusGood
        RelativeStatus.DUE_SOON -> extended.statusDueSoonContainer to extended.statusDueSoon
        RelativeStatus.OVERDUE -> extended.statusOverdueContainer to extended.statusOverdue
        RelativeStatus.WARM -> extended.statusWarmContainer to extended.statusWarm
    }

    Row(
        modifier = modifier
            .clip(SilaTheme.shapes.extraSmall)
            .background(containerColor)
            .padding(horizontal = spacing.sm, vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(contentColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
                .copy(fontWeight = FontWeight.Bold)
                .withTabularNumbers(),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

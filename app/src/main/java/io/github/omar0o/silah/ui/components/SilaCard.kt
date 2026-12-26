package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.ui.theme.SilaTheme

/**
 * Standard Figma v2.1 elevated-flat card surface.
 */
@Composable
fun SilaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = SilaTheme.shapes.medium
    val border = BorderStroke(1.dp, borderColor)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(SilaTheme.spacing.cardPadding),
                content = content
            )
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(SilaTheme.spacing.cardPadding),
                content = content
            )
        }
    }
}

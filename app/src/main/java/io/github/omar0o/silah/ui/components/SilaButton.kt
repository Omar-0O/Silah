package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.ui.theme.SilaTheme

enum class SilaButtonStyle {
    Primary,
    Tonal,
    Outlined,
    Text
}

enum class SilaButtonSize(val height: Dp, val iconSize: Dp) {
    Large(height = 52.dp, iconSize = 20.dp),
    Small(height = 40.dp, iconSize = 18.dp)
}

/**
 * Figma v2.1 Button component with 4 visual styles × 2 heights (Large 52dp, Small 40dp).
 */
@Composable
fun SilaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SilaButtonStyle = SilaButtonStyle.Primary,
    size: SilaButtonSize = SilaButtonSize.Large,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val shape = if (size == SilaButtonSize.Large) SilaTheme.shapes.medium else SilaTheme.shapes.small
    val padding = if (size == SilaButtonSize.Large) {
        PaddingValues(horizontal = 20.dp, vertical = 0.dp)
    } else {
        PaddingValues(horizontal = 14.dp, vertical = 0.dp)
    }

    val content: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    val sizedModifier = modifier.height(size.height)

    when (style) {
        SilaButtonStyle.Primary -> Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = sizedModifier
        ) { content() }

        SilaButtonStyle.Tonal -> Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = sizedModifier
        ) { content() }

        SilaButtonStyle.Outlined -> OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = padding,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            ),
            modifier = sizedModifier
        ) { content() }

        SilaButtonStyle.Text -> TextButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = padding,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = sizedModifier
        ) { content() }
    }
}

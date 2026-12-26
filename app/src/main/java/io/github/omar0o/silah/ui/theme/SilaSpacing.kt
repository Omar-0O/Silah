package io.github.omar0o.silah.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Silah 4dp/8dp consistent spacing grid system (Design System v2.1).
 */
@Immutable
data class SilaSpacing(
    val none: Dp = 0.dp,
    val xxs: Dp = 2.dp,            // Hairline gaps, micro borders
    val xs: Dp = 4.dp,             // Text-to-icon gaps, tag insets
    val sm: Dp = 8.dp,             // Compact item spacing, icon padding
    val md: Dp = 12.dp,            // Standard internal spacing, grid gap
    val lg: Dp = 16.dp,            // Screen horizontal margins, card padding
    val xl: Dp = 20.dp,            // Section gaps, hero inner padding
    val xxl: Dp = 24.dp,           // Sheet headers, major dialog padding
    val xxxl: Dp = 32.dp,          // Empty state illustrations, bottom anchors
    val section: Dp = 40.dp,       // Major vertical flow separation
    val cardPadding: Dp = 16.dp,
    val screenHorizontal: Dp = 16.dp,
    val sectionGap: Dp = 20.dp
)

val LocalSilaSpacing = staticCompositionLocalOf { SilaSpacing() }

val androidx.compose.material3.MaterialTheme.spacing: SilaSpacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSilaSpacing.current

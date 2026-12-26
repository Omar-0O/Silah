package io.github.omar0o.silah.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers

// ── 3-Destination Tab Enum (Design System v2.1) ──────────────────────────────
enum class SilaTab(
    val labelAr: String,
    val labelEn: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector
) {
    HOME(
        labelAr = "صلتك",
        labelEn = "Home",
        iconOutlined = Icons.Outlined.Home,
        iconFilled = Icons.Filled.Home
    ),
    FAMILY(
        labelAr = "العائلة",
        labelEn = "Family",
        iconOutlined = Icons.Outlined.People,
        iconFilled = Icons.Filled.People
    ),
    MEMORIES(
        labelAr = "الذكريات",
        labelEn = "Memories",
        iconOutlined = Icons.Outlined.BookmarkBorder,
        iconFilled = Icons.Filled.Bookmark
    );

    fun label(lang: String) = if (lang == "en") labelEn else labelAr
}

/**
 * Scroll-aware state for the floating pill navigation bar.
 */
@Stable
class SilaNavBarScrollState {
    /** 1f = labels fully visible (expanded), 0f = labels hidden (collapsed, icons only) */
    var labelVisibility by mutableFloatStateOf(1f)
        private set

    private var accumulatedDelta = 0f

    fun expand() {
        labelVisibility = 1f
        accumulatedDelta = 0f
    }

    fun collapse() {
        labelVisibility = 0f
        accumulatedDelta = 0f
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val deltaY = available.y
            if (deltaY == 0f) return Offset.Zero

            accumulatedDelta += deltaY

            if (accumulatedDelta < -SCROLL_THRESHOLD && labelVisibility != 0f) {
                labelVisibility = 0f
                accumulatedDelta = 0f
            } else if (accumulatedDelta > SCROLL_THRESHOLD && labelVisibility != 1f) {
                labelVisibility = 1f
                accumulatedDelta = 0f
            }

            if (deltaY < 0f && accumulatedDelta > 0f) accumulatedDelta = deltaY
            if (deltaY > 0f && accumulatedDelta < 0f) accumulatedDelta = deltaY

            return Offset.Zero
        }
    }

    companion object {
        private const val SCROLL_THRESHOLD = 50f
    }
}

@Composable
fun rememberSilaNavBarScrollState(): SilaNavBarScrollState = remember { SilaNavBarScrollState() }

/**
 * Design System v2.1 Floating Navigation Bar (3 destinations).
 * Uses selective Haze glassmorphism on API 31+ with clean translucent fallback on API < 31.
 */
@Composable
fun SilaFloatingNavigationBar(
    selectedTab: SilaTab,
    onTabSelected: (SilaTab) -> Unit,
    modifier: Modifier = Modifier,
    lang: String = "ar",
    dueCount: Int = 0,
    scrollState: SilaNavBarScrollState? = null,
    hazeState: HazeState? = null
) {
    val view = LocalView.current
    val extended = SilaTheme.extendedColors
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hazeState != null

    val labelFraction by animateFloatAsState(
        targetValue = scrollState?.labelVisibility ?: 1f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "nav_label_fraction"
    )
    val showLabels = labelFraction > 0.5f

    val expandedHorizontalPadding = 16.dp
    val collapsedHorizontalPadding = 56.dp
    val horizontalPadding =
        expandedHorizontalPadding + (collapsedHorizontalPadding - expandedHorizontalPadding) * (1f - labelFraction)

    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val containerBg = if (supportsBlur) {
        extended.glassSurface
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = navBarBottomInset + 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = horizontalPadding)
                .fillMaxWidth()
                .height(60.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.16f)
                )
                .then(
                    if (supportsBlur) {
                        Modifier.hazeEffect(state = hazeState) {
                            blurRadius = 24.dp
                        }
                    } else {
                        Modifier
                    }
                ),
            shape = CircleShape,
            color = containerBg,
            border = BorderStroke(1.dp, extended.glassBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SilaTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val badge = if (tab == SilaTab.FAMILY && dueCount > 0) dueCount else null

                    SilaNavBarItem(
                        tab = tab,
                        isSelected = isSelected,
                        showLabel = showLabels,
                        badge = badge,
                        lang = lang,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onTabSelected(tab)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SilaNavBarItem(
    tab: SilaTab,
    isSelected: Boolean,
    showLabel: Boolean,
    badge: Int?,
    lang: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    val itemContentColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        animationSpec = tween(200),
        label = "nav_item_content_color"
    )

    val itemBgColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(200),
        label = "nav_item_bg_color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.04f else 1.0f,
        animationSpec = tween(180),
        label = "nav_item_scale"
    )

    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .background(itemBgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgedBox(
            badge = {
                if (badge != null && badge > 0) {
                    Badge(
                        containerColor = SilaTheme.extendedColors.statusOverdue,
                        contentColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.offset(x = (-2).dp, y = 1.dp)
                    ) {
                        Text(
                            text = if (badge > 99) "99+" else badge.toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall.withTabularNumbers()
                        )
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (isSelected) tab.iconFilled else tab.iconOutlined,
                contentDescription = tab.label(lang),
                tint = itemContentColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
        }

        AnimatedVisibility(visible = showLabel) {
            Text(
                text = tab.label(lang),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = itemContentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Helper to blend content with a gradient brush.
 */
fun Modifier.gradientMask(brush: Brush): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            onDrawWithContent {
                drawContent()
                drawRect(brush = brush, blendMode = BlendMode.SrcIn)
            }
        }

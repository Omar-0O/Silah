package io.github.omar0o.silah.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// Silah (صِلَة) — Design System v2.1 Color Tokens (Figma 0:1 Foundations)
// Warm, calm, Arabic-first palette with guilt-free semantic status colors.
// ─────────────────────────────────────────────────────────────────────────────

// ── Light Scheme Core Tokens ─────────────────────────────────────────────────
val SilahPrimaryLight                 = Color(0xFF1B5E4B)
val SilahOnPrimaryLight               = Color(0xFFFFFFFF)
val SilahPrimaryContainerLight        = Color(0xFFD7EFE6)
val SilahOnPrimaryContainerLight      = Color(0xFF0A2E23)

val SilahSecondaryLight               = Color(0xFF7F5435)
val SilahOnSecondaryLight             = Color(0xFFFFFFFF)
val SilahSecondaryContainerLight      = Color(0xFFF5E6DA)
val SilahOnSecondaryContainerLight    = Color(0xFF331D0E)

val SilahTertiaryLight                = Color(0xFF9C7222)
val SilahOnTertiaryLight              = Color(0xFFFFFFFF)
val SilahTertiaryContainerLight       = Color(0xFFFEF3C7)
val SilahOnTertiaryContainerLight     = Color(0xFF3A2700)

val SilahSurfaceLight                 = Color(0xFFFAF8F5) // Warm Sand
val SilahSurfaceContainerLowestLight  = Color(0xFFFFFFFF)
val SilahSurfaceContainerLowLight     = Color(0xFFF5F1EB)
val SilahSurfaceContainerLight        = Color(0xFFEFEAE2)
val SilahSurfaceContainerHighLight    = Color(0xFFE8E2D8)
val SilahSurfaceContainerHighestLight = Color(0xFFE0D9CE)

val SilahOnSurfaceLight               = Color(0xFF17211D)
val SilahOnSurfaceVariantLight        = Color(0xFF4A5B54)
val SilahOutlineLight                 = Color(0xFFC8D2CC)
val SilahOutlineVariantLight          = Color(0xFFE2E6E1)

val SilahErrorLight                   = Color(0xFFB3261E)
val SilahOnErrorLight                 = Color(0xFFFFFFFF)
val SilahErrorContainerLight          = Color(0xFFFCE4E1)
val SilahOnErrorContainerLight        = Color(0xFF410E0B)

// ── Dark Scheme Core Tokens ──────────────────────────────────────────────────
val SilahPrimaryDark                  = Color(0xFF6EE7B7)
val SilahOnPrimaryDark                = Color(0xFF063325)
val SilahPrimaryContainerDark         = Color(0xFF144234)
val SilahOnPrimaryContainerDark       = Color(0xFFD7EFE6)

val SilahSecondaryDark                = Color(0xFFE2B490)
val SilahOnSecondaryDark              = Color(0xFF3D2210)
val SilahSecondaryContainerDark       = Color(0xFF563722)
val SilahOnSecondaryContainerDark     = Color(0xFFF5E6DA)

val SilahTertiaryDark                 = Color(0xFFF5D278)
val SilahOnTertiaryDark               = Color(0xFF332300)
val SilahTertiaryContainerDark        = Color(0xFF4D3809)
val SilahOnTertiaryContainerDark      = Color(0xFFFEF3C7)

val SilahSurfaceDark                  = Color(0xFF101513)
val SilahSurfaceContainerLowestDark   = Color(0xFF0B0F0D)
val SilahSurfaceContainerLowDark      = Color(0xFF161D1A)
val SilahSurfaceContainerDark         = Color(0xFF1B2420)
val SilahSurfaceContainerHighDark     = Color(0xFF232E29)
val SilahSurfaceContainerHighestDark  = Color(0xFF2B3832)

val SilahOnSurfaceDark                = Color(0xFFECEFE9)
val SilahOnSurfaceVariantDark         = Color(0xFFA7B8B0)
val SilahOutlineDark                  = Color(0xFF384A42)
val SilahOutlineVariantDark           = Color(0xFF23302A)

val SilahErrorDark                    = Color(0xFFF2B8B5)
val SilahOnErrorDark                  = Color(0xFF601410)
val SilahErrorContainerDark           = Color(0xFF8C1D18)
val SilahOnErrorContainerDark         = Color(0xFFF9DEDC)

// ── Semantic Status & Glass Tokens (Figma 0:1 & 4:2 StatusBadge) ─────────────
@Immutable
data class SilaExtendedColors(
    val statusGood: Color,
    val statusGoodContainer: Color,
    val statusDueSoon: Color,
    val statusDueSoonContainer: Color,
    val statusOverdue: Color,
    val statusOverdueContainer: Color,
    val statusWarm: Color,
    val statusWarmContainer: Color,
    val glassSurface: Color,
    val glassBorder: Color
)

val SilaLightExtendedColors = SilaExtendedColors(
    statusGood = Color(0xFF1B5E4B),
    statusGoodContainer = Color(0xFFE3F2EC),
    statusDueSoon = Color(0xFF92590B),
    statusDueSoonContainer = Color(0xFFFEF3C7),
    statusOverdue = Color(0xFF9E3A24),
    statusOverdueContainer = Color(0xFFFDECE6),
    statusWarm = Color(0xFF7F5435),
    statusWarmContainer = Color(0xFFF5E6DA),
    glassSurface = Color(0xCCFAF8F5),
    glassBorder = Color(0x331B5E4B)
)

val SilaDarkExtendedColors = SilaExtendedColors(
    statusGood = Color(0xFF6EE7B7),
    statusGoodContainer = Color(0xFF143B2D),
    statusDueSoon = Color(0xFFFCD34D),
    statusDueSoonContainer = Color(0xFF3D2E0A),
    statusOverdue = Color(0xFFFCA58B),
    statusOverdueContainer = Color(0xFF422119),
    statusWarm = Color(0xFFE2B490),
    statusWarmContainer = Color(0xFF3B281B),
    glassSurface = Color(0xCC161D1A),
    glassBorder = Color(0x33FFFFFF)
)

// ── Legacy Compatibility Aliases (remove after Phase 3 screen rebuild) ───────
val PrimaryGreen         = SilahPrimaryLight
val PrimaryGreenLight    = SilahPrimaryDark
val PrimaryGreenMuted    = Color(0xFF236E59)

val SecondaryGreyGreen   = SilahOnSurfaceVariantLight
val SageLight            = Color(0xFF8DB39E)

val SoftGold             = Color(0xFFD4A843)
val SoftGoldDark         = SilahTertiaryLight
val GoldGlow             = SilahTertiaryDark

val BackgroundSand       = SilahSurfaceLight
val SurfaceLight         = SilahSurfaceContainerLowestLight
val SurfaceLightElevated = SilahSurfaceContainerLowLight
val CardLightGreen       = SilahPrimaryContainerLight

val DeepCharcoal         = SilahSurfaceDark
val SurfaceDark          = SilahSurfaceContainerLowDark
val SurfaceDarkVariant   = SilahSurfaceContainerDark
val SurfaceDarkElevated  = SilahSurfaceContainerHighDark

val TextDark             = SilahOnSurfaceLight
val TextMedium           = Color(0xFF264632)
val TextLight            = SilahOnSurfaceVariantLight
val TextLightDark        = SilahOnSurfaceVariantDark

val AlertRed             = SilahErrorLight
val SuccessGreen         = SilahPrimaryLight
val WarnAmber            = Color(0xFFF59E0B)
val InfoBlue             = Color(0xFF1565C0)

val CallIncomingColor    = SilahPrimaryLight
val CallOutgoingColor    = Color(0xFF1565C0)
val CallMissedColor      = Color(0xFF9E3A24)

val Emerald80            = SilahPrimaryDark
val EmeraldGrey80        = SageLight
val Gold80               = SilahTertiaryDark
val Emerald40            = SilahPrimaryLight
val EmeraldGrey40        = SilahOnSurfaceVariantLight
val Gold40               = SilahTertiaryLight

val SilaHeaderBrush = Brush.linearGradient(
    colors = listOf(SilahPrimaryLight, Color(0xFF124234))
)

val SilaCardBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF216F59), Color(0xFF124234))
)

val GlassBorderBrush = Brush.horizontalGradient(
    listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.08f))
)

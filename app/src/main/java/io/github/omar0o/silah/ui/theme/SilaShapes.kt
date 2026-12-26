package io.github.omar0o.silah.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Silah Design System v2.1 shape tokens exposed via [SilaTheme.shapes] and Material 3 [Shapes].
 */
@Immutable
data class SilaShapeTokens(
    val extraSmall: CornerBasedShape = RoundedCornerShape(8.dp),
    val small: CornerBasedShape = RoundedCornerShape(12.dp),
    val medium: CornerBasedShape = RoundedCornerShape(16.dp),
    val large: CornerBasedShape = RoundedCornerShape(24.dp),
    val extraLarge: CornerBasedShape = RoundedCornerShape(28.dp),
    val pill: CornerBasedShape = RoundedCornerShape(50),
    val bottomSheet: CornerBasedShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
) {
    fun toMaterialShapes(): Shapes = Shapes(
        extraSmall = extraSmall,
        small = small,
        medium = medium,
        large = large,
        extraLarge = extraLarge
    )
}

val LocalSilaShapes = staticCompositionLocalOf { SilaShapeTokens() }

/**
 * Direct shape constants kept for backward compatibility and convenience.
 */
object SilaShapes {
    val small = RoundedCornerShape(12.dp)
    val medium = RoundedCornerShape(16.dp)
    val large = RoundedCornerShape(24.dp)
    val extraLarge = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(50)

    val Chip = RoundedCornerShape(8.dp)
    val Tag = RoundedCornerShape(10.dp)
    val Button = RoundedCornerShape(14.dp)
    val ActionCard = RoundedCornerShape(16.dp)
    val Card = RoundedCornerShape(20.dp)
    val CardLarge = RoundedCornerShape(24.dp)
    val Dialog = RoundedCornerShape(24.dp)
    val BottomSheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    @get:JvmName("getLegacyPill")
    val Pill = RoundedCornerShape(50.dp)
    val Avatar = CircleShape
}

package io.github.omar0o.silah.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.omar0o.silah.R

// ─────────────────────────────────────────────────────────────────────────────
// Silah (صِلَة) — 100% Local Bundled Arabic Font Families
// Zero network / Google Play Services dependency; crisp in Roborazzi JVM tests.
// ─────────────────────────────────────────────────────────────────────────────

enum class SilaFontOption(
    val id: String,
    val displayNameAr: String,
    val displayNameEn: String
) {
    ALMARAI(
        id = "almarai",
        displayNameAr = "المراعي (Almarai)",
        displayNameEn = "Almarai"
    ),
    CAIRO(
        id = "cairo",
        displayNameAr = "القاهرة (Cairo)",
        displayNameEn = "Cairo"
    ),
    IBM_PLEX_ARABIC(
        id = "ibm_plex_arabic",
        displayNameAr = "آي بي إم بليكس (IBM Plex)",
        displayNameEn = "IBM Plex Sans Arabic"
    ),
    TAJAWAL(
        id = "tajawal",
        displayNameAr = "تجوال (Tajawal)",
        displayNameEn = "Tajawal"
    );

    fun label(lang: String): String = if (lang == "en") displayNameEn else displayNameAr

    companion object {
        fun fromId(id: String?): SilaFontOption {
            val normalized = id?.trim()?.lowercase() ?: return ALMARAI
            return when (normalized) {
                "almarai" -> ALMARAI
                "cairo" -> CAIRO
                "ibm_plex_arabic", "ibm plex", "ibm plex sans arabic", "ibm_plex" -> IBM_PLEX_ARABIC
                "tajawal" -> TAJAWAL
                else -> entries.firstOrNull { it.id == normalized } ?: ALMARAI
            }
        }
    }
}

val AlmaraiFontFamily = FontFamily(
    Font(R.font.almarai_light, weight = FontWeight.Light),
    Font(R.font.almarai_regular, weight = FontWeight.Normal),
    Font(R.font.almarai_bold, weight = FontWeight.Bold),
    Font(R.font.almarai_extrabold, weight = FontWeight.ExtraBold)
)

val CairoFontFamily = FontFamily(
    Font(R.font.cairo_regular, weight = FontWeight.Normal),
    Font(R.font.cairo_medium, weight = FontWeight.Medium),
    Font(R.font.cairo_bold, weight = FontWeight.Bold)
)

val IbmPlexArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, weight = FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, weight = FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_bold, weight = FontWeight.Bold)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal_regular, weight = FontWeight.Normal),
    Font(R.font.tajawal_medium, weight = FontWeight.Medium),
    Font(R.font.tajawal_bold, weight = FontWeight.Bold)
)

fun SilaFontOption.toFontFamily(): FontFamily = when (this) {
    SilaFontOption.ALMARAI -> AlmaraiFontFamily
    SilaFontOption.CAIRO -> CairoFontFamily
    SilaFontOption.IBM_PLEX_ARABIC -> IbmPlexArabicFontFamily
    SilaFontOption.TAJAWAL -> TajawalFontFamily
}

fun getFontFamily(fontName: String = SilaFontOption.ALMARAI.id): FontFamily =
    SilaFontOption.fromId(fontName).toFontFamily()

/**
 * Enables tabular (monospaced) numerals so counters, dates, and badges stay aligned.
 */
fun TextStyle.withTabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")

// ─────────────────────────────────────────────────────────────────────────────
// Typography Scale — Aligned with Figma Design System v2.1 (Foundations 0:1)
// ─────────────────────────────────────────────────────────────────────────────
fun getTypography(fontFamily: FontFamily): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 48.sp,
            lineHeight = 60.sp,
            letterSpacing = (-0.015).em
        ),
        displayMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            lineHeight = 46.sp,
            letterSpacing = (-0.01).em
        ),
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 38.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.01).em
        ),
        // Figma v2.1: Headline Medium · 24/34 Bold
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 34.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 28.sp
        ),
        // Figma v2.1: Title Large · 20/30 Bold
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 30.sp
        ),
        // Figma v2.1: Title Medium · 16/24 Bold
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        titleSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        // Figma v2.1: Body Large · 15/24 Regular
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 22.sp
        ),
        bodySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 18.sp
        ),
        // Figma v2.1: Label Large · 14/20 Bold (tnum)
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontFeatureSettings = "tnum"
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.005.em
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.005.em
        )
    )
}

val Typography = getTypography(AlmaraiFontFamily)

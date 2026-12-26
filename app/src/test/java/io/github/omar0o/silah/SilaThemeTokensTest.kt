package io.github.omar0o.silah

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.omar0o.silah.ui.theme.AlmaraiFontFamily
import io.github.omar0o.silah.ui.theme.SilaDarkExtendedColors
import io.github.omar0o.silah.ui.theme.SilaFontOption
import io.github.omar0o.silah.ui.theme.SilaLightExtendedColors
import io.github.omar0o.silah.ui.theme.SilahPrimaryContainerLight
import io.github.omar0o.silah.ui.theme.SilahPrimaryDark
import io.github.omar0o.silah.ui.theme.SilahPrimaryLight
import io.github.omar0o.silah.ui.theme.SilahSecondaryContainerLight
import io.github.omar0o.silah.ui.theme.SilahSecondaryLight
import io.github.omar0o.silah.ui.theme.SilahSurfaceDark
import io.github.omar0o.silah.ui.theme.SilahSurfaceLight
import io.github.omar0o.silah.ui.theme.getTypography
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import org.junit.Assert.assertEquals
import org.junit.Test

class SilaThemeTokensTest {

    @Test
    fun `font option resolves ids, legacy display names, and defaults to Almarai`() {
        assertEquals(SilaFontOption.ALMARAI, SilaFontOption.fromId("almarai"))
        assertEquals(SilaFontOption.ALMARAI, SilaFontOption.fromId("Almarai"))
        assertEquals(SilaFontOption.CAIRO, SilaFontOption.fromId("cairo"))
        assertEquals(SilaFontOption.CAIRO, SilaFontOption.fromId("Cairo"))
        assertEquals(SilaFontOption.IBM_PLEX_ARABIC, SilaFontOption.fromId("ibm_plex_arabic"))
        assertEquals(SilaFontOption.IBM_PLEX_ARABIC, SilaFontOption.fromId("IBM Plex Sans Arabic"))
        assertEquals(SilaFontOption.TAJAWAL, SilaFontOption.fromId("tajawal"))
        assertEquals(SilaFontOption.ALMARAI, SilaFontOption.fromId(null))
        assertEquals(SilaFontOption.ALMARAI, SilaFontOption.fromId("unknown_font"))
    }

    @Test
    fun `withTabularNumbers sets tnum font feature setting`() {
        val style = TextStyle(fontSize = 14.sp).withTabularNumbers()
        assertEquals("tnum", style.fontFeatureSettings)
    }

    @Test
    fun `typography scale matches Figma v2_1 foundations`() {
        val typography = getTypography(AlmaraiFontFamily)

        assertEquals(24.sp, typography.headlineMedium.fontSize)
        assertEquals(34.sp, typography.headlineMedium.lineHeight)
        assertEquals(FontWeight.Bold, typography.headlineMedium.fontWeight)

        assertEquals(20.sp, typography.titleLarge.fontSize)
        assertEquals(30.sp, typography.titleLarge.lineHeight)
        assertEquals(FontWeight.Bold, typography.titleLarge.fontWeight)

        assertEquals(16.sp, typography.titleMedium.fontSize)
        assertEquals(24.sp, typography.titleMedium.lineHeight)
        assertEquals(FontWeight.Bold, typography.titleMedium.fontWeight)

        assertEquals(15.sp, typography.bodyLarge.fontSize)
        assertEquals(24.sp, typography.bodyLarge.lineHeight)
        assertEquals(FontWeight.Normal, typography.bodyLarge.fontWeight)

        assertEquals(14.sp, typography.labelLarge.fontSize)
        assertEquals(20.sp, typography.labelLarge.lineHeight)
        assertEquals(FontWeight.Bold, typography.labelLarge.fontWeight)
        assertEquals("tnum", typography.labelLarge.fontFeatureSettings)
    }

    @Test
    fun `color tokens match exact Figma v2_1 hex values`() {
        assertEquals(Color(0xFF1B5E4B), SilahPrimaryLight)
        assertEquals(Color(0xFFD7EFE6), SilahPrimaryContainerLight)
        assertEquals(Color(0xFF7F5435), SilahSecondaryLight)
        assertEquals(Color(0xFFF5E6DA), SilahSecondaryContainerLight)
        assertEquals(Color(0xFFFAF8F5), SilahSurfaceLight)
        assertEquals(Color(0xFF6EE7B7), SilahPrimaryDark)
        assertEquals(Color(0xFF101513), SilahSurfaceDark)

        assertEquals(Color(0xFFE3F2EC), SilaLightExtendedColors.statusGoodContainer)
        assertEquals(Color(0xFFFEF3C7), SilaLightExtendedColors.statusDueSoonContainer)
        assertEquals(Color(0xFFFDECE6), SilaLightExtendedColors.statusOverdueContainer)
        assertEquals(Color(0xFFF5E6DA), SilaLightExtendedColors.statusWarmContainer)

        assertEquals(Color(0xFF6EE7B7), SilaDarkExtendedColors.statusGood)
    }
}

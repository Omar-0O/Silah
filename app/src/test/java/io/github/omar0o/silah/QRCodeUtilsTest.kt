package io.github.omar0o.silah

import io.github.omar0o.silah.core.util.QRCodeUtils
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class QRCodeUtilsTest {

    @Test
    fun testGenerateQRCodeBitmap_ValidContent() {
        val qrBitmap = QRCodeUtils.generateQRCode("https://ipn.eg/S/aather/instapay", 256)
        assertNotNull("Bitmap should be generated for valid string", qrBitmap)
    }

    @Test
    fun testGenerateQRCodeBitmap_BlankContent() {
        val qrBitmap = QRCodeUtils.generateQRCode("   ")
        assertNull("Bitmap should be null for blank content", qrBitmap)
    }
}

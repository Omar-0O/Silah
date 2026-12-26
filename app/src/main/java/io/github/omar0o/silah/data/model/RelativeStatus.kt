package io.github.omar0o.silah.data.model

/**
 * Pure domain status matching Figma Design System v2.1's 4 StatusBadge variants:
 * Good, Warm, DueSoon, and Overdue. Colors are mapped strictly in the UI layer
 * via `SilaTheme.extendedColors`.
 */
enum class RelativeStatus(
    private val labelAr: String,
    private val labelEn: String
) {
    GOOD("تواصل مبارك ومستمر", "Recently Connected"),
    WARM("ابدأ التواصل اليوم بودّ", "Start Connecting Warmly"),
    DUE_SOON("اقترب موعد الاطمئنان", "Check In Soon"),
    OVERDUE("فرصة جميلة للتواصل اليوم", "Time to Reconnect");

    fun getLabel(lang: String = "ar"): String = if (lang == "en") labelEn else labelAr
}

package io.github.omar0o.silah.data

object CallLogManager {

    /**
     * Cleans and normalizes phone numbers for accurate comparison.
     */
    fun normalizePhoneNumber(phone: String): String {
        val digitsOnly = phone.replace("[^0-9+]".toRegex(), "")
        return if (digitsOnly.length > 8) {
            digitsOnly.takeLast(9) // Match last 9 digits to handle country code variations
        } else {
            digitsOnly
        }
    }
}

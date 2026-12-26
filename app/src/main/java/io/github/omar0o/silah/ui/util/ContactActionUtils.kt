package io.github.omar0o.silah.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import io.github.omar0o.silah.R
import io.github.omar0o.silah.core.util.DateUtils
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelativeStatus
import java.net.URLEncoder

/**
 * Play-Store-safe contact actions (strictly ACTION_DIAL, never ACTION_CALL).
 */
object ContactActionUtils {

    fun openDialer(context: Context, phone: String, errorMessage: String) {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$trimmed")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(
        context: Context,
        phone: String,
        message: String = "",
        errorMessage: String
    ) {
        val cleanPhone = phone.replace("+", "").replace(" ", "").replace("-", "").trim()
        val encodedMsg = if (message.isNotBlank()) {
            URLEncoder.encode(message, "UTF-8")
        } else {
            ""
        }

        if (cleanPhone.isNotEmpty()) {
            val url = buildString {
                append("https://api.whatsapp.com/send?phone=")
                append(cleanPhone)
                if (encodedMsg.isNotEmpty()) {
                    append("&text=")
                    append(encodedMsg)
                }
            }
            try {
                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(waIntent)
                return
            } catch (_: Exception) {
                // Fallback to SMS below
            }

            try {
                val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${phone.trim()}")).apply {
                    if (message.isNotBlank()) putExtra("sms_body", message)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(smsIntent)
                return
            } catch (_: Exception) {
                // Fallback to chooser share if message exists
            }
        }

        if (message.isNotBlank()) {
            shareText(context, message)
        } else {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun shareText(context: Context, text: String, chooserTitle: String? = null) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(chooser) }
    }

    fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String? = null) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        if (!toastMessage.isNullOrBlank()) {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Pure days calculation relative to interval (no Context needed).
     */
    fun daysSinceLastContact(relative: Relative, nowMillis: Long = System.currentTimeMillis()): Int? {
        if (relative.lastContactDate <= 0L) return null
        return ((nowMillis - relative.lastContactDate).coerceAtLeast(0L) / 86_400_000L).toInt()
    }

    fun daysUntilDue(relative: Relative, nowMillis: Long = System.currentTimeMillis()): Int {
        if (relative.lastContactDate <= 0L) return 0
        val dueMs = relative.lastContactDate + (relative.contactIntervalDays.coerceAtLeast(1) * 86_400_000L)
        return ((dueMs - nowMillis) / 86_400_000L).toInt()
    }

    fun formatStatusBadgeText(
        relative: Relative,
        status: RelativeStatus,
        dueTodayText: String,
        overdueFormat: String,
        inDaysFormat: String,
        startWarmText: String,
        goodText: String,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        return when (status) {
            RelativeStatus.WARM -> startWarmText
            RelativeStatus.OVERDUE -> {
                val overdue = -daysUntilDue(relative, nowMillis)
                if (overdue <= 0) dueTodayText else String.format(overdueFormat, overdue)
            }
            RelativeStatus.DUE_SOON -> {
                val remaining = daysUntilDue(relative, nowMillis)
                when {
                    remaining <= 0 -> dueTodayText
                    else -> String.format(inDaysFormat, remaining)
                }
            }
            RelativeStatus.GOOD -> {
                val remaining = daysUntilDue(relative, nowMillis)
                if (remaining > 0) String.format(inDaysFormat, remaining) else goodText
            }
        }
    }

    fun formatLastContactLine(
        relative: Relative,
        neverFormat: String,
        lastContactFormat: String,
        lang: String = "ar"
    ): String {
        return if (relative.lastContactDate <= 0L) {
            String.format(neverFormat, relative.contactIntervalDays)
        } else {
            String.format(
                lastContactFormat,
                DateUtils.formatRelativeTimeExact(relative.lastContactDate, lang),
                relative.contactIntervalDays
            )
        }
    }

    fun buildVCardPayload(relative: Relative): String {
        val safeName = relative.name.trim()
        val safePhone = relative.phone.trim()
        return buildString {
            appendLine("BEGIN:VCARD")
            appendLine("VERSION:3.0")
            appendLine("FN:$safeName")
            if (safePhone.isNotEmpty()) appendLine("TEL;TYPE=CELL:$safePhone")
            if (relative.notes.isNotBlank()) appendLine("NOTE:${relative.notes.trim()}")
            appendLine("END:VCARD")
        }
    }

    fun getRelativeResIdForError(phone: String): Int {
        return if (phone.isBlank()) R.string.no_phone_number_toast else R.string.dial_error_toast
    }
}

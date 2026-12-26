package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.ui.theme.SilaTheme

@Composable
fun CallLogBadge(
    logType: CommunicationType,
    lang: String = "ar",
    modifier: Modifier = Modifier
) {
    val extended = SilaTheme.extendedColors
    val (bgColor, textColor, icon) = when (logType) {
        CommunicationType.CALL -> Triple(extended.statusGoodContainer, extended.statusGood, Icons.Default.Call)
        CommunicationType.WHATSAPP -> Triple(extended.statusGoodContainer, extended.statusGood, Icons.AutoMirrored.Filled.Chat)
        CommunicationType.MESSAGE -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.AutoMirrored.Filled.Chat)
        CommunicationType.VISIT -> Triple(extended.statusWarmContainer, extended.statusWarm, Icons.Default.People)
        CommunicationType.GIFT -> Triple(extended.statusDueSoonContainer, extended.statusDueSoon, Icons.Default.CardGiftcard)
        CommunicationType.OTHER -> Triple(Color.Transparent, MaterialTheme.colorScheme.onSurfaceVariant, Icons.AutoMirrored.Filled.PhoneCallback)
    }
    val label = logType.displayLabel(lang)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (bgColor == Color.Transparent) MaterialTheme.colorScheme.surfaceVariant else bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

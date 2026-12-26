package io.github.omar0o.silah.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest

enum class SilaAvatarSize(val dp: Dp) {
    Small(40.dp),
    Medium(48.dp),
    Large(72.dp)
}

/**
 * Figma v2.1 Avatar component.
 * Displays the contact photo via Coil when provided, otherwise a warm monogram circle.
 */
@Composable
fun SilaAvatar(
    name: String,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    size: SilaAvatarSize = SilaAvatarSize.Medium
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "؟"
    val textStyle = when (size) {
        SilaAvatarSize.Large -> MaterialTheme.typography.headlineMedium
        SilaAvatarSize.Medium -> MaterialTheme.typography.titleLarge
        SilaAvatarSize.Small -> MaterialTheme.typography.titleMedium
    }.copy(fontWeight = FontWeight.Bold)

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.Center
        )

        if (!photoUri.isNullOrBlank()) {
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoUri)
                    .crossfade(true)
                    .build(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

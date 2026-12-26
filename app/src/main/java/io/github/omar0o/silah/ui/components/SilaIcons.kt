package io.github.omar0o.silah.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Central icon mapping for Figma Design System v2.1 (15 core icons + utility icons).
 * Directional icons use AutoMirrored variants for seamless RTL/LTR support.
 */
object SilaIcons {
    // 15 Figma v2.1 Core Icons
    val Call: ImageVector = Icons.Rounded.Call
    val Chat: ImageVector = Icons.AutoMirrored.Rounded.Chat
    val Schedule: ImageVector = Icons.Rounded.Schedule
    val Check: ImageVector = Icons.Rounded.Check
    val Add: ImageVector = Icons.Rounded.Add
    val Group: ImageVector = Icons.Rounded.Group
    val Settings: ImageVector = Icons.Rounded.Settings
    val Search: ImageVector = Icons.Rounded.Search
    val Close: ImageVector = Icons.Rounded.Close
    val Back: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack
    val Contacts: ImageVector = Icons.Rounded.Contacts
    val Leaf: ImageVector = Icons.Rounded.Spa
    val Bell: ImageVector = Icons.Rounded.NotificationsNone
    val Cake: ImageVector = Icons.Rounded.Cake
    val Edit: ImageVector = Icons.Rounded.Edit

    // Additional Utility Icons used in Phase 3 Screens
    val Home: ImageVector = Icons.Rounded.Home
    val Memories: ImageVector = Icons.Rounded.Bookmark
    val Sparkles: ImageVector = Icons.Rounded.AutoAwesome
    val Filter: ImageVector = Icons.Rounded.Tune
    val QrCode: ImageVector = Icons.Rounded.QrCode2
    val Copy: ImageVector = Icons.Rounded.ContentCopy
    val Share: ImageVector = Icons.Rounded.Share
    val Photo: ImageVector = Icons.Rounded.PhotoLibrary
    val Delete: ImageVector = Icons.Rounded.DeleteOutline
    val History: ImageVector = Icons.Rounded.History
}

package io.github.omar0o.silah.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.omar0o.silah.R
import io.github.omar0o.silah.core.util.DateUtils
import io.github.omar0o.silah.core.util.QRCodeUtils
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.FamilyMemory
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.ui.components.CallLogBadge
import io.github.omar0o.silah.ui.components.ReminderIntervalSelector
import io.github.omar0o.silah.ui.components.SilaAvatar
import io.github.omar0o.silah.ui.components.SilaAvatarSize
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaCard
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaStatusBadge
import io.github.omar0o.silah.ui.dialogs.AddEditRelativeDialog
import io.github.omar0o.silah.ui.dialogs.RecordLogBottomSheet
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import io.github.omar0o.silah.ui.util.ContactActionUtils
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface TimelineEntry {
    val timestamp: Long
    val key: String

    data class LogItem(val log: CommunicationLog) : TimelineEntry {
        override val timestamp: Long get() = log.timestamp
        override val key: String get() = "log_${log.id}"
    }

    data class MemoryItem(val memory: FamilyMemory) : TimelineEntry {
        override val timestamp: Long get() = memory.timestamp
        override val key: String get() = "mem_${memory.id}"
    }
}

/**
 * Task 3.5 · Relative Detail Screen (Design System v2.1).
 * Warm identity header, Call/WhatsApp/Log actions, gender-aware Quick Message Chips,
 * unified CommunicationLog + FamilyMemory Timeline, and QR Share ModalBottomSheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RelativeDetailScreen(
    relative: Relative,
    viewModel: RelativeViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val lang by viewModel.selectedLanguage.collectAsState()
    val relatives by viewModel.relatives.collectAsState()
    val currentRelative = relatives.find { it.id == relative.id } ?: relative
    val status = viewModel.getRelativeStatus(currentRelative)
    val sheetState by viewModel.sheetState.collectAsState()

    val relativeLogs by remember(currentRelative.id) {
        viewModel.getLogsForRelative(currentRelative.id)
    }.collectAsState(initial = emptyList())
    val relativeMemories by remember(currentRelative.id) {
        viewModel.getMemoriesForRelative(currentRelative.id)
    }.collectAsState(initial = emptyList())

    val timeline = remember(relativeLogs, relativeMemories) {
        (relativeLogs.map { TimelineEntry.LogItem(it) } +
            relativeMemories.map { TimelineEntry.MemoryItem(it) })
            .sortedByDescending { it.timestamp }
    }

    var selectedOccasion by remember { mutableStateOf<MessageOccasion?>(MessageOccasion.CHECK_IN) }
    var showIntervalSheet by remember { mutableStateOf(false) }
    var showAddMemorySheet by remember { mutableStateOf(false) }

    val dateLocale = if (lang == "en") Locale.ENGLISH else Locale.forLanguageTag("ar")
    val dateFormat = remember(lang) { SimpleDateFormat("dd MMM yyyy · hh:mm a", dateLocale) }

    // Pre-resolved strings for safe usage in lambdas (strict Lint)
    val dialError = stringResource(R.string.dial_error_toast)
    val noPhoneError = stringResource(R.string.no_phone_number_toast)
    val waError = stringResource(R.string.whatsapp_error_toast)
    val copiedToast = stringResource(R.string.templates_copied_toast)
    val shareTitle = stringResource(R.string.share_via)
    val dueTodayText = stringResource(R.string.badge_due_today)
    val overdueFormat = stringResource(R.string.badge_overdue_days)
    val inDaysFormat = stringResource(R.string.badge_in_days)
    val startWarmText = stringResource(R.string.badge_start_warm)
    val goodText = stringResource(R.string.badge_good)
    val statusLabel = ContactActionUtils.formatStatusBadgeText(
        currentRelative, status, dueTodayText, overdueFormat, inDaysFormat, startWarmText, goodText
    )

    val occasionLabels = mapOf(
        MessageOccasion.CHECK_IN to stringResource(R.string.occasion_check_in),
        MessageOccasion.FRIDAY to stringResource(R.string.occasion_friday),
        MessageOccasion.EID to stringResource(R.string.occasion_eid),
        MessageOccasion.RECOVERY_DUA to stringResource(R.string.occasion_recovery),
        MessageOccasion.GENERAL to stringResource(R.string.occasion_general)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = SilaTheme.spacing.lg, vertical = SilaTheme.spacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = SilaIcons.Back,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    Surface(
                        onClick = {
                            viewModel.openSheet(RelativeSheetState.QrShare(currentRelative.id))
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = SilaIcons.QrCode,
                                contentDescription = stringResource(R.string.detail_qr_share),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = { viewModel.openEditRelativeDialog(currentRelative.id) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = SilaIcons.Edit,
                                contentDescription = stringResource(R.string.edit),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            viewModel.openSheet(RelativeSheetState.ConfirmDelete(currentRelative.id))
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = SilaIcons.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = SilaTheme.spacing.screenHorizontal,
                end = SilaTheme.spacing.screenHorizontal,
                top = SilaTheme.spacing.sm,
                bottom = SilaTheme.spacing.section
            ),
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.lg)
        ) {
            // 1. Warm Identity Header
            item {
                SilaCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                    ) {
                        SilaAvatar(
                            name = currentRelative.name,
                            photoUri = currentRelative.photoUri,
                            size = SilaAvatarSize.Large
                        )
                        Text(
                            text = currentRelative.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = SilaTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = currentRelative.relationshipDegree.displayLabel(lang),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            SilaStatusBadge(status = status, label = statusLabel)
                        }

                        if (currentRelative.phone.isNotBlank()) {
                            Text(
                                text = currentRelative.phone,
                                style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        SilaChip(
                            label = stringResource(
                                R.string.detail_interval_label,
                                currentRelative.contactIntervalDays
                            ),
                            selected = false,
                            leadingIcon = SilaIcons.Schedule,
                            onClick = { showIntervalSheet = true }
                        )

                        if (currentRelative.notes.isNotBlank()) {
                            Surface(
                                shape = SilaTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentRelative.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(SilaTheme.spacing.md)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Primary Action Row (Call, WhatsApp, Log)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                ) {
                    SilaButton(
                        text = stringResource(R.string.home_action_call),
                        onClick = {
                            ContactActionUtils.openDialer(
                                context,
                                currentRelative.phone,
                                if (currentRelative.phone.isBlank()) noPhoneError else dialError
                            )
                        },
                        style = SilaButtonStyle.Primary,
                        size = SilaButtonSize.Large,
                        leadingIcon = SilaIcons.Call,
                        modifier = Modifier.weight(1f)
                    )
                    SilaButton(
                        text = stringResource(R.string.home_action_whatsapp),
                        onClick = {
                            ContactActionUtils.openWhatsApp(
                                context,
                                currentRelative.phone,
                                errorMessage = waError
                            )
                        },
                        style = SilaButtonStyle.Tonal,
                        size = SilaButtonSize.Large,
                        leadingIcon = SilaIcons.Chat,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(SilaTheme.spacing.sm))
                SilaButton(
                    text = stringResource(R.string.detail_log_action),
                    onClick = { viewModel.openRecordLogSheet(currentRelative.id) },
                    style = SilaButtonStyle.Outlined,
                    size = SilaButtonSize.Small,
                    leadingIcon = SilaIcons.Check,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Horizontal Gender-Aware Quick Message Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    Text(
                        text = stringResource(R.string.detail_quick_messages),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                        items(MessageOccasion.entries) { occasion ->
                            SilaChip(
                                label = occasionLabels[occasion] ?: occasion.name,
                                selected = selectedOccasion == occasion,
                                onClick = { selectedOccasion = occasion }
                            )
                        }
                    }

                    selectedOccasion?.let { occasion ->
                        val generated = remember(currentRelative, occasion, lang) {
                            viewModel.generateLocalSmartMessage(
                                name = currentRelative.name,
                                degree = currentRelative.relationshipDegree,
                                occasion = occasion,
                                gender = currentRelative.gender
                            )
                        }
                        SilaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                                Text(
                                    text = generated,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                                ) {
                                    SilaButton(
                                        text = stringResource(R.string.home_action_whatsapp),
                                        onClick = {
                                            ContactActionUtils.openWhatsApp(
                                                context,
                                                currentRelative.phone,
                                                generated,
                                                waError
                                            )
                                        },
                                        style = SilaButtonStyle.Primary,
                                        size = SilaButtonSize.Small,
                                        leadingIcon = SilaIcons.Chat,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SilaButton(
                                        text = stringResource(R.string.templates_copy),
                                        onClick = {
                                            ContactActionUtils.copyToClipboard(
                                                context,
                                                currentRelative.name,
                                                generated,
                                                copiedToast
                                            )
                                        },
                                        style = SilaButtonStyle.Outlined,
                                        size = SilaButtonSize.Small,
                                        leadingIcon = SilaIcons.Copy,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Unified Chronological Timeline Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.detail_timeline),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = { showAddMemorySheet = true }) {
                        Icon(
                            imageVector = SilaIcons.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = stringResource(R.string.detail_add_memory),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (timeline.isEmpty()) {
                item {
                    SilaCard {
                        Text(
                            text = stringResource(R.string.detail_timeline_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(timeline, key = { it.key }) { entry ->
                    when (entry) {
                        is TimelineEntry.LogItem -> {
                            SilaCard {
                                Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CallLogBadge(logType = entry.log.type, lang = lang)
                                        Text(
                                            text = DateUtils.formatRelativeTimeExact(entry.log.timestamp, lang),
                                            style = MaterialTheme.typography.labelSmall.withTabularNumbers(),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = dateFormat.format(Date(entry.log.timestamp)),
                                        style = MaterialTheme.typography.labelSmall.withTabularNumbers(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (entry.log.notes.isNotBlank()) {
                                        Text(
                                            text = entry.log.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        is TimelineEntry.MemoryItem -> {
                            SilaCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                                    if (!entry.memory.imagePath.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(File(entry.memory.imagePath))
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = entry.memory.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(148.dp)
                                                .clip(SilaTheme.shapes.small)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = SilaTheme.shapes.extraSmall,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = stringResource(R.string.detail_memory_badge),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteMemory(entry.memory) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = SilaIcons.Delete,
                                                contentDescription = stringResource(R.string.delete),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = entry.memory.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (entry.memory.description.isNotBlank()) {
                                        Text(
                                            text = entry.memory.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = dateFormat.format(Date(entry.memory.timestamp)),
                                        style = MaterialTheme.typography.labelSmall.withTabularNumbers(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Sheets & Dialogs wired to RelativeSheetState ─────────────────────────
    when (val currentSheet = sheetState) {
        is RelativeSheetState.AddEditRelative -> {
            if (currentSheet.relativeId == currentRelative.id) {
                AddEditRelativeDialog(
                    viewModel = viewModel,
                    relativeToEdit = currentRelative,
                    onDismiss = { viewModel.closeSheet() }
                )
            }
        }

        is RelativeSheetState.RecordLog -> {
            if (currentSheet.relativeId == currentRelative.id) {
                RecordLogBottomSheet(
                    relative = currentRelative,
                    viewModel = viewModel,
                    onDismiss = { viewModel.closeSheet() }
                )
            }
        }

        is RelativeSheetState.QrShare -> {
            if (currentSheet.relativeId == currentRelative.id) {
                val qrSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val vCard = remember(currentRelative) {
                    ContactActionUtils.buildVCardPayload(currentRelative)
                }
                val qrBitmap = remember(vCard) {
                    QRCodeUtils.generateQRCode(vCard, size = 512)
                }

                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    sheetState = qrSheetState,
                    shape = SilaTheme.shapes.bottomSheet,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SilaTheme.spacing.xl)
                            .padding(bottom = SilaTheme.spacing.xl)
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
                    ) {
                        Text(
                            text = stringResource(R.string.detail_qr_share),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.detail_qr_subtitle, currentRelative.name),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (qrBitmap != null) {
                            Surface(
                                shape = SilaTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Image(
                                    bitmap = qrBitmap,
                                    contentDescription = currentRelative.name,
                                    modifier = Modifier
                                        .size(220.dp)
                                        .padding(16.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                        ) {
                            SilaButton(
                                text = stringResource(R.string.share),
                                onClick = {
                                    ContactActionUtils.shareText(
                                        context,
                                        "${currentRelative.name}\n${currentRelative.phone}",
                                        shareTitle
                                    )
                                },
                                style = SilaButtonStyle.Primary,
                                size = SilaButtonSize.Large,
                                leadingIcon = SilaIcons.Share,
                                modifier = Modifier.weight(1f)
                            )
                            SilaButton(
                                text = stringResource(R.string.close),
                                onClick = { viewModel.closeSheet() },
                                style = SilaButtonStyle.Outlined,
                                size = SilaButtonSize.Large,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        is RelativeSheetState.ConfirmDelete -> {
            if (currentSheet.relativeId == currentRelative.id) {
                AlertDialog(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    title = {
                        Text(
                            text = stringResource(R.string.detail_delete_title, currentRelative.name),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.detail_delete_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.closeSheet()
                                viewModel.deleteRelative(currentRelative)
                                onBack()
                            }
                        ) {
                            Text(
                                text = stringResource(R.string.detail_delete_confirm),
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.closeSheet() }) {
                            Text(text = stringResource(R.string.cancel))
                        }
                    }
                )
            }
        }

        else -> Unit
    }

    if (showIntervalSheet) {
        val intervalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var pendingDays by remember(currentRelative.contactIntervalDays) {
            mutableIntStateOf(currentRelative.contactIntervalDays)
        }
        ModalBottomSheet(
            onDismissRequest = { showIntervalSheet = false },
            sheetState = intervalSheetState,
            shape = SilaTheme.shapes.bottomSheet,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SilaTheme.spacing.xl)
                    .padding(bottom = SilaTheme.spacing.xl)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.lg)
            ) {
                ReminderIntervalSelector(
                    intervalDays = pendingDays,
                    onIntervalChange = { pendingDays = it },
                    relationshipDegree = currentRelative.relationshipDegree,
                    lang = lang
                )
                SilaButton(
                    text = stringResource(R.string.save_changes_btn),
                    onClick = {
                        viewModel.updateRelativeInterval(currentRelative, pendingDays)
                        showIntervalSheet = false
                    },
                    style = SilaButtonStyle.Primary,
                    size = SilaButtonSize.Large,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showAddMemorySheet) {
        AddMemoryBottomSheet(
            relatives = listOf(currentRelative),
            viewModel = viewModel,
            preselectedRelativeId = currentRelative.id,
            onDismiss = { showAddMemorySheet = false }
        )
    }
}

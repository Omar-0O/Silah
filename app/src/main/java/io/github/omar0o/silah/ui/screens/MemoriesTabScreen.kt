package io.github.omar0o.silah.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.QuickTemplate
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.TemplateCategory
import io.github.omar0o.silah.ui.components.SilaAvatar
import io.github.omar0o.silah.ui.components.SilaAvatarSize
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaCard
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaEmptyState
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaTextField
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import io.github.omar0o.silah.ui.util.ContactActionUtils
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class MemoriesSegment {
    MEMORIES,
    OCCASIONS,
    TEMPLATES
}

private data class DisplayTemplate(
    val id: String,
    val title: String,
    val content: String,
    val category: TemplateCategory,
    val savedEntity: QuickTemplate? = null
)

/**
 * Task 3.4 · Memories & Templates Screen ("الذكريات والقوالب").
 * Combines FamilyMemory cards (with Android Photo Picker), upcoming occasions,
 * and 1-tap copy/WhatsApp QuickTemplate library.
 */
@Composable
fun MemoriesTabScreen(
    viewModel: RelativeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val memories by viewModel.memories.collectAsState()
    val templates by viewModel.templates.collectAsState()
    val relatives by viewModel.relatives.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()

    var activeSegment by remember { mutableStateOf(MemoriesSegment.MEMORIES) }
    var selectedTemplateCategory by remember { mutableStateOf<TemplateCategory?>(null) }
    var showAddMemorySheet by remember { mutableStateOf(false) }
    var showAddTemplateSheet by remember { mutableStateOf(false) }

    val dateLocale = if (lang == "en") Locale.ENGLISH else Locale.forLanguageTag("ar")
    val dateFormat = remember(lang) { SimpleDateFormat("dd MMM yyyy", dateLocale) }

    val copiedToast = stringResource(R.string.templates_copied_toast)
    val deletedMemoryToast = stringResource(R.string.memories_deleted_toast)
    val deletedTemplateToast = stringResource(R.string.templates_deleted_toast)
    val shareTitle = stringResource(R.string.share_via)
    val defaultBadge = stringResource(R.string.templates_default_label)
    val customBadge = stringResource(R.string.templates_custom_label)

    // Days until upcoming Friday
    val daysUntilFriday = remember {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val delta = (Calendar.FRIDAY - today + 7) % 7
        delta
    }

    // Built-in default templates generated via gender-aware UseCase fallback
    val builtInFridayTitle = stringResource(R.string.occasion_friday)
    val builtInEidTitle = stringResource(R.string.occasion_eid)
    val builtInCheckInTitle = stringResource(R.string.occasion_check_in)
    val builtInRecoveryTitle = stringResource(R.string.occasion_recovery)
    val builtInGeneralTitle = stringResource(R.string.occasion_general)
    val fallbackFamilyName = if (lang == "en") "family" else "الأهل"

    val defaultTemplates = remember(
        lang,
        builtInFridayTitle,
        builtInEidTitle,
        builtInCheckInTitle,
        builtInRecoveryTitle,
        builtInGeneralTitle
    ) {
        listOf(
            DisplayTemplate(
                id = "builtin_friday",
                title = builtInFridayTitle,
                content = viewModel.generateLocalSmartMessage(
                    fallbackFamilyName, RelationshipDegree.OTHER, MessageOccasion.FRIDAY
                ),
                category = TemplateCategory.FRIDAY
            ),
            DisplayTemplate(
                id = "builtin_checkin",
                title = builtInCheckInTitle,
                content = viewModel.generateLocalSmartMessage(
                    fallbackFamilyName, RelationshipDegree.OTHER, MessageOccasion.CHECK_IN
                ),
                category = TemplateCategory.CHECK_IN
            ),
            DisplayTemplate(
                id = "builtin_eid",
                title = builtInEidTitle,
                content = viewModel.generateLocalSmartMessage(
                    fallbackFamilyName, RelationshipDegree.OTHER, MessageOccasion.EID
                ),
                category = TemplateCategory.EID_OCCASIONS
            ),
            DisplayTemplate(
                id = "builtin_recovery",
                title = builtInRecoveryTitle,
                content = viewModel.generateLocalSmartMessage(
                    fallbackFamilyName, RelationshipDegree.OTHER, MessageOccasion.RECOVERY_DUA
                ),
                category = TemplateCategory.DUA_RECOVERY
            ),
            DisplayTemplate(
                id = "builtin_general",
                title = builtInGeneralTitle,
                content = viewModel.generateLocalSmartMessage(
                    fallbackFamilyName, RelationshipDegree.OTHER, MessageOccasion.GENERAL
                ),
                category = TemplateCategory.GRATITUDE
            )
        )
    }

    val allDisplayTemplates = remember(templates, defaultTemplates, selectedTemplateCategory) {
        val merged = templates.map {
            DisplayTemplate(
                id = "custom_${it.id}",
                title = it.title,
                content = it.content,
                category = it.category,
                savedEntity = it
            )
        } + defaultTemplates
        if (selectedTemplateCategory == null) merged else merged.filter { it.category == selectedTemplateCategory }
    }

    val relativesWithNotes = remember(relatives) {
        relatives.filter { it.notes.isNotBlank() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = SilaTheme.spacing.screenHorizontal,
            end = SilaTheme.spacing.screenHorizontal,
            top = SilaTheme.spacing.sm,
            bottom = 116.dp
        ),
        verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.memories_screen_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    if (activeSegment != MemoriesSegment.OCCASIONS) {
                        Surface(
                            onClick = {
                                if (activeSegment == MemoriesSegment.MEMORIES) {
                                    showAddMemorySheet = true
                                } else {
                                    showAddTemplateSheet = true
                                }
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = SilaIcons.Add,
                                    contentDescription = stringResource(R.string.memories_add_cta),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { viewModel.openSettingsDialog() },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = SilaIcons.Settings,
                                contentDescription = stringResource(R.string.settings_v2_title),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Segmented Chip Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                item {
                    SilaChip(
                        label = stringResource(R.string.memories_tab_memories),
                        selected = activeSegment == MemoriesSegment.MEMORIES,
                        leadingIcon = SilaIcons.Memories,
                        onClick = { activeSegment = MemoriesSegment.MEMORIES }
                    )
                }
                item {
                    SilaChip(
                        label = stringResource(R.string.memories_tab_occasions),
                        selected = activeSegment == MemoriesSegment.OCCASIONS,
                        leadingIcon = SilaIcons.Cake,
                        onClick = { activeSegment = MemoriesSegment.OCCASIONS }
                    )
                }
                item {
                    SilaChip(
                        label = stringResource(R.string.memories_tab_templates),
                        selected = activeSegment == MemoriesSegment.TEMPLATES,
                        leadingIcon = SilaIcons.Chat,
                        onClick = { activeSegment = MemoriesSegment.TEMPLATES }
                    )
                }
            }
        }

        // Segment Content
        when (activeSegment) {
            MemoriesSegment.MEMORIES -> {
                if (memories.isEmpty()) {
                    item {
                        SilaEmptyState(
                            title = stringResource(R.string.memories_empty_title),
                            description = stringResource(R.string.memories_empty_desc),
                            icon = SilaIcons.Photo,
                            primaryActionLabel = stringResource(R.string.memories_add_cta),
                            onPrimaryAction = { showAddMemorySheet = true }
                        )
                    }
                } else {
                    items(memories, key = { "mem_${it.id}" }) { memory ->
                        SilaCard {
                            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                                if (!memory.imagePath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(File(memory.imagePath))
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = memory.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(176.dp)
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
                                            text = memory.relativeName,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = dateFormat.format(Date(memory.timestamp)),
                                            style = MaterialTheme.typography.labelSmall.withTabularNumbers(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        IconButton(
                                            onClick = {
                                                viewModel.deleteMemory(memory)
                                                Toast.makeText(context, deletedMemoryToast, Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = SilaIcons.Delete,
                                                contentDescription = stringResource(R.string.delete),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = memory.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (memory.description.isNotBlank()) {
                                    Text(
                                        text = memory.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            MemoriesSegment.OCCASIONS -> {
                // Friday Card
                item {
                    SilaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = SilaIcons.Leaf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = stringResource(R.string.occasions_friday_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = if (daysUntilFriday == 0) {
                                    stringResource(R.string.occasions_friday_today)
                                } else {
                                    stringResource(R.string.occasions_friday_in_days, daysUntilFriday)
                                },
                                style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            SilaButton(
                                text = stringResource(R.string.occasions_friday_cta),
                                onClick = {
                                    val msg = viewModel.generateLocalSmartMessage(
                                        fallbackFamilyName,
                                        RelationshipDegree.OTHER,
                                        MessageOccasion.FRIDAY
                                    )
                                    ContactActionUtils.shareText(context, msg, shareTitle)
                                },
                                style = SilaButtonStyle.Primary,
                                size = SilaButtonSize.Small,
                                leadingIcon = SilaIcons.Share
                            )
                        }
                    }
                }

                // Eid & Gatherings Card
                item {
                    SilaCard {
                        Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = SilaIcons.Cake,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = stringResource(R.string.occasions_eid_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = stringResource(R.string.occasions_eid_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Reminders derived from relative notes
                item {
                    Text(
                        text = stringResource(R.string.occasions_notes_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (relativesWithNotes.isEmpty()) {
                    item {
                        SilaCard {
                            Text(
                                text = stringResource(R.string.occasions_notes_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(relativesWithNotes, key = { "occ_${it.id}" }) { relative ->
                        SilaCard(onClick = { viewModel.selectRelativeForDetail(relative) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SilaAvatar(
                                    name = relative.name,
                                    photoUri = relative.photoUri,
                                    size = SilaAvatarSize.Medium
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = relative.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = relative.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SilaButton(
                                    text = stringResource(R.string.occasions_send_greeting),
                                    onClick = {
                                        viewModel.openSheet(RelativeSheetState.QuickMessagePicker(relative.id))
                                    },
                                    style = SilaButtonStyle.Tonal,
                                    size = SilaButtonSize.Small
                                )
                            }
                        }
                    }
                }
            }

            MemoriesSegment.TEMPLATES -> {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                        item {
                            SilaChip(
                                label = stringResource(R.string.home_filter_all),
                                selected = selectedTemplateCategory == null,
                                onClick = { selectedTemplateCategory = null }
                            )
                        }
                        items(TemplateCategory.entries) { category ->
                            SilaChip(
                                label = category.displayLabel(lang),
                                selected = selectedTemplateCategory == category,
                                onClick = { selectedTemplateCategory = category }
                            )
                        }
                    }
                }

                items(allDisplayTemplates, key = { it.id }) { template ->
                    SilaCard {
                        Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = template.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = SilaTheme.shapes.extraSmall,
                                        color = if (template.savedEntity != null) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    ) {
                                        Text(
                                            text = if (template.savedEntity != null) customBadge else defaultBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (template.savedEntity != null) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (template.savedEntity != null) {
                                    IconButton(
                                        onClick = {
                                            viewModel.deleteTemplate(template.savedEntity)
                                            Toast.makeText(context, deletedTemplateToast, Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = SilaIcons.Delete,
                                            contentDescription = stringResource(R.string.delete),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = template.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                            ) {
                                SilaButton(
                                    text = stringResource(R.string.templates_copy),
                                    onClick = {
                                        ContactActionUtils.copyToClipboard(
                                            context,
                                            template.title,
                                            template.content,
                                            copiedToast
                                        )
                                    },
                                    style = SilaButtonStyle.Outlined,
                                    size = SilaButtonSize.Small,
                                    leadingIcon = SilaIcons.Copy,
                                    modifier = Modifier.weight(1f)
                                )
                                SilaButton(
                                    text = stringResource(R.string.home_action_whatsapp),
                                    onClick = {
                                        ContactActionUtils.shareText(context, template.content, shareTitle)
                                    },
                                    style = SilaButtonStyle.Tonal,
                                    size = SilaButtonSize.Small,
                                    leadingIcon = SilaIcons.Chat,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMemorySheet) {
        AddMemoryBottomSheet(
            relatives = relatives,
            viewModel = viewModel,
            onDismiss = { showAddMemorySheet = false }
        )
    }

    if (showAddTemplateSheet) {
        AddTemplateBottomSheet(
            viewModel = viewModel,
            lang = lang,
            onDismiss = { showAddTemplateSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMemoryBottomSheet(
    relatives: List<Relative>,
    viewModel: RelativeViewModel,
    onDismiss: () -> Unit,
    preselectedRelativeId: Int? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedRelative by remember(relatives, preselectedRelativeId) {
        mutableStateOf(
            preselectedRelativeId?.let { id -> relatives.find { it.id == id } }
                ?: relatives.firstOrNull()
        )
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var savedPhotoPath by remember { mutableStateOf<String?>(null) }

    val photoSaveError = stringResource(R.string.memories_photo_save_error)
    val savedToast = stringResource(R.string.memories_saved_toast)
    val errorEmpty = stringResource(R.string.memories_error_empty)

    // Android Photo Picker (zero storage permission required)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(context.filesDir, "memories").apply { mkdirs() }
                        val target = File(dir, "mem_${System.currentTimeMillis()}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(target).use { output ->
                                input.copyTo(output)
                            }
                        } ?: return@runCatching null
                        target.absolutePath
                    }.getOrNull()
                }
                if (path != null) {
                    savedPhotoPath = path
                } else {
                    Toast.makeText(context, photoSaveError, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SilaTheme.shapes.bottomSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SilaTheme.spacing.xl)
                .padding(bottom = SilaTheme.spacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
        ) {
            Text(
                text = stringResource(R.string.memories_add_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (relatives.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    Text(
                        text = stringResource(R.string.memories_select_relative),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                    ) {
                        relatives.forEach { relative ->
                            SilaChip(
                                label = relative.name,
                                selected = selectedRelative?.id == relative.id,
                                onClick = { selectedRelative = relative }
                            )
                        }
                    }
                }
            }

            SilaTextField(
                value = title,
                onValueChange = { title = it },
                label = stringResource(R.string.memories_field_title),
                placeholder = stringResource(R.string.memories_field_title_hint)
            )

            SilaTextField(
                value = description,
                onValueChange = { description = it },
                label = stringResource(R.string.memories_field_desc),
                placeholder = stringResource(R.string.memories_field_desc_hint),
                singleLine = false,
                minLines = 3,
                maxLines = 6
            )

            if (!savedPhotoPath.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(savedPhotoPath!!))
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(SilaTheme.shapes.small)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                SilaButton(
                    text = if (savedPhotoPath != null) {
                        stringResource(R.string.memories_change_photo)
                    } else {
                        stringResource(R.string.memories_pick_photo)
                    },
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    style = SilaButtonStyle.Tonal,
                    size = SilaButtonSize.Small,
                    leadingIcon = SilaIcons.Photo,
                    modifier = Modifier.weight(1f)
                )
                if (savedPhotoPath != null) {
                    SilaButton(
                        text = stringResource(R.string.memories_remove_photo),
                        onClick = { savedPhotoPath = null },
                        style = SilaButtonStyle.Text,
                        size = SilaButtonSize.Small
                    )
                }
            }

            Spacer(modifier = Modifier.height(SilaTheme.spacing.xs))

            SilaButton(
                text = stringResource(R.string.save_changes_btn),
                onClick = {
                    val target = selectedRelative
                    if (target == null || title.trim().isBlank()) {
                        Toast.makeText(context, errorEmpty, Toast.LENGTH_SHORT).show()
                        return@SilaButton
                    }
                    viewModel.addMemory(
                        relativeId = target.id,
                        relativeName = target.name,
                        title = title.trim(),
                        description = description.trim(),
                        imagePath = savedPhotoPath
                    )
                    Toast.makeText(context, savedToast, Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                style = SilaButtonStyle.Primary,
                size = SilaButtonSize.Large,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddTemplateBottomSheet(
    viewModel: RelativeViewModel,
    lang: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TemplateCategory.CHECK_IN) }
    val savedToast = stringResource(R.string.templates_saved_toast)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SilaTheme.shapes.bottomSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SilaTheme.spacing.xl)
                .padding(bottom = SilaTheme.spacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
        ) {
            Text(
                text = stringResource(R.string.templates_add_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            SilaTextField(
                value = title,
                onValueChange = { title = it },
                label = stringResource(R.string.templates_field_title),
                placeholder = stringResource(R.string.templates_field_title_hint)
            )

            SilaTextField(
                value = content,
                onValueChange = { content = it },
                label = stringResource(R.string.templates_field_content),
                placeholder = stringResource(R.string.templates_field_content_hint),
                singleLine = false,
                minLines = 3,
                maxLines = 6
            )

            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Text(
                    text = stringResource(R.string.templates_field_category),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                ) {
                    TemplateCategory.entries.forEach { option ->
                        SilaChip(
                            label = option.displayLabel(lang),
                            selected = category == option,
                            onClick = { category = option }
                        )
                    }
                }
            }

            SilaButton(
                text = stringResource(R.string.save_changes_btn),
                onClick = {
                    if (title.trim().isNotBlank() && content.trim().isNotBlank()) {
                        viewModel.addTemplate(title.trim(), content.trim(), category)
                        Toast.makeText(context, savedToast, Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                },
                style = SilaButtonStyle.Primary,
                size = SilaButtonSize.Large,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

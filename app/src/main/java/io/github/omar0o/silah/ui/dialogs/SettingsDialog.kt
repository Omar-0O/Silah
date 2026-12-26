package io.github.omar0o.silah.ui.dialogs

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.omar0o.silah.R
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaCard
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaChoiceCard
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaSettingRow
import io.github.omar0o.silah.ui.components.SilaSwitch
import io.github.omar0o.silah.ui.components.SilaUserAvatar
import io.github.omar0o.silah.ui.theme.SilaFontOption
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.toFontFamily
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import java.util.Locale

/**
 * Task 3.7 · Figma 09 · Settings & Profile ModalBottomSheet.
 * Includes Profile edit, Dark Mode, Language, Arabic Font Picker (4 bundled OFL fonts),
 * Reminders, SAF JSON Backup/Restore, and Local-Only Privacy Summary.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    viewModel: RelativeViewModel,
    onDismiss: () -> Unit,
    onReplayOnboarding: () -> Unit = {}
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()
    val selectedFont by viewModel.selectedFont.collectAsState()
    val notifyDue by viewModel.prefNotifyDueRelatives.collectAsState()
    val notifyWeekly by viewModel.prefNotifyEncouragement.collectAsState()
    val notifyMonthly by viewModel.prefNotifyMonthly.collectAsState()
    val reminderHour by viewModel.reminderHour.collectAsState()
    val reminderMinute by viewModel.reminderMinute.collectAsState()

    val userName by viewModel.userName.collectAsState()
    val userPhotoPath by viewModel.userPhotoPath.collectAsState()
    val userPhotoTimestamp by viewModel.userPhotoTimestamp.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.toggleNotifyDueRelatives(true)
    }

    val formattedTime = remember(reminderHour, reminderMinute, lang) {
        val isPm = reminderHour >= 12
        val h12 = when {
            reminderHour == 0 -> 12
            reminderHour > 12 -> reminderHour - 12
            else -> reminderHour
        }
        val period = if (lang == "en") (if (isPm) "PM" else "AM") else (if (isPm) "م" else "ص")
        String.format(Locale.US, "%d:%02d %s", h12, reminderMinute, period)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SilaTheme.shapes.bottomSheet,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SilaTheme.spacing.xl)
                .padding(bottom = SilaTheme.spacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_v2_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SilaButton(
                    text = stringResource(R.string.close),
                    onClick = onDismiss,
                    style = SilaButtonStyle.Text,
                    size = SilaButtonSize.Small
                )
            }

            // Profile Summary Card
            SilaCard(onClick = { showProfileDialog = true }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SilaUserAvatar(
                        photoPath = userPhotoPath,
                        userName = userName,
                        timestamp = userPhotoTimestamp,
                        size = 52.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = userName.ifBlank { stringResource(R.string.settings_default_user_name) },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.settings_edit_profile),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = SilaIcons.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Appearance & Typography
            SettingsSectionTitle(stringResource(R.string.settings_section_appearance))

            SilaSettingRow(
                title = stringResource(R.string.settings_dark_mode),
                subtitle = stringResource(R.string.settings_dark_mode_desc),
                leadingIcon = SilaIcons.Sparkles,
                trailingContent = {
                    SilaSwitch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode(it) }
                    )
                }
            )

            SilaCard {
                Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    Text(
                        text = stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                        SilaChip(
                            label = "العربية",
                            selected = lang == "ar",
                            onClick = { viewModel.selectLanguage("ar") }
                        )
                        SilaChip(
                            label = "English",
                            selected = lang == "en",
                            onClick = { viewModel.selectLanguage("en") }
                        )
                    }
                }
            }

            // Bundled Arabic Font Picker (4 OFL fonts)
            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Text(
                    text = stringResource(R.string.settings_font_picker_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val previewText = stringResource(R.string.settings_font_preview)
                SilaFontOption.entries.forEach { option ->
                    SilaChoiceCard(
                        title = option.label(lang),
                        subtitle = previewText,
                        selected = selectedFont == option,
                        previewFontFamily = option.toFontFamily(),
                        onClick = { viewModel.selectFont(option) }
                    )
                }
            }

            // Reminders & Occasions
            SettingsSectionTitle(stringResource(R.string.settings_section_reminders))

            SilaSettingRow(
                title = stringResource(R.string.settings_reminder_due),
                subtitle = stringResource(R.string.settings_reminder_due_desc),
                leadingIcon = SilaIcons.Bell,
                trailingContent = {
                    SilaSwitch(
                        checked = notifyDue,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.toggleNotifyDueRelatives(enabled)
                            }
                        }
                    )
                }
            )

            SilaSettingRow(
                title = stringResource(R.string.settings_reminder_time),
                subtitle = formattedTime,
                leadingIcon = SilaIcons.Schedule,
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, h, m -> viewModel.updateReminderTime(h, m) },
                        reminderHour,
                        reminderMinute,
                        false
                    ).show()
                },
                trailingContent = {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelLarge.withTabularNumbers(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            )

            SilaSettingRow(
                title = stringResource(R.string.settings_reminder_weekly),
                subtitle = stringResource(R.string.settings_reminder_weekly_desc),
                leadingIcon = SilaIcons.Leaf,
                trailingContent = {
                    SilaSwitch(
                        checked = notifyWeekly,
                        onCheckedChange = { viewModel.toggleNotifyEncouragement(it) }
                    )
                }
            )

            SilaSettingRow(
                title = stringResource(R.string.settings_reminder_monthly),
                subtitle = stringResource(R.string.settings_reminder_monthly_desc),
                leadingIcon = SilaIcons.History,
                trailingContent = {
                    SilaSwitch(
                        checked = notifyMonthly,
                        onCheckedChange = { viewModel.toggleNotifyMonthly(it) }
                    )
                }
            )

            // Data & Backup (SAF JSON)
            SettingsSectionTitle(stringResource(R.string.settings_section_data))

            SilaSettingRow(
                title = stringResource(R.string.settings_export_json),
                subtitle = stringResource(R.string.settings_export_json_desc),
                leadingIcon = SilaIcons.Share,
                onClick = { viewModel.triggerExport() }
            )

            SilaSettingRow(
                title = stringResource(R.string.settings_import_json),
                subtitle = stringResource(R.string.settings_import_json_desc),
                leadingIcon = SilaIcons.History,
                onClick = { viewModel.triggerImport() }
            )

            // Local-Only Privacy Summary & Support
            SettingsSectionTitle(stringResource(R.string.settings_section_about))

            SilaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = SilaIcons.Leaf,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.settings_privacy_badge_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(R.string.settings_privacy_badge_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            SilaSettingRow(
                title = stringResource(R.string.settings_why_kinship),
                leadingIcon = SilaIcons.Memories,
                onClick = {
                    onDismiss()
                    viewModel.openWhyKinshipScreen()
                }
            )

            SilaSettingRow(
                title = stringResource(R.string.settings_replay_onboarding),
                leadingIcon = SilaIcons.Sparkles,
                onClick = {
                    onDismiss()
                    onReplayOnboarding()
                }
            )

            SilaSettingRow(
                title = stringResource(R.string.settings_support_app),
                leadingIcon = SilaIcons.Leaf,
                onClick = { viewModel.openSupportSilaDialog() }
            )

            Spacer(modifier = Modifier.height(SilaTheme.spacing.sm))
        }
    }

    if (showProfileDialog) {
        UserProfileDialog(
            viewModel = viewModel,
            onDismiss = { showProfileDialog = false }
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = SilaTheme.spacing.sm)
    )
}

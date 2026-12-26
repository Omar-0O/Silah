package io.github.omar0o.silah.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.omar0o.silah.R
import io.github.omar0o.silah.ui.components.SilaAvatar
import io.github.omar0o.silah.ui.components.SilaAvatarSize
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaCard
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaSettingRow
import io.github.omar0o.silah.ui.components.SilaTextField
import io.github.omar0o.silah.ui.dialogs.AddEditRelativeDialog
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import java.util.Locale

/**
 * Task 3.6 · Zero-Friction 2-Step Onboarding (Play-Safe, Design System v2.1).
 * Step 1: Pick your 3 closest relatives via Native Contact Picker (zero broad permissions).
 * Step 2: Contextual POST_NOTIFICATIONS (Android 13+) + daily reminder time + local-only privacy.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: RelativeViewModel,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val lang by viewModel.selectedLanguage.collectAsState()
    val savedName by viewModel.userName.collectAsState()
    val relatives by viewModel.relatives.collectAsState()
    val reminderHour by viewModel.reminderHour.collectAsState()
    val reminderMinute by viewModel.reminderMinute.collectAsState()
    val sheetState by viewModel.sheetState.collectAsState()

    val hasPicked by viewModel.hasPendingPickedContact.collectAsState()
    val pickedName by viewModel.pickedContactName.collectAsState()
    val pickedPhone by viewModel.pickedContactPhone.collectAsState()

    var currentStep by remember { mutableIntStateOf(0) }
    var nameInput by remember(savedName) { mutableStateOf(savedName) }
    var notificationsGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted
        if (granted) {
            viewModel.toggleNotifyDueRelatives(true)
        }
    }

    val addedToastFormat = stringResource(R.string.onboarding_contact_added_toast)

    // Auto-add picked contact cleanly during onboarding (zero broad READ_CONTACTS permission)
    LaunchedEffect(hasPicked) {
        if (hasPicked && pickedName.isNotBlank()) {
            val degree = viewModel.suggestRelationshipDegree(pickedName)
            viewModel.addRelative(
                name = pickedName.trim(),
                phone = pickedPhone.trim(),
                relationshipDegree = degree,
                intervalDays = degree.defaultIntervalDays
            )
            Toast.makeText(
                context,
                String.format(addedToastFormat, pickedName.trim()),
                Toast.LENGTH_SHORT
            ).show()
            viewModel.clearPickedContact()
        }
    }

    val layoutDirection = if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    val timePresets = remember { listOf(9 to 0, 14 to 0, 19 to 0, 21 to 0) }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = SilaTheme.spacing.xl, vertical = SilaTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.lg)
        ) {
            // Top step indicator + quick language toggle
            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_step_progress, currentStep + 1),
                        style = MaterialTheme.typography.labelLarge.withTabularNumbers(),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs)) {
                        SilaChip(
                            label = "العربية",
                            selected = lang == "ar",
                            onClick = { viewModel.selectLanguage("ar") }
                        )
                        SilaChip(
                            label = "EN",
                            selected = lang == "en",
                            onClick = { viewModel.selectLanguage("en") }
                        )
                    }
                }

                // 2-segment progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                ) {
                    repeat(2) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (idx <= currentStep) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
            }

            // Animated Step Body
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "onboarding_step",
                modifier = Modifier.weight(1f)
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.lg)
                ) {
                    if (step == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                            Text(
                                text = stringResource(R.string.onboarding_step1_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.onboarding_step1_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        SilaTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = stringResource(R.string.onboarding_name_optional_label),
                            placeholder = stringResource(R.string.onboarding_name_optional_hint)
                        )

                        // Picked / Added Relatives List
                        relatives.forEach { relative ->
                            SilaCard {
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
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${relative.name} · ${relative.relationshipDegree.displayLabel(lang)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.detail_interval_label,
                                                relative.contactIntervalDays
                                            ),
                                            style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteRelative(relative) }) {
                                        Icon(
                                            imageVector = SilaIcons.Close,
                                            contentDescription = stringResource(R.string.delete),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        SilaButton(
                            text = stringResource(R.string.onboarding_pick_contact_btn),
                            onClick = { viewModel.launchContactPicker() },
                            style = SilaButtonStyle.Tonal,
                            size = SilaButtonSize.Large,
                            leadingIcon = SilaIcons.Contacts,
                            modifier = Modifier.fillMaxWidth()
                        )

                        SilaButton(
                            text = stringResource(R.string.onboarding_add_manual_btn),
                            onClick = { viewModel.openAddRelativeDialog() },
                            style = SilaButtonStyle.Outlined,
                            size = SilaButtonSize.Small,
                            leadingIcon = SilaIcons.Add,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = stringResource(R.string.onboarding_privacy_no_contacts),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                            Text(
                                text = stringResource(R.string.onboarding_step2_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.onboarding_step2_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Contextual Notification Permission Row (Android 13+)
                        SilaSettingRow(
                            title = stringResource(R.string.onboarding_enable_notif_title),
                            subtitle = stringResource(R.string.onboarding_enable_notif_desc),
                            leadingIcon = SilaIcons.Bell,
                            trailingContent = {
                                if (notificationsGranted) {
                                    Text(
                                        text = stringResource(R.string.onboarding_notif_granted),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    SilaButton(
                                        text = stringResource(R.string.onboarding_notif_enable_btn),
                                        onClick = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                notificationsGranted = true
                                                viewModel.toggleNotifyDueRelatives(true)
                                            }
                                        },
                                        style = SilaButtonStyle.Tonal,
                                        size = SilaButtonSize.Small
                                    )
                                }
                            }
                        )

                        // Daily Reminder Time Selector
                        Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                            Text(
                                text = stringResource(R.string.onboarding_reminder_time_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                            ) {
                                timePresets.forEach { (h, m) ->
                                    val label = formatTimeLabel(h, m, lang)
                                    SilaChip(
                                        label = label,
                                        selected = reminderHour == h && reminderMinute == m,
                                        onClick = { viewModel.updateReminderTime(h, m) }
                                    )
                                }
                                SilaChip(
                                    label = stringResource(R.string.onboarding_custom_time),
                                    selected = timePresets.none { it.first == reminderHour && it.second == reminderMinute },
                                    leadingIcon = SilaIcons.Schedule,
                                    onClick = {
                                        TimePickerDialog(
                                            context,
                                            { _, h, m -> viewModel.updateReminderTime(h, m) },
                                            reminderHour,
                                            reminderMinute,
                                            false
                                        ).show()
                                    }
                                )
                            }
                        }

                        // 100% Local-Only Privacy Card
                        SilaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = SilaIcons.Leaf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = stringResource(R.string.onboarding_local_only_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = stringResource(R.string.onboarding_local_only_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Buttons
            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs)) {
                if (currentStep == 0) {
                    SilaButton(
                        text = stringResource(R.string.onboarding_next_btn),
                        onClick = {
                            if (nameInput.isNotBlank()) {
                                viewModel.saveUserProfile(nameInput.trim(), viewModel.userGender.value)
                            }
                            currentStep = 1
                        },
                        style = SilaButtonStyle.Primary,
                        size = SilaButtonSize.Large,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (relatives.isEmpty()) {
                        SilaButton(
                            text = stringResource(R.string.onboarding_skip_btn),
                            onClick = { currentStep = 1 },
                            style = SilaButtonStyle.Text,
                            size = SilaButtonSize.Small,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                    ) {
                        SilaButton(
                            text = stringResource(R.string.back),
                            onClick = { currentStep = 0 },
                            style = SilaButtonStyle.Outlined,
                            size = SilaButtonSize.Large,
                            modifier = Modifier.weight(0.4f)
                        )
                        SilaButton(
                            text = stringResource(R.string.onboarding_start_btn),
                            onClick = {
                                if (nameInput.isNotBlank()) {
                                    viewModel.saveUserProfile(nameInput.trim(), viewModel.userGender.value)
                                }
                                if (notificationsGranted) {
                                    viewModel.toggleNotifyDueRelatives(true)
                                }
                                onFinished()
                            },
                            style = SilaButtonStyle.Primary,
                            size = SilaButtonSize.Large,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                }
            }
        }
    }

    if (sheetState is RelativeSheetState.AddEditRelative) {
        AddEditRelativeDialog(
            viewModel = viewModel,
            relativeToEdit = null,
            onDismiss = { viewModel.closeSheet() }
        )
    }
}

private fun formatTimeLabel(hour: Int, minute: Int, lang: String): String {
    val isPm = hour >= 12
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val period = if (lang == "en") {
        if (isPm) "PM" else "AM"
    } else {
        if (isPm) "م" else "ص"
    }
    return String.format(Locale.US, "%d:%02d %s", h12, minute, period)
}

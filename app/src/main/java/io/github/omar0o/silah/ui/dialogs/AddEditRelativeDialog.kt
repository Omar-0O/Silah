package io.github.omar0o.silah.ui.dialogs

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.ui.components.ReminderIntervalSelector
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaTextField
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.viewmodel.RelativeViewModel

/**
 * Figma 05 · Sheet — Add/Edit Person (ModalBottomSheet, Design System v2.1).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditRelativeDialog(
    viewModel: RelativeViewModel,
    relativeToEdit: Relative? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isEditMode = relativeToEdit != null
    val lang by viewModel.selectedLanguage.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val pickedName by viewModel.pickedContactName.collectAsState()
    val pickedPhone by viewModel.pickedContactPhone.collectAsState()
    val hasPicked by viewModel.hasPendingPickedContact.collectAsState()

    val initialPickedName = remember { viewModel.pickedContactName.value }
    val initialPickedPhone = remember { viewModel.pickedContactPhone.value }
    val initialHasPicked = remember { viewModel.hasPendingPickedContact.value }

    var name by remember {
        mutableStateOf(relativeToEdit?.name ?: if (initialHasPicked) initialPickedName else "")
    }
    var phone by remember {
        mutableStateOf(relativeToEdit?.phone ?: if (initialHasPicked) initialPickedPhone else "")
    }
    var relationshipDegree by remember {
        mutableStateOf(
            relativeToEdit?.relationshipDegree
                ?: viewModel.suggestRelationshipDegree(if (initialHasPicked) initialPickedName else "")
        )
    }
    var gender by remember { mutableStateOf(relativeToEdit?.gender ?: RelativeGender.UNSPECIFIED) }
    var intervalDays by remember { mutableIntStateOf(relativeToEdit?.contactIntervalDays ?: 7) }
    var notes by remember { mutableStateOf(relativeToEdit?.notes ?: "") }

    LaunchedEffect(hasPicked) {
        if (hasPicked && !isEditMode) {
            if (pickedName.isNotBlank()) name = pickedName
            if (pickedPhone.isNotBlank()) phone = pickedPhone
            if (pickedName.isNotBlank()) {
                relationshipDegree = viewModel.suggestRelationshipDegree(pickedName)
            }
            viewModel.clearPickedContact()
        }
    }

    val nameEmptyToast = stringResource(R.string.relative_name_empty_toast)
    val updatedToast = stringResource(R.string.relative_updated_toast, name)
    val addedToast = stringResource(R.string.relative_added_toast, name)
    val genderMale = if (lang == "en") "Male" else "مذكر"
    val genderFemale = if (lang == "en") "Female" else "مؤنث"
    val genderGeneral = if (lang == "en") "General" else "عام"
    val notesLabel = if (lang == "en") "Note (optional)" else "ملاحظة (اختياري)"
    val notesHint = if (lang == "en") "e.g. Check in after surgery" else "مثلاً: اسأل عن صحته بعد الموعد"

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
                text = if (isEditMode) {
                    stringResource(R.string.edit_relative_title, relativeToEdit?.name ?: "")
                } else {
                    stringResource(R.string.add_relative_title)
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!isEditMode) {
                SilaButton(
                    text = stringResource(R.string.choose_from_contacts),
                    onClick = { viewModel.launchContactPicker() },
                    style = SilaButtonStyle.Tonal,
                    size = SilaButtonSize.Small,
                    leadingIcon = SilaIcons.Contacts,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SilaTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (!isEditMode) {
                        relationshipDegree = viewModel.suggestRelationshipDegree(it)
                    }
                },
                label = stringResource(R.string.relative_name_label),
                placeholder = stringResource(R.string.relative_name_hint)
            )

            SilaTextField(
                value = phone,
                onValueChange = { phone = it },
                label = stringResource(R.string.phone_number_label),
                placeholder = "+201000000000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                trailingIcon = if (!isEditMode) {
                    {
                        IconButton(onClick = { viewModel.launchContactPicker() }) {
                            Icon(
                                imageVector = SilaIcons.Contacts,
                                contentDescription = stringResource(R.string.pick_contact_desc),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else null
            )

            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Text(
                    text = stringResource(R.string.relationship_degree_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                ) {
                    RelationshipDegree.entries.forEach { degree ->
                        SilaChip(
                            label = degree.displayLabel(lang),
                            selected = relationshipDegree == degree,
                            onClick = { relationshipDegree = degree }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                RelativeGender.entries.forEach { option ->
                    val label = when (option) {
                        RelativeGender.MALE -> genderMale
                        RelativeGender.FEMALE -> genderFemale
                        RelativeGender.UNSPECIFIED -> genderGeneral
                    }
                    SilaChip(
                        label = label,
                        selected = gender == option,
                        onClick = { gender = option }
                    )
                }
            }

            ReminderIntervalSelector(
                intervalDays = intervalDays,
                onIntervalChange = { intervalDays = it },
                relationshipDegree = relationshipDegree,
                lang = lang
            )

            SilaTextField(
                value = notes,
                onValueChange = { notes = it },
                label = notesLabel,
                placeholder = notesHint,
                singleLine = false,
                minLines = 2,
                maxLines = 4
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
            ) {
                SilaButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                    style = SilaButtonStyle.Outlined,
                    size = SilaButtonSize.Large,
                    modifier = Modifier.weight(1f)
                )
                SilaButton(
                    text = if (isEditMode) stringResource(R.string.save_changes_btn)
                    else stringResource(R.string.save_and_activate_btn),
                    onClick = {
                        if (name.trim().isBlank()) {
                            Toast.makeText(context, nameEmptyToast, Toast.LENGTH_SHORT).show()
                            return@SilaButton
                        }
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        if (relativeToEdit != null) {
                            viewModel.editRelative(
                                original = relativeToEdit,
                                newName = name.trim(),
                                newPhone = phone.trim(),
                                newDegree = relationshipDegree,
                                newIntervalDays = intervalDays,
                                newNotes = notes.trim(),
                                newGender = gender
                            )
                            Toast.makeText(context, updatedToast, Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addRelative(
                                name = name.trim(),
                                phone = phone.trim(),
                                relationshipDegree = relationshipDegree,
                                intervalDays = intervalDays,
                                notes = notes.trim(),
                                gender = gender
                            )
                            Toast.makeText(context, addedToast, Toast.LENGTH_SHORT).show()
                        }
                        onDismiss()
                    },
                    style = SilaButtonStyle.Primary,
                    size = SilaButtonSize.Large,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

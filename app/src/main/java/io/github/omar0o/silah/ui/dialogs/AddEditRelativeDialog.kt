package io.github.omar0o.silah.ui.dialogs

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.ui.components.ReminderIntervalSelector
import io.github.omar0o.silah.ui.theme.SoftGold
import io.github.omar0o.silah.viewmodel.RelativeViewModel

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
    val notes by remember { mutableStateOf(relativeToEdit?.notes ?: "") }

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

    val degreeOptions = RelationshipDegree.entries

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val isTablet = maxWidth > 600.dp
            val dialogWidth = if (isTablet) 560.dp else maxWidth

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .width(dialogWidth)
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .wrapContentHeight()
                ) {
                    Text(
                        text = if (isEditMode)
                            stringResource(R.string.edit_relative_title, relativeToEdit?.name ?: "")
                        else
                            stringResource(R.string.add_relative_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (!isEditMode) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            onClick = { viewModel.launchContactPicker() },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContactPhone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.choose_from_contacts),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (!isEditMode) {
                                    relationshipDegree = viewModel.suggestRelationshipDegree(it)
                                }
                            },
                            label = { Text(stringResource(R.string.relative_name_label)) },
                            placeholder = { Text(stringResource(R.string.relative_name_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text(stringResource(R.string.phone_number_label)) },
                            placeholder = { Text("+201000000000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            trailingIcon = {
                                if (!isEditMode) {
                                    IconButton(onClick = { viewModel.launchContactPicker() }) {
                                        Icon(
                                            Icons.Default.ContactPhone,
                                            contentDescription = stringResource(R.string.pick_contact_desc),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                stringResource(R.string.relationship_degree_label),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(degreeOptions) { degree ->
                                    FilterChip(
                                        selected = relationshipDegree == degree,
                                        onClick = { relationshipDegree = degree },
                                        label = { Text(degree.displayLabel(lang), fontSize = 11.sp) },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RelativeGender.entries.forEach { option ->
                                val label = when (option) {
                                    RelativeGender.MALE -> if (lang == "en") "Male" else "مذكر"
                                    RelativeGender.FEMALE -> if (lang == "en") "Female" else "مؤنث"
                                    RelativeGender.UNSPECIFIED -> if (lang == "en") "General" else "عام"
                                }
                                FilterChip(
                                    selected = gender == option,
                                    onClick = { gender = option },
                                    label = { Text(label, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        ReminderIntervalSelector(
                            intervalDays = intervalDays,
                            onIntervalChange = { intervalDays = it },
                            relationshipDegree = relationshipDegree,
                            lang = lang
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val nameEmptyToast = stringResource(R.string.relative_name_empty_toast)
                        val updatedToast = stringResource(R.string.relative_updated_toast, name)
                        val addedToast = stringResource(R.string.relative_added_toast, name)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (name.trim().isBlank()) {
                                        Toast.makeText(context, nameEmptyToast, Toast.LENGTH_SHORT).show()
                                        return@Button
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
                                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = Color(0xFF141816)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    if (isEditMode) stringResource(R.string.save_changes_btn)
                                    else stringResource(R.string.save_and_activate_btn),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

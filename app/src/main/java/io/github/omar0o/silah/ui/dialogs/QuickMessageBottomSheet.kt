package io.github.omar0o.silah.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaTextField
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.util.ContactActionUtils
import io.github.omar0o.silah.viewmodel.RelativeViewModel

/**
 * Figma 06 · Sheet — WhatsApp Templates powered by gender-aware GenerateMessageUseCase.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickMessageBottomSheet(
    relative: Relative,
    viewModel: RelativeViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedOccasion by remember { mutableStateOf(MessageOccasion.CHECK_IN) }
    var messageText by remember(relative.id, selectedOccasion) {
        mutableStateOf(
            viewModel.generateLocalSmartMessage(
                name = relative.name,
                degree = relative.relationshipDegree,
                occasion = selectedOccasion,
                gender = relative.gender
            )
        )
    }

    val waError = stringResource(R.string.whatsapp_error_toast)
    val copiedToast = stringResource(R.string.templates_copied_toast)

    val occasionLabels = mapOf(
        MessageOccasion.CHECK_IN to stringResource(R.string.occasion_check_in),
        MessageOccasion.FRIDAY to stringResource(R.string.occasion_friday),
        MessageOccasion.EID to stringResource(R.string.occasion_eid),
        MessageOccasion.RECOVERY_DUA to stringResource(R.string.occasion_recovery),
        MessageOccasion.GENERAL to stringResource(R.string.occasion_general)
    )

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
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.lg)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs)) {
                Text(
                    text = stringResource(R.string.quick_msg_title, relative.name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.quick_msg_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                contentPadding = PaddingValues(end = SilaTheme.spacing.sm)
            ) {
                items(MessageOccasion.entries) { occasion ->
                    SilaChip(
                        label = occasionLabels[occasion] ?: occasion.name,
                        selected = selectedOccasion == occasion,
                        onClick = { selectedOccasion = occasion }
                    )
                }
            }

            SilaTextField(
                value = messageText,
                onValueChange = { messageText = it },
                label = stringResource(R.string.quick_msg_edit_label),
                singleLine = false,
                minLines = 4,
                maxLines = 8
            )

            SilaButton(
                text = stringResource(R.string.quick_msg_send_wa),
                onClick = {
                    ContactActionUtils.openWhatsApp(
                        context = context,
                        phone = relative.phone,
                        message = messageText.trim(),
                        errorMessage = waError
                    )
                    onDismiss()
                },
                style = SilaButtonStyle.Primary,
                size = SilaButtonSize.Large,
                leadingIcon = SilaIcons.Chat,
                modifier = Modifier.fillMaxWidth()
            )

            SilaButton(
                text = stringResource(R.string.quick_msg_copy_only),
                onClick = {
                    ContactActionUtils.copyToClipboard(
                        context = context,
                        label = relative.name,
                        text = messageText.trim(),
                        toastMessage = copiedToast
                    )
                },
                style = SilaButtonStyle.Tonal,
                size = SilaButtonSize.Small,
                leadingIcon = SilaIcons.Copy,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

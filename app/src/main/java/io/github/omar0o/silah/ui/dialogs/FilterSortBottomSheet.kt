package io.github.omar0o.silah.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaChoiceCard
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.viewmodel.RelativeSortOrder
import io.github.omar0o.silah.viewmodel.RelativeViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSortBottomSheet(
    viewModel: RelativeViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedDegree by viewModel.selectedDegreeFilter.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()

    val sortLabels = mapOf(
        RelativeSortOrder.URGENCY to stringResource(R.string.family_sort_urgency),
        RelativeSortOrder.DEGREE to stringResource(R.string.family_sort_degree),
        RelativeSortOrder.NAME to stringResource(R.string.family_sort_name),
        RelativeSortOrder.LAST_CONTACT to stringResource(R.string.family_sort_last_contact)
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
                .padding(horizontal = SilaTheme.spacing.xl)
                .padding(bottom = SilaTheme.spacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.lg)
        ) {
            Text(
                text = stringResource(R.string.family_filter_sort),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Text(
                    text = stringResource(R.string.family_sort_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RelativeSortOrder.entries.forEach { option ->
                    SilaChoiceCard(
                        title = sortLabels[option] ?: option.name,
                        selected = sortOrder == option,
                        onClick = { viewModel.setSortOrder(option) }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Text(
                    text = stringResource(R.string.family_filter_degree_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                ) {
                    SilaChip(
                        label = stringResource(R.string.home_filter_all),
                        selected = selectedDegree == null,
                        onClick = { viewModel.selectedDegreeFilter.value = null }
                    )
                    RelationshipDegree.entries.forEach { degree ->
                        SilaChip(
                            label = degree.displayLabel(lang),
                            selected = selectedDegree == degree,
                            onClick = { viewModel.selectedDegreeFilter.value = degree }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
            ) {
                SilaButton(
                    text = stringResource(R.string.family_reset_filters),
                    onClick = {
                        viewModel.selectedDegreeFilter.value = null
                        viewModel.setSortOrder(RelativeSortOrder.URGENCY)
                        onDismiss()
                    },
                    style = SilaButtonStyle.Outlined,
                    size = SilaButtonSize.Large,
                    modifier = Modifier.weight(1f)
                )
                SilaButton(
                    text = stringResource(R.string.family_apply_filters),
                    onClick = onDismiss,
                    style = SilaButtonStyle.Primary,
                    size = SilaButtonSize.Large,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

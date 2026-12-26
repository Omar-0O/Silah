package io.github.omar0o.silah.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaEmptyState
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaRelativeCard
import io.github.omar0o.silah.ui.components.SilaTextField
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import io.github.omar0o.silah.ui.util.ContactActionUtils
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeSortOrder
import io.github.omar0o.silah.viewmodel.RelativeViewModel

/**
 * Figma 12 · Family Directory Screen ("العائلة").
 * Grouped by RelationshipDegree, instant search, FilterSort sheet, and Native Contact Picker FAB.
 */
@Composable
fun RelativesTabScreen(
    viewModel: RelativeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allRelatives by viewModel.relatives.collectAsState()
    val filteredRelatives by viewModel.filteredRelatives.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDegreeFilter by viewModel.selectedDegreeFilter.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()
    val hasPicked by viewModel.hasPendingPickedContact.collectAsState()

    // When a contact is picked while on the Family tab, open AddEditRelative sheet pre-filled
    LaunchedEffect(hasPicked) {
        if (hasPicked) {
            viewModel.openAddRelativeDialog()
        }
    }

    val sortedRelatives = remember(filteredRelatives, sortOrder) {
        when (sortOrder) {
            RelativeSortOrder.URGENCY -> filteredRelatives.sortedBy { ContactActionUtils.daysUntilDue(it) }
            RelativeSortOrder.DEGREE -> filteredRelatives.sortedWith(
                compareBy<Relative> { it.relationshipDegree.priority }.thenBy { it.name }
            )
            RelativeSortOrder.NAME -> filteredRelatives.sortedBy { it.name.lowercase() }
            RelativeSortOrder.LAST_CONTACT -> filteredRelatives.sortedBy { it.lastContactDate }
        }
    }

    val groupedByDegree = remember(sortedRelatives) {
        RelationshipDegree.entries.mapNotNull { degree ->
            val group = sortedRelatives.filter { it.relationshipDegree == degree }
            if (group.isEmpty()) null else degree to group
        }
    }

    // Pre-resolved strings for Lint safety inside lambdas
    val dialError = stringResource(R.string.dial_error_toast)
    val noPhoneError = stringResource(R.string.no_phone_number_toast)
    val dueTodayText = stringResource(R.string.badge_due_today)
    val overdueFormat = stringResource(R.string.badge_overdue_days)
    val inDaysFormat = stringResource(R.string.badge_in_days)
    val startWarmText = stringResource(R.string.badge_start_warm)
    val goodText = stringResource(R.string.badge_good)
    val callLabel = stringResource(R.string.home_action_call)
    val swipeCallLabel = stringResource(R.string.home_swipe_call)
    val swipeDoneLabel = stringResource(R.string.home_swipe_done)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.launchContactPicker() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = SilaTheme.shapes.medium,
                modifier = Modifier
                    .padding(bottom = 86.dp)
                    .testTag("add_relative_fab")
            ) {
                Icon(
                    imageVector = SilaIcons.Add,
                    contentDescription = stringResource(R.string.add_relative_fab_desc),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = SilaTheme.spacing.screenHorizontal,
                end = SilaTheme.spacing.screenHorizontal,
                top = SilaTheme.spacing.sm,
                bottom = 128.dp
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
                        text = stringResource(R.string.family_title, allRelatives.size),
                        style = MaterialTheme.typography.headlineMedium.withTabularNumbers(),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                        Surface(
                            onClick = { viewModel.openSheet(RelativeSheetState.FilterSort) },
                            shape = CircleShape,
                            color = if (selectedDegreeFilter != null || sortOrder != RelativeSortOrder.URGENCY) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = SilaIcons.Filter,
                                    contentDescription = stringResource(R.string.family_filter_sort),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = { viewModel.openAddRelativeDialog() },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = SilaIcons.Add,
                                    contentDescription = stringResource(R.string.home_add_person),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Instant Search Bar
            item {
                SilaTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = stringResource(R.string.family_search_hint),
                    leadingIcon = {
                        Icon(
                            imageVector = SilaIcons.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(
                                    imageVector = SilaIcons.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else null
                )
            }

            // Degree Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    item {
                        SilaChip(
                            label = stringResource(R.string.home_filter_all),
                            selected = selectedDegreeFilter == null,
                            onClick = { viewModel.selectedDegreeFilter.value = null }
                        )
                    }
                    items(RelationshipDegree.entries) { degree ->
                        SilaChip(
                            label = degree.displayLabel(lang),
                            selected = selectedDegreeFilter == degree,
                            onClick = { viewModel.selectedDegreeFilter.value = degree }
                        )
                    }
                }
            }

            // Empty States
            if (allRelatives.isEmpty()) {
                item {
                    SilaEmptyState(
                        title = stringResource(R.string.home_empty_title),
                        description = stringResource(R.string.home_empty_desc),
                        icon = SilaIcons.Group,
                        primaryActionLabel = stringResource(R.string.home_empty_cta_contacts),
                        onPrimaryAction = { viewModel.launchContactPicker() },
                        secondaryActionLabel = stringResource(R.string.home_empty_cta_manual),
                        onSecondaryAction = { viewModel.openAddRelativeDialog() }
                    )
                }
            } else if (groupedByDegree.isEmpty()) {
                item {
                    SilaEmptyState(
                        title = stringResource(R.string.family_no_results_title),
                        description = stringResource(R.string.family_no_results_desc),
                        icon = SilaIcons.Search,
                        primaryActionLabel = stringResource(R.string.family_reset_filters),
                        onPrimaryAction = {
                            viewModel.searchQuery.value = ""
                            viewModel.selectedDegreeFilter.value = null
                        }
                    )
                }
            } else {
                // Grouped by RelationshipDegree
                groupedByDegree.forEach { (degree, groupList) ->
                    item(key = "degree_hdr_${degree.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = SilaTheme.spacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = degree.displayLabel(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = groupList.size.toString(),
                                style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(groupList, key = { "family_${it.id}" }) { relative ->
                        val status = viewModel.getRelativeStatus(relative)
                        SilaRelativeCard(
                            relative = relative,
                            status = status,
                            statusLabel = ContactActionUtils.formatStatusBadgeText(
                                relative, status, dueTodayText, overdueFormat, inDaysFormat, startWarmText, goodText
                            ),
                            callLabel = callLabel,
                            swipeCallLabel = swipeCallLabel,
                            swipeDoneLabel = swipeDoneLabel,
                            onClick = { viewModel.selectRelativeForDetail(relative) },
                            onCall = {
                                ContactActionUtils.openDialer(
                                    context,
                                    relative.phone,
                                    if (relative.phone.isBlank()) noPhoneError else dialError
                                )
                            },
                            onMarkConnected = {
                                viewModel.recordCommunication(relative.id, CommunicationType.CALL)
                            }
                        )
                    }
                }
            }
        }
    }
}

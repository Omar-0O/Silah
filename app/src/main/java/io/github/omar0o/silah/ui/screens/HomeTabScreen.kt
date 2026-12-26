package io.github.omar0o.silah.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.omar0o.silah.R
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaCard
import io.github.omar0o.silah.ui.components.SilaChip
import io.github.omar0o.silah.ui.components.SilaEmptyState
import io.github.omar0o.silah.ui.components.SilaHeroCard
import io.github.omar0o.silah.ui.components.SilaIcons
import io.github.omar0o.silah.ui.components.SilaRelativeCard
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.ui.theme.withTabularNumbers
import io.github.omar0o.silah.ui.util.ContactActionUtils
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import java.util.Calendar

private enum class HomeStatusFilter {
    ALL,
    TODAY,
    SOON,
    GOOD
}

/**
 * Figma 01–03 · Home Screen ("صلتك اليوم").
 * Calm, guilt-free prioritization with HeroCard (PARENTS first), weekly summary,
 * grouped sections, and swipe-to-call / swipe-to-connected with Undo.
 */
@Composable
fun HomeTabScreen(
    viewModel: RelativeViewModel,
    onOpenFamilyTab: () -> Unit = {}
) {
    val context = LocalContext.current
    val relatives by viewModel.relatives.collectAsState()
    val logs by viewModel.logs.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()
    val snoozedIds by viewModel.snoozedRelativeIds.collectAsState()

    var skippedHeroIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedFilter by remember { mutableStateOf(HomeStatusFilter.ALL) }

    val extended = SilaTheme.extendedColors

    val isMorning = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        hour in 4..11
    }
    val greetingText = when {
        isMorning && userName.isNotBlank() -> stringResource(R.string.greeting_morning_name, userName)
        isMorning -> stringResource(R.string.greeting_morning)
        userName.isNotBlank() -> stringResource(R.string.greeting_evening_name, userName)
        else -> stringResource(R.string.greeting_evening)
    }

    // Weekly encouragement calculation (distinct relatives contacted in last 7 days)
    val weekStartMillis = remember { System.currentTimeMillis() - (7 * 86_400_000L) }
    val weeklyContactedCount = remember(logs, weekStartMillis) {
        logs.filter { it.timestamp >= weekStartMillis }.map { it.relativeId }.toSet().size
    }
    val weeklyProgress = if (relatives.isNotEmpty()) {
        (weeklyContactedCount.toFloat() / relatives.size.toFloat()).coerceIn(0f, 1f)
    } else 0f

    // Precompute statuses & sort priority (PARENTS first, then OVERDUE/DUE_SOON/WARM)
    val statusMap = remember(relatives) {
        relatives.associate { it.id to viewModel.getRelativeStatus(it) }
    }
    val prioritizedCandidates = remember(relatives, statusMap, snoozedIds) {
        relatives
            .filter { r ->
                val s = statusMap[r.id] ?: RelativeStatus.WARM
                s != RelativeStatus.GOOD && r.id !in snoozedIds
            }
            .sortedWith(
                compareBy<Relative> {
                    when (it.relationshipDegree) {
                        RelationshipDegree.PARENTS -> 0
                        RelationshipDegree.SIBLINGS -> 1
                        RelationshipDegree.UNCLES_AUNTS -> 2
                        RelationshipDegree.EXTENDED_FAMILY -> 3
                        RelationshipDegree.OTHER -> 4
                    }
                }.thenBy {
                    when (statusMap[it.id]) {
                        RelativeStatus.OVERDUE -> 0
                        RelativeStatus.DUE_SOON -> 1
                        RelativeStatus.WARM -> 2
                        else -> 3
                    }
                }.thenBy { ContactActionUtils.daysUntilDue(it) }
            )
    }

    val heroRelative = remember(prioritizedCandidates, skippedHeroIds) {
        prioritizedCandidates.firstOrNull { it.id !in skippedHeroIds }
            ?: prioritizedCandidates.firstOrNull()
    }

    // Group list items cleanly excluding the active hero card when on ALL filter
    val listSource = remember(relatives, heroRelative, selectedFilter) {
        if (selectedFilter == HomeStatusFilter.ALL && heroRelative != null) {
            relatives.filter { it.id != heroRelative.id }
        } else {
            relatives
        }
    }

    val todayItems = remember(listSource, statusMap) {
        listSource.filter {
            val s = statusMap[it.id]
            s == RelativeStatus.OVERDUE || s == RelativeStatus.WARM
        }
    }
    val soonItems = remember(listSource, statusMap) {
        listSource.filter { statusMap[it.id] == RelativeStatus.DUE_SOON }
    }
    val goodItems = remember(listSource, statusMap) {
        listSource.filter { statusMap[it.id] == RelativeStatus.GOOD }
    }

    val nearestUpcomingDays = remember(relatives, statusMap) {
        relatives
            .filter { statusMap[it.id] == RelativeStatus.GOOD }
            .map { ContactActionUtils.daysUntilDue(it) }
            .filter { it > 0 }
            .minOrNull()
    }

    // Pre-resolved strings for safe usage inside lambdas (strict Lint LocalContextGetResourceValueCall)
    val dialError = stringResource(R.string.dial_error_toast)
    val noPhoneError = stringResource(R.string.no_phone_number_toast)
    val waError = stringResource(R.string.whatsapp_error_toast)
    val dueTodayText = stringResource(R.string.badge_due_today)
    val overdueFormat = stringResource(R.string.badge_overdue_days)
    val inDaysFormat = stringResource(R.string.badge_in_days)
    val startWarmText = stringResource(R.string.badge_start_warm)
    val goodText = stringResource(R.string.badge_good)
    val neverContactFormat = stringResource(R.string.home_hero_never_contacted)
    val lastContactFormat = stringResource(R.string.home_hero_last_contact)
    val notePrefixFormat = stringResource(R.string.home_hero_note_prefix)
    val snoozedFormat = stringResource(R.string.home_snoozed_toast)
    val callLabel = stringResource(R.string.home_action_call)
    val waLabel = stringResource(R.string.home_action_whatsapp)
    val quickMsgLabel = stringResource(R.string.home_action_quick_msg)
    val notNowLabel = stringResource(R.string.home_action_not_now)
    val remindTomorrowLabel = stringResource(R.string.home_action_remind_tomorrow)
    val swipeCallLabel = stringResource(R.string.home_swipe_call)
    val swipeDoneLabel = stringResource(R.string.home_swipe_done)

    LazyColumn(
        modifier = Modifier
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
        // 1. Top Bar: Greeting + Family Pill + Settings Icon
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenFamilyTab,
                        shape = SilaTheme.shapes.pill,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.xs + 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = SilaIcons.Group,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_family_pill, relatives.size),
                                style = MaterialTheme.typography.labelMedium
                                    .copy(fontWeight = FontWeight.Bold)
                                    .withTabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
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

        // 2. Headline & Positive Weekly Encouragement Ring/Summary
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                Text(
                    text = stringResource(R.string.home_headline),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (relatives.isNotEmpty()) {
                    Surface(
                        shape = SilaTheme.shapes.pill,
                        color = extended.statusGoodContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = { weeklyProgress },
                                    modifier = Modifier.size(20.dp),
                                    color = extended.statusGood,
                                    trackColor = extended.statusGood.copy(alpha = 0.18f),
                                    strokeWidth = 2.5.dp
                                )
                                Icon(
                                    imageVector = SilaIcons.Leaf,
                                    contentDescription = null,
                                    tint = extended.statusGood,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                            Text(
                                text = if (weeklyContactedCount > 0) {
                                    stringResource(
                                        R.string.home_weekly_summary,
                                        weeklyContactedCount,
                                        relatives.size
                                    )
                                } else {
                                    stringResource(R.string.home_weekly_summary_zero)
                                },
                                style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
                                color = extended.statusGood
                            )
                        }
                    }
                }
            }
        }

        // 3. Empty State / Hero Card / All-Good Card
        if (relatives.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(SilaTheme.spacing.sm))
                SilaEmptyState(
                    title = stringResource(R.string.home_empty_title),
                    description = stringResource(R.string.home_empty_desc),
                    icon = SilaIcons.Leaf,
                    primaryActionLabel = stringResource(R.string.home_empty_cta_contacts),
                    onPrimaryAction = { viewModel.launchContactPicker() },
                    secondaryActionLabel = stringResource(R.string.home_empty_cta_manual),
                    onSecondaryAction = { viewModel.openAddRelativeDialog() }
                )
            }
        } else {
            if (heroRelative != null) {
                item(key = "hero_${heroRelative.id}") {
                    SilaHeroCard(
                        relative = heroRelative,
                        eyebrowText = stringResource(R.string.home_hero_eyebrow),
                        subtitleText = ContactActionUtils.formatLastContactLine(
                            relative = heroRelative,
                            neverFormat = neverContactFormat,
                            lastContactFormat = lastContactFormat,
                            lang = lang
                        ),
                        callLabel = callLabel,
                        whatsAppLabel = waLabel,
                        quickMessageLabel = quickMsgLabel,
                        notNowLabel = notNowLabel,
                        remindTomorrowLabel = remindTomorrowLabel,
                        noteText = heroRelative.notes.takeIf { it.isNotBlank() }?.let {
                            String.format(notePrefixFormat, it)
                        },
                        onCardClick = { viewModel.selectRelativeForDetail(heroRelative) },
                        onCall = {
                            ContactActionUtils.openDialer(
                                context = context,
                                phone = heroRelative.phone,
                                errorMessage = if (heroRelative.phone.isBlank()) noPhoneError else dialError
                            )
                        },
                        onWhatsApp = {
                            ContactActionUtils.openWhatsApp(
                                context = context,
                                phone = heroRelative.phone,
                                errorMessage = waError
                            )
                        },
                        onQuickMessage = {
                            viewModel.openSheet(RelativeSheetState.QuickMessagePicker(heroRelative.id))
                        },
                        onNotNow = {
                            val nextSet = skippedHeroIds + heroRelative.id
                            skippedHeroIds = if (nextSet.size >= prioritizedCandidates.size) emptySet() else nextSet
                        },
                        onRemindTomorrow = {
                            viewModel.snoozeRelativeTomorrow(heroRelative)
                            Toast.makeText(
                                context,
                                String.format(snoozedFormat, heroRelative.name),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            } else {
                item(key = "all_good_card") {
                    SilaCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = SilaTheme.spacing.md),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.md)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(extended.statusGoodContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = SilaIcons.Leaf,
                                    contentDescription = null,
                                    tint = extended.statusGood,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.home_all_good_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (nearestUpcomingDays != null) {
                                    stringResource(R.string.home_all_good_desc, nearestUpcomingDays)
                                } else {
                                    stringResource(R.string.home_all_good_desc_simple)
                                },
                                style = MaterialTheme.typography.bodyMedium.withTabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            SilaButton(
                                text = stringResource(R.string.home_view_family),
                                onClick = onOpenFamilyTab,
                                style = SilaButtonStyle.Tonal,
                                size = SilaButtonSize.Large
                            )
                        }
                    }
                }
            }

            // 4. Filter Chips + Add Relative action
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_section_upcoming),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = { viewModel.openAddRelativeDialog() }) {
                        Icon(
                            imageVector = SilaIcons.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = stringResource(R.string.home_add_person),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)) {
                    item {
                        SilaChip(
                            label = stringResource(R.string.home_filter_all),
                            selected = selectedFilter == HomeStatusFilter.ALL,
                            onClick = { selectedFilter = HomeStatusFilter.ALL }
                        )
                    }
                    item {
                        SilaChip(
                            label = stringResource(R.string.home_section_today),
                            selected = selectedFilter == HomeStatusFilter.TODAY,
                            onClick = { selectedFilter = HomeStatusFilter.TODAY }
                        )
                    }
                    item {
                        SilaChip(
                            label = stringResource(R.string.home_section_soon),
                            selected = selectedFilter == HomeStatusFilter.SOON,
                            onClick = { selectedFilter = HomeStatusFilter.SOON }
                        )
                    }
                    item {
                        SilaChip(
                            label = stringResource(R.string.home_section_good),
                            selected = selectedFilter == HomeStatusFilter.GOOD,
                            onClick = { selectedFilter = HomeStatusFilter.GOOD }
                        )
                    }
                }
            }

            // 5. Grouped Relative Sections (اليوم / قريباً / بخير)
            val showToday = selectedFilter == HomeStatusFilter.ALL || selectedFilter == HomeStatusFilter.TODAY
            val showSoon = selectedFilter == HomeStatusFilter.ALL || selectedFilter == HomeStatusFilter.SOON
            val showGood = selectedFilter == HomeStatusFilter.ALL || selectedFilter == HomeStatusFilter.GOOD

            if (showToday && todayItems.isNotEmpty()) {
                item(key = "hdr_today") {
                    SectionLabel(stringResource(R.string.home_section_today), todayItems.size)
                }
                items(todayItems, key = { "today_${it.id}" }) { relative ->
                    val status = statusMap[relative.id] ?: RelativeStatus.WARM
                    SilaRelativeCard(
                        relative = relative,
                        status = status,
                        statusLabel = ContactActionUtils.formatStatusBadgeText(
                            relative, status, dueTodayText, overdueFormat, inDaysFormat, startWarmText, goodText
                        ),
                        callLabel = callLabel,
                        swipeCallLabel = swipeCallLabel,
                        swipeDoneLabel = swipeDoneLabel,
                        subtitleOverride = relative.relationshipDegree.displayLabel(lang),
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

            if (showSoon && soonItems.isNotEmpty()) {
                item(key = "hdr_soon") {
                    SectionLabel(stringResource(R.string.home_section_soon), soonItems.size)
                }
                items(soonItems, key = { "soon_${it.id}" }) { relative ->
                    val status = statusMap[relative.id] ?: RelativeStatus.DUE_SOON
                    SilaRelativeCard(
                        relative = relative,
                        status = status,
                        statusLabel = ContactActionUtils.formatStatusBadgeText(
                            relative, status, dueTodayText, overdueFormat, inDaysFormat, startWarmText, goodText
                        ),
                        callLabel = callLabel,
                        swipeCallLabel = swipeCallLabel,
                        swipeDoneLabel = swipeDoneLabel,
                        subtitleOverride = relative.relationshipDegree.displayLabel(lang),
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

            if (showGood && goodItems.isNotEmpty()) {
                item(key = "hdr_good") {
                    SectionLabel(stringResource(R.string.home_section_good), goodItems.size)
                }
                items(goodItems, key = { "good_${it.id}" }) { relative ->
                    val status = statusMap[relative.id] ?: RelativeStatus.GOOD
                    SilaRelativeCard(
                        relative = relative,
                        status = status,
                        statusLabel = ContactActionUtils.formatStatusBadgeText(
                            relative, status, dueTodayText, overdueFormat, inDaysFormat, startWarmText, goodText
                        ),
                        callLabel = callLabel,
                        swipeCallLabel = swipeCallLabel,
                        swipeDoneLabel = swipeDoneLabel,
                        subtitleOverride = relative.relationshipDegree.displayLabel(lang),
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

@Composable
private fun SectionLabel(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = SilaTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

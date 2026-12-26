package io.github.omar0o.silah.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.omar0o.silah.R
import io.github.omar0o.silah.core.util.DateUtils
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.ui.components.CallLogBadge
import io.github.omar0o.silah.ui.components.SilaButton
import io.github.omar0o.silah.ui.components.SilaButtonSize
import io.github.omar0o.silah.ui.components.SilaButtonStyle
import io.github.omar0o.silah.ui.components.SilaCard
import io.github.omar0o.silah.ui.components.SilaFloatingNavigationBar
import io.github.omar0o.silah.ui.components.SilaTab
import io.github.omar0o.silah.ui.components.rememberSilaNavBarScrollState
import io.github.omar0o.silah.ui.dialogs.AddEditRelativeDialog
import io.github.omar0o.silah.ui.dialogs.FilterSortBottomSheet
import io.github.omar0o.silah.ui.dialogs.ImportContactsDialog
import io.github.omar0o.silah.ui.dialogs.KinshipCheckInDialog
import io.github.omar0o.silah.ui.dialogs.MilestoneDialog
import io.github.omar0o.silah.ui.dialogs.QuickMessageBottomSheet
import io.github.omar0o.silah.ui.dialogs.RecordLogBottomSheet
import io.github.omar0o.silah.ui.dialogs.SettingsDialog
import io.github.omar0o.silah.ui.dialogs.SupportSilaDialog
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

// Helper: pick the right string based on language
fun String.ifEn(lang: String, en: String): String = if (lang == "en") en else this

// ── App Navigation (Splash → Onboarding → Main via Navigation Compose) ───────────
@Composable
fun AppNavigation(viewModel: RelativeViewModel) {
    io.github.omar0o.silah.core.navigation.SilaNavGraph(viewModel = viewModel)
}

// ── Main Dashboard Screen with 3-Destination Floating Nav Bar ─────────────────
@Composable
fun MainDashboardScreen(
    viewModel: RelativeViewModel,
    onReplayOnboarding: () -> Unit = {}
) {
    val sheetState by viewModel.sheetState.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val relatives by viewModel.relatives.collectAsState()
    val logs by viewModel.logs.collectAsState()
    val pendingNotifiedRelatives by viewModel.pendingNotifiedRelatives.collectAsState()
    val appFirstLaunchTime by viewModel.appFirstLaunchTime.collectAsState()
    val lastUndoable by viewModel.lastUndoableCommunication.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkPendingNotifiedRelatives()
    }

    val layoutDirection = if (selectedLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    var selectedTab by remember { mutableStateOf(SilaTab.HOME) }

    val dueCount by remember {
        derivedStateOf {
            relatives.count { r ->
                val diffDays = if (r.lastContactDate == 0L) Int.MAX_VALUE
                else ((System.currentTimeMillis() - r.lastContactDate) / 86_400_000L).toInt()
                diffDays >= r.contactIntervalDays
            }
        }
    }

    val navBarScrollState = rememberSilaNavBarScrollState()
    val hazeState = rememberHazeState()
    val snackbarHostState = remember { SnackbarHostState() }

    val undoLabel = stringResource(R.string.snackbar_undo)
    val loggedGeneric = stringResource(R.string.snackbar_contact_logged_generic)
    val loggedFormat = stringResource(R.string.snackbar_contact_logged)

    // Global Undo Snackbar for swipe-to-connected and communication logging
    LaunchedEffect(lastUndoable) {
        val token = lastUndoable ?: return@LaunchedEffect
        val relativeName = relatives.find { it.id == token.relativeId }?.name
        val message = if (!relativeName.isNullOrBlank()) {
            String.format(loggedFormat, relativeName)
        } else {
            loggedGeneric
        }
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoLastCommunication()
        } else {
            viewModel.clearUndoableCommunication()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(navBarScrollState.nestedScrollConnection)
                    .hazeSource(state = hazeState)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(tween(200)) + slideInHorizontally { w ->
                            if (targetState.ordinal > initialState.ordinal) w / 8 else -w / 8
                        }).togetherWith(
                            fadeOut(tween(160)) + slideOutHorizontally { w ->
                                if (targetState.ordinal > initialState.ordinal) -w / 8 else w / 8
                            }
                        )
                    },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        SilaTab.HOME -> HomeTabScreen(
                            viewModel = viewModel,
                            onOpenFamilyTab = { selectedTab = SilaTab.FAMILY }
                        )
                        SilaTab.FAMILY -> RelativesTabScreen(viewModel = viewModel)
                        SilaTab.MEMORIES -> MemoriesTabScreen(viewModel = viewModel)
                    }
                }
            }

            // Global Undo Snackbar positioned cleanly above floating nav bar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = SilaTheme.spacing.lg, end = SilaTheme.spacing.lg)
            )

            // Floating Navigation Bar (3 Destinations)
            SilaFloatingNavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                lang = selectedLanguage,
                dueCount = dueCount,
                scrollState = navBarScrollState,
                hazeState = hazeState
            )

            // ── Unified Global Sheets & Dialogs ──────────────────────────────
            when (val currentSheet = sheetState) {
                RelativeSheetState.Closed,
                is RelativeSheetState.QuickActions,
                is RelativeSheetState.SetReminder,
                is RelativeSheetState.QrShare,
                is RelativeSheetState.ConfirmDelete -> Unit

                is RelativeSheetState.AddEditRelative -> {
                    val target = currentSheet.relativeId?.let { id -> relatives.find { it.id == id } }
                    AddEditRelativeDialog(
                        viewModel = viewModel,
                        relativeToEdit = target,
                        onDismiss = { viewModel.closeSheet() }
                    )
                }

                is RelativeSheetState.QuickMessagePicker -> {
                    relatives.find { it.id == currentSheet.relativeId }?.let { target ->
                        QuickMessageBottomSheet(
                            relative = target,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                }

                RelativeSheetState.FilterSort -> {
                    FilterSortBottomSheet(
                        viewModel = viewModel,
                        onDismiss = { viewModel.closeSheet() }
                    )
                }

                RelativeSheetState.Settings -> {
                    SettingsDialog(
                        viewModel = viewModel,
                        onDismiss = { viewModel.closeSheet() },
                        onReplayOnboarding = onReplayOnboarding
                    )
                }

                RelativeSheetState.ImportContacts -> {
                    ImportContactsDialog(
                        viewModel = viewModel,
                        onDismiss = { viewModel.closeSheet() }
                    )
                }

                is RelativeSheetState.RecordLog -> {
                    relatives.find { it.id == currentSheet.relativeId }?.let { target ->
                        RecordLogBottomSheet(
                            relative = target,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                }

                is RelativeSheetState.LogsHistory -> {
                    relatives.find { it.id == currentSheet.relativeId }?.let { target ->
                        LogsHistoryDialog(
                            relative = target,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                }

                RelativeSheetState.SupportSila -> {
                    val contactedCount = relatives.count { it.lastContactDate > 0 }
                    val firstLaunch = if (appFirstLaunchTime > 0L) appFirstLaunchTime else System.currentTimeMillis()
                    val daysUsingApp = TimeUnit.MILLISECONDS.toDays(
                        (System.currentTimeMillis() - firstLaunch).coerceAtLeast(0L)
                    )
                    SupportSilaDialog(
                        contactedCount = contactedCount,
                        interactionCount = logs.size,
                        daysUsingApp = daysUsingApp,
                        lang = selectedLanguage,
                        onDismiss = { viewModel.closeSheet() }
                    )
                }

                is RelativeSheetState.Milestone -> {
                    MilestoneDialog(
                        milestoneCount = currentSheet.milestoneCount,
                        onSupportClick = { viewModel.openSheet(RelativeSheetState.SupportSila) },
                        onDismiss = { viewModel.closeSheet() }
                    )
                }

                RelativeSheetState.KinshipCheckIn -> {
                    if (pendingNotifiedRelatives.isNotEmpty()) {
                        KinshipCheckInDialog(
                            relatives = pendingNotifiedRelatives,
                            viewModel = viewModel,
                            onDismiss = { viewModel.dismissKinshipCheckInDialog() }
                        )
                    }
                }
            }
        }
    }
}

// ── Logs History Dialog (Design System v2.1) ──────────────────────────────────
@Composable
fun LogsHistoryDialog(
    relative: Relative,
    viewModel: RelativeViewModel,
    onDismiss: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val layoutDirection = if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    val relativeLogs by remember(relative.id) {
        viewModel.getLogsForRelative(relative.id)
    }.collectAsState(initial = emptyList())
    val dateLocale = if (lang == "en") Locale.ENGLISH else Locale.forLanguageTag("ar")
    val dateFormat = remember(lang) { SimpleDateFormat("yyyy/MM/dd - hh:mm a", dateLocale) }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Surface(
                shape = SilaTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
            ) {
                Column(modifier = Modifier.padding(SilaTheme.spacing.xl)) {
                    Text(
                        text = stringResource(R.string.relative_comm_log_title, relative.name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(SilaTheme.spacing.md))

                    if (relativeLogs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_comm_recorded_relative),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(SilaTheme.spacing.sm)
                        ) {
                            items(relativeLogs, key = { it.id }) { log ->
                                SilaCard(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CallLogBadge(logType = log.type, lang = lang)
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = DateUtils.formatRelativeTimeExact(log.timestamp),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = dateFormat.format(Date(log.timestamp)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (log.notes.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(SilaTheme.spacing.xs))
                                        Text(
                                            text = log.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SilaTheme.spacing.md))
                    SilaButton(
                        text = stringResource(R.string.close),
                        onClick = onDismiss,
                        style = SilaButtonStyle.Primary,
                        size = SilaButtonSize.Small,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

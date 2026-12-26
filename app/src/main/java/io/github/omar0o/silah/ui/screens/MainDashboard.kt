package io.github.omar0o.silah.ui.screens

import android.annotation.SuppressLint
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.ui.components.CallLogBadge
import io.github.omar0o.silah.ui.dialogs.AddEditRelativeDialog
import io.github.omar0o.silah.ui.dialogs.ImportContactsDialog
import io.github.omar0o.silah.ui.dialogs.KinshipCheckInDialog
import io.github.omar0o.silah.ui.dialogs.MilestoneDialog
import io.github.omar0o.silah.ui.dialogs.RecordLogBottomSheet
import io.github.omar0o.silah.ui.dialogs.SettingsDialog
import io.github.omar0o.silah.ui.dialogs.SupportSilaDialog
import io.github.omar0o.silah.ui.theme.PrimaryGreen
import io.github.omar0o.silah.ui.theme.SoftGold
import io.github.omar0o.silah.core.util.DateUtils
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.ui.input.nestedscroll.nestedScroll
import io.github.omar0o.silah.ui.components.SilaFloatingNavigationBar
import io.github.omar0o.silah.ui.components.SilaNavBarScrollState
import io.github.omar0o.silah.ui.components.rememberSilaNavBarScrollState
import io.github.omar0o.silah.ui.components.SilaTab
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.ui.res.stringResource
import io.github.omar0o.silah.R
import dev.chrisbanes.haze.hazeSource

// Helper: pick the right string based on language
fun String.ifEn(lang: String, en: String): String = if (lang == "en") en else this

// ── App Navigation (Splash → Onboarding → Main via Navigation Compose) ───────────
@Composable
fun AppNavigation(viewModel: RelativeViewModel) {
    io.github.omar0o.silah.core.navigation.SilaNavGraph(viewModel = viewModel)
}

// ── Main Dashboard Screen with Bottom Nav ────────────────────────────────────
@Composable
fun MainDashboardScreen(
    viewModel: RelativeViewModel,
    onReplayOnboarding: () -> Unit = {}
) {
    val sheetState by viewModel.sheetState.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val relatives by viewModel.relatives.collectAsState()
    val pendingNotifiedRelatives by viewModel.pendingNotifiedRelatives.collectAsState()
    val appFirstLaunchTime by viewModel.appFirstLaunchTime.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkPendingNotifiedRelatives()
    }

    val userName by viewModel.userName.collectAsState()
    val userPhotoPath by viewModel.userPhotoPath.collectAsState()
    val userPhotoTimestamp by viewModel.userPhotoTimestamp.collectAsState()
    val userAvatarId by viewModel.userAvatarId.collectAsState()

    val layoutDirection = if (selectedLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl

    // Current selected tab
    var selectedTab by remember { mutableStateOf(SilaTab.DASHBOARD) }

    // Due relatives count for badge
    val dueCount by remember {
        derivedStateOf {
            relatives.count { r ->
                val diffDays = if (r.lastContactDate == 0L) Int.MAX_VALUE
                               else ((System.currentTimeMillis() - r.lastContactDate) / 86400000).toInt()
                diffDays >= r.contactIntervalDays
            }
        }
    }

    val navBarScrollState = rememberSilaNavBarScrollState()
    val hazeState = rememberHazeState()

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Tab Content with nested scroll connection for responsive navbar + hazeSource for background blur
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(navBarScrollState.nestedScrollConnection)
                    .hazeSource(state = hazeState)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInHorizontally { w ->
                            if (targetState.ordinal > initialState.ordinal) w / 6 else -w / 6
                        }).togetherWith(
                            fadeOut(tween(180)) + slideOutHorizontally { w ->
                                if (targetState.ordinal > initialState.ordinal) -w / 6 else w / 6
                            }
                        )
                    },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        SilaTab.DASHBOARD -> HomeTabScreen(viewModel = viewModel)
                        SilaTab.RELATIVES -> RelativesTabScreen(viewModel = viewModel)
                        SilaTab.PROFILE   -> ProfileTabScreen(
                            viewModel = viewModel,
                            onReplayOnboarding = onReplayOnboarding
                        )
                    }
                }
            }

            // Floating Navigation Bar overlaid at bottom center with blur effect
            SilaFloatingNavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                },
                lang = selectedLanguage,
                dueCount = dueCount,
                userPhotoPath = userPhotoPath,
                userName = userName,
                userPhotoTimestamp = userPhotoTimestamp,
                userAvatarId = userAvatarId,
                scrollState = navBarScrollState,
                hazeState = hazeState
            )

            // ── Global Dialogs & Bottom Sheets (Unified RelativeSheetState) ──
            val logs by viewModel.logs.collectAsState()
            when (val currentSheet = sheetState) {
                RelativeSheetState.Closed,
                is RelativeSheetState.QuickActions,
                is RelativeSheetState.QuickMessagePicker,
                is RelativeSheetState.SetReminder,
                is RelativeSheetState.QrShare,
                RelativeSheetState.FilterSort,
                is RelativeSheetState.ConfirmDelete -> Unit

                is RelativeSheetState.AddEditRelative -> {
                    val target = currentSheet.relativeId?.let { id -> relatives.find { it.id == id } }
                    AddEditRelativeDialog(
                        viewModel = viewModel,
                        relativeToEdit = target,
                        onDismiss = { viewModel.closeSheet() }
                    )
                }

                RelativeSheetState.Settings -> {
                    SettingsDialog(
                        viewModel = viewModel,
                        onDismiss = { viewModel.closeSheet() }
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
                    val daysUsingApp = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(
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


// ── Logs History Dialog ───────────────────────────────────────────────────────
@Composable
fun LogsHistoryDialog(
    relative: Relative,
    viewModel: RelativeViewModel,
    onDismiss: () -> Unit
) {
    val logs by viewModel.logs.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()
    val layoutDirection = if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    // BUG-10 Fix: collect only this relative's logs directly — avoids loading all logs into memory
    val relativeLogs by remember(relative.id) {
        viewModel.getLogsForRelative(relative.id)
    }.collectAsState(initial = emptyList())
    val dateLocale = if (lang == "en") Locale.ENGLISH else Locale.forLanguageTag("ar")
    val dateFormat = remember(lang) { SimpleDateFormat("yyyy/MM/dd - hh:mm a", dateLocale) }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
            ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(R.string.relative_comm_log_title, relative.name),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (relativeLogs.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_comm_recorded_relative),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(relativeLogs, key = { it.id }) { log ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CallLogBadge(logType = log.type, lang = lang)
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = DateUtils.formatRelativeTimeExact(log.timestamp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = dateFormat.format(Date(log.timestamp)),
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                    if (log.notes.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = log.notes,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftGold,
                        contentColor = Color(0xFF141816)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(stringResource(R.string.close), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
}

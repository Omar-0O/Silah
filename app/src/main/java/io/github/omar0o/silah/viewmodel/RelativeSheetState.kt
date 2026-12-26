package io.github.omar0o.silah.viewmodel

/**
 * Single source of truth for all dialogs and bottom sheets triggered from the main flow.
 */
sealed interface RelativeSheetState {
    data object Closed : RelativeSheetState
    data class QuickActions(val relativeId: Int) : RelativeSheetState
    data class AddEditRelative(val relativeId: Int? = null) : RelativeSheetState
    data class QuickMessagePicker(val relativeId: Int) : RelativeSheetState
    data class RecordLog(val relativeId: Int) : RelativeSheetState
    data class LogsHistory(val relativeId: Int) : RelativeSheetState
    data class SetReminder(val relativeId: Int) : RelativeSheetState
    data class QrShare(val relativeId: Int) : RelativeSheetState
    data object Settings : RelativeSheetState
    data object SupportSila : RelativeSheetState
    data object ImportContacts : RelativeSheetState
    data object FilterSort : RelativeSheetState
    data class ConfirmDelete(val relativeId: Int) : RelativeSheetState
    data class Milestone(val milestoneCount: Int) : RelativeSheetState
    data object KinshipCheckIn : RelativeSheetState
}

package io.github.omar0o.silah.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.omar0o.silah.core.platform.WidgetUpdater
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.RelativeRepository
import io.github.omar0o.silah.data.model.CommunicationType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RelativeDetailViewModel @Inject constructor(
    private val repository: RelativeRepository,
    private val widgetUpdater: WidgetUpdater
) : ViewModel() {

    val selectedRelativeForDetail = MutableStateFlow<Relative?>(null)

    fun selectRelative(relative: Relative) {
        selectedRelativeForDetail.value = relative
    }

    fun clearSelectedRelative() {
        selectedRelativeForDetail.value = null
    }

    fun getLogsForRelative(relativeId: Int): Flow<List<CommunicationLog>> =
        repository.getLogsForRelative(relativeId)

    fun recordCommunication(
        relativeId: Int,
        type: CommunicationType,
        notes: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordCommunication(
                relativeId = relativeId,
                type = type,
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            widgetUpdater.refreshWidgets()
        }
    }
}

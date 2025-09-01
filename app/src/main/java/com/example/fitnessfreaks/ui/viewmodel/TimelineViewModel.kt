package com.example.fitnessfreaks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnessfreaks.data.model.FitnessTimeline
import com.example.fitnessfreaks.data.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TimelineViewModel(private val repository: FitnessRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState

    private val _timelineEntries = MutableStateFlow<List<FitnessTimeline>>(emptyList())
    val timelineEntries: StateFlow<List<FitnessTimeline>> = _timelineEntries

    fun loadTimelineForUser(userId: Long) {
        viewModelScope.launch {
            repository.getTimelineForUser(userId).collect { entries ->
                _timelineEntries.value = entries
            }
        }
    }

    fun addTimelineEntry(
        userId: Long,
        title: String,
        description: String,
        imageUrl: String?,
        weight: Float?,
        measurements: String?,
        date: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val entry = FitnessTimeline(
                userId = userId,
                title = title,
                description = description,
                imageUrl = imageUrl,
                weight = weight,
                measurements = measurements,
                date = date
            )

            repository.addTimelineEntry(entry).fold(
                onSuccess = { entryId ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Timeline entry added successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to add timeline entry"
                    )
                }
            )
        }
    }

    fun updateTimelineEntry(entry: FitnessTimeline) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            repository.updateTimelineEntry(entry).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Timeline entry updated successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to update timeline entry"
                    )
                }
            )
        }
    }

    fun deleteTimelineEntry(entry: FitnessTimeline) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            repository.deleteTimelineEntry(entry).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Timeline entry deleted successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to delete timeline entry"
                    )
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
}

data class TimelineUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

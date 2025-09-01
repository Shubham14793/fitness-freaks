package com.example.fitnessfreaks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnessfreaks.data.model.FitnessPath
import com.example.fitnessfreaks.data.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FitnessPathViewModel(private val repository: FitnessRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(FitnessPathUiState())
    val uiState: StateFlow<FitnessPathUiState> = _uiState

    private val _currentStep = MutableStateFlow(1)
    val currentStep: StateFlow<Int> = _currentStep

    // Step 1 data
    private val _personalInfo = MutableStateFlow(PersonalInfo())
    val personalInfo: StateFlow<PersonalInfo> = _personalInfo

    // Step 2 data
    private val _workoutPlan = MutableStateFlow(WorkoutPlanInfo())
    val workoutPlan: StateFlow<WorkoutPlanInfo> = _workoutPlan

    fun updatePersonalInfo(
        height: Float,
        weight: Float,
        age: Int,
        medicalConditions: String,
        fitnessGoals: List<String>
    ) {
        _personalInfo.value = _personalInfo.value.copy(
            height = height,
            weight = weight,
            age = age,
            medicalConditions = medicalConditions,
            fitnessGoals = fitnessGoals
        )
    }

    fun updateWorkoutPlan(
        workoutDaysPerWeek: Int,
        hoursPerDay: Float,
        additionalInfo: String
    ) {
        _workoutPlan.value = _workoutPlan.value.copy(
            workoutDaysPerWeek = workoutDaysPerWeek,
            hoursPerDay = hoursPerDay,
            additionalInfo = additionalInfo
        )
    }

    fun nextStep() {
        if (_currentStep.value < 3) {
            _currentStep.value = _currentStep.value + 1
        }
    }

    fun previousStep() {
        if (_currentStep.value > 1) {
            _currentStep.value = _currentStep.value - 1
        }
    }

    fun submitFitnessPath(userId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val fitnessPath = FitnessPath(
                userId = userId,
                height = _personalInfo.value.height,
                weight = _personalInfo.value.weight,
                age = _personalInfo.value.age,
                medicalConditions = _personalInfo.value.medicalConditions,
                fitnessGoals = _personalInfo.value.fitnessGoals,
                workoutDaysPerWeek = _workoutPlan.value.workoutDaysPerWeek,
                hoursPerDay = _workoutPlan.value.hoursPerDay,
                startDate = getCurrentWeekStartDate()
            )

            repository.createFitnessPath(fitnessPath).fold(
                onSuccess = { pathId ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        fitnessPathId = pathId
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to create fitness path"
                    )
                }
            )
        }
    }

    fun loadFitnessPathsForUser(userId: Long) {
        viewModelScope.launch {
            repository.getFitnessPathsForUser(userId).collect { paths ->
                _uiState.value = _uiState.value.copy(fitnessPathHistory = paths)
            }
        }
    }

    private fun getCurrentWeekStartDate(): String {
        // Get the start of current week (Sunday)
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.SUNDAY)
        val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return format.format(calendar.time)
    }

    fun resetJourney() {
        _currentStep.value = 1
        _personalInfo.value = PersonalInfo()
        _workoutPlan.value = WorkoutPlanInfo()
        _uiState.value = FitnessPathUiState()
    }
}

data class FitnessPathUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val fitnessPathId: Long? = null,
    val fitnessPathHistory: List<FitnessPath> = emptyList()
)

data class PersonalInfo(
    val height: Float = 0f,
    val weight: Float = 0f,
    val age: Int = 0,
    val medicalConditions: String = "",
    val fitnessGoals: List<String> = emptyList()
)

data class WorkoutPlanInfo(
    val workoutDaysPerWeek: Int = 3,
    val hoursPerDay: Float = 1f,
    val additionalInfo: String = ""
)

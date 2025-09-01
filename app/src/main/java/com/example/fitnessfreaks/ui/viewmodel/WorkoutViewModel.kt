package com.example.fitnessfreaks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnessfreaks.data.model.*
import com.example.fitnessfreaks.data.repository.FitnessRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WorkoutViewModel(private val repository: FitnessRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises

    private val _workoutPlans = MutableStateFlow<List<WorkoutPlan>>(emptyList())
    val workoutPlans: StateFlow<List<WorkoutPlan>> = _workoutPlans

    private val _selectedDay = MutableStateFlow(1)
    val selectedDay: StateFlow<Int> = _selectedDay

    fun loadExercises() {
        viewModelScope.launch {
            repository.getAllExercises().collect { exerciseList ->
                _exercises.value = exerciseList
            }
        }
    }

    fun loadWorkoutPlans(fitnessPathId: Long) {
        viewModelScope.launch {
            repository.getWorkoutPlansForPath(fitnessPathId).collect { plans ->
                _workoutPlans.value = plans
            }
        }
    }

    fun generateWorkoutPlan(fitnessPath: FitnessPath) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val workoutPlans = createWeeklyWorkoutPlan(fitnessPath)

            workoutPlans.forEach { plan ->
                repository.createWorkoutPlan(plan)
            }

            _uiState.value = _uiState.value.copy(isLoading = false, isWorkoutGenerated = true)
        }
    }

    private fun createWeeklyWorkoutPlan(fitnessPath: FitnessPath): List<WorkoutPlan> {
        val plans = mutableListOf<WorkoutPlan>()
        val workoutDays = fitnessPath.workoutDaysPerWeek
        val exercisesPerDay = getExercisesPerDay(fitnessPath.fitnessGoals)

        // Create workout for each day of the week based on selected days
        val dayPattern = getDayPattern(workoutDays)

        dayPattern.forEachIndexed { index, isWorkoutDay ->
            if (isWorkoutDay) {
                val dayExercises = selectExercisesForDay(index + 1, exercisesPerDay, fitnessPath.fitnessGoals)
                val plan = WorkoutPlan(
                    fitnessPathId = fitnessPath.id,
                    dayOfWeek = index + 1,
                    exercises = dayExercises,
                    totalDuration = calculateTotalDuration(dayExercises)
                )
                plans.add(plan)
            }
        }

        return plans
    }

    private fun getDayPattern(workoutDays: Int): List<Boolean> {
        return when (workoutDays) {
            3 -> listOf(false, true, false, true, false, true, false) // Mon, Wed, Fri
            4 -> listOf(false, true, false, true, false, true, true) // Mon, Wed, Fri, Sat
            5 -> listOf(false, true, true, true, true, true, false) // Mon-Fri
            6 -> listOf(false, true, true, true, true, true, true) // Mon-Sat
            7 -> listOf(true, true, true, true, true, true, true) // All days
            else -> listOf(false, true, false, true, false, false, false) // Default: Mon, Wed
        }
    }

    private fun selectExercisesForDay(dayOfWeek: Int, exercisesPerDay: Int, goals: List<String>): List<WorkoutExercise> {
        val availableExercises = _exercises.value
        val dayExercises = mutableListOf<WorkoutExercise>()

        // Rotate body parts based on day
        val bodyPartFocus = when (dayOfWeek % 3) {
            1 -> "Chest" // Upper body push
            2 -> "Back" // Upper body pull
            0 -> "Legs" // Lower body
            else -> "Core"
        }

        val relevantExercises = availableExercises.filter {
            it.bodyPart == bodyPartFocus || it.bodyPart == "Core"
        }.take(exercisesPerDay)

        relevantExercises.forEach { exercise ->
            val workoutExercise = WorkoutExercise(
                exerciseId = exercise.id,
                sets = if (goals.contains("strength training")) 5 else 3,
                reps = if (goals.contains("strength training")) 5 else 12,
                restTime = if (goals.contains("strength training")) 120 else 60
            )
            dayExercises.add(workoutExercise)
        }

        return dayExercises
    }

    private fun getExercisesPerDay(goals: List<String>): Int {
        return when {
            goals.contains("muscle build") -> 6
            goals.contains("strength training") -> 5
            goals.contains("endurance training") -> 8
            else -> 4
        }
    }

    private fun calculateTotalDuration(exercises: List<WorkoutExercise>): Int {
        return exercises.sumOf { it.sets * (it.reps * 3 + it.restTime) } / 60 // Convert to minutes
    }

    fun markWorkoutCompleted(planId: Long) {
        viewModelScope.launch {
            repository.markWorkoutCompleted(planId).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Workout completed! Great job!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        error = error.message ?: "Failed to mark workout complete"
                    )
                }
            )
        }
    }

    fun searchExercises(query: String) {
        viewModelScope.launch {
            repository.searchExercises(query).collect { results ->
                _uiState.value = _uiState.value.copy(searchResults = results)
            }
        }
    }

    fun selectDay(day: Int) {
        _selectedDay.value = day
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
}

data class WorkoutUiState(
    val isLoading: Boolean = false,
    val isWorkoutGenerated: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val searchResults: List<Exercise> = emptyList()
)

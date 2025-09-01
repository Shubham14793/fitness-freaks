package com.example.fitnessfreaks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfreaks.data.model.User
import com.example.fitnessfreaks.ui.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    workoutViewModel: WorkoutViewModel,
    currentUser: User?,
    onNavigateBack: () -> Unit
) {
    val uiState by workoutViewModel.uiState.collectAsState()
    val workoutPlans by workoutViewModel.workoutPlans.collectAsState()
    val exercises by workoutViewModel.exercises.collectAsState()
    val selectedDay by workoutViewModel.selectedDay.collectAsState()

    // Load data when screen opens
    LaunchedEffect(Unit) {
        workoutViewModel.loadExercises()
        // TODO: Load workout plans for active fitness path when available
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "Workout Plan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = { /* Search exercises */ }) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Week Days Selector
        Text(
            text = "Select Day",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(getDaysOfWeek()) { day ->
                DayCard(
                    day = day,
                    isSelected = selectedDay == day.dayNumber,
                    onClick = { workoutViewModel.selectDay(day.dayNumber) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Today's Workout
        if (workoutPlans.isEmpty()) {
            NoWorkoutCard(
                onGenerateWorkout = {
                    // TODO: Generate workout plan when fitness path is available
                }
            )
        } else {
            val todaysPlan = workoutPlans.find { it.dayOfWeek == selectedDay }
            if (todaysPlan != null) {
                WorkoutPlanCard(
                    plan = todaysPlan,
                    exercises = exercises,
                    onMarkCompleted = { workoutViewModel.markWorkoutCompleted(todaysPlan.id) }
                )
            } else {
                RestDayCard()
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Exercise Library
        Text(
            text = "Exercise Library",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(exercises.take(5)) { exercise ->
                ExerciseCard(exercise = exercise)
            }

            if (exercises.size > 5) {
                item {
                    TextButton(
                        onClick = { /* Navigate to full exercise list */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View All Exercises")
                    }
                }
            }
        }

        // Success/Error messages
        uiState.successMessage?.let { message ->
            LaunchedEffect(message) {
                workoutViewModel.clearMessages()
            }
        }

        uiState.error?.let { error ->
            LaunchedEffect(error) {
                workoutViewModel.clearMessages()
            }
        }
    }
}

@Composable
private fun DayCard(
    day: DayInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(80.dp)
            .height(80.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.shortName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                       else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = day.date,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                       else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NoWorkoutCard(onGenerateWorkout: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No Workout Plan Yet",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Complete your fitness path to get a personalized workout plan",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onGenerateWorkout) {
                Text("Generate Workout Plan")
            }
        }
    }
}

@Composable
private fun WorkoutPlanCard(
    plan: com.example.fitnessfreaks.data.model.WorkoutPlan,
    exercises: List<com.example.fitnessfreaks.data.model.Exercise>,
    onMarkCompleted: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Workout",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (!plan.isCompleted) {
                    Button(onClick = onMarkCompleted) {
                        Text("Mark Complete")
                    }
                } else {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${plan.totalDuration} minutes",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            plan.exercises.forEach { workoutExercise ->
                val exercise = exercises.find { it.id == workoutExercise.exerciseId }
                exercise?.let {
                    ExerciseItemCard(
                        exercise = it,
                        sets = workoutExercise.sets,
                        reps = workoutExercise.reps,
                        restTime = workoutExercise.restTime
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun RestDayCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.SelfImprovement,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Rest Day",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )

            Text(
                text = "Recovery is just as important as training",
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun ExerciseCard(exercise: com.example.fitnessfreaks.data.model.Exercise) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { /* Navigate to exercise details */ }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exercise image placeholder
            Card(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${exercise.bodyPart} • ${exercise.difficulty}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Text(
                    text = "${exercise.caloriesBurned} cal/hour",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun ExerciseItemCard(
    exercise: com.example.fitnessfreaks.data.model.Exercise,
    sets: Int,
    reps: Int,
    restTime: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$sets sets × $reps reps",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Text(
                text = "${restTime}s rest",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private data class DayInfo(
    val dayNumber: Int,
    val shortName: String,
    val date: String
)

private fun getDaysOfWeek(): List<DayInfo> {
    val calendar = Calendar.getInstance()
    // Start from Sunday (1)
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)

    val days = mutableListOf<DayInfo>()
    val dayFormat = SimpleDateFormat("dd", Locale.getDefault())
    val dayNames = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    for (i in 1..7) {
        days.add(
            DayInfo(
                dayNumber = i,
                shortName = dayNames[i - 1],
                date = dayFormat.format(calendar.time)
            )
        )
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }

    return days
}

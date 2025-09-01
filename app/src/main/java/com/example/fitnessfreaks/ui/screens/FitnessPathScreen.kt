package com.example.fitnessfreaks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfreaks.data.model.User
import com.example.fitnessfreaks.ui.viewmodel.FitnessPathViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessPathScreen(
    fitnessPathViewModel: FitnessPathViewModel,
    currentUser: User?,
    onNavigateToWorkout: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentStep by fitnessPathViewModel.currentStep.collectAsState()
    val personalInfo by fitnessPathViewModel.personalInfo.collectAsState()
    val workoutPlan by fitnessPathViewModel.workoutPlan.collectAsState()
    val uiState by fitnessPathViewModel.uiState.collectAsState()

    // Handle success navigation
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onNavigateToWorkout()
        }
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
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "Path to Fitness",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress Indicator
        LinearProgressIndicator(
            progress = currentStep / 3f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Step $currentStep of 3",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Step Content
        when (currentStep) {
            1 -> PersonalInfoStep(
                personalInfo = personalInfo,
                onUpdatePersonalInfo = fitnessPathViewModel::updatePersonalInfo,
                onNext = fitnessPathViewModel::nextStep
            )
            2 -> WorkoutPlanStep(
                workoutPlan = workoutPlan,
                onUpdateWorkoutPlan = fitnessPathViewModel::updateWorkoutPlan,
                onNext = fitnessPathViewModel::nextStep,
                onBack = fitnessPathViewModel::previousStep
            )
            3 -> ReviewStep(
                personalInfo = personalInfo,
                workoutPlan = workoutPlan,
                isLoading = uiState.isLoading,
                error = uiState.error,
                onSubmit = { currentUser?.let { fitnessPathViewModel.submitFitnessPath(it.id) } },
                onBack = fitnessPathViewModel::previousStep
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalInfoStep(
    personalInfo: com.example.fitnessfreaks.ui.viewmodel.PersonalInfo,
    onUpdatePersonalInfo: (Float, Float, Int, String, List<String>) -> Unit,
    onNext: () -> Unit
) {
    var height by remember { mutableStateOf(personalInfo.height.toString()) }
    var weight by remember { mutableStateOf(personalInfo.weight.toString()) }
    var age by remember { mutableStateOf(personalInfo.age.toString()) }
    var medicalConditions by remember { mutableStateOf(personalInfo.medicalConditions) }
    var selectedGoals by remember { mutableStateOf(personalInfo.fitnessGoals.toSet()) }

    val fitnessGoals = listOf(
        "Weight Loss", "Muscle Build", "Strength Training",
        "Endurance Training", "Flexibility", "General Fitness"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Personal Information",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tell us about yourself to create a personalized plan",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = medicalConditions,
                onValueChange = { medicalConditions = it },
                label = { Text("Medical Conditions (Optional)") },
                placeholder = { Text("Any injuries, allergies, or health conditions?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }

        item {
            Text(
                text = "Fitness Goals",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Select all that apply",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        items(fitnessGoals) { goal ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selectedGoals.contains(goal),
                        onClick = {
                            selectedGoals = if (selectedGoals.contains(goal)) {
                                selectedGoals - goal
                            } else {
                                selectedGoals + goal
                            }
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = selectedGoals.contains(goal),
                    onCheckedChange = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = goal)
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onUpdatePersonalInfo(
                        height.toFloatOrNull() ?: 0f,
                        weight.toFloatOrNull() ?: 0f,
                        age.toIntOrNull() ?: 0,
                        medicalConditions,
                        selectedGoals.toList()
                    )
                    onNext()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = height.toFloatOrNull() != null &&
                         weight.toFloatOrNull() != null &&
                         age.toIntOrNull() != null &&
                         selectedGoals.isNotEmpty()
            ) {
                Text("Next Step")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkoutPlanStep(
    workoutPlan: com.example.fitnessfreaks.ui.viewmodel.WorkoutPlanInfo,
    onUpdateWorkoutPlan: (Int, Float, String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var workoutDays by remember { mutableStateOf(workoutPlan.workoutDaysPerWeek) }
    var hoursPerDay by remember { mutableStateOf(workoutPlan.hoursPerDay.toString()) }
    var additionalInfo by remember { mutableStateOf(workoutPlan.additionalInfo) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Workout Planning",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Let's plan your weekly workout schedule",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        item {
            Text(
                text = "How many days per week do you want to work out?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items((3..7).toList()) { days ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = workoutDays == days,
                                onClick = { workoutDays = days }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = workoutDays == days,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "$days days per week")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = hoursPerDay,
                onValueChange = { hoursPerDay = it },
                label = { Text("Hours per workout session") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("Recommended: 0.5 - 2.0 hours") }
            )
        }

        item {
            OutlinedTextField(
                value = additionalInfo,
                onValueChange = { additionalInfo = it },
                label = { Text("Additional Information (Optional)") },
                placeholder = { Text("Preferred workout time, equipment available, etc.") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Button(
                    onClick = {
                        onUpdateWorkoutPlan(
                            workoutDays,
                            hoursPerDay.toFloatOrNull() ?: 1f,
                            additionalInfo
                        )
                        onNext()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = hoursPerDay.toFloatOrNull() != null
                ) {
                    Text("Next Step")
                }
            }
        }
    }
}

@Composable
private fun ReviewStep(
    personalInfo: com.example.fitnessfreaks.ui.viewmodel.PersonalInfo,
    workoutPlan: com.example.fitnessfreaks.ui.viewmodel.WorkoutPlanInfo,
    isLoading: Boolean,
    error: String?,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Review Your Plan",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Review your information before creating your fitness path",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Personal Information",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Height: ${personalInfo.height} cm")
                    Text("Weight: ${personalInfo.weight} kg")
                    Text("Age: ${personalInfo.age}")
                    if (personalInfo.medicalConditions.isNotBlank()) {
                        Text("Medical Conditions: ${personalInfo.medicalConditions}")
                    }
                    Text("Goals: ${personalInfo.fitnessGoals.joinToString(", ")}")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Workout Plan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Workout Days: ${workoutPlan.workoutDaysPerWeek} per week")
                    Text("Duration: ${workoutPlan.hoursPerDay} hours per session")
                    if (workoutPlan.additionalInfo.isNotBlank()) {
                        Text("Additional Info: ${workoutPlan.additionalInfo}")
                    }
                }
            }
        }

        item {
            error?.let { errorMessage ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Button(
                    onClick = onSubmit,
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Create Fitness Path")
                    }
                }
            }
        }
    }
}

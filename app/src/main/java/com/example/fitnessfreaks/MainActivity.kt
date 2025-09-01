package com.example.fitnessfreaks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.fitnessfreaks.data.database.FitnessDatabase
import com.example.fitnessfreaks.data.repository.FitnessRepository
import com.example.fitnessfreaks.ui.navigation.FitnessNavigation
import com.example.fitnessfreaks.ui.theme.FitnessFreaksTheme
import com.example.fitnessfreaks.ui.viewmodel.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize database and repository
        val database = FitnessDatabase.getDatabase(this)
        val repository = FitnessRepository(
            userDao = database.userDao(),
            fitnessPathDao = database.fitnessPathDao(),
            exerciseDao = database.exerciseDao(),
            workoutPlanDao = database.workoutPlanDao(),
            fitnessTimelineDao = database.fitnessTimelineDao(),
            adminDao = database.adminDao()
        )

        // Initialize sample data
        CoroutineScope(Dispatchers.IO).launch {
            repository.initializeSampleData()
        }

        setContent {
            FitnessFreaksTheme {
                val navController = rememberNavController()

                // Create ViewModels with repository
                val authViewModel = AuthViewModel(repository)
                val fitnessPathViewModel = FitnessPathViewModel(repository)
                val workoutViewModel = WorkoutViewModel(repository)
                val timelineViewModel = TimelineViewModel(repository)
                val adminViewModel = AdminViewModel(repository)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FitnessNavigation(
                        navController = navController,
                        authViewModel = authViewModel,
                        fitnessPathViewModel = fitnessPathViewModel,
                        workoutViewModel = workoutViewModel,
                        timelineViewModel = timelineViewModel,
                        adminViewModel = adminViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

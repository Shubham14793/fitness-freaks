package com.example.fitnessfreaks.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fitness_paths")
data class FitnessPath(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val height: Float, // in cm
    val weight: Float, // in kg
    val age: Int,
    val medicalConditions: String,
    val fitnessGoals: List<String>,
    val workoutDaysPerWeek: Int,
    val hoursPerDay: Float,
    val startDate: String, // Weekly timestamp
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val instructions: String,
    val bodyPart: String,
    val equipment: String,
    val difficulty: String, // Beginner, Intermediate, Advanced
    val caloriesBurned: Int, // per hour
    val gifUrl: String? = null,
    val imageUrl: String? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "workout_plans")
data class WorkoutPlan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fitnessPathId: Long,
    val dayOfWeek: Int, // 1-7 (Sunday = 1)
    val exercises: List<WorkoutExercise>,
    val totalDuration: Int, // in minutes
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

data class WorkoutExercise(
    val exerciseId: Long,
    val sets: Int,
    val reps: Int,
    val weight: Float = 0f,
    val duration: Int = 0, // in seconds for time-based exercises
    val restTime: Int = 60 // in seconds
)

@Entity(tableName = "fitness_timeline")
data class FitnessTimeline(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val weight: Float? = null,
    val measurements: String? = null, // JSON string of body measurements
    val date: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_users")
data class AdminUser(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val password: String,
    val role: String = "ADMIN",
    val isActive: Boolean = true
)

@Entity(tableName = "app_content")
data class AppContent(
    @PrimaryKey
    val key: String,
    val value: String,
    val type: String, // TEXT, HTML, JSON
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscription_packages")
data class SubscriptionPackage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val price: Float,
    val durationDays: Int,
    val features: List<String>,
    val isActive: Boolean = true
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey
    val code: String,
    val discountPercentage: Float,
    val maxDiscount: Float,
    val minAmount: Float,
    val validFrom: String,
    val validTo: String,
    val usageLimit: Int,
    val usedCount: Int = 0,
    val isActive: Boolean = true
)

package com.example.fitnessfreaks.data.repository

import com.example.fitnessfreaks.data.database.*
import com.example.fitnessfreaks.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FitnessRepository(
    private val userDao: UserDao,
    private val fitnessPathDao: FitnessPathDao,
    private val exerciseDao: ExerciseDao,
    private val workoutPlanDao: WorkoutPlanDao,
    private val fitnessTimelineDao: FitnessTimelineDao,
    private val adminDao: AdminDao
) {
    // User operations
    suspend fun registerUser(user: User): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val existingUser = userDao.getUserByEmail(user.email)
            if (existingUser != null) {
                Result.failure(Exception("User already exists"))
            } else {
                val userId = userDao.insertUser(user)
                Result.success(userId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val user = userDao.login(email, password)
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid credentials"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(user: User): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            userDao.updateUser(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Fitness Path operations
    suspend fun createFitnessPath(fitnessPath: FitnessPath): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Deactivate existing paths
            fitnessPathDao.deactivateAllPaths(fitnessPath.userId)
            val pathId = fitnessPathDao.insertFitnessPath(fitnessPath)
            Result.success(pathId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getFitnessPathsForUser(userId: Long): Flow<List<FitnessPath>> {
        return fitnessPathDao.getFitnessPathsForUser(userId)
    }

    suspend fun getActiveFitnessPath(userId: Long): FitnessPath? {
        return fitnessPathDao.getActiveFitnessPath(userId)
    }

    // Exercise operations
    fun getAllExercises(): Flow<List<Exercise>> {
        return exerciseDao.getAllExercises()
    }

    fun getExercisesByBodyPart(bodyPart: String): Flow<List<Exercise>> {
        return exerciseDao.getExercisesByBodyPart(bodyPart)
    }

    suspend fun addExercise(exercise: Exercise): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val exerciseId = exerciseDao.insertExercise(exercise)
            Result.success(exerciseId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun searchExercises(query: String): Flow<List<Exercise>> {
        return exerciseDao.searchExercises(query)
    }

    // Workout Plan operations
    suspend fun createWorkoutPlan(workoutPlan: WorkoutPlan): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val planId = workoutPlanDao.insertWorkoutPlan(workoutPlan)
            Result.success(planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getWorkoutPlansForPath(fitnessPathId: Long): Flow<List<WorkoutPlan>> {
        return workoutPlanDao.getWorkoutPlansForPath(fitnessPathId)
    }

    suspend fun markWorkoutCompleted(planId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            workoutPlanDao.markWorkoutCompleted(planId, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Fitness Timeline operations
    fun getTimelineForUser(userId: Long): Flow<List<FitnessTimeline>> {
        return fitnessTimelineDao.getTimelineForUser(userId)
    }

    suspend fun addTimelineEntry(entry: FitnessTimeline): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val entryId = fitnessTimelineDao.insertTimelineEntry(entry)
            Result.success(entryId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTimelineEntry(entry: FitnessTimeline): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            fitnessTimelineDao.updateTimelineEntry(entry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTimelineEntry(entry: FitnessTimeline): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            fitnessTimelineDao.deleteTimelineEntry(entry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Admin operations
    suspend fun adminLogin(username: String, password: String): Result<AdminUser> = withContext(Dispatchers.IO) {
        try {
            val admin = adminDao.adminLogin(username, password)
            if (admin != null) {
                Result.success(admin)
            } else {
                Result.failure(Exception("Invalid admin credentials"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllContent(): Flow<List<AppContent>> {
        return adminDao.getAllContent()
    }

    suspend fun updateContent(content: AppContent): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            adminDao.insertOrUpdateContent(content)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllPackages(): Flow<List<SubscriptionPackage>> {
        return adminDao.getAllPackages()
    }

    suspend fun addPackage(pkg: SubscriptionPackage): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val packageId = adminDao.insertPackage(pkg)
            Result.success(packageId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllCoupons(): Flow<List<Coupon>> {
        return adminDao.getAllCoupons()
    }

    suspend fun addCoupon(coupon: Coupon): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            adminDao.insertCoupon(coupon)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Initialize sample data
    suspend fun initializeSampleData() = withContext(Dispatchers.IO) {
        try {
            // Add default admin user
            val defaultAdmin = AdminUser(
                username = "admin",
                password = "admin123",
                role = "SUPER_ADMIN"
            )
            adminDao.insertCoupon(Coupon(code = "WELCOME", discountPercentage = 20f, maxDiscount = 100f,
                minAmount = 0f, validFrom = "2025-01-01", validTo = "2025-12-31", usageLimit = 1000))

            // Add sample exercises
            val sampleExercises = getSampleExercises()
            sampleExercises.forEach { exercise ->
                exerciseDao.insertExercise(exercise)
            }

            // Add sample content
            val sampleContent = listOf(
                AppContent("welcome_message", "Welcome to Fitness Freaks!", "TEXT"),
                AppContent("app_description", "Your ultimate fitness companion", "TEXT")
            )
            sampleContent.forEach { content ->
                adminDao.insertOrUpdateContent(content)
            }
        } catch (e: Exception) {
            // Handle initialization errors
        }
    }

    private fun getSampleExercises(): List<Exercise> {
        return listOf(
            Exercise(
                name = "Push-ups",
                description = "Classic upper body exercise",
                instructions = "Start in plank position, lower body to ground, push back up",
                bodyPart = "Chest",
                equipment = "None",
                difficulty = "Beginner",
                caloriesBurned = 300
            ),
            Exercise(
                name = "Squats",
                description = "Lower body strength exercise",
                instructions = "Stand with feet shoulder-width apart, lower into sitting position, stand back up",
                bodyPart = "Legs",
                equipment = "None",
                difficulty = "Beginner",
                caloriesBurned = 250
            ),
            Exercise(
                name = "Deadlifts",
                description = "Full body compound exercise",
                instructions = "Stand with barbell, lift with straight back, lower controlled",
                bodyPart = "Back",
                equipment = "Barbell",
                difficulty = "Intermediate",
                caloriesBurned = 400
            ),
            Exercise(
                name = "Bench Press",
                description = "Upper body strength exercise",
                instructions = "Lie on bench, lower barbell to chest, press up",
                bodyPart = "Chest",
                equipment = "Barbell",
                difficulty = "Intermediate",
                caloriesBurned = 350
            ),
            Exercise(
                name = "Pull-ups",
                description = "Upper body pulling exercise",
                instructions = "Hang from bar, pull body up until chin over bar",
                bodyPart = "Back",
                equipment = "Pull-up bar",
                difficulty = "Advanced",
                caloriesBurned = 320
            )
        )
    }
}

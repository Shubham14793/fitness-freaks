package com.example.fitnessfreaks.data.database

import androidx.room.*
import com.example.fitnessfreaks.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login(email: String, password: String): User?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): User?

    @Insert
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)
}

@Dao
interface FitnessPathDao {
    @Query("SELECT * FROM fitness_paths WHERE userId = :userId ORDER BY createdAt DESC")
    fun getFitnessPathsForUser(userId: Long): Flow<List<FitnessPath>>

    @Query("SELECT * FROM fitness_paths WHERE userId = :userId AND isActive = 1 LIMIT 1")
    suspend fun getActiveFitnessPath(userId: Long): FitnessPath?

    @Insert
    suspend fun insertFitnessPath(fitnessPath: FitnessPath): Long

    @Update
    suspend fun updateFitnessPath(fitnessPath: FitnessPath)

    @Query("UPDATE fitness_paths SET isActive = 0 WHERE userId = :userId")
    suspend fun deactivateAllPaths(userId: Long)
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE isActive = 1")
    fun getAllExercises(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE bodyPart = :bodyPart AND isActive = 1")
    fun getExercisesByBodyPart(bodyPart: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExerciseById(id: Long): Exercise?

    @Insert
    suspend fun insertExercise(exercise: Exercise): Long

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :searchQuery || '%' AND isActive = 1")
    fun searchExercises(searchQuery: String): Flow<List<Exercise>>
}

@Dao
interface WorkoutPlanDao {
    @Query("SELECT * FROM workout_plans WHERE fitnessPathId = :fitnessPathId ORDER BY dayOfWeek")
    fun getWorkoutPlansForPath(fitnessPathId: Long): Flow<List<WorkoutPlan>>

    @Query("SELECT * FROM workout_plans WHERE fitnessPathId = :fitnessPathId AND dayOfWeek = :dayOfWeek")
    suspend fun getWorkoutPlanForDay(fitnessPathId: Long, dayOfWeek: Int): WorkoutPlan?

    @Insert
    suspend fun insertWorkoutPlan(workoutPlan: WorkoutPlan): Long

    @Update
    suspend fun updateWorkoutPlan(workoutPlan: WorkoutPlan)

    @Delete
    suspend fun deleteWorkoutPlan(workoutPlan: WorkoutPlan)

    @Query("UPDATE workout_plans SET isCompleted = 1, completedAt = :completedAt WHERE id = :id")
    suspend fun markWorkoutCompleted(id: Long, completedAt: Long)
}

@Dao
interface FitnessTimelineDao {
    @Query("SELECT * FROM fitness_timeline WHERE userId = :userId ORDER BY date DESC")
    fun getTimelineForUser(userId: Long): Flow<List<FitnessTimeline>>

    @Insert
    suspend fun insertTimelineEntry(entry: FitnessTimeline): Long

    @Update
    suspend fun updateTimelineEntry(entry: FitnessTimeline)

    @Delete
    suspend fun deleteTimelineEntry(entry: FitnessTimeline)

    @Query("SELECT * FROM fitness_timeline WHERE id = :id")
    suspend fun getTimelineEntryById(id: Long): FitnessTimeline?
}

@Dao
interface AdminDao {
    @Query("SELECT * FROM admin_users WHERE username = :username AND password = :password AND isActive = 1")
    suspend fun adminLogin(username: String, password: String): AdminUser?

    @Query("SELECT * FROM app_content")
    fun getAllContent(): Flow<List<AppContent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateContent(content: AppContent)

    @Query("SELECT * FROM subscription_packages WHERE isActive = 1")
    fun getAllPackages(): Flow<List<SubscriptionPackage>>

    @Insert
    suspend fun insertPackage(pkg: SubscriptionPackage): Long

    @Update
    suspend fun updatePackage(pkg: SubscriptionPackage)

    @Query("SELECT * FROM coupons WHERE isActive = 1")
    fun getAllCoupons(): Flow<List<Coupon>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupon(coupon: Coupon)

    @Update
    suspend fun updateCoupon(coupon: Coupon)
}

package com.example.fitnessfreaks.data.api

import com.example.fitnessfreaks.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface FitnessApiService {

    // User Authentication APIs
    @POST("auth/register")
    suspend fun registerUser(@Body user: User): Response<ApiResponse<Long>>

    @POST("auth/login")
    suspend fun loginUser(@Body loginRequest: LoginRequest): Response<ApiResponse<User>>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") userId: Long, @Body user: User): Response<ApiResponse<Unit>>

    // Fitness Path APIs
    @POST("fitness-paths")
    suspend fun createFitnessPath(@Body fitnessPath: FitnessPath): Response<ApiResponse<Long>>

    @GET("fitness-paths/user/{userId}")
    suspend fun getFitnessPathsForUser(@Path("userId") userId: Long): Response<ApiResponse<List<FitnessPath>>>

    @GET("fitness-paths/active/{userId}")
    suspend fun getActiveFitnessPath(@Path("userId") userId: Long): Response<ApiResponse<FitnessPath>>

    // Exercise APIs
    @GET("exercises")
    suspend fun getAllExercises(): Response<ApiResponse<List<Exercise>>>

    @GET("exercises/body-part/{bodyPart}")
    suspend fun getExercisesByBodyPart(@Path("bodyPart") bodyPart: String): Response<ApiResponse<List<Exercise>>>

    @POST("exercises")
    suspend fun addExercise(@Body exercise: Exercise): Response<ApiResponse<Long>>

    @PUT("exercises/{id}")
    suspend fun updateExercise(@Path("id") exerciseId: Long, @Body exercise: Exercise): Response<ApiResponse<Unit>>

    @DELETE("exercises/{id}")
    suspend fun deleteExercise(@Path("id") exerciseId: Long): Response<ApiResponse<Unit>>

    @GET("exercises/search")
    suspend fun searchExercises(@Query("q") query: String): Response<ApiResponse<List<Exercise>>>

    // Workout Plan APIs
    @POST("workout-plans")
    suspend fun createWorkoutPlan(@Body workoutPlan: WorkoutPlan): Response<ApiResponse<Long>>

    @GET("workout-plans/fitness-path/{fitnessPathId}")
    suspend fun getWorkoutPlansForPath(@Path("fitnessPathId") fitnessPathId: Long): Response<ApiResponse<List<WorkoutPlan>>>

    @PUT("workout-plans/{id}/complete")
    suspend fun markWorkoutCompleted(@Path("id") planId: Long): Response<ApiResponse<Unit>>

    // Fitness Timeline APIs
    @POST("fitness-timeline")
    suspend fun addTimelineEntry(@Body entry: FitnessTimeline): Response<ApiResponse<Long>>

    @GET("fitness-timeline/user/{userId}")
    suspend fun getTimelineForUser(@Path("userId") userId: Long): Response<ApiResponse<List<FitnessTimeline>>>

    @PUT("fitness-timeline/{id}")
    suspend fun updateTimelineEntry(@Path("id") entryId: Long, @Body entry: FitnessTimeline): Response<ApiResponse<Unit>>

    @DELETE("fitness-timeline/{id}")
    suspend fun deleteTimelineEntry(@Path("id") entryId: Long): Response<ApiResponse<Unit>>

    // Admin APIs
    @POST("admin/login")
    suspend fun adminLogin(@Body loginRequest: AdminLoginRequest): Response<ApiResponse<AdminUser>>

    @GET("admin/content")
    suspend fun getAllContent(): Response<ApiResponse<List<AppContent>>>

    @PUT("admin/content")
    suspend fun updateContent(@Body content: AppContent): Response<ApiResponse<Unit>>

    @GET("admin/packages")
    suspend fun getAllPackages(): Response<ApiResponse<List<SubscriptionPackage>>>

    @POST("admin/packages")
    suspend fun addPackage(@Body pkg: SubscriptionPackage): Response<ApiResponse<Long>>

    @GET("admin/coupons")
    suspend fun getAllCoupons(): Response<ApiResponse<List<Coupon>>>

    @POST("admin/coupons")
    suspend fun addCoupon(@Body coupon: Coupon): Response<ApiResponse<Unit>>
}

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AdminLoginRequest(
    val username: String,
    val password: String
)

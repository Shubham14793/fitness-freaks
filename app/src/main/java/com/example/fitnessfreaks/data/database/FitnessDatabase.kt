package com.example.fitnessfreaks.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitnessfreaks.data.model.*

@Database(
    entities = [
        User::class,
        FitnessPath::class,
        Exercise::class,
        WorkoutPlan::class,
        FitnessTimeline::class,
        AdminUser::class,
        AppContent::class,
        SubscriptionPackage::class,
        Coupon::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FitnessDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun fitnessPathDao(): FitnessPathDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun fitnessTimelineDao(): FitnessTimelineDao
    abstract fun adminDao(): AdminDao

    companion object {
        @Volatile
        private var INSTANCE: FitnessDatabase? = null

        fun getDatabase(context: Context): FitnessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitnessDatabase::class.java,
                    "fitness_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

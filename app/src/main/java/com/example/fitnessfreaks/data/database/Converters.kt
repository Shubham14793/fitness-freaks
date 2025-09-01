package com.example.fitnessfreaks.data.database

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.fitnessfreaks.data.model.WorkoutExercise

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return Gson().fromJson(value, object : TypeToken<List<String>>() {}.type)
    }

    @TypeConverter
    fun fromWorkoutExerciseList(value: List<WorkoutExercise>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toWorkoutExerciseList(value: String): List<WorkoutExercise> {
        return Gson().fromJson(value, object : TypeToken<List<WorkoutExercise>>() {}.type)
    }
}

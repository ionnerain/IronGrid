package com.example.mobiledev_maat.models

data class DayLogModel(
    val date: String = "",
    val workoutType: String = "",
    val createdAt: Long = 0L,
    val status: String = "Completed",
    val exercises: List<ExerciseEntry> = emptyList()
)

data class ExerciseEntry(
    val name: String = "",
    val sets: List<SetEntry> = emptyList()
)

data class SetEntry(
    val weightKg: Double = 0.0,
    val reps: Int = 0
)
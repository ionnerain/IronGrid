package com.example.mobiledev_maat.repository

import android.util.Log
import com.example.mobiledev_maat.models.DayLogModel
import com.example.mobiledev_maat.models.ExerciseEntry
import com.example.mobiledev_maat.models.SetEntry
import com.example.mobiledev_maat.models.musclesForExercise
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class WorkoutRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getWorkouts(): List<DayLogModel> {
        return try {
            val dayLogsSnapshot = db.collection("day_logs").get().await()
            val workouts = mutableListOf<DayLogModel>()

            for (dayDoc in dayLogsSnapshot.documents) {
                val date = dayDoc.id
                val workoutType = dayDoc.getString("workoutType") ?: ""

                val exercisesSnapshot = db.collection("exercises")
                    .whereEqualTo("dayDate", date)
                    .get().await()

                val exercisesList = mutableListOf<ExerciseEntry>()

                for (exDoc in exercisesSnapshot.documents) {
                    val name = exDoc.getString("name") ?: ""
                    val exerciseId = exDoc.id

                    val setsSnapshot = db.collection("sets")
                        .whereEqualTo("exerciseId", exerciseId)
                        .get().await()

                    val setsList = setsSnapshot.documents.map { setDoc ->
                        SetEntry(
                            weightKg = setDoc.getDouble("weightKg") ?: 0.0,
                            reps = setDoc.getLong("reps")?.toInt() ?: 0
                        )
                    }

                    exercisesList.add(ExerciseEntry(name, setsList))
                }

                workouts.add(DayLogModel(date, workoutType, exercises = exercisesList))
            }
            workouts
        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "Error loading: ${e.message}")
            emptyList()
        }
    }

    suspend fun addWorkout(dayLog: DayLogModel, string: String) {
        try {
            val dayDate = dayLog.date

            val dayLogData = hashMapOf(
                "workoutType" to dayLog.workoutType,
                "createdAt" to dayLog.createdAt)
            db.collection("day_logs").document(dayDate).set(dayLogData).await()

            val sessionData = hashMapOf(
                "userId" to "user1",
                "dayDate" to dayDate
            )
            db.collection("workout_sessions").add(sessionData).await()

            dayLog.exercises.forEachIndexed { index, exercise ->
                val exerciseData = hashMapOf(
                    "dayDate" to dayDate,
                    "name" to exercise.name,
                    "orderIndex" to index
                )

                val exerciseDocRef = db.collection("exercises").add(exerciseData).await()
                val exerciseId = exerciseDocRef.id

                exercise.sets.forEachIndexed { setIndex, set ->
                    val setData = hashMapOf(
                        "exerciseId" to exerciseId,
                        "weightKg" to set.weightKg,
                        "reps" to set.reps,
                        "orderIndex" to setIndex
                    )
                    db.collection("sets").add(setData).await()
                }
            }

            val musclesTrained = dayLog.exercises.flatMap { musclesForExercise(it.name) }.distinct()
            musclesTrained.forEach { muscleName ->
                val loggedMuscleData = hashMapOf(
                    "dayDate" to dayDate,
                    "muscleId" to muscleName
                )
                db.collection("logged_muscles").add(loggedMuscleData).await()
            }

            Log.d("FIREBASE_DEBUG", "SUCCESS! Workout saved to 5 collections.")

        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "ERROR UPLOADING: ${e.message}")
        }
    }

    suspend fun getPersonalRecord(exerciseName: String): Double {
        return try {
            val exercisesSnapshot = db.collection("exercises")
                .whereEqualTo("name", exerciseName)
                .get().await()

            val exerciseIds = exercisesSnapshot.documents.map { it.id }

            if (exerciseIds.isEmpty()) return 0.0

            val setsSnapshot = db.collection("sets").get().await()
            var maxWeight = 0.0

            for (doc in setsSnapshot.documents) {
                val exId = doc.getString("exerciseId")
                if (exId in exerciseIds) {
                    val weight = doc.getDouble("weightKg") ?: 0.0
                    if (weight > maxWeight) {
                        maxWeight = weight
                    }
                }
            }
            maxWeight
        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "Error getting PR: ${e.message}")
            0.0
        }
    }
}
package com.example.mobiledev_maat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobiledev_maat.models.DayLogModel
import com.example.mobiledev_maat.models.ExerciseEntry
import com.example.mobiledev_maat.models.ALL_MUSCLES
import com.example.mobiledev_maat.models.recoveryDaysFor
import com.example.mobiledev_maat.models.musclesForExercise
import com.example.mobiledev_maat.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

class DayLogViewModel : ViewModel() {

    private val repository = WorkoutRepository()

    private val _logs = MutableStateFlow<Map<String, DayLogModel>>(emptyMap())
    val logs: StateFlow<Map<String, DayLogModel>> = _logs.asStateFlow()

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _currentPR = MutableStateFlow(0.0)
    val currentPR: StateFlow<Double> = _currentPR.asStateFlow()

    init {
        loadLogs()
    }

    fun loadLogs() {
        viewModelScope.launch {
            val list = repository.getWorkouts()
            _logs.value = list.associateBy { it.date }
        }
    }

    fun saveLog(date: LocalDate, workoutType: String, exercises: List<ExerciseEntry>) {
        val newLog = DayLogModel(
            date = date.toString(),
            workoutType = workoutType,
            exercises = exercises
        )
        _logs.value = _logs.value + (newLog.date to newLog)
        viewModelScope.launch {
            repository.addWorkout(newLog, "user1")
            loadLogs()
        }
    }

    fun checkPersonalRecord(exerciseName: String) {
        if (exerciseName.isBlank()) {
            _currentPR.value = 0.0
            return
        }
        viewModelScope.launch {
            _currentPR.value = repository.getPersonalRecord(exerciseName)
        }
    }

    fun deleteLog(date: LocalDate) {
        viewModelScope.launch { loadLogs() }
    }

    fun getLog(date: LocalDate): DayLogModel? = _logs.value[date.toString()]

    fun previousMonth() { _currentMonth.value = _currentMonth.value.minusMonths(1) }
    fun nextMonth() { _currentMonth.value = _currentMonth.value.plusMonths(1) }

    fun daysSinceTrained(muscle: String): Long? {
        val lastDate = _logs.value.values
            .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
            .filter { date ->
                val log = _logs.value[date.toString()]
                log?.exercises?.any { musclesForExercise(it.name).contains(muscle) } == true
            }
            .maxOrNull() ?: return null
        return ChronoUnit.DAYS.between(lastDate, LocalDate.now())
    }

    fun recoveryProgress(muscle: String): Float {
        val days = daysSinceTrained(muscle) ?: return 1f
        val window = recoveryDaysFor(muscle).toDouble()
        return (days / window).coerceIn(0.0, 1.0).toFloat()
    }

    fun recommendedMuscle(): String? {
        return ALL_MUSCLES.maxByOrNull { recoveryProgress(it) }?.takeIf { recoveryProgress(it) >= 0.6f }
    }

    fun recommendedMessage(): String {
        val muscle = recommendedMuscle()
        return if (muscle == null) {
            "Log your first workout to get started"
        } else {
            val days = daysSinceTrained(muscle)
            if (days == null) "$muscle — never trained, good time to start"
            else "$muscle — last trained $days days ago, fully recovered"
        }
    }
}
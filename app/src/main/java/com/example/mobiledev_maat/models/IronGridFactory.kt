package com.example.mobiledev_maat.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mobiledev_maat.repository.AuthRepository
import com.example.mobiledev_maat.repository.WorkoutRepository
import com.example.mobiledev_maat.viewmodel.AuthViewModel
import com.example.mobiledev_maat.viewmodel.DayLogViewModel

class IronGridFactory(
    private val dayLogRepository: WorkoutRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DayLogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DayLogViewModel() as T
        }
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
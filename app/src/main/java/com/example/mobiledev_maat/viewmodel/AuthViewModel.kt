package com.example.mobiledev_maat.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mobiledev_maat.repository.AuthRepository

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            onResult(false, "Email and password cannot be empty")
            return
        }
        repository.loginFunc(email, password) { success, message ->
            onResult(success, message)
        }
    }

    fun registration(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            onResult(false, "Email and password cannot be empty")
            return
        }
        repository.registrationFunc(email, password) { success, message ->
            onResult(success, message)
        }
    }

    fun forgotPassword(
        email: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onResult(false, "Please enter a valid email address")
            return
        }
        repository.forgotPasswordFunc(email, onResult)
    }

    fun logout() {
        repository.logoutFunc()
    }

    fun getLoginUser(): String? {
        return repository.getLoginUser()
    }

    fun isLogin(): Boolean {
        return repository.isLogin()
    }
}
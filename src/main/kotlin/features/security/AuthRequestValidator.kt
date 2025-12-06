package com.piedpiper.features.security

import com.piedpiper.common.requests.AuthRequests
import java.util.regex.Pattern

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

class AuthRequestValidator {
    fun validate(authRequest: AuthRequests): ValidationResult {
        return when {
            !isValidUsername(authRequest.username) ->
                ValidationResult(false, "Username must contain only Latin letters and numbers, 4-20 characters long")

            !isValidPassword(authRequest.password) ->
                ValidationResult(false, "Password must contain only Latin letters, numbers and special symbols, 8-30 characters long")

            !isValidEmail(authRequest.email) ->
                ValidationResult(false, "Invalid email format")

            !isValidFullName(authRequest.fullName) ->
                ValidationResult(false, "Full name must contain only letters and spaces, 2-50 characters long")

            else -> ValidationResult(true, "Success")
        }
    }

    private fun isValidUsername(username: String): Boolean {
        val usernameRegex = "^[a-zA-Z0-9]{4,20}$"
        return Pattern.matches(usernameRegex, username)
    }

    private fun isValidPassword(password: String): Boolean {
        // Allows Latin letters, numbers and common special characters
        val passwordRegex = "^[a-zA-Z0-9!@#\$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]{8,30}$"
        return Pattern.matches(passwordRegex, password)
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$"
        return Pattern.matches(emailRegex, email)
    }

    private fun isValidFullName(fullName: String): Boolean {
        // Allows letters, spaces and hyphens
        val fullNameRegex = "^[a-zA-Zа-яА-Я\\s-]{2,50}$"
        return Pattern.matches(fullNameRegex, fullName)
    }
}
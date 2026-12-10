/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-21
 */
package com.example.gecbadminapp.domain.model

data class RegistrationForm(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val graduationYear: String = "",
    val passoutYear: String = "",
    val password: String = "",
    val confirmPassword: String = ""
)

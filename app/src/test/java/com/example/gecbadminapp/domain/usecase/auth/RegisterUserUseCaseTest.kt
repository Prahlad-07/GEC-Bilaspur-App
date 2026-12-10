/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-05-13
 */
package com.example.gecbadminapp.domain.usecase.auth

import com.example.gecbadminapp.domain.model.RegistrationForm
import com.example.gecbadminapp.testing.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterUserUseCaseTest {

    private val authRepository = FakeAuthRepository()
    private val register = RegisterUserUseCase(authRepository)

    private val validForm = RegistrationForm(
        firstName = " Asha ",
        lastName = " Verma ",
        email = " asha@example.com ",
        graduationYear = "2022",
        passoutYear = "2026",
        password = "secret1",
        confirmPassword = "secret1"
    )

    @Test
    fun validFormPassesValidation() {
        assertNull(register.validate(validForm))
    }

    @Test
    fun anyBlankFieldMakesTheFormIncomplete() {
        val incompleteForms = listOf(
            validForm.copy(firstName = " "),
            validForm.copy(lastName = ""),
            validForm.copy(email = ""),
            validForm.copy(graduationYear = ""),
            validForm.copy(passoutYear = " ")
        )

        incompleteForms.forEach { form ->
            assertEquals(RegistrationResult.IncompleteForm, register.validate(form))
        }
    }

    @Test
    fun shortPasswordMakesTheFormIncomplete() {
        val form = validForm.copy(password = "12345", confirmPassword = "12345")

        assertEquals(RegistrationResult.IncompleteForm, register.validate(form))
    }

    @Test
    fun differentPasswordsAreAMismatch() {
        val form = validForm.copy(confirmPassword = "secret2")

        assertEquals(RegistrationResult.PasswordMismatch, register.validate(form))
    }

    @Test
    fun passwordWithOuterSpacesIsRejected() {
        val form = validForm.copy(password = " secret1 ", confirmPassword = " secret1 ")

        assertEquals(RegistrationResult.PasswordHasOuterSpaces, register.validate(form))
    }

    @Test
    fun invalidFormNeverReachesTheRepository() = runTest {
        val result = register(validForm.copy(email = ""))

        assertEquals(RegistrationResult.IncompleteForm, result)
        assertTrue(authRepository.registrations.isEmpty())
    }

    @Test
    fun validFormRegistersWithTrimmedEmailAndFullName() = runTest {
        val result = register(validForm)

        assertEquals(RegistrationResult.Success, result)
        assertEquals(
            listOf(FakeAuthRepository.Registration("asha@example.com", "secret1", "Asha Verma")),
            authRepository.registrations
        )
    }

    @Test
    fun repositoryFailureIsReturnedWithItsMessage() = runTest {
        authRepository.registerResult = Result.failure(IllegalStateException("Email already in use"))

        assertEquals(RegistrationResult.Failure("Email already in use"), register(validForm))
    }
}

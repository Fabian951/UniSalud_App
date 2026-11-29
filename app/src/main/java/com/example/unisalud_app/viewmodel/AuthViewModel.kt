package com.example.unisalud_app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unisalud_app.model.User
import com.example.unisalud_app.repository.AppResult
import com.example.unisalud_app.repository.AuthRepository
import com.example.unisalud_app.repository.UserRepository
import com.example.unisalud_app.util.isInstitutionalEmail
import com.example.unisalud_app.util.isValidPassword
import com.example.unisalud_app.util.isValidStudentCode
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val userRepo: UserRepository = UserRepository()
) : ViewModel() {

    var currentUser by mutableStateOf<User?>(null)
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun register(
        email: String,
        password: String,
        fullName: String,
        studentCode: String,
        onSuccess: (User) -> Unit
    ) {
        errorMessage = null

        if (!isInstitutionalEmail(email)) {
            errorMessage = "Debe usar un correo institucional válido (@tuuniversidad.edu.co)"
            return
        }
        if (!isValidPassword(password)) {
            errorMessage = "La contraseña debe tener al menos 6 caracteres."
            return
        }
        if (fullName.trim().isEmpty()) {
            errorMessage = "El nombre completo no puede estar vacío."
            return
        }
        if (!isValidStudentCode(studentCode)) {
            errorMessage = "El código de estudiante no es válido."
            return
        }

        viewModelScope.launch {
            loading = true
            when (val authRes = authRepo.register(email, password)) {
                is AppResult.Error -> {
                    errorMessage = authRes.message
                    loading = false
                }
                is AppResult.Success -> {
                    val newUser = User(
                        id = authRes.data,
                        email = email,
                        fullName = fullName,
                        studentCode = studentCode,
                        role = "STUDENT"
                    )
                    when (val userRes = userRepo.createUser(newUser)) {
                        is AppResult.Error -> {
                            errorMessage = userRes.message
                            loading = false
                        }
                        is AppResult.Success -> {
                            currentUser = newUser
                            loading = false
                            onSuccess(newUser)
                        }
                    }
                }
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (User) -> Unit
    ) {
        errorMessage = null

        if (!isInstitutionalEmail(email)) {
            errorMessage = "Debe usar un correo institucional válido (@tuuniversidad.edu.co)"
            return
        }
        if (!isValidPassword(password)) {
            errorMessage = "La contraseña debe tener al menos 6 caracteres."
            return
        }

        viewModelScope.launch {
            loading = true
            when (val authRes = authRepo.login(email, password)) {
                is AppResult.Error -> {
                    errorMessage = authRes.message
                    loading = false
                }
                is AppResult.Success -> {
                    val uid = authRes.data
                    when (val userRes = userRepo.getUser(uid)) {
                        is AppResult.Error -> {
                            errorMessage = userRes.message
                            loading = false
                        }
                        is AppResult.Success -> {
                            val user = userRes.data
                            if (user != null) {
                                currentUser = user
                                loading = false
                                onSuccess(user)
                            } else {
                                errorMessage = "No se encontró el perfil de usuario."
                                loading = false
                            }
                        }
                    }
                }
            }
        }
    }

    fun restoreSession(onSuccess: (User) -> Unit) {
        val uid = authRepo.currentUserId()
        if (uid != null) {
            viewModelScope.launch {
                loading = true
                when (val userRes = userRepo.getUser(uid)) {
                    is AppResult.Success -> {
                        val user = userRes.data
                        if (user != null) {
                            currentUser = user
                            onSuccess(user)
                        }
                    }
                    is AppResult.Error -> {
                        errorMessage = userRes.message
                    }
                }
                loading = false
            }
        }
    }

    fun logout() {
        authRepo.logout()
        currentUser = null
        errorMessage = null
    }

    fun clearError() {
        errorMessage = null
    }
}

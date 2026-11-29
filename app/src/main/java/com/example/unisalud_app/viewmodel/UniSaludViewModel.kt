package com.example.unisalud_app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unisalud_app.model.IncapacidadItem
import com.example.unisalud_app.model.UserRole

sealed class Screen {
    object Login : Screen()
    object StudentSetup : Screen()
    object StudentDashboard : Screen()
    object ScheduleView : Screen()
    object IncapacidadForm : Screen()
    object DoctorDashboard : Screen()
    data class DoctorValidation(val incapacidad: IncapacidadItem) : Screen()
}

class UniSaludViewModel : ViewModel() {
    var currentScreen by mutableStateOf<Screen>(Screen.Login)
        private set

    fun login(role: UserRole, email: String) {
        if (role == UserRole.STUDENT) {
            currentScreen = Screen.StudentSetup
        } else {
            currentScreen = Screen.DoctorDashboard
        }
    }

    fun confirmScheduleSetup() {
        currentScreen = Screen.StudentDashboard
    }

    fun navigateToScheduleView() {
        currentScreen = Screen.ScheduleView
    }

    fun navigateToUploadIncapacidad() {
        currentScreen = Screen.IncapacidadForm
    }

    fun navigateBackToStudentDashboard() {
        currentScreen = Screen.StudentDashboard
    }

    fun navigateBackToDoctorDashboard() {
        currentScreen = Screen.DoctorDashboard
    }

    fun selectIncapacidadForDoctor(item: IncapacidadItem) {
        currentScreen = Screen.DoctorValidation(item)
    }

    fun logout() {
        currentScreen = Screen.Login
    }
}

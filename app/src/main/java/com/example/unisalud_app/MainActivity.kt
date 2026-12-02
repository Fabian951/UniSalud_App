
package com.example.unisalud_app

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.unisalud_app.model.User
import com.example.unisalud_app.model.UserRole
import com.example.unisalud_app.ui.theme.UniSalud_AppTheme
import com.example.unisalud_app.view.*
import com.example.unisalud_app.viewmodel.*
import com.example.unisalud_app.util.LanguageManager
import com.example.unisalud_app.util.AppSettingsManager

class MainActivity : ComponentActivity() {

    private val mainViewModel: UniSaludViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val incapacidadViewModel: IncapacidadViewModel by viewModels()
    private val scheduleViewModel: ScheduleViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageManager.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            var darkModeEnabled by remember {
                mutableStateOf(
                    AppSettingsManager.isDarkModeEnabled(this@MainActivity)
                )
            }

            var notificationsEnabled by remember {
                mutableStateOf(
                    AppSettingsManager.areNotificationsEnabled(this@MainActivity)
                )
            }

            UniSalud_AppTheme(
                darkTheme = darkModeEnabled
            ) {

                LaunchedEffect(Unit) {
                    authViewModel.restoreSession { user ->
                        handleUserSuccess(user)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    when (val screen = mainViewModel.currentScreen) {

                        is Screen.Login -> {
                            LoginScreen(
                                loading = authViewModel.loading,
                                errorMessage = authViewModel.errorMessage,
                                onLogin = { email, password ->
                                    authViewModel.login(email, password) { user ->
                                        handleUserSuccess(user)
                                    }
                                },
                                onRegister = { email, password, fullName, code ->
                                    authViewModel.register(
                                        email,
                                        password,
                                        fullName,
                                        code
                                    ) { user ->
                                        handleUserSuccess(user)
                                    }
                                }
                            )
                        }

                        is Screen.StudentSetup -> {
                            StudentScheduleSetupScreen(
                                isProcessing = scheduleViewModel.isProcessing,
                                extractedSchedule = scheduleViewModel.extractedSchedule,
                                errorMessage = scheduleViewModel.errorMessage,
                                onImageSelected = { bytes ->
                                    scheduleViewModel.processImage(bytes)
                                },
                                onItemRemoved = { index ->
                                    scheduleViewModel.removeItem(index)
                                },
                                onConfirm = {
                                    val uid = authViewModel.currentUser?.id ?: ""

                                    if (uid.isNotEmpty()) {
                                        scheduleViewModel.confirm(uid) {
                                            mainViewModel.confirmScheduleSetup()
                                        }
                                    } else {
                                        mainViewModel.confirmScheduleSetup()
                                    }
                                }
                            )
                        }

                        is Screen.StudentDashboard -> {
                            StudentDashboardScreen(
                                studentEmail = authViewModel.currentUser?.email
                                    ?: "estudiante@tuuniversidad.edu.co",

                                schedule = scheduleViewModel.schedule,
                                incapacidades = incapacidadViewModel.incapacidades,

                                onNavigateToUpload = {
                                    mainViewModel.navigateToUploadIncapacidad()
                                },

                                onViewFullSchedule = {
                                    mainViewModel.navigateToScheduleView()
                                },

                                onDeletePending = { id ->
                                    incapacidadViewModel.deletePending(id)
                                },

                                onLogout = {
                                    authViewModel.logout()
                                    mainViewModel.logout()
                                },

                                notificationsEnabled = notificationsEnabled,

                                onNotificationsEnabledChange = { enabled ->
                                    notificationsEnabled = enabled

                                    AppSettingsManager.setNotificationsEnabled(
                                        this@MainActivity,
                                        enabled
                                    )
                                },

                                darkModeEnabled = darkModeEnabled,

                                onDarkModeChange = { enabled ->
                                    darkModeEnabled = enabled

                                    AppSettingsManager.setDarkModeEnabled(
                                        this@MainActivity,
                                        enabled
                                    )
                                }
                            )
                        }

                        is Screen.ScheduleView -> {
                            ScheduleScreen(
                                schedule = scheduleViewModel.schedule,
                                onBack = {
                                    mainViewModel.navigateBackToStudentDashboard()
                                }
                            )
                        }

                        is Screen.IncapacidadForm -> {
                            IncapacidadFormScreen(
                                loading = incapacidadViewModel.loading,
                                errorMessage = incapacidadViewModel.errorMessage,
                                onSubmitted = { start, end, photoName, photoBase64 ->
                                    val student = authViewModel.currentUser

                                    if (student != null) {
                                        val filteredSchedule =
                                            com.example.unisalud_app.util.ScheduleValidator.filterScheduleForDateRange(
                                                schedule = scheduleViewModel.schedule,
                                                startDateStr = start,
                                                endDateStr = end
                                            )

                                        incapacidadViewModel.submit(
                                            startDate = start,
                                            endDate = end,
                                            photoName = photoName,
                                            photoBase64 = photoBase64,
                                            student = student,
                                            schedule = filteredSchedule
                                        ) {
                                            mainViewModel.navigateBackToStudentDashboard()
                                        }
                                    }
                                },
                                onBack = {
                                    mainViewModel.navigateBackToStudentDashboard()
                                }
                            )
                        }

                        is Screen.DoctorDashboard -> {
                            DoctorDashboardScreen(
                                doctorEmail = authViewModel.currentUser?.email
                                    ?: "medico.salud@tuuniversidad.edu.co",

                                incapacidades = incapacidadViewModel.incapacidades,

                                onSelectIncapacidad = { inc ->
                                    mainViewModel.selectIncapacidadForDoctor(inc)
                                },

                                onLogout = {
                                    authViewModel.logout()
                                    mainViewModel.logout()
                                }
                            )
                        }

                        is Screen.DoctorValidation -> {
                            DoctorValidationScreen(
                                incapacidad = screen.incapacidad,
                                photoBase64 = incapacidadViewModel.currentPhotoBase64,
                                loadingPhoto = incapacidadViewModel.loadingPhoto,

                                onLoadPhoto = {
                                    incapacidadViewModel.loadPhoto(screen.incapacidad.id)
                                },

                                onStatusUpdated = { newStatus, obs ->
                                    val doctorEmail =
                                        authViewModel.currentUser?.email
                                            ?: "medico@tuuniversidad.edu.co"

                                    incapacidadViewModel.updateStatus(
                                        id = screen.incapacidad.id,
                                        status = newStatus,
                                        observations = obs,
                                        doctorEmail = doctorEmail
                                    ) {
                                        mainViewModel.navigateBackToDoctorDashboard()
                                    }
                                },

                                onBack = {
                                    mainViewModel.navigateBackToDoctorDashboard()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun handleUserSuccess(user: User) {
        if (user.role.equals("DOCTOR", ignoreCase = true)) {
            incapacidadViewModel.observeForDoctor()
            mainViewModel.login(UserRole.DOCTOR, user.email)
        } else {
            incapacidadViewModel.observeForStudent(user.id, this@MainActivity)
            scheduleViewModel.load(user.id)

            if (user.hasSchedule) {
                mainViewModel.confirmScheduleSetup()
            } else {
                mainViewModel.login(UserRole.STUDENT, user.email)
            }
        }
    }
}

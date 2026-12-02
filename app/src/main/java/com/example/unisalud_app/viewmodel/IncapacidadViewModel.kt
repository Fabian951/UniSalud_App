package com.example.unisalud_app.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unisalud_app.model.IncapacidadItem
import com.example.unisalud_app.model.ScheduleItem
import com.example.unisalud_app.model.User
import com.example.unisalud_app.repository.AppResult
import com.example.unisalud_app.repository.IncapacidadFotoRepository
import com.example.unisalud_app.repository.IncapacidadRepository
import com.example.unisalud_app.service.MailService
import com.example.unisalud_app.util.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IncapacidadViewModel(
    private val repository: IncapacidadRepository = IncapacidadRepository(),
    private val fotoRepository: IncapacidadFotoRepository = IncapacidadFotoRepository(),
    private val mailService: MailService = MailService()
) : ViewModel() {

    var incapacidades by mutableStateOf<List<IncapacidadItem>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var currentPhotoBase64 by mutableStateOf<String?>(null)
        private set

    var loadingPhoto by mutableStateOf(false)
        private set

    private var observeJob: Job? = null
    private val previousStatuses = mutableMapOf<String, String>()

    fun observeForStudent(uid: String, context: Context? = null) {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            loading = true
            repository.observeByStudent(uid).collect { result ->
                loading = false
                when (result) {
                    is AppResult.Success -> {
                        val newList = result.data
                        if (context != null && previousStatuses.isNotEmpty()) {
                            for (item in newList) {
                                val oldStatus = previousStatuses[item.id]
                                if (oldStatus != null && !oldStatus.equals(item.status, ignoreCase = true)) {
                                    if (item.status.equals("Aprobada", ignoreCase = true)) {
                                        NotificationHelper.showIncapacidadNotification(
                                            context,
                                            "Incapacidad Aprobada ✅",
                                            "Tu solicitud de incapacidad radicado #${item.id} fue aprobada por el área médica."
                                        )
                                    } else if (item.status.equals("Rechazada", ignoreCase = true)) {
                                        NotificationHelper.showIncapacidadNotification(
                                            context,
                                            "Incapacidad Rechazada ❌",
                                            "Tu solicitud de incapacidad radicado #${item.id} fue rechazada por el área médica."
                                        )
                                    }
                                }
                            }
                        }
                        // Actualizar mapa de estados anteriores
                        previousStatuses.clear()
                        for (item in newList) {
                            previousStatuses[item.id] = item.status
                        }
                        incapacidades = newList
                    }
                    is AppResult.Error -> errorMessage = result.message
                }
            }
        }
    }

    fun observeForDoctor() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            loading = true
            repository.observeAll().collect { result ->
                loading = false
                when (result) {
                    is AppResult.Success -> incapacidades = result.data
                    is AppResult.Error -> errorMessage = result.message
                }
            }
        }
    }

    fun loadPhoto(incapacidadId: String) {
        viewModelScope.launch {
            loadingPhoto = true
            currentPhotoBase64 = null
            when (val res = fotoRepository.get(incapacidadId)) {
                is AppResult.Success -> {
                    currentPhotoBase64 = res.data
                    loadingPhoto = false
                }
                is AppResult.Error -> {
                    errorMessage = res.message
                    loadingPhoto = false
                }
            }
        }
    }

    fun submit(
        startDate: String,
        endDate: String,
        photoName: String,
        photoBase64: String,
        student: User,
        schedule: List<ScheduleItem>,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            loading = true
            errorMessage = null

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            val item = IncapacidadItem(
                studentName = student.fullName,
                studentEmail = student.email,
                studentCode = student.studentCode,
                startDate = startDate,
                endDate = endDate,
                status = "Pendiente",
                photoPlaceholder = photoName.ifEmpty { "Incapacidad_Adjunta.jpg" },
                observations = "",
                submissionDate = currentDate,
                scheduleItems = schedule,
                studentId = student.id,
                reviewedBy = ""
            )

            when (val res = repository.create(item)) {
                is AppResult.Success -> {
                    val docId = res.data
                    when (val fotoRes = fotoRepository.save(docId, photoBase64)) {
                        is AppResult.Success -> {
                            loading = false
                            onSuccess?.invoke()
                        }
                        is AppResult.Error -> {
                            errorMessage = "Se creó la solicitud pero falló la carga de la foto: ${fotoRes.message}"
                            loading = false
                        }
                    }
                }
                is AppResult.Error -> {
                    errorMessage = res.message
                    loading = false
                }
            }
        }
    }

    fun updateStatus(
        id: String,
        status: String,
        observations: String,
        doctorEmail: String,
        context: Context? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            loading = true
            errorMessage = null

            when (val res = repository.updateStatus(id, status, observations, doctorEmail)) {
                is AppResult.Success -> {
                    if (status.equals("Aprobada", ignoreCase = true)) {
                        val currentItem = incapacidades.find { it.id == id }
                        if (currentItem != null) {
                            val itemWithObs = currentItem.copy(observations = observations)
                            mailService.notifyProfessorsAboutIncapacidad(itemWithObs)
                        }
                    }

                    // Enviar notificación local Android al estudiante / sistema
                    if (context != null) {
                        val isApproved = status.equals("Aprobada", ignoreCase = true)
                        val title = if (isApproved) "Incapacidad Aprobada ✅" else "Incapacidad Rechazada ❌"
                        val msg = if (isApproved) {
                            "Tu solicitud de incapacidad #$id fue aprobada. Profesores notificados."
                        } else {
                            "Tu solicitud de incapacidad #$id fue rechazada por el área médica."
                        }
                        NotificationHelper.showIncapacidadNotification(context, title, msg)
                    }

                    loading = false
                    onSuccess?.invoke()
                }
                is AppResult.Error -> {
                    errorMessage = res.message
                    loading = false
                }
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }
}

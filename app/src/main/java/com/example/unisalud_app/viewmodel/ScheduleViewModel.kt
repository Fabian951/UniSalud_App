package com.example.unisalud_app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unisalud_app.model.ScheduleItem
import com.example.unisalud_app.repository.AppResult
import com.example.unisalud_app.repository.ScheduleRepository
import com.example.unisalud_app.repository.UserRepository
import com.example.unisalud_app.service.GeminiScheduleService
import com.example.unisalud_app.service.ScheduleExtractor
import kotlinx.coroutines.launch

class ScheduleViewModel(
    private val scheduleExtractor: ScheduleExtractor = GeminiScheduleService(),
    private val scheduleRepo: ScheduleRepository = ScheduleRepository(),
    private val userRepo: UserRepository = UserRepository()
) : ViewModel() {

    var selectedImageBytes by mutableStateOf<ByteArray?>(null)
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var extractedSchedule by mutableStateOf<List<ScheduleItem>>(emptyList())
        private set

    var schedule by mutableStateOf<List<ScheduleItem>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun processImage(bytes: ByteArray) {
        selectedImageBytes = bytes
        isProcessing = true
        errorMessage = null

        viewModelScope.launch {
            when (val res = scheduleExtractor.extractSchedule(bytes)) {
                is AppResult.Success -> {
                    extractedSchedule = res.data
                    isProcessing = false
                }
                is AppResult.Error -> {
                    errorMessage = res.message
                    isProcessing = false
                }
            }
        }
    }

    fun editItem(index: Int, updatedItem: ScheduleItem) {
        if (index in extractedSchedule.indices) {
            val list = extractedSchedule.toMutableList()
            list[index] = updatedItem
            extractedSchedule = list
        }
    }

    fun removeItem(index: Int) {
        if (index in extractedSchedule.indices) {
            val list = extractedSchedule.toMutableList()
            list.removeAt(index)
            extractedSchedule = list
        }
    }

    fun addItem(newItem: ScheduleItem) {
        extractedSchedule = extractedSchedule + newItem
    }

    fun isValidSchedule(): Boolean {
        if (extractedSchedule.isEmpty()) return false
        return extractedSchedule.all { item ->
            item.subjectName.isNotBlank() &&
                    item.dayOfWeek.isNotBlank() &&
                    item.startTime.isNotBlank() &&
                    item.endTime.isNotBlank() &&
                    item.startTime < item.endTime
        }
    }

    fun confirm(uid: String, onDone: () -> Unit) {
        if (!isValidSchedule()) {
            errorMessage = "El horario no es válido. Verifica las materias y horas."
            return
        }

        viewModelScope.launch {
            loading = true
            errorMessage = null
            when (val saveRes = scheduleRepo.saveSchedule(uid, extractedSchedule)) {
                is AppResult.Error -> {
                    errorMessage = saveRes.message
                    loading = false
                }
                is AppResult.Success -> {
                    when (val userRes = userRepo.setHasSchedule(uid, true)) {
                        is AppResult.Error -> {
                            errorMessage = userRes.message
                            loading = false
                        }
                        is AppResult.Success -> {
                            schedule = extractedSchedule
                            loading = false
                            onDone()
                        }
                    }
                }
            }
        }
    }

    fun load(uid: String) {
        viewModelScope.launch {
            loading = true
            errorMessage = null
            when (val res = scheduleRepo.getSchedule(uid)) {
                is AppResult.Success -> {
                    schedule = res.data
                    loading = false
                }
                is AppResult.Error -> {
                    errorMessage = res.message
                    loading = false
                }
            }
        }
    }

    fun save(uid: String, items: List<ScheduleItem>, onDone: () -> Unit) {
        extractedSchedule = items
        confirm(uid, onDone)
    }

    fun clearError() {
        errorMessage = null
    }
}

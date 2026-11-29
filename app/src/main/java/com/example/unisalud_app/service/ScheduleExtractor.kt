package com.example.unisalud_app.service

import com.example.unisalud_app.model.ScheduleItem
import com.example.unisalud_app.repository.AppResult

interface ScheduleExtractor {
    suspend fun extractSchedule(imageBytes: ByteArray): AppResult<List<ScheduleItem>>
}

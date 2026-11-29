package com.example.unisalud_app.model

import com.google.firebase.firestore.DocumentId

data class ScheduleItem(
    val dayOfWeek: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val subjectName: String = "",
    val professorName: String = "",
    val professorEmail: String = "",
    val room: String = "",
    @DocumentId val id: String = ""
)

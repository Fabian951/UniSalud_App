package com.example.unisalud_app.model

import com.google.firebase.firestore.DocumentId

data class IncapacidadItem(
    val studentName: String = "",
    val studentEmail: String = "",
    val studentCode: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val status: String = "", // "Pendiente", "Aprobada", "Rechazada"
    val photoPlaceholder: String = "",
    val observations: String = "",
    val submissionDate: String = "",
    val scheduleItems: List<ScheduleItem> = emptyList(),
    @DocumentId var id: String = "",
    val studentId: String = "",
    val reviewedBy: String = ""
)

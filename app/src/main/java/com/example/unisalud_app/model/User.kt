package com.example.unisalud_app.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class User(
    @DocumentId val id: String = "",
    val email: String = "",
    val fullName: String = "",
    val studentCode: String = "",
    val role: String = "STUDENT",
    val hasSchedule: Boolean = false,
    @ServerTimestamp val createdAt: Date? = null
)

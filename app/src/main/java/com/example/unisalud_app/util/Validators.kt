package com.example.unisalud_app.util

fun isInstitutionalEmail(email: String): Boolean {
    val trimmed = email.trim()
    return trimmed.isNotBlank() && trimmed.endsWith("@tuuniversidad.edu.co", ignoreCase = true)
}

fun isValidPassword(password: String): Boolean {
    return password.length >= 6
}

fun isValidStudentCode(code: String): Boolean {
    val trimmed = code.trim()
    return trimmed.isNotEmpty() && trimmed.all { it.isDigit() }
}

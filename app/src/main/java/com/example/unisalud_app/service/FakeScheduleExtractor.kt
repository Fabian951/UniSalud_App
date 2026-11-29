package com.example.unisalud_app.service

import com.example.unisalud_app.model.ScheduleItem
import com.example.unisalud_app.repository.AppResult

class FakeScheduleExtractor : ScheduleExtractor {
    override suspend fun extractSchedule(imageBytes: ByteArray): AppResult<List<ScheduleItem>> {
        val sampleList = listOf(
            ScheduleItem("Lunes", "08:00", "10:00", "Cálculo Diferencial", "Dr. Roberto Gómez", "roberto.gomez@tuuniversidad.edu.co", "Auditorio 301"),
            ScheduleItem("Martes", "10:15", "12:00", "Física Mecánica", "Dra. María Pérez", "maria.perez@tuuniversidad.edu.co", "Lab Física 102"),
            ScheduleItem("Miércoles", "14:00", "16:00", "Programación Orientada a Objetos", "Ing. Carlos Ruiz", "carlos.ruiz@tuuniversidad.edu.co", "Sistemas 204"),
            ScheduleItem("Jueves", "08:00", "10:00", "Álgebra Lineal", "Dr. Roberto Gómez", "roberto.gomez@tuuniversidad.edu.co", "Salón 402"),
            ScheduleItem("Viernes", "10:00", "12:00", "Bases de Datos", "Dra. Ana Torres", "ana.torres@tuuniversidad.edu.co", "Sistemas 105")
        )
        return AppResult.Success(sampleList)
    }
}

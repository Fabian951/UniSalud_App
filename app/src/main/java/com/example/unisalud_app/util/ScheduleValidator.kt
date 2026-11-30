package com.example.unisalud_app.util

import com.example.unisalud_app.model.ScheduleItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ScheduleValidator {

    private val dayOrderMap = mapOf(
        "lunes" to 1,
        "martes" to 2,
        "miércoles" to 3,
        "miercoles" to 3,
        "jueves" to 4,
        "viernes" to 5,
        "sábado" to 6,
        "sabado" to 6,
        "domingo" to 7
    )

    fun sortScheduleItems(items: List<ScheduleItem>): List<ScheduleItem> {
        return items.sortedWith(
            compareBy<ScheduleItem> { dayOrderMap[it.dayOfWeek.trim().lowercase(Locale.getDefault())] ?: 99 }
                .thenBy { it.startTime }
        )
    }

    fun filterScheduleForDateRange(
        schedule: List<ScheduleItem>,
        startDateStr: String,
        endDateStr: String
    ): List<ScheduleItem> {
        try {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val startDate = formatter.parse(startDateStr) ?: Date()
            val endDate = formatter.parse(endDateStr) ?: startDate

            val startCal = Calendar.getInstance().apply { time = startDate }
            val endCal = Calendar.getInstance().apply { time = endDate }

            val affectedDays = mutableSetOf<String>()
            val currCal = startCal.clone() as Calendar

            while (!currCal.after(endCal)) {
                val dayName = when (currCal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "Lunes"
                    Calendar.TUESDAY -> "Martes"
                    Calendar.WEDNESDAY -> "Miércoles"
                    Calendar.THURSDAY -> "Jueves"
                    Calendar.FRIDAY -> "Viernes"
                    Calendar.SATURDAY -> "Sábado"
                    else -> "Domingo"
                }
                affectedDays.add(dayName.lowercase(Locale.getDefault()))
                currCal.add(Calendar.DAY_OF_MONTH, 1)
            }

            val filtered = schedule.filter { item ->
                affectedDays.contains(item.dayOfWeek.trim().lowercase(Locale.getDefault()))
            }

            return sortScheduleItems(filtered)
        } catch (e: Exception) {
            return sortScheduleItems(schedule)
        }
    }
}

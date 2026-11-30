package com.example.unisalud_app.service

import com.example.unisalud_app.BuildConfig
import com.example.unisalud_app.model.IncapacidadItem
import com.example.unisalud_app.repository.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class MailService(
    private val overrideTestEmail: String? = "rfabianmateo@gmail.com"
) {

    private val resendApiKey = BuildConfig.RESEND_API_KEY

    suspend fun notifyProfessorsAboutIncapacidad(
        incapacidad: IncapacidadItem
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            val itemsToNotify = if (incapacidad.scheduleItems.isNotEmpty()) {
                incapacidad.scheduleItems
            } else {
                listOf(
                    com.example.unisalud_app.model.ScheduleItem(
                        subjectName = "General",
                        professorName = "Docente Universitario",
                        professorEmail = overrideTestEmail ?: "profesor@tuuniversidad.edu.co"
                    )
                )
            }

            for (scheduleItem in itemsToNotify) {
                val recipientEmail = overrideTestEmail ?: scheduleItem.professorEmail
                val subject = "Notificación de Incapacidad Médica - Estudiante: ${incapacidad.studentName}"
                val htmlBody = """
                    <h2>Notificación Oficial de Incapacidad Médica</h2>
                    <p>Estimado(a) Profesor(a) <b>${scheduleItem.professorName}</b>,</p>
                    <p>Le informamos que el área médica universitaria de <b>UniSalud</b> ha aprobado la incapacidad médica del estudiante:</p>
                    <ul>
                        <li><b>Estudiante:</b> ${incapacidad.studentName}</li>
                        <li><b>Código:</b> ${incapacidad.studentCode}</li>
                        <li><b>Materia afectada:</b> ${scheduleItem.subjectName}</li>
                        <li><b>Periodo de Incapacidad:</b> Desde ${incapacidad.startDate} hasta ${incapacidad.endDate}</li>
                    </ul>
                    <p><b>Observaciones Médicas:</b> ${incapacidad.observations}</p>
                    <br/>
                    <p>Atentamente,<br/><b>Servicio Médico UniSalud</b></p>
                """.trimIndent()

                sendEmailViaApi(
                    toEmail = recipientEmail,
                    subject = subject,
                    htmlContent = htmlBody
                )
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error("Error al enviar correos a docentes: ${e.localizedMessage}")
        }
    }

    private fun sendEmailViaApi(toEmail: String, subject: String, htmlContent: String) {
        val url = URL("https://api.resend.com/emails")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Authorization", "Bearer $resendApiKey")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        val jsonPayload = """
            {
              "from": "UniSalud <onboarding@resend.dev>",
              "to": ["$toEmail"],
              "subject": "$subject",
              "html": "${htmlContent.replace("\n", "\\n").replace("\"", "\\\"")}"
            }
        """.trimIndent()

        conn.outputStream.use { os ->
            os.write(jsonPayload.toByteArray())
        }

        val responseCode = conn.responseCode
        if (responseCode !in 200..299) {
            throw Exception("Respuesta no exitosa de la API de correo (Código: $responseCode)")
        }
    }
}

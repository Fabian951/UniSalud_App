package com.example.unisalud_app.service

import android.util.Base64
import com.example.unisalud_app.BuildConfig
import com.example.unisalud_app.model.ScheduleItem
import com.example.unisalud_app.repository.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class GeminiScheduleService(
    private val apiKey: String = BuildConfig.GEMINI_API_KEY
) : ScheduleExtractor {

    override suspend fun extractSchedule(imageBytes: ByteArray): AppResult<List<ScheduleItem>> = withContext(Dispatchers.IO) {
        val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

        val promptText = """
            Analiza detenidamente la imagen adjunta correspondiente al horario de clases de un estudiante universitario.
            Lee todas las materias, días de la semana, horas, salones y nombres de profesores que aparezcan en la imagen.

            Devuelve ÚNICAMENTE un arreglo JSON con el siguiente formato por cada materia encontrada:
            [
              {
                "dayOfWeek": "Lunes",
                "startTime": "08:00",
                "endTime": "10:00",
                "subjectName": "Nombre exacto de la materia en la foto",
                "professorName": "Nombre del Profesor o Docente",
                "professorEmail": "correo.profesor@tuuniversidad.edu.co",
                "room": "Salón, Aula o Edificio"
              }
            ]

            Reglas:
            1. dayOfWeek debe ser: Lunes, Martes, Miércoles, Jueves, Viernes o Sábado.
            2. Formato de horas: HH:mm (24 horas).
            3. Si el correo del profesor no aparece en la foto, invéntalo siguiendo el formato nombre.apellido@tuuniversidad.edu.co.
        """.trimIndent()

        val modelsToTry = listOf(
            "gemini-3.5-flash",
            "gemini-3-flash-preview",
            "gemini-3.1-pro-preview",
            "gemini-3.1-flash-lite"
        )
        var lastErrorMessage = ""

        for (modelName in modelsToTry) {
            try {
                val responseText = callGeminiApi(modelName, apiKey, promptText, base64Image)
                val cleanJson = cleanJsonOutput(responseText)

                if (cleanJson.isNotBlank()) {
                    val scheduleList = mutableListOf<ScheduleItem>()
                    val jsonArray = JSONArray(cleanJson)

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        scheduleList.add(
                            ScheduleItem(
                                dayOfWeek = obj.optString("dayOfWeek", "Lunes"),
                                startTime = obj.optString("startTime", "08:00"),
                                endTime = obj.optString("endTime", "10:00"),
                                subjectName = obj.optString("subjectName", "Materia sin nombre"),
                                professorName = obj.optString("professorName", "Docente por asignar"),
                                professorEmail = obj.optString("professorEmail", "docente@tuuniversidad.edu.co"),
                                room = obj.optString("room", "Aula por definir")
                            )
                        )
                    }

                    if (scheduleList.isNotEmpty()) {
                        return@withContext AppResult.Success(scheduleList)
                    }
                }
            } catch (e: Exception) {
                lastErrorMessage = "[$modelName] ${e.localizedMessage ?: "Error desconocido"}"
            }
        }

        return@withContext AppResult.Error(
            "Error al leer la foto con Gemini IA: $lastErrorMessage"
        )
    }

    private fun callGeminiApi(
        modelName: String,
        key: String,
        prompt: String,
        base64Image: String
    ): String {
        val endpointUrl = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$key"
        val url = URL(endpointUrl)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true
        conn.connectTimeout = 15000
        conn.readTimeout = 45000

        val payloadJson = JSONObject().apply {
            val contents = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                        put(JSONObject().apply {
                            put("inline_data", JSONObject().apply {
                                put("mime_type", "image/jpeg")
                                put("data", base64Image)
                            })
                        })
                    }
                    put("parts", parts)
                }
                put(contentObj)
            }
            put("contents", contents)
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
            })
        }

        conn.outputStream.use { os ->
            os.write(payloadJson.toString().toByteArray(Charsets.UTF_8))
        }

        val responseCode = conn.responseCode
        val inputStream = if (responseCode in 200..299) conn.inputStream else conn.errorStream
        val response = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { it.readText() }

        if (responseCode !in 200..299) {
            val errorMsg = try {
                JSONObject(response).getJSONObject("error").getString("message")
            } catch (_: Exception) {
                "Código HTTP $responseCode"
            }
            throw Exception(errorMsg)
        }

        val rootObj = JSONObject(response)
        val candidates = rootObj.getJSONArray("candidates")
        if (candidates.length() > 0) {
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            if (parts.length() > 0) {
                return parts.getJSONObject(0).getString("text")
            }
        }
        return ""
    }

    private fun cleanJsonOutput(raw: String): String {
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        return if (start != -1 && end != -1 && end > start) {
            raw.substring(start, end + 1).trim()
        } else {
            raw.trim()
        }
    }
}

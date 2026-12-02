package com.example.unisalud_app.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.unisalud_app.model.IncapacidadItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    fun exportMonthlyDoctorReport(context: Context, doctorEmail: String, incapacidades: List<IncapacidadItem>) {
        val pdfDocument = PdfDocument()

        try {
            val pageWidth = 595 // Ancho A4 en puntos (72 dpi)
            val pageHeight = 842 // Alto A4 en puntos
            var pageNumber = 1

            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            val paintText = Paint().apply {
                color = Color.BLACK
                textSize = 10f
                typeface = Typeface.DEFAULT
            }

            val paintHeaderBackground = Paint().apply {
                color = Color.rgb(26, 35, 126)
            }

            val paintHeaderText = Paint().apply {
                color = Color.WHITE
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
            }

            val paintSubTitle = Paint().apply {
                color = Color.rgb(40, 53, 147)
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
            }

            val paintLine = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            var yPosition: Float

            // Dibujar Encabezado Azul de la Página 1
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 60f, paintHeaderBackground)
            canvas.drawText("UNISALUD • REPORTE MENSUAL DE INCAPACIDADES", 20f, 38f, paintHeaderText)

            yPosition = 85f

            val currentDateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Médico Evaluador: $doctorEmail", 20f, yPosition, paintText)
            yPosition += 15f
            canvas.drawText("Fecha de Expedición: $currentDateStr", 20f, yPosition, paintText)
            yPosition += 15f
            canvas.drawText("Total Histórico de Solicitudes: ${incapacidades.size}", 20f, yPosition, paintText)
            yPosition += 25f

            canvas.drawLine(20f, yPosition, pageWidth - 20f, yPosition, paintLine)
            yPosition += 20f

            // Agrupar incapacidades por Año-Mes (ej. "2026-11")
            val groupedByMonth = incapacidades.groupBy { item ->
                if (item.startDate.length >= 7) {
                    item.startDate.substring(0, 7)
                } else if (item.submissionDate.length >= 7) {
                    item.submissionDate.substring(0, 7)
                } else {
                    "Sin Fecha"
                }
            }.toSortedMap(compareByDescending { it })

            if (groupedByMonth.isEmpty()) {
                canvas.drawText("No hay solicitudes de incapacidad registradas en el sistema.", 20f, yPosition, paintText)
            } else {
                for ((monthKey, items) in groupedByMonth) {
                    // Verificar si necesitamos una nueva página PDF si estamos cerca del borde inferior
                    if (yPosition > pageHeight - 120f) {
                        pdfDocument.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        yPosition = 40f
                    }

                    val approvedCount = items.count { it.status.equals("Aprobada", ignoreCase = true) }
                    val rejectedCount = items.count { it.status.equals("Rechazada", ignoreCase = true) }
                    val pendingCount = items.count { it.status.equals("Pendiente", ignoreCase = true) }

                    canvas.drawText("MES DE EVALUACIÓN: $monthKey", 20f, yPosition, paintSubTitle)
                    yPosition += 16f
                    canvas.drawText("Resumen Mensual -> Total: ${items.size} | Aprobadas: $approvedCount | Rechazadas: $rejectedCount | Pendientes: $pendingCount", 20f, yPosition, paintText)
                    yPosition += 20f

                    for ((idx, inc) in items.withIndex()) {
                        if (yPosition > pageHeight - 100f) {
                            pdfDocument.finishPage(page)
                            pageNumber++
                            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                            page = pdfDocument.startPage(pageInfo)
                            canvas = page.canvas
                            yPosition = 40f
                        }

                        val studentHeader = "[${idx + 1}] Estudiante: ${inc.studentName} (Código: ${inc.studentCode})"
                        val paintBold = Paint(paintText).apply { typeface = Typeface.DEFAULT_BOLD }
                        canvas.drawText(studentHeader, 30f, yPosition, paintBold)
                        yPosition += 14f

                        val details = "Radicado: ${inc.id}  |  Estado: ${inc.status.uppercase(Locale.getDefault())}  |  Reposo: ${inc.startDate} al ${inc.endDate}"
                        canvas.drawText(details, 40f, yPosition, paintText)
                        yPosition += 14f

                        if (inc.observations.isNotBlank()) {
                            val obsText = "Observación Médica: ${inc.observations}"
                            canvas.drawText(obsText, 40f, yPosition, paintText)
                            yPosition += 14f
                        }

                        if (inc.scheduleItems.isNotEmpty()) {
                            val classesSummary = "Clases Notificadas (${inc.scheduleItems.size}): " +
                                    inc.scheduleItems.joinToString(", ") { "${it.subjectName} (${it.dayOfWeek} ${it.startTime})" }
                            // Truncar texto si sobrepasa el ancho de página
                            val safeText = if (classesSummary.length > 85) classesSummary.substring(0, 82) + "..." else classesSummary
                            canvas.drawText(safeText, 40f, yPosition, paintText)
                            yPosition += 14f
                        }

                        yPosition += 8f
                    }

                    yPosition += 12f
                    canvas.drawLine(20f, yPosition, pageWidth - 20f, yPosition, paintLine)
                    yPosition += 20f
                }
            }

            pdfDocument.finishPage(page)

            val pdfFile = File(context.cacheDir, "Reporte_Mensual_Incapacidades_UniSalud.pdf")
            val outputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()

            val fileUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_SUBJECT, "Reporte Mensual Consolidado de Incapacidades PDF - UniSalud")
                putExtra(Intent.EXTRA_STREAM, fileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Descargar / Guardar Reporte PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            pdfDocument.close()
        }
    }
}

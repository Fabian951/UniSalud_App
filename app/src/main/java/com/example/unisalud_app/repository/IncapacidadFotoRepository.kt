package com.example.unisalud_app.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class IncapacidadFotoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collection = db.collection("incapacidad_fotos")

    suspend fun save(incapacidadId: String, base64Str: String): AppResult<Unit> {
        return try {
            val data = mapOf(
                "base64Photo" to base64Str,
                "mimeType" to "image/jpeg"
            )
            collection.document(incapacidadId).set(data).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al guardar la foto de la incapacidad.")
        }
    }

    suspend fun get(incapacidadId: String): AppResult<String?> {
        return try {
            val snapshot = collection.document(incapacidadId).get().await()
            val base64Str = snapshot.getString("base64Photo")
            AppResult.Success(base64Str)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al obtener la foto de la incapacidad.")
        }
    }
}

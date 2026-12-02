package com.example.unisalud_app.repository

import com.example.unisalud_app.model.IncapacidadItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class IncapacidadRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collection = db.collection("incapacidades")

    suspend fun create(item: IncapacidadItem): AppResult<String> {
        return try {
            val docRef = collection.add(item).await()
            AppResult.Success(docRef.id)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al crear la incapacidad.")
        }
    }

    fun observeByStudent(studentId: String): Flow<AppResult<List<IncapacidadItem>>> = callbackFlow {
        val listener = collection.whereEqualTo("studentId", studentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(AppResult.Error(error.localizedMessage ?: "Error al observar incapacidades del estudiante."))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(IncapacidadItem::class.java)
                    }.sortedByDescending { it.submissionDate }
                    trySend(AppResult.Success(items))
                }
            }
        awaitClose { listener.remove() }
    }

    fun observeAll(): Flow<AppResult<List<IncapacidadItem>>> = callbackFlow {
        val listener = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(AppResult.Error(error.localizedMessage ?: "Error al observar incapacidades."))
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val items = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(IncapacidadItem::class.java)
                }.sortedByDescending { it.submissionDate }
                trySend(AppResult.Success(items))
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Comprueba si el estudiante ya tiene una incapacidad APROBADA
     * que cruce cualquier día del rango solicitado.
     */
    suspend fun hasPendingOrApprovedOverlap(
        studentId: String,
        startDate: String,
        endDate: String
    ): AppResult<Boolean> {
        return try {
            val snapshot = collection
                .whereEqualTo("studentId", studentId)
                .get()
                .await()

            val overlaps = snapshot.documents.any { document ->
                val status = document.getString("status").orEmpty()
                val existingStart = document.getString("startDate").orEmpty()
                val existingEnd = document.getString("endDate").orEmpty()

                (
                        status.equals("Aprobada", ignoreCase = true) ||
                                status.equals("Pendiente", ignoreCase = true)
                        ) &&
                        existingStart.isNotBlank() &&
                        existingEnd.isNotBlank() &&
                        existingStart <= endDate &&
                        existingEnd >= startDate
            }

            AppResult.Success(overlaps)

        } catch (e: Exception) {
            AppResult.Error(
                e.localizedMessage
                    ?: "No fue posible validar las fechas ya aprobadas."
            )
        }
    }

    suspend fun getById(id: String): AppResult<IncapacidadItem?> {
        return try {
            val snapshot = collection.document(id).get().await()
            val item = snapshot.toObject(IncapacidadItem::class.java)
            AppResult.Success(item)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al obtener la incapacidad.")
        }
    }

    suspend fun updateStatus(
        id: String,
        status: String,
        observations: String,
        reviewedBy: String
    ): AppResult<Unit> {
        return try {
            val updates = mapOf(
                "status" to status,
                "observations" to observations,
                "reviewedBy" to reviewedBy
            )
            collection.document(id).update(updates).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al actualizar la incapacidad.")
        }
    }

    suspend fun deletePending(id: String): AppResult<Unit> {
        return try {
            val document = collection.document(id)
            val snapshot = document.get().await()

            if (!snapshot.exists()) {
                return AppResult.Error("La solicitud ya no existe.")
            }

            val status = snapshot.getString("status").orEmpty()

            if (!status.equals("Pendiente", ignoreCase = true)) {
                return AppResult.Error(
                    "Solo puedes eliminar solicitudes que estén pendientes."
                )
            }

            document.delete().await()

            AppResult.Success(Unit)

        } catch (e: Exception) {
            AppResult.Error(
                e.localizedMessage ?: "Error al eliminar la incapacidad."
            )
        }
    }
}

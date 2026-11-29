package com.example.unisalud_app.repository

import com.example.unisalud_app.model.ScheduleItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ScheduleRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun saveSchedule(uid: String, items: List<ScheduleItem>): AppResult<Unit> {
        return try {
            val scheduleRef = db.collection("users").document(uid).collection("scheduleItems")
            val oldDocs = scheduleRef.get().await()

            val batch = db.batch()
            for (doc in oldDocs.documents) {
                batch.delete(doc.reference)
            }
            for (item in items) {
                val newDocRef = scheduleRef.document()
                batch.set(newDocRef, item)
            }
            batch.commit().await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al guardar el horario.")
        }
    }

    suspend fun getSchedule(uid: String): AppResult<List<ScheduleItem>> {
        return try {
            val scheduleRef = db.collection("users").document(uid).collection("scheduleItems")
            val snapshot = scheduleRef.get().await()
            val items = snapshot.toObjects(ScheduleItem::class.java)
            AppResult.Success(items)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al obtener el horario.")
        }
    }
}

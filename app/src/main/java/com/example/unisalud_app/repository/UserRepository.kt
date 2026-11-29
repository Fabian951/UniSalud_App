package com.example.unisalud_app.repository

import com.example.unisalud_app.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection = db.collection("users")

    suspend fun createUser(user: User): AppResult<Unit> {
        return try {
            usersCollection.document(user.id).set(user).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al crear el usuario.")
        }
    }

    suspend fun getUser(uid: String): AppResult<User?> {
        return try {
            val snapshot = usersCollection.document(uid).get().await()
            val user = snapshot.toObject(User::class.java)
            AppResult.Success(user)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al obtener el usuario.")
        }
    }

    suspend fun setHasSchedule(uid: String, value: Boolean): AppResult<Unit> {
        return try {
            usersCollection.document(uid).update("hasSchedule", value).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Error al actualizar la configuración del horario.")
        }
    }
}

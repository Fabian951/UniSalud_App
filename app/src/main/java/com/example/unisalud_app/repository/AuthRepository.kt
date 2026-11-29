package com.example.unisalud_app.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    fun currentUserId(): String? = auth.currentUser?.uid

    suspend fun register(email: String, password: String): AppResult<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
            if (uid != null) {
                AppResult.Success(uid)
            } else {
                AppResult.Error("No se pudo obtener el ID del usuario registrado.")
            }
        } catch (e: Exception) {
            AppResult.Error(mapError(e))
        }
    }

    suspend fun login(email: String, password: String): AppResult<String> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
            if (uid != null) {
                AppResult.Success(uid)
            } else {
                AppResult.Error("No se pudo obtener el ID del usuario.")
            }
        } catch (e: Exception) {
            AppResult.Error(mapError(e))
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun mapError(e: Exception): String {
        return when (e) {
            is FirebaseAuthUserCollisionException -> "El correo electrónico ya está registrado."
            is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil. Debe tener al menos 6 caracteres."
            is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
            is FirebaseAuthInvalidUserException -> "Usuario no encontrado o deshabilitado."
            is FirebaseNetworkException -> "Sin conexión a internet. Verifica tu red."
            else -> e.localizedMessage ?: "Ocurrió un error inesperado."
        }
    }
}

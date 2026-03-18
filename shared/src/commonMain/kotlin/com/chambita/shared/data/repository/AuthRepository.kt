package com.chambita.shared.data.repository

import com.chambita.shared.data.model.Rol
import com.chambita.shared.data.model.Usuario
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    // Usuario actualmente logueado (null = no autenticado)
    val usuarioActual: Flow<Usuario?>

    suspend fun registrar(email: String, password: String, nombre: String, rol: Rol): Result<Usuario>

    suspend fun login(email: String, password: String): Result<Usuario>

    suspend fun logout()

    fun estaAutenticado(): Boolean
}

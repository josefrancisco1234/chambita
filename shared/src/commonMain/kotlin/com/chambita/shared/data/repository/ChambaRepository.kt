package com.chambita.shared.data.repository

import com.chambita.shared.data.model.Chamba
import com.chambita.shared.data.model.Categoria
import kotlinx.coroutines.flow.Flow

interface ChambaRepository {
    // Chambero: ver chambas disponibles
    fun getChambasDisponibles(categoria: Categoria? = null): Flow<List<Chamba>>

    // Empleador: ver sus chambas publicadas
    fun getMisChambas(empleadorId: String): Flow<List<Chamba>>

    // Publicar una nueva chamba
    suspend fun publicarChamba(chamba: Chamba): Result<String>

    // Chambero acepta una chamba
    suspend fun aceptarChamba(chambaId: String, chamberoId: String): Result<Unit>

    // Marcar chamba como completada
    suspend fun completarChamba(chambaId: String): Result<Unit>

    // Cancelar chamba
    suspend fun cancelarChamba(chambaId: String): Result<Unit>

    // Obtener chamba por id
    suspend fun getChambaById(chambaId: String): Result<Chamba>
}

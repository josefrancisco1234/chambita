package com.chambita.shared.domain.usecase

import com.chambita.shared.data.model.Categoria
import com.chambita.shared.data.model.Chamba
import com.chambita.shared.data.repository.ChambaRepository

class PublicarChambaUseCase(private val repository: ChambaRepository) {

    suspend operator fun invoke(
        titulo: String,
        descripcion: String,
        categoria: Categoria,
        precio: Double,
        empleadorId: String,
        empleadorNombre: String
    ): Result<String> {
        if (titulo.isBlank()) return Result.failure(Exception("El título no puede estar vacío"))
        if (descripcion.isBlank()) return Result.failure(Exception("La descripción no puede estar vacía"))
        if (precio <= 0) return Result.failure(Exception("El precio debe ser mayor a 0"))

        val chamba = Chamba(
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            categoria = categoria,
            precio = precio,
            empleadorId = empleadorId,
            empleadorNombre = empleadorNombre,
            fechaPublicacion = currentTimeMillis()
        )

        return repository.publicarChamba(chamba)
    }
}

// expect/actual para obtener tiempo en KMP
expect fun currentTimeMillis(): Long

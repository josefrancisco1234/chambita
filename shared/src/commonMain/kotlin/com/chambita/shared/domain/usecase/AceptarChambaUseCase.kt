package com.chambita.shared.domain.usecase

import com.chambita.shared.data.repository.ChambaRepository

class AceptarChambaUseCase(private val repository: ChambaRepository) {

    suspend operator fun invoke(chambaId: String, chamberoId: String): Result<Unit> {
        if (chambaId.isBlank()) return Result.failure(Exception("ID de chamba inválido"))
        return repository.aceptarChamba(chambaId, chamberoId)
    }
}

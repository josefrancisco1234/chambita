package com.chambita.shared.domain.usecase

import com.chambita.shared.data.model.Categoria
import com.chambita.shared.data.model.Chamba
import com.chambita.shared.data.repository.ChambaRepository
import kotlinx.coroutines.flow.Flow

class BuscarChambasUseCase(private val repository: ChambaRepository) {

    operator fun invoke(categoria: Categoria? = null): Flow<List<Chamba>> {
        return repository.getChambasDisponibles(categoria)
    }
}

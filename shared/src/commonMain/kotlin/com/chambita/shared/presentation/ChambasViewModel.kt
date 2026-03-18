package com.chambita.shared.presentation

import com.chambita.shared.data.model.Categoria
import com.chambita.shared.data.model.Chamba
import com.chambita.shared.data.repository.ChambaRepository
import com.chambita.shared.domain.usecase.AceptarChambaUseCase
import com.chambita.shared.domain.usecase.BuscarChambasUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class ChambasState(
    val chambas: List<Chamba> = emptyList(),
    val categoriaSeleccionada: Categoria? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val accionExitosa: Boolean = false
)

class ChambasViewModel(
    private val repository: ChambaRepository,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
) {
    private val buscarChambasUseCase = BuscarChambasUseCase(repository)
    private val aceptarChambaUseCase = AceptarChambaUseCase(repository)

    private val _state = MutableStateFlow(ChambasState())
    val state: StateFlow<ChambasState> = _state.asStateFlow()

    private var observerJob: Job? = null

    init {
        cargarChambas()
    }

    fun cargarChambas(categoria: Categoria? = null) {
        observerJob?.cancel()
        _state.value = _state.value.copy(cargando = true, categoriaSeleccionada = categoria)

        observerJob = buscarChambasUseCase(categoria)
            .onEach { lista ->
                _state.value = _state.value.copy(chambas = lista, cargando = false)
            }
            .launchIn(scope)
    }

    fun aceptarChamba(chambaId: String, chamberoId: String) {
        scope.launch {
            _state.value = _state.value.copy(cargando = true, error = null)
            aceptarChambaUseCase(chambaId, chamberoId)
                .onSuccess {
                    _state.value = _state.value.copy(cargando = false, accionExitosa = true)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message, cargando = false)
                }
        }
    }

    fun limpiarError() {
        _state.value = _state.value.copy(error = null)
    }

    fun limpiarAccion() {
        _state.value = _state.value.copy(accionExitosa = false)
    }
}

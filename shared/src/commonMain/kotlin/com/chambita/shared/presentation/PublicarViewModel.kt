package com.chambita.shared.presentation

import com.chambita.shared.data.model.Categoria
import com.chambita.shared.data.repository.ChambaRepository
import com.chambita.shared.domain.usecase.PublicarChambaUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PublicarState(
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: Categoria = Categoria.OTRO,
    val precio: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val publicado: Boolean = false
)

class PublicarViewModel(
    private val repository: ChambaRepository,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
) {
    private val publicarUseCase = PublicarChambaUseCase(repository)

    private val _state = MutableStateFlow(PublicarState())
    val state: StateFlow<PublicarState> = _state.asStateFlow()

    fun onTituloChange(value: String)      { _state.value = _state.value.copy(titulo = value) }
    fun onDescripcionChange(value: String) { _state.value = _state.value.copy(descripcion = value) }
    fun onCategoriaChange(value: Categoria){ _state.value = _state.value.copy(categoria = value) }
    fun onPrecioChange(value: String)      { _state.value = _state.value.copy(precio = value) }

    fun publicar(empleadorId: String, empleadorNombre: String) {
        val precio = _state.value.precio.toDoubleOrNull() ?: run {
            _state.value = _state.value.copy(error = "Ingresa un precio válido")
            return
        }

        scope.launch {
            _state.value = _state.value.copy(cargando = true, error = null)
            publicarUseCase(
                titulo = _state.value.titulo,
                descripcion = _state.value.descripcion,
                categoria = _state.value.categoria,
                precio = precio,
                empleadorId = empleadorId,
                empleadorNombre = empleadorNombre
            )
                .onSuccess { _state.value = _state.value.copy(cargando = false, publicado = true) }
                .onFailure { e -> _state.value = _state.value.copy(error = e.message, cargando = false) }
        }
    }

    fun limpiarError() { _state.value = _state.value.copy(error = null) }
}

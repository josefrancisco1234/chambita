package com.chambita.shared.presentation

import com.chambita.shared.data.model.Rol
import com.chambita.shared.data.model.Usuario
import com.chambita.shared.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class AuthState(
    val usuario: Usuario? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
) {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        // Observar cambios de sesión
        authRepository.usuarioActual
            .onEach { usuario -> _state.value = _state.value.copy(usuario = usuario) }
            .launchIn(scope)
    }

    fun login(email: String, password: String) {
        scope.launch {
            _state.value = _state.value.copy(cargando = true, error = null)
            authRepository.login(email, password)
                .onSuccess { usuario ->
                    _state.value = _state.value.copy(usuario = usuario, cargando = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message, cargando = false)
                }
        }
    }

    fun registrar(email: String, password: String, nombre: String, rol: Rol) {
        scope.launch {
            _state.value = _state.value.copy(cargando = true, error = null)
            authRepository.registrar(email, password, nombre, rol)
                .onSuccess { usuario ->
                    _state.value = _state.value.copy(usuario = usuario, cargando = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message, cargando = false)
                }
        }
    }

    fun logout() {
        scope.launch { authRepository.logout() }
    }

    fun limpiarError() {
        _state.value = _state.value.copy(error = null)
    }
}

package com.chambita.shared.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val email: String = "",
    val fotoUrl: String? = null,
    val rol: Rol = Rol.CHAMBERO,
    val rating: Double = 0.0,
    val totalChambas: Int = 0
)

enum class Rol {
    EMPLEADOR,
    CHAMBERO
}

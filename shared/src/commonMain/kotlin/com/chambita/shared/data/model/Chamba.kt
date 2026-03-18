package com.chambita.shared.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Chamba(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: Categoria = Categoria.OTRO,
    val precio: Double = 0.0,
    val empleadorId: String = "",
    val empleadorNombre: String = "",
    val chamberoId: String? = null,
    val estado: EstadoChamba = EstadoChamba.DISPONIBLE,
    val fechaPublicacion: Long = 0L
)

enum class EstadoChamba {
    DISPONIBLE,
    TOMADA,
    COMPLETADA,
    CANCELADA
}

enum class Categoria(val label: String) {
    MASCOTAS("Mascotas"),
    LIMPIEZA("Limpieza"),
    MANDADOS("Mandados"),
    REPARACIONES("Reparaciones"),
    TRANSPORTE("Transporte"),
    OTRO("Otro")
}

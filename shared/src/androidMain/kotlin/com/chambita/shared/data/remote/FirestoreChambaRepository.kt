package com.chambita.shared.data.remote

import com.chambita.shared.data.model.Categoria
import com.chambita.shared.data.model.Chamba
import com.chambita.shared.data.model.EstadoChamba
import com.chambita.shared.data.repository.ChambaRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreChambaRepository : ChambaRepository {

    private val db = FirebaseFirestore.getInstance()
    private val coleccion = db.collection("chambas")

    override fun getChambasDisponibles(categoria: Categoria?): Flow<List<Chamba>> = callbackFlow {
        var query: Query = coleccion
            .whereEqualTo("estado", EstadoChamba.DISPONIBLE.name)
            .orderBy("fechaPublicacion", Query.Direction.DESCENDING)

        if (categoria != null) {
            query = query.whereEqualTo("categoria", categoria.name)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val lista = snapshot?.documents?.mapNotNull { it.toObject(Chamba::class.java) }
                ?: emptyList()
            trySend(lista)
        }
        awaitClose { listener.remove() }
    }

    override fun getMisChambas(empleadorId: String): Flow<List<Chamba>> = callbackFlow {
        val listener = coleccion
            .whereEqualTo("empleadorId", empleadorId)
            .orderBy("fechaPublicacion", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val lista = snapshot?.documents?.mapNotNull { it.toObject(Chamba::class.java) }
                    ?: emptyList()
                trySend(lista)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun publicarChamba(chamba: Chamba): Result<String> = runCatching {
        val ref = coleccion.document()
        val chambaConId = chamba.copy(id = ref.id)
        ref.set(chambaConId).await()
        ref.id
    }

    override suspend fun aceptarChamba(chambaId: String, chamberoId: String): Result<Unit> =
        runCatching {
            coleccion.document(chambaId).update(
                mapOf(
                    "chamberoId" to chamberoId,
                    "estado" to EstadoChamba.TOMADA.name
                )
            ).await()
        }

    override suspend fun completarChamba(chambaId: String): Result<Unit> = runCatching {
        coleccion.document(chambaId).update("estado", EstadoChamba.COMPLETADA.name).await()
    }

    override suspend fun cancelarChamba(chambaId: String): Result<Unit> = runCatching {
        coleccion.document(chambaId).update("estado", EstadoChamba.CANCELADA.name).await()
    }

    override suspend fun getChambaById(chambaId: String): Result<Chamba> = runCatching {
        val doc = coleccion.document(chambaId).get().await()
        doc.toObject(Chamba::class.java) ?: error("Chamba no encontrada")
    }
}

package com.chambita.shared.data.remote

import com.chambita.shared.data.model.Rol
import com.chambita.shared.data.model.Usuario
import com.chambita.shared.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository : AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override val usuarioActual: Flow<Usuario?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                trySend(null)
            } else {
                // Buscar datos del usuario en Firestore
                db.collection("usuarios").document(firebaseUser.uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        trySend(doc.toObject(Usuario::class.java))
                    }
                    .addOnFailureListener { trySend(null) }
            }
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun registrar(
        email: String, password: String, nombre: String, rol: Rol
    ): Result<Usuario> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("No se pudo obtener UID")

        val usuario = Usuario(id = uid, nombre = nombre, email = email, rol = rol)
        db.collection("usuarios").document(uid).set(usuario).await()
        usuario
    }

    override suspend fun login(email: String, password: String): Result<Usuario> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("No se pudo obtener UID")

        val doc = db.collection("usuarios").document(uid).get().await()
        doc.toObject(Usuario::class.java) ?: error("Usuario no encontrado en Firestore")
    }

    override suspend fun logout() {
        auth.signOut()
    }

    override fun estaAutenticado(): Boolean = auth.currentUser != null
}

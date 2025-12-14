package com.example.compot.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class UserRepositoryFirebase {

    private val firestore = FirebaseFirestore.getInstance()
    private val users = firestore.collection("users")

    fun getUser(uid: String): Flow<UserEntity?> = callbackFlow {
        val listener = users.document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(UserEntity::class.java))
            }

        awaitClose { listener.remove() }
    }

    suspend fun updateUser(user: UserEntity) {
        users.document(user.uid).set(user)
    }

    suspend fun createUser(user: UserEntity) {
        users.document(user.uid).set(user)
    }

    suspend fun deleteUser(uid: String) {
        users.document(uid).delete()
    }
}

package com.example.almatyplaces.data.repository

import com.example.almatyplaces.data.mapper.toDomain
import com.example.almatyplaces.data.remote.FavoriteDto
import com.example.almatyplaces.domain.model.Favorite
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.repository.FavoritesRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** Stores favorites in Firestore under users/{uid}/favorites. */
class FavoritesRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : FavoritesRepository {

    private fun collection(uid: String): CollectionReference =
        db.collection("users").document(uid).collection("favorites")

    private fun myCollection(): CollectionReference {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        return collection(uid)
    }

    // Current uid; changes on sign in and sign out.
    private fun uidFlow(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observe(): Flow<List<Favorite>> = uidFlow().flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            collection(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot -> snapshot.toObjects(FavoriteDto::class.java).map { it.toDomain() } }
        }
    }

    override suspend fun add(place: Place) {
        myCollection().document(place.id.toString())
            .set(FavoriteDto(placeId = place.id, name = place.name)).await()
    }

    override suspend fun remove(placeId: Int) {
        myCollection().document(placeId.toString()).delete().await()
    }

    override suspend fun setVisited(placeId: Int, visited: Boolean) {
        myCollection().document(placeId.toString()).update("visited", visited).await()
    }
}

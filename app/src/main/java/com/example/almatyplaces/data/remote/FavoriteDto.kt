package com.example.almatyplaces.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** Firestore document users/{uid}/favorites/{placeId}. */
data class FavoriteDto(
    @DocumentId val id: String = "",
    val placeId: Int = 0,
    val name: String = "",
    val visited: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

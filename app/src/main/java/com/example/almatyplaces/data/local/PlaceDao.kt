package com.example.almatyplaces.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PlaceDao {

    @Query("SELECT * FROM places ORDER BY id")
    abstract fun observeAll(): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE id = :id")
    abstract fun observeById(id: Int): Flow<PlaceEntity?>

    @Query("SELECT COALESCE(MAX(id), 0) FROM places WHERE isCustom = 1")
    abstract suspend fun maxCustomId(): Int

    @Upsert
    abstract suspend fun upsert(entity: PlaceEntity)

    @Upsert
    abstract suspend fun upsertAll(entities: List<PlaceEntity>)

    @Query("DELETE FROM places WHERE id = :id")
    abstract suspend fun deleteById(id: Int)

    @Query("DELETE FROM places WHERE isCustom = 0")
    abstract suspend fun deleteRemote()

    /** Replaces the cached API places and keeps the places created by the user. */
    @Transaction
    open suspend fun replaceRemote(entities: List<PlaceEntity>) {
        deleteRemote()
        upsertAll(entities)
    }
}

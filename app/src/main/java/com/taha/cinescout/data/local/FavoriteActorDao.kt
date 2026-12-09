package com.taha.cinescout.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteActorDao {

    @Query("SELECT * FROM favorite_actors WHERE ownerEmail = :ownerEmail ORDER BY name ASC")
    fun getAll(ownerEmail: String): Flow<List<FavoriteActorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(actor: FavoriteActorEntity)

    @Query("DELETE FROM favorite_actors WHERE ownerEmail = :ownerEmail AND actorId = :actorId")
    suspend fun deleteById(ownerEmail: String, actorId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_actors WHERE ownerEmail = :ownerEmail AND actorId = :actorId)")
    suspend fun isFavorite(ownerEmail: String, actorId: Int): Boolean

    @Query("SELECT COUNT(*) FROM favorite_actors WHERE ownerEmail = :ownerEmail")
    fun countFavorites(ownerEmail: String): Flow<Int>
}

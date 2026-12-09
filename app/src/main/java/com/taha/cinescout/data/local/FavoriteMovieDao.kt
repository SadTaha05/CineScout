package com.taha.cinescout.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMovieDao {

    @Query("SELECT * FROM favorites WHERE ownerEmail = :ownerEmail")
    fun getAllFavorites(ownerEmail: String): Flow<List<FavoriteMovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: FavoriteMovieEntity)

    @Query("DELETE FROM favorites WHERE ownerEmail = :ownerEmail AND movieId = :movieId")
    suspend fun deleteByMovieId(ownerEmail: String, movieId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE ownerEmail = :ownerEmail AND movieId = :movieId)")
    suspend fun isFavorite(ownerEmail: String, movieId: Int): Boolean
}

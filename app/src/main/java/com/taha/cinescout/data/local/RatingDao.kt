package com.taha.cinescout.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RatingDao {

    @Query("SELECT * FROM ratings WHERE ownerEmail = :ownerEmail")
    fun getAll(ownerEmail: String): Flow<List<RatingEntity>>

    @Query("SELECT rating FROM ratings WHERE ownerEmail = :ownerEmail AND movieId = :movieId LIMIT 1")
    suspend fun getRating(ownerEmail: String, movieId: Int): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rating: RatingEntity)

    @Query("DELETE FROM ratings WHERE ownerEmail = :ownerEmail AND movieId = :movieId")
    suspend fun deleteByMovieId(ownerEmail: String, movieId: Int)
}

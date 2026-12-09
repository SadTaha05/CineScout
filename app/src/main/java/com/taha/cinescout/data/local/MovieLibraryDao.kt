package com.taha.cinescout.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieLibraryDao {

    @Query("""
        SELECT * FROM movie_library 
        WHERE ownerEmail = :ownerEmail AND status = :status 
        ORDER BY updatedAt DESC
    """)
    fun getByStatus(ownerEmail: String, status: LibraryStatus): Flow<List<MovieLibraryEntity>>

    @Query("""
        SELECT status FROM movie_library 
        WHERE ownerEmail = :ownerEmail AND movieId = :movieId 
        LIMIT 1
    """)
    suspend fun getStatus(ownerEmail: String, movieId: Int): LibraryStatus?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MovieLibraryEntity)

    @Query("DELETE FROM movie_library WHERE ownerEmail = :ownerEmail AND movieId = :movieId")
    suspend fun deleteByMovieId(ownerEmail: String, movieId: Int)

    @Query("DELETE FROM movie_library WHERE ownerEmail = :ownerEmail")
    suspend fun clearAll(ownerEmail: String)
}

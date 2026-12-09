package com.taha.cinescout.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "movie_library",
    indices = [Index(value = ["ownerEmail", "movieId"], unique = true)]
)
data class MovieLibraryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerEmail: String,
    val movieId: Int,
    val status: LibraryStatus,
    val updatedAt: Long = System.currentTimeMillis()
)

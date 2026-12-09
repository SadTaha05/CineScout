package com.taha.cinescout.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["ownerEmail", "movieId"], unique = true)]
)
data class FavoriteMovieEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerEmail: String,
    val movieId: Int,
    val title: String,
    val posterUrl: String?
)

package com.taha.cinescout.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ratings",
    indices = [Index(value = ["ownerEmail", "movieId"], unique = true)]
)
data class RatingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerEmail: String,
    val movieId: Int,
    val rating: Int
)

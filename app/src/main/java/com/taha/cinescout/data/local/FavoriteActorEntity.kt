package com.taha.cinescout.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorite_actors",
    indices = [Index(value = ["ownerEmail", "actorId"], unique = true)]
)
data class FavoriteActorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerEmail: String,
    val actorId: Int,
    val name: String,
    val profilePath: String?,
    val department: String?
)

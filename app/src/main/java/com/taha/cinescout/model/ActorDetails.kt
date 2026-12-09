package com.taha.cinescout.model

data class ActorDetails(
    val id: Int,
    val name: String,
    val biography: String,
    val profilePath: String?,
    val birthday: String?,
    val placeOfBirth: String?,
    val department: String?
)

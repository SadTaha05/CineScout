package com.taha.cinescout.model

data class ActorMovieCredit(
    val movieId: Int,
    val title: String,
    val posterPath: String?,
    val releaseDate: String,
    val rating: Double,
    val roleLabel: String
)

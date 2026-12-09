package com.taha.cinescout.model

// This data class represents a movie from the TMDb API
data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?, // This is just a path like "/abc123.jpg"
    val releaseDate: String,
    val voteAverage: Double
)
package com.taha.cinescout.data.remote

/**
 * DTO = Data Transfer Object
 * This matches the JSON response of: GET /movie/{movie_id}
 */
data class MovieDetailsDto(
    val id: Int,
    val title: String,
    val overview: String,
    val poster_path: String?,
    val backdrop_path: String?,
    val release_date: String?,
    val runtime: Int?,
    val vote_average: Double,
    val genres: List<GenreDto> = emptyList()
)

data class GenreDto(
    val id: Int,
    val name: String
)

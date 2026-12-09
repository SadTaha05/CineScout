package com.taha.cinescout.data.remote

data class PersonMovieCreditsDto(
    val cast: List<PersonMovieCastDto> = emptyList()
)

data class PersonMovieCastDto(
    val id: Int,
    val title: String?,
    val poster_path: String?,
    val release_date: String?,
    val vote_average: Double?,
    val character: String?
)

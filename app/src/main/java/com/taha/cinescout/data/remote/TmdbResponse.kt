// File: app/src/main/java/com/taha/cinescout/data/remote/TmdbResponse.kt
package com.taha.cinescout.data.remote

import com.taha.cinescout.model.Movie

/**
 * This matches the JSON structure from TMDb's "movie/popular" endpoint.
 */
data class TmdbMovieResponse(
    val page: Int,
    val results: List<RemoteMovie>,
    val total_pages: Int,
    val total_results: Int
)

/**
 * This represents a movie as it comes from the TMDb API.
 * We'll convert it to our app's [Movie] model later.
 */
data class RemoteMovie(
    val id: Int,
    val title: String,
    val overview: String,
    val poster_path: String?,
    val release_date: String?,
    val vote_average: Double
)
// File: app/src/main/java/com/taha/cinescout/data/ApiConfig.kt
package com.taha.cinescout.data

/**
 * Contains constants and helpers for API configuration.
 */
object ApiConfig {
    const val TMDB_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"

    // Common image sizes
    const val IMAGE_SIZE_SMALL = "w185"
    const val IMAGE_SIZE_MEDIUM = "w342"
    const val IMAGE_SIZE_LARGE = "w500"

    /**
     * Builds a complete image URL from a poster path.
     */
    fun buildImageUrl(posterPath: String?, size: String = IMAGE_SIZE_MEDIUM): String? {
        return if (!posterPath.isNullOrEmpty()) {
            "$TMDB_IMAGE_BASE_URL$size$posterPath"
        } else {
            null
        }
    }
}
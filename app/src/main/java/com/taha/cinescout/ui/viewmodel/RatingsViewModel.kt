package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.local.RatingDao
import com.taha.cinescout.data.local.RatingEntity
import com.taha.cinescout.data.repository.MovieRepository
import com.taha.cinescout.model.MovieDetails
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RatedMovieUi(
    val movieId: Int,
    val title: String,
    val posterPath: String?,
    val rating: Int
)

class RatingViewModel(
    app: Application,
    private val ratingDao: RatingDao
) : AndroidViewModel(app) {

    private val repository = MovieRepository().apply {
        initDatabase(app)
    }

    private val context = app.applicationContext

    private val movieCache = MutableStateFlow<Map<Int, MovieDetails>>(emptyMap())
    private val loadingIds = mutableSetOf<Int>()

    private val ownerEmailFlow = AuthSession.emailFlow
        .map { it ?: "guest@cinescout.app" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, "guest@cinescout.app")

    val ratings: StateFlow<List<RatingEntity>> =
        ownerEmailFlow.flatMapLatest { email ->
            ratingDao.getAll(email)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val ratedMoviesUi: StateFlow<List<RatedMovieUi>> =
        combine(ratings, movieCache) { list, cache ->
            list.map { r ->
                val details = cache[r.movieId]
                RatedMovieUi(
                    movieId = r.movieId,
                    title = details?.title ?: "Movie #${r.movieId}",
                    posterPath = details?.posterPath,
                    rating = r.rating
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            ratings.collect { list ->
                list.map { it.movieId }.distinct().forEach { ensureMovieLoaded(it) }
            }
        }
    }

    private fun ensureMovieLoaded(movieId: Int) {
        if (movieCache.value.containsKey(movieId)) return
        if (!loadingIds.add(movieId)) return

        viewModelScope.launch {
            try {
                repository.getMovieDetails(movieId).collect { details ->
                    movieCache.update { old -> old + (movieId to details) }
                }
            } finally {
                loadingIds.remove(movieId)
            }
        }
    }

    fun setRating(movieId: Int, rating: Int) {
        val safe = rating.coerceIn(1, 5)
        val ownerEmail = AuthSession.currentEmailOrGuest(context)

        viewModelScope.launch {
            ratingDao.upsert(
                RatingEntity(
                    ownerEmail = ownerEmail,
                    movieId = movieId,
                    rating = safe
                )
            )
            ensureMovieLoaded(movieId)
        }
    }

    fun removeRating(movieId: Int) {
        val ownerEmail = AuthSession.currentEmailOrGuest(context)

        viewModelScope.launch {
            ratingDao.deleteByMovieId(ownerEmail, movieId)
        }
    }
}

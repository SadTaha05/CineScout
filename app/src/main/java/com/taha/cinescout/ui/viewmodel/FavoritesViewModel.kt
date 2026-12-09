package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.local.FavoriteMovieEntity
import com.taha.cinescout.data.repository.MovieRepository
import com.taha.cinescout.model.Movie
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository().apply {
        initDatabase(application.applicationContext)
    }

    private val ownerEmailFlow: StateFlow<String?> =
        AuthSession.emailFlow

    val favorites: StateFlow<List<FavoriteMovieEntity>> =
        ownerEmailFlow
            .filterNotNull()
            .flatMapLatest { email ->
                repository.getFavorites(email)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun removeFavorite(fav: FavoriteMovieEntity) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value ?: return@launch

            repository.removeFavorite(
                email,
                Movie(
                    id = fav.movieId,
                    title = fav.title,
                    posterPath = fav.posterUrl,
                    overview = "",
                    releaseDate = "",
                    voteAverage = 0.0
                )
            )
        }
    }
}

package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.repository.MovieRepository
import com.taha.cinescout.model.Movie
import com.taha.cinescout.model.MovieDetails
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository().apply {
        initDatabase(application.applicationContext)
    }

    private var currentMovie: Movie? = null

    private val _details = MutableStateFlow<MovieDetails?>(null)
    val details: StateFlow<MovieDetails?> = _details.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val ownerEmailFlow = AuthSession.emailFlow

    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                repository.getMovieDetails(movieId).collect { data ->
                    _details.value = data

                    currentMovie = Movie(
                        id = data.id,
                        title = data.title,
                        overview = data.overview,
                        posterPath = data.posterPath,
                        releaseDate = data.releaseDate,
                        voteAverage = data.voteAverage
                    )

                    val email = ownerEmailFlow.value
                    _isFavorite.value =
                        if (email != null) repository.isFavorite(email, data.id)
                        else false

                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load details: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val email = ownerEmailFlow.value ?: return@launch
            val movie = currentMovie ?: return@launch

            if (_isFavorite.value) {
                repository.removeFavorite(email, movie)
                _isFavorite.value = false
            } else {
                repository.addFavorite(email, movie)
                _isFavorite.value = true
            }
        }
    }
}

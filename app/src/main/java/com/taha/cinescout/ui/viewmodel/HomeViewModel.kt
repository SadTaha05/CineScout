package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.repository.MovieRepository
import com.taha.cinescout.model.Movie
import com.taha.cinescout.ui.HomeSort
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository().apply {
        initDatabase(application.applicationContext)
    }

    private val ownerEmailFlow: StateFlow<String> =
        AuthSession.emailFlow
            .map { it ?: "guest@cinescout.app" }
            .stateIn(viewModelScope, SharingStarted.Eagerly, "guest@cinescout.app")

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    // ✅ NEW: Selected genre & sort
    private val _selectedGenreId = MutableStateFlow<Int?>(null)
    val selectedGenreId: StateFlow<Int?> = _selectedGenreId.asStateFlow()

    private val _homeSort = MutableStateFlow(HomeSort.NEWEST)
    val homeSort: StateFlow<HomeSort> = _homeSort.asStateFlow()

    init {
        viewModelScope.launch {
            ownerEmailFlow.flatMapLatest { email ->
                repository.getFavorites(email)
            }.collect { favorites ->
                _favoriteIds.value = favorites.map { it.movieId }.toSet()
            }
        }
    }

    // ---------------- Feed ----------------

    fun loadHomeFeed(sort: HomeSort, genreId: Int?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _searchQuery.value = ""

            try {
                when {
                    genreId != null -> {
                        repository.discoverMoviesByGenre(genreId).collect {
                            _movies.value = it
                        }
                    }

                    sort == HomeSort.TOP_RATED -> {
                        repository.getTopRatedMovies().collect {
                            _movies.value = it
                        }
                    }

                    sort == HomeSort.POPULAR -> {
                        repository.getPopularMovies().collect {
                            _movies.value = it
                        }
                    }

                    else -> { // NEWEST default
                        repository.getNewestMovies().collect {
                            _movies.value = it
                        }
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setGenre(genreId: Int?) {
        _selectedGenreId.value = genreId
    }

    fun setSort(sort: HomeSort) {
        _homeSort.value = sort
    }

    // ---------------- Search ----------------

    fun searchMovies(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _searchQuery.value = query

            try {
                if (query.isNotBlank()) {
                    repository.searchMovies(query).collect {
                        _movies.value = it
                    }
                } else {
                    loadHomeFeed(_homeSort.value, _selectedGenreId.value)
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        loadHomeFeed(_homeSort.value, _selectedGenreId.value)
    }

    // ---------------- Favorites ----------------

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value
            if (email.isBlank()) return@launch

            val isFav = repository.isFavorite(email, movie.id)
            if (isFav) {
                repository.removeFavorite(email, movie)
            } else {
                repository.addFavorite(email, movie)
            }
        }
    }
}

package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.local.LibraryStatus
import com.taha.cinescout.data.local.MovieLibraryEntity
import com.taha.cinescout.data.repository.MovieRepository
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryMovieUi(
    val movieId: Int,
    val title: String,
    val posterPath: String?,
    val status: LibraryStatus
)

class MovieLibraryViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MovieRepository().apply { initDatabase(app) }

    private val ownerEmailFlow: StateFlow<String> =
        AuthSession.emailFlow
            .map { it ?: "guest@cinescout.app" }
            .stateIn(viewModelScope, SharingStarted.Eagerly, "guest@cinescout.app")

    private val cache = MutableStateFlow<Map<Int, Pair<String, String?>>>(emptyMap())
    private val loadingIds = mutableSetOf<Int>()

    fun library(status: LibraryStatus): StateFlow<List<LibraryMovieUi>> {
        val entitiesFlow: Flow<List<MovieLibraryEntity>> =
            ownerEmailFlow.flatMapLatest { email ->
                repo.getLibraryByStatus(email, status)
            }

        viewModelScope.launch {
            entitiesFlow.collect { list ->
                list.map { it.movieId }.distinct().forEach { ensureLoaded(it) }
            }
        }

        return combine(entitiesFlow, cache) { list, c ->
            list.map { e ->
                val cached = c[e.movieId]
                LibraryMovieUi(
                    movieId = e.movieId,
                    title = cached?.first ?: "Movie #${e.movieId}",
                    posterPath = cached?.second,
                    status = e.status
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    }

    private fun ensureLoaded(movieId: Int) {
        if (cache.value.containsKey(movieId)) return
        if (!loadingIds.add(movieId)) return

        viewModelScope.launch {
            try {
                val details = repo.getMovieDetails(movieId).first()
                cache.update { old -> old + (movieId to (details.title to details.posterPath)) }
            } catch (_: Exception) {
            } finally {
                loadingIds.remove(movieId)
            }
        }
    }

    fun setStatus(movieId: Int, status: LibraryStatus) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value
            repo.setLibraryStatus(email, movieId, status)
            ensureLoaded(movieId)
        }
    }

    fun remove(movieId: Int) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value
            repo.removeFromLibrary(email, movieId)
        }
    }
}

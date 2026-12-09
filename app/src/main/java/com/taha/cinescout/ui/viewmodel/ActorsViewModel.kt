package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.repository.ActorRepository
import com.taha.cinescout.model.Actor
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ActorsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ActorRepository(app)

    private enum class Mode { POPULAR, SEARCH }

    private val ownerEmailFlow = AuthSession.emailFlow

    // UI state
    private val _actors = MutableStateFlow<List<Actor>>(emptyList())
    val actors: StateFlow<List<Actor>> = _actors.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _favMap = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val favMap: StateFlow<Map<Int, Boolean>> = _favMap.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private var mode: Mode = Mode.POPULAR
    private var currentPage: Int = 1
    private var canLoadMore: Boolean = true

    private var fetchJob: Job? = null

    init {
        viewModelScope.launch {
            ownerEmailFlow.collect {
                _favMap.value = emptyMap()
                refreshFavoritesFor(_actors.value)
            }
        }

        viewModelScope.launch {
            _searchText
                .debounce(400)
                .distinctUntilChanged()
                .collect { q ->
                    if (q.isBlank()) {
                        mode = Mode.POPULAR
                        resetPaging()
                        loadPopularActors(reset = true)
                    } else {
                        mode = Mode.SEARCH
                        resetPaging()
                        searchActors(q, reset = true)
                    }
                }
        }

        loadPopularActors(reset = true)
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    fun clearSearch() {
        _searchText.value = ""
    }

    private fun resetPaging() {
        currentPage = 1
        canLoadMore = true
        _actors.value = emptyList()
        _errorMessage.value = null
    }

    fun loadPopularActors(reset: Boolean = false) {
        if (_isLoading.value) return
        if (!canLoadMore && !reset) return

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val pageToLoad = if (reset) 1 else currentPage
                repo.getPopularActors(pageToLoad).collect { list ->
                    if (list.isEmpty()) {
                        canLoadMore = false
                    } else {
                        val merged = if (reset) list else (_actors.value + list).distinctBy { it.id }
                        _actors.value = merged
                        currentPage = pageToLoad + 1
                        refreshFavoritesFor(list)
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load actors"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun searchActors(query: String, reset: Boolean = false) {
        if (_isLoading.value) return
        if (!canLoadMore && !reset) return

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            delay(80)

            try {
                val pageToLoad = if (reset) 1 else currentPage
                repo.searchActors(query, pageToLoad).collect { list ->
                    if (list.isEmpty()) {
                        canLoadMore = false
                    } else {
                        val merged = if (reset) list else (_actors.value + list).distinctBy { it.id }
                        _actors.value = merged
                        currentPage = pageToLoad + 1
                        refreshFavoritesFor(list)
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Search failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadNextPage() {
        if (_isLoading.value) return
        if (!canLoadMore) return

        when (mode) {
            Mode.POPULAR -> loadPopularActors(reset = false)
            Mode.SEARCH -> {
                val q = _searchText.value.trim()
                if (q.isNotBlank()) searchActors(q, reset = false)
            }
        }
    }

    private suspend fun refreshFavoritesFor(list: List<Actor>) {
        val email = ownerEmailFlow.value ?: return
        val current = _favMap.value.toMutableMap()

        list.forEach { actor ->
            if (!current.containsKey(actor.id)) {
                current[actor.id] = repo.isFavorite(email, actor.id)
            }
        }

        _favMap.value = current
    }

    fun toggleFavorite(actor: Actor) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value ?: return@launch
            val isFav = repo.isFavorite(email, actor.id)

            if (isFav) repo.removeFavorite(email, actor.id)
            else repo.addFavorite(email, actor)

            _favMap.update { old -> old + (actor.id to !isFav) }
        }
    }
}

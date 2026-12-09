package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.repository.ActorRepository
import com.taha.cinescout.model.ActorDetails
import com.taha.cinescout.model.ActorMovieCredit
import com.taha.cinescout.model.Actor
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ActorDetailsViewModel(
    app: Application
) : AndroidViewModel(app) {

    private val repo = ActorRepository(app)
    private val ownerEmailFlow = AuthSession.emailFlow

    private val _details = MutableStateFlow<ActorDetails?>(null)
    val details: StateFlow<ActorDetails?> = _details.asStateFlow()

    private val _filmography = MutableStateFlow<List<ActorMovieCredit>>(emptyList())
    val filmography: StateFlow<List<ActorMovieCredit>> = _filmography.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    fun load(actorId: Int) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value
            _isLoading.value = true
            _error.value = null

            try {
                _isFavorite.value = email?.let { repo.isFavorite(it, actorId) } ?: false

                repo.getActorDetails(actorId).collect { d ->
                    _details.value = d
                }

                repo.getFilmography(actorId).collect { list ->
                    _filmography.value = list
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load actor"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(actorId: Int) {
        val d = _details.value ?: return

        viewModelScope.launch {
            val email = ownerEmailFlow.value ?: return@launch
            val isFav = repo.isFavorite(email, actorId)

            if (isFav) {
                repo.removeFavorite(email, actorId)
            } else {
                repo.addFavorite(
                    email,
                    Actor(
                        id = d.id,
                        name = d.name,
                        profilePath = d.profilePath,
                        department = d.department
                    )
                )
            }

            _isFavorite.value = !isFav
        }
    }
}

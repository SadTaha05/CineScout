package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.repository.ActorRepository
import com.taha.cinescout.model.Actor
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FavoriteActorsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ActorRepository(app)

    private val ownerEmailFlow: StateFlow<String?> =
        AuthSession.emailFlow

    val favorites: StateFlow<List<Actor>> =
        ownerEmailFlow
            .filterNotNull()
            .flatMapLatest { email ->
                repo.favorites(email)
            }
            .map { list ->
                list.map {
                    Actor(
                        id = it.actorId,
                        name = it.name,
                        profilePath = it.profilePath,
                        department = it.department
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun remove(actorId: Int) {
        viewModelScope.launch {
            val email = ownerEmailFlow.value ?: return@launch
            repo.removeFavorite(email, actorId)
        }
    }
}

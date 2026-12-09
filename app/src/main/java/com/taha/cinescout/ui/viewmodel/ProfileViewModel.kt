package com.taha.cinescout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taha.cinescout.data.local.DatabaseProvider
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val db = DatabaseProvider.getDatabase(context)

    private val ownerEmailFlow: StateFlow<String> =
        AuthSession.emailFlow
            .map { it ?: "guest@cinescout.app" }
            .stateIn(viewModelScope, SharingStarted.Eagerly, "guest@cinescout.app")

    val email: StateFlow<String> = ownerEmailFlow

    val favoriteActorsCount: StateFlow<Int> =
        ownerEmailFlow.flatMapLatest { email ->
            db.favoriteActorDao().countFavorites(email)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val favoritesCount: StateFlow<Int> =
        ownerEmailFlow.flatMapLatest { email ->
            db.favoriteMovieDao().getAllFavorites(email)
        }.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val ratingsCount: StateFlow<Int> =
        ownerEmailFlow.flatMapLatest { email ->
            db.ratingDao().getAll(email)
        }.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}

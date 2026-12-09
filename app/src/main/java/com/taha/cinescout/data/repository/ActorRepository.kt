package com.taha.cinescout.data.repository

import android.content.Context
import com.taha.cinescout.BuildConfig
import com.taha.cinescout.data.ApiConfig
import com.taha.cinescout.data.di.NetworkModule
import com.taha.cinescout.data.local.DatabaseProvider
import com.taha.cinescout.data.local.FavoriteActorDao
import com.taha.cinescout.data.local.FavoriteActorEntity
import com.taha.cinescout.model.Actor
import com.taha.cinescout.model.ActorDetails
import com.taha.cinescout.model.ActorMovieCredit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ActorRepository(context: Context) {

    private val api = NetworkModule.provideTmdbApi(
        NetworkModule.provideRetrofit(
            NetworkModule.provideOkHttpClient()
        )
    )

    private val favoriteDao: FavoriteActorDao =
        DatabaseProvider.getDatabase(context.applicationContext).favoriteActorDao()

    // ---------------- API ----------------

    fun getPopularActors(page: Int = 1): Flow<List<Actor>> = flow {
        val response = api.getPopularPeople(BuildConfig.TMDB_API_KEY, page)
        if (response.isSuccessful) {
            emit(
                response.body()?.results?.map {
                    Actor(
                        id = it.id,
                        name = it.name,
                        profilePath = ApiConfig.buildImageUrl(it.profile_path),
                        department = it.known_for_department
                    )
                } ?: emptyList()
            )
        } else emit(emptyList())
    }

    fun searchActors(query: String, page: Int = 1): Flow<List<Actor>> = flow {
        val response = api.searchPeople(
            apiKey = BuildConfig.TMDB_API_KEY,
            query = query,
            page = page,
            includeAdult = false
        )
        if (response.isSuccessful) {
            emit(
                response.body()?.results?.map {
                    Actor(
                        id = it.id,
                        name = it.name,
                        profilePath = ApiConfig.buildImageUrl(it.profile_path),
                        department = it.known_for_department
                    )
                } ?: emptyList()
            )
        } else emit(emptyList())
    }

    fun getActorDetails(actorId: Int): Flow<ActorDetails> = flow {
        val response = api.getPersonDetails(actorId, BuildConfig.TMDB_API_KEY)
        if (response.isSuccessful) {
            val dto = response.body() ?: return@flow
            emit(
                ActorDetails(
                    id = dto.id,
                    name = dto.name,
                    biography = dto.biography ?: "",
                    profilePath = ApiConfig.buildImageUrl(dto.profile_path),
                    birthday = dto.birthday,
                    placeOfBirth = dto.place_of_birth,
                    department = dto.known_for_department
                )
            )
        }
    }

    fun getFilmography(actorId: Int): Flow<List<ActorMovieCredit>> = flow {
        val response = api.getPersonMovieCredits(actorId, BuildConfig.TMDB_API_KEY)
        if (response.isSuccessful) {
            emit(
                response.body()?.cast?.map {
                    ActorMovieCredit(
                        movieId = it.id,
                        title = it.title ?: "",
                        posterPath = ApiConfig.buildImageUrl(it.poster_path),
                        releaseDate = it.release_date ?: "",
                        rating = it.vote_average ?: 0.0,
                        roleLabel = it.character ?: ""
                    )
                } ?: emptyList()
            )
        } else emit(emptyList())
    }

    // ---------------- Favorites (DB, scoped by ownerEmail) ----------------

    fun favorites(ownerEmail: String): Flow<List<FavoriteActorEntity>> =
        favoriteDao.getAll(ownerEmail)

    suspend fun addFavorite(ownerEmail: String, actor: Actor) {
        favoriteDao.insert(
            FavoriteActorEntity(
                ownerEmail = ownerEmail,
                actorId = actor.id,
                name = actor.name,
                profilePath = actor.profilePath,
                department = actor.department
            )
        )
    }

    suspend fun removeFavorite(ownerEmail: String, actorId: Int) {
        favoriteDao.deleteById(ownerEmail, actorId)
    }

    suspend fun isFavorite(ownerEmail: String, actorId: Int): Boolean =
        favoriteDao.isFavorite(ownerEmail, actorId)
}

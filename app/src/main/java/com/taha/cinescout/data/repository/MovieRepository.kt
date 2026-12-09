package com.taha.cinescout.data.repository

import android.content.Context
import com.taha.cinescout.BuildConfig
import com.taha.cinescout.data.ApiConfig
import com.taha.cinescout.data.di.NetworkModule
import com.taha.cinescout.data.local.DatabaseProvider
import com.taha.cinescout.data.local.FavoriteMovieDao
import com.taha.cinescout.data.local.FavoriteMovieEntity
import com.taha.cinescout.data.local.MovieLibraryDao
import com.taha.cinescout.data.local.MovieLibraryEntity
import com.taha.cinescout.data.local.LibraryStatus
import com.taha.cinescout.data.remote.TmdbApi
import com.taha.cinescout.model.Movie
import com.taha.cinescout.model.MovieDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MovieRepository {

    private val tmdbApi: TmdbApi = NetworkModule.provideTmdbApi(
        NetworkModule.provideRetrofit(
            NetworkModule.provideOkHttpClient()
        )
    )

    private lateinit var favoriteDao: FavoriteMovieDao
    private lateinit var libraryDao: MovieLibraryDao

    fun initDatabase(context: Context) {
        val db = DatabaseProvider.getDatabase(context)
        favoriteDao = db.favoriteMovieDao()
        libraryDao = db.movieLibraryDao()
    }

    // ---------------- NEW: Discover / Sort helpers (API) ----------------

    fun discoverMoviesByGenre(genreId: Int, page: Int = 1): Flow<List<Movie>> = flow {
        val response = tmdbApi.discoverMovies(
            apiKey = BuildConfig.TMDB_API_KEY,
            withGenres = genreId.toString(),
            sortBy = null,
            page = page
        )

        if (response.isSuccessful) {
            val body = response.body()
            emit(
                body?.results?.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        overview = it.overview,
                        posterPath = ApiConfig.buildImageUrl(it.poster_path, ApiConfig.IMAGE_SIZE_LARGE),
                        releaseDate = it.release_date ?: "Unknown",
                        voteAverage = it.vote_average
                    )
                } ?: emptyList()
            )
        } else {
            throw Exception("API error ${response.code()}")
        }
    }

    fun getTopRatedMovies(page: Int = 1): Flow<List<Movie>> = flow {
        val response = tmdbApi.getTopRatedMovies(BuildConfig.TMDB_API_KEY, page)

        if (response.isSuccessful) {
            val body = response.body()
            emit(
                body?.results?.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        overview = it.overview,
                        posterPath = ApiConfig.buildImageUrl(it.poster_path, ApiConfig.IMAGE_SIZE_LARGE),
                        releaseDate = it.release_date ?: "Unknown",
                        voteAverage = it.vote_average
                    )
                } ?: emptyList()
            )
        } else {
            throw Exception("API error ${response.code()}")
        }
    }

    fun getNewestMovies(page: Int = 1): Flow<List<Movie>> = flow {
        val response = tmdbApi.discoverMovies(
            apiKey = BuildConfig.TMDB_API_KEY,
            withGenres = null,
            sortBy = "primary_release_date.desc",
            page = page
        )

        if (response.isSuccessful) {
            val body = response.body()
            emit(
                body?.results?.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        overview = it.overview,
                        posterPath = ApiConfig.buildImageUrl(it.poster_path, ApiConfig.IMAGE_SIZE_LARGE),
                        releaseDate = it.release_date ?: "Unknown",
                        voteAverage = it.vote_average
                    )
                } ?: emptyList()
            )
        } else {
            throw Exception("API error ${response.code()}")
        }
    }

    // ---------------- Favorites (DB, scoped by ownerEmail) ----------------

    fun getFavorites(ownerEmail: String): Flow<List<FavoriteMovieEntity>> =
        if (::favoriteDao.isInitialized) favoriteDao.getAllFavorites(ownerEmail)
        else flow { emit(emptyList()) }

    suspend fun addFavorite(ownerEmail: String, movie: Movie) {
        if (!::favoriteDao.isInitialized) return

        favoriteDao.insert(
            FavoriteMovieEntity(
                ownerEmail = ownerEmail,
                movieId = movie.id,
                title = movie.title,
                posterUrl = movie.posterPath
            )
        )
    }

    suspend fun removeFavorite(ownerEmail: String, movie: Movie) {
        if (!::favoriteDao.isInitialized) return
        favoriteDao.deleteByMovieId(ownerEmail, movie.id)
    }

    suspend fun removeFavoriteById(ownerEmail: String, movieId: Int) {
        if (!::favoriteDao.isInitialized) return
        favoriteDao.deleteByMovieId(ownerEmail, movieId)
    }

    suspend fun isFavorite(ownerEmail: String, movieId: Int): Boolean {
        return if (::favoriteDao.isInitialized) {
            favoriteDao.isFavorite(ownerEmail, movieId)
        } else false
    }

    // ---------------- Library (DB, scoped by ownerEmail) ----------------

    fun getLibraryByStatus(ownerEmail: String, status: LibraryStatus): Flow<List<MovieLibraryEntity>> =
        if (::libraryDao.isInitialized) libraryDao.getByStatus(ownerEmail, status)
        else flow { emit(emptyList()) }

    suspend fun setLibraryStatus(ownerEmail: String, movieId: Int, status: LibraryStatus) {
        if (!::libraryDao.isInitialized) return

        libraryDao.upsert(
            MovieLibraryEntity(
                ownerEmail = ownerEmail,
                movieId = movieId,
                status = status,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeFromLibrary(ownerEmail: String, movieId: Int) {
        if (!::libraryDao.isInitialized) return
        libraryDao.deleteByMovieId(ownerEmail, movieId)
    }

    suspend fun getLibraryStatus(ownerEmail: String, movieId: Int): LibraryStatus? {
        return if (::libraryDao.isInitialized) libraryDao.getStatus(ownerEmail, movieId) else null
    }

    suspend fun clearLibrary(ownerEmail: String) {
        if (!::libraryDao.isInitialized) return
        libraryDao.clearAll(ownerEmail)
    }

    // ---------------- Movies (API) ----------------

    fun getPopularMovies(page: Int = 1): Flow<List<Movie>> = flow {
        val response = tmdbApi.getPopularMovies(BuildConfig.TMDB_API_KEY, page)
        if (response.isSuccessful) {
            emit(
                response.body()?.results?.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        overview = it.overview,
                        posterPath = ApiConfig.buildImageUrl(it.poster_path, ApiConfig.IMAGE_SIZE_LARGE),
                        releaseDate = it.release_date ?: "Unknown",
                        voteAverage = it.vote_average
                    )
                } ?: emptyList()
            )
        } else throw Exception("API error ${response.code()}")
    }

    fun searchMovies(query: String, page: Int = 1): Flow<List<Movie>> = flow {
        val response = tmdbApi.searchMovies(BuildConfig.TMDB_API_KEY, query, page)
        if (response.isSuccessful) {
            emit(
                response.body()?.results?.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        overview = it.overview,
                        posterPath = ApiConfig.buildImageUrl(it.poster_path, ApiConfig.IMAGE_SIZE_LARGE),
                        releaseDate = it.release_date ?: "Unknown",
                        voteAverage = it.vote_average
                    )
                } ?: emptyList()
            )
        } else throw Exception("API error ${response.code()}")
    }

    fun getMovieDetails(movieId: Int): Flow<MovieDetails> = flow {
        val response = tmdbApi.getMovieDetails(movieId, BuildConfig.TMDB_API_KEY)
        if (response.isSuccessful) {
            val dto = response.body() ?: throw Exception("Empty body")
            emit(
                MovieDetails(
                    id = dto.id,
                    title = dto.title,
                    overview = dto.overview,
                    posterPath = ApiConfig.buildImageUrl(dto.poster_path, ApiConfig.IMAGE_SIZE_LARGE),
                    backdropPath = ApiConfig.buildImageUrl(dto.backdrop_path, ApiConfig.IMAGE_SIZE_LARGE),
                    releaseDate = dto.release_date ?: "Unknown",
                    runtimeMinutes = dto.runtime,
                    voteAverage = dto.vote_average,
                    genres = dto.genres.map { it.name }
                )
            )
        } else throw Exception("API error ${response.code()}")
    }
}

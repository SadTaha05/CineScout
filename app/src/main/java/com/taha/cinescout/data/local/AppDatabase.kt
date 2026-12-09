package com.taha.cinescout.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        FavoriteMovieEntity::class,
        RatingEntity::class,
        MovieLibraryEntity::class,
        FavoriteActorEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteMovieDao(): FavoriteMovieDao
    abstract fun ratingDao(): RatingDao
    abstract fun movieLibraryDao(): MovieLibraryDao
    abstract fun favoriteActorDao(): FavoriteActorDao
}

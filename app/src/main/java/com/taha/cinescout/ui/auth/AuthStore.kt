package com.taha.cinescout.ui.auth

import android.content.Context
import com.taha.cinescout.data.local.DatabaseProvider
import com.taha.cinescout.data.local.UserEntity
import java.security.MessageDigest

object AuthStore {

    private fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun register(
        context: Context,
        email: String,
        username: String,
        password: String
    ): Result<Unit> {
        val e = email.trim()
        val u = username.trim()

        if (e.isBlank()) return Result.failure(IllegalArgumentException("Email is required."))
        if (u.isBlank()) return Result.failure(IllegalArgumentException("Username is required."))
        if (password.length < 4) return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))

        val db = DatabaseProvider.getDatabase(context)
        val userDao = db.userDao()

        if (userDao.exists(e)) {
            return Result.failure(IllegalStateException("This email is already used."))
        }

        userDao.insert(
            UserEntity(
                email = e,
                username = u,
                passwordHash = sha256(password)
            )
        )

        return Result.success(Unit)
    }

    suspend fun login(
        context: Context,
        email: String,
        password: String
    ): Result<String> {
        val e = email.trim()
        if (e.isBlank()) return Result.failure(IllegalArgumentException("Email is required."))
        if (password.isBlank()) return Result.failure(IllegalArgumentException("Password is required."))

        val db = DatabaseProvider.getDatabase(context)
        val user = db.userDao().getByEmail(e) ?: return Result.failure(IllegalStateException("Account not found."))

        if (user.passwordHash != sha256(password)) {
            return Result.failure(IllegalStateException("Invalid credentials."))
        }

        return Result.success(user.email)
    }

    suspend fun getUsername(context: Context, email: String): String? {
        val db = DatabaseProvider.getDatabase(context)
        return db.userDao().getByEmail(email)?.username
    }
}

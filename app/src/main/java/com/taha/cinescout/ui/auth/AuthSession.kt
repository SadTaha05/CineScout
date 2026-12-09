package com.taha.cinescout.ui.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AuthSession {

    private const val PREF = "cinescout_session"
    private const val KEY_EMAIL = "session_email"
    private const val KEY_USERNAME = "session_username" // ✅ NEW

    private val _emailFlow = MutableStateFlow<String?>(null)
    val emailFlow: StateFlow<String?> = _emailFlow.asStateFlow()

    private val _usernameFlow = MutableStateFlow<String?>(null)
    val usernameFlow: StateFlow<String?> = _usernameFlow.asStateFlow() // ✅ NEW

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        _emailFlow.value = sp.getString(KEY_EMAIL, null)
        _usernameFlow.value = sp.getString(KEY_USERNAME, null) // ✅
    }

    fun login(
        context: Context,
        email: String,
        username: String // ✅ NEW PARAM
    ) {
        val sp = context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        sp.edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_USERNAME, username)
            .apply()

        _emailFlow.value = email
        _usernameFlow.value = username
    }

    fun logout(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        sp.edit().clear().apply()

        _emailFlow.value = null
        _usernameFlow.value = null
    }

    fun currentEmail(context: Context): String? {
        val sp = context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return sp.getString(KEY_EMAIL, null)
    }

    fun currentUsername(context: Context): String? {
        val sp = context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return sp.getString(KEY_USERNAME, null)
    }

    fun currentEmailOrGuest(context: Context): String =
        currentEmail(context) ?: "guest@cinescout.app"

    fun currentUsernameOrGuest(context: Context): String =
        currentUsername(context) ?: "Guest"
}

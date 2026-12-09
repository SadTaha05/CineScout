package com.taha.cinescout.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.taha.cinescout.ui.auth.AuthSession
import com.taha.cinescout.ui.auth.AuthStore
import com.taha.cinescout.ui.components.HeroHeader
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToSignup: () -> Unit,
    onMenuClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val cardBrush = if (isDark) {
        Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
    } else {
        Brush.horizontalGradient(
            listOf(
                Color(0xFFC58A2C),
                Color(0xFFFFD07A),
                Color(0xFFE0A94A),
                Color(0xFFC58A2C)
            )
        )
    }

    Scaffold(containerColor = Color.Transparent) { padding ->
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HeroHeader(
                searchText = "",
                onSearchChange = {},
                onSearch = {},
                onClear = {},
                onMenuClick = onMenuClick,
                title = "Login",
                subtitle = "Sign in to your account",
                showQuickChips = false,
                showSearch = false
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(Modifier.height(12.dp))

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        error = null
                        loading = true
                        scope.launch {
                            val result = AuthStore.login(context, email, pass)
                            loading = false

                            if (result.isSuccess) {
                                // ✅ IMPORTANT: fetch username from DB (NOT from AuthSession)
                                val usernameFromDb = AuthStore.getUsername(context, email)

                                AuthSession.login(
                                    context = context,
                                    email = email.trim(),
                                    username = usernameFromDb?.trim().takeUnless { it.isNullOrBlank() }
                                        ?: email.trim().substringBefore("@")
                                )

                                onLoginSuccess()
                            } else {
                                error = result.exceptionOrNull()?.message ?: "Login failed."
                            }
                        }
                    },
                    enabled = !loading && email.isNotBlank() && pass.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Login")
                    }
                }

                Spacer(Modifier.height(10.dp))

                TextButton(onClick = onGoToSignup) {
                    Text("No account? Create one")
                }
            }
        }
    }
}

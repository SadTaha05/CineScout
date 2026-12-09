package com.taha.cinescout.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun SignupScreen(
    onMenuClick: () -> Unit,
    onSignupSuccess: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            HeroHeader(
                searchText = "",
                onSearchChange = {},
                onSearch = {},
                onClear = {},
                onMenuClick = onMenuClick,
                title = "Signup",
                subtitle = "Create your CineScout account",
                showQuickChips = false,
                showSearch = false
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(18.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(Modifier.height(10.dp))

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
                    label = { Text("Password (min 4 chars)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Confirm password") },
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
                        if (pass != confirm) {
                            error = "Passwords do not match."
                            return@Button
                        }
                        loading = true
                        scope.launch {
                            val result = AuthStore.register(context, email, username, pass)
                            loading = false
                            if (result.isSuccess) {
                                // optional: auto-login after signup
                                AuthSession.login(
                                    context = context,
                                    email = email,
                                    username = username // 👈 the username user typed at signup
                                )

                                onSignupSuccess()
                            } else {
                                error = result.exceptionOrNull()?.message ?: "Signup failed."
                            }
                        }
                    },
                    enabled = !loading && username.isNotBlank() && email.isNotBlank() && pass.isNotBlank() && confirm.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Sign up")
                }

                Spacer(Modifier.height(10.dp))

                TextButton(onClick = onGoToLogin) {
                    Text("Already have an account? Login")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

package com.taha.cinescout.ui

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.data.local.FavoriteMovieEntity
import com.taha.cinescout.ui.auth.AuthSession
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.viewmodel.FavoritesViewModel
import com.taha.cinescout.ui.viewmodel.FavoritesViewModelFactory

@Composable
fun FavoritesScreen(
    onMovieClick: (Int) -> Unit,
    onMenuClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    // ✅ session state (null = not logged in)
    val sessionEmail by AuthSession.emailFlow.collectAsState()
    val isLoggedIn = !sessionEmail.isNullOrBlank()

    // ✅ Gold-only (no cream/white)
    val lightGoldBrush = remember {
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
                title = "Favorite Movies",
                subtitle = if (isLoggedIn) "Your saved movies" else "Login required",
                showQuickChips = false,
                showSearch = false
            )

            // 🔒 Guest state
            if (!isLoggedIn) {
                GuestLockState(
                    title = "You're not logged in",
                    subtitle = "Login or create an account to save favorite movies."
                )
                return@Scaffold
            }

            // ✅ LOGGED-IN MODE: normal behavior
            val app = LocalContext.current.applicationContext as Application
            val vm: FavoritesViewModel = viewModel(factory = FavoritesViewModelFactory(app))
            val favorites by vm.favorites.collectAsState()

            if (favorites.isEmpty()) {
                EmptyFavoritesState(isDark = isDark, lightGoldBrush = lightGoldBrush)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 32.dp, top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = favorites,
                        key = { it.movieId }
                    ) { fav ->
                        AnimatedFavoriteRow(
                            fav = fav,
                            isDark = isDark,
                            lightGoldBrush = lightGoldBrush,
                            onClick = { onMovieClick(fav.movieId) },
                            onRemove = { vm.removeFavorite(fav) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestLockState(title: String, subtitle: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Open the drawer → Login or Sign Up",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FavoritesHeader(count: Int, isDark: Boolean, lightGoldBrush: Brush) {
    val shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.55f) else Color.Transparent)
            .then(
                if (isDark) Modifier else Modifier.background(lightGoldBrush)
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Favorites",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "$count saved movie${if (count == 1) "" else "s"}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
            )

            Spacer(Modifier.height(10.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
            )
        }
    }
}

@Composable
private fun EmptyFavoritesState(isDark: Boolean, lightGoldBrush: Brush) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.50f) else Color.Transparent)
                .then(if (isDark) Modifier else Modifier.background(lightGoldBrush))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No favorites yet.",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tap the heart on a movie to save it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun AnimatedFavoriteRow(
    fav: FavoriteMovieEntity,
    isDark: Boolean,
    lightGoldBrush: Brush,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    var visible by remember(fav.movieId) { mutableStateOf(false) }
    LaunchedEffect(fav.movieId) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.82f)
        ) + slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.82f),
            initialOffsetY = { it / 6 }
        ) + scaleIn(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.82f),
            initialScale = 0.98f
        ),
        exit = fadeOut() + scaleOut(targetScale = 0.98f)
    ) {
        FavoriteMovieRow(
            fav = fav,
            isDark = isDark,
            lightGoldBrush = lightGoldBrush,
            onClick = onClick,
            onRemove = onRemove
        )
    }
}

@Composable
private fun FavoriteMovieRow(
    fav: FavoriteMovieEntity,
    isDark: Boolean,
    lightGoldBrush: Brush,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val cardShape = RoundedCornerShape(26.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.68f) else Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
    ) {
        // ✅ Gold-only background for light mode
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDark) Modifier else Modifier.background(lightGoldBrush))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 92.dp, height = 120.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = if (isDark) 0.18f else 0.10f))
                ) {
                    fav.posterUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = fav.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fav.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap to open details",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                    )
                }

                IconButton(onClick = onRemove) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.50f else 0.30f),
                                        Color.Black.copy(alpha = if (isDark) 0.30f else 0.12f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Remove favorite",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

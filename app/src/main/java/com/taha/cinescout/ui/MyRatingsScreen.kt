package com.taha.cinescout.ui

import android.app.Application
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.ui.auth.AuthSession
import com.taha.cinescout.ui.components.CosmicBackgroundV2
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.components.StarRating
import com.taha.cinescout.ui.viewmodel.RatedMovieUi
import com.taha.cinescout.ui.viewmodel.RatingViewModel
import com.taha.cinescout.ui.viewmodel.RatingsViewModelFactory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRatingsScreen(
    onMenuClick: (() -> Unit)? = null,
    onGoToLogin: () -> Unit = {},
    onGoToSignup: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionEmail by AuthSession.emailFlow.collectAsState()
    val isLoggedIn = sessionEmail != null

    val app = context.applicationContext as Application
    val vm: RatingViewModel = viewModel(factory = RatingsViewModelFactory(app))
    val movies by vm.ratedMoviesUi.collectAsState()
    val isDark = isSystemInDarkTheme()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun requireAuthSnack() {
        scope.launch {
            snackbarHostState.showSnackbar(
                "Please login to rate movies.",
                withDismissAction = true
            )
        }
    }

    CosmicBackgroundV2 {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                HeroHeader(
                    searchText = "",
                    onSearchChange = {},
                    onSearch = {},
                    onClear = {},
                    onMenuClick = { onMenuClick?.invoke() },
                    title = "My Ratings",
                    subtitle = if (isLoggedIn) "Your movie ratings" else "Login required",
                    showQuickChips = false,
                    showSearch = false
                )

                // 🔒 Guest state
                if (!isLoggedIn) {
                    GuestLockState(
                        title = "You're not logged in",
                        subtitle = "Login or create an account to save rated movies."
                    )
                    return@Scaffold
                }


                Spacer(Modifier.height(16.dp))

                // ✅ NEW: Empty state message (when logged in but no ratings yet)
                if (movies.isEmpty()) {
                    EmptyRatingsCard(
                        title = "No ratings yet",
                        subtitle = "Rate movies from Home or Details and they’ll appear here."
                    )
                    return@Column
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    items(movies, key = { it.movieId }) { movie ->
                        RatingRow(
                            movie = movie,
                            isDark = isDark,
                            onChange = {
                                if (!isLoggedIn) requireAuthSnack()
                                else vm.setRating(movie.movieId, it)
                            },
                            onRemove = {
                                if (!isLoggedIn) requireAuthSnack()
                                else vm.removeRating(movie.movieId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRatingsCard(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun RatingRow(
    movie: RatedMovieUi,
    isDark: Boolean,
    onChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark)
                MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = movie.posterPath,
                contentDescription = movie.title,
                modifier = Modifier
                    .size(width = 64.dp, height = 92.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                StarRating(
                    rating = movie.rating,
                    onRatingChange = onChange
                )
            }

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = onRemove,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Remove",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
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

package com.taha.cinescout.ui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.ui.viewmodel.DetailsViewModel
import com.taha.cinescout.ui.viewmodel.DetailsViewModelFactory

@Composable
fun MovieDetailsScreen(movieId: Int) {

    val context = LocalContext.current.applicationContext as Application

    val viewModel: DetailsViewModel = viewModel(
        key = "details-$movieId",
        factory = DetailsViewModelFactory(context)
    )

    val details by viewModel.details.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    val error by viewModel.errorMessage.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    LaunchedEffect(movieId) {
        viewModel.loadMovieDetails(movieId)
    }

    // ✅ IMPORTANT: enforce readable text on top of cosmic background
    val textColor = MaterialTheme.colorScheme.onBackground

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = textColor
    ) { padding ->

        when {
            loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        error ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            details != null -> {
                val d = details!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = d.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )

                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else textColor
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    AsyncImage(
                        model = d.posterPath,
                        contentDescription = d.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "⭐ ${String.format("%.1f", d.voteAverage)} • ${d.releaseDate} • ${d.runtimeMinutes ?: "?"} min",
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )

                    if (d.genres.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Genres: ${d.genres.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.90f)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = d.overview,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

package com.taha.cinescout.ui

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import com.taha.cinescout.model.ActorMovieCredit
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.viewmodel.ActorDetailsViewModel

@Composable
fun ActorDetailsScreen(
    actorId: Int,
    onMenuClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    vm: ActorDetailsViewModel = viewModel(key = "actor-details-$actorId")
) {
    val details by vm.details.collectAsState()
    val films by vm.filmography.collectAsState()
    val loading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()
    val isFav by vm.isFavorite.collectAsState()

    LaunchedEffect(actorId) {
        vm.load(actorId)
    }

    Scaffold(containerColor = Color.Transparent) { padding ->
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
                onMenuClick = onMenuClick,
                title = "Actor",
                subtitle = "Biography & filmography",
                showQuickChips = false,
                showSearch = false
            )

            Box(Modifier.fillMaxSize()) {
                when {
                    loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    !error.isNullOrEmpty() -> Text(
                        text = error ?: "Error",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    details == null -> Text(
                        "No details",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    else -> {
                        val d = details!!

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 24.dp, top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                // Top profile card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    shape = RoundedCornerShape(26.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
                                    ),
                                    elevation = CardDefaults.cardElevation(10.dp)
                                ) {
                                    Box {
                                        AsyncImage(
                                            model = d.profilePath,
                                            contentDescription = d.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(260.dp)
                                        )

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(260.dp)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            Color.Transparent,
                                                            Color.Black.copy(alpha = 0.10f),
                                                            Color.Black.copy(alpha = 0.75f)
                                                        )
                                                    )
                                                )
                                        )

                                        // favorite bubble
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp)
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                                                .clickable { vm.toggleFavorite(actorId) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                contentDescription = "Favorite actor",
                                                tint = if (isFav) MaterialTheme.colorScheme.primary else Color.White
                                            )
                                        }

                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(14.dp)
                                        ) {
                                            Text(
                                                text = d.name,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = listOfNotNull(
                                                    d.department?.takeIf { it.isNotBlank() },
                                                    d.birthday?.takeIf { it.isNotBlank() },
                                                    d.placeOfBirth?.takeIf { it.isNotBlank() }
                                                ).joinToString(" • "),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White.copy(alpha = 0.82f)
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                // Bio card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.60f)
                                    ),
                                    elevation = CardDefaults.cardElevation(8.dp)
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(
                                            "Biography",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = if (d.biography.isBlank()) "No biography available." else d.biography,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                                        )
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "Filmography",
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            items(films, key = { it.movieId }) { credit ->
                                FilmRow(credit = credit, onMovieClick = onMovieClick)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilmRow(
    credit: ActorMovieCredit,
    onMovieClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clickable { onMovieClick(credit.movieId) },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = credit.posterPath,
                contentDescription = credit.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = credit.title,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = listOfNotNull(
                        credit.releaseDate.takeIf { it.isNotBlank() },
                        credit.roleLabel.takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
        }
    }
}

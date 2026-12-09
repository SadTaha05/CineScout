package com.taha.cinescout.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.model.Actor
import com.taha.cinescout.ui.auth.AuthSession
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.viewmodel.ActorsViewModel
import kotlinx.coroutines.launch

@Composable
fun ActorsScreen(
    onActorClick: (Int) -> Unit,
    onMenuClick: () -> Unit,
    vm: ActorsViewModel = viewModel()
) {
    val actors by vm.actors.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.errorMessage.collectAsState()
    val favMap by vm.favMap.collectAsState()
    val searchText by vm.searchText.collectAsState()

    val sessionEmail by AuthSession.emailFlow.collectAsState()
    val isLoggedIn = sessionEmail != null

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun requireAuthSnack() {
        scope.launch {
            snackbarHostState.showSnackbar("Please login or signup to save favorite actors.")
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            HeroHeader(
                searchText = searchText,
                onSearchChange = vm::onSearchTextChange,
                onSearch = {},
                onClear = vm::clearSearch,
                onMenuClick = onMenuClick,
                title = "Actors",
                subtitle = if (searchText.isBlank()) "Popular actors right now" else "Search results",
                showQuickChips = false,
                showSearch = true
            )

            Box(Modifier.fillMaxSize()) {
                when {
                    isLoading && actors.isEmpty() ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    !error.isNullOrEmpty() ->
                        Text(
                            text = error ?: "Error",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )

                    else ->
                        ActorsList(
                            actors = actors,
                            favMap = favMap,
                            onActorClick = onActorClick,
                            onToggleFav = { actor ->
                                if (isLoggedIn) vm.toggleFavorite(actor)
                                else requireAuthSnack()
                            },
                            onLoadMore = { vm.loadNextPage() },
                            isLoadingMore = isLoading
                        )
                }
            }
        }
    }
}

@Composable
private fun ActorsList(
    actors: List<Actor>,
    favMap: Map<Int, Boolean>,
    onActorClick: (Int) -> Unit,
    onToggleFav: (Actor) -> Unit,
    onLoadMore: () -> Unit,
    isLoadingMore: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(actors, key = { _, it -> it.id }) { index, actor ->
            if (index >= actors.size - 4) {
                LaunchedEffect(Unit) { onLoadMore() }
            }

            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
            ) {
                ActorCard(
                    actor = actor,
                    isFav = favMap[actor.id] == true,
                    onClick = { onActorClick(actor.id) },
                    onToggleFav = { onToggleFav(actor) }
                )
            }
        }

        if (isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun ActorCard(
    actor: Actor,
    isFav: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        val height = 220.dp

        Box {
            AsyncImage(
                model = actor.profilePath,
                contentDescription = actor.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.10f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                    .clickable { onToggleFav() },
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
                    text = actor.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = actor.department?.ifBlank { "Actor" } ?: "Actor",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
        }
    }
}

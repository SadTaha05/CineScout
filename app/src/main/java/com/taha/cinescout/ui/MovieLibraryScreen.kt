package com.taha.cinescout.ui

import android.app.Application
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.animation.ExperimentalAnimationApi

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.data.local.LibraryStatus
import com.taha.cinescout.ui.components.StarRating
import com.taha.cinescout.ui.viewmodel.MovieLibraryViewModel
import com.taha.cinescout.ui.viewmodel.MovieLibraryViewModelFactory
import com.taha.cinescout.ui.viewmodel.LibraryMovieUi

@OptIn(ExperimentalAnimationApi::class)

@Composable
fun MovieLibraryScreen(
    onMovieClick: (Int) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as Application
    val vm: MovieLibraryViewModel = viewModel(factory = MovieLibraryViewModelFactory(app))

    var selected by remember { mutableStateOf(LibraryStatus.WATCHED) }

    val watched by vm.library(LibraryStatus.WATCHED).collectAsState()
    val want by vm.library(LibraryStatus.WANT_TO_WATCH).collectAsState()
    val later by vm.library(LibraryStatus.CONTINUE_LATER).collectAsState()
    val notInt by vm.library(LibraryStatus.NOT_INTERESTED).collectAsState()

    val currentList = when (selected) {
        LibraryStatus.WATCHED -> watched
        LibraryStatus.WANT_TO_WATCH -> want
        LibraryStatus.CONTINUE_LATER -> later
        LibraryStatus.NOT_INTERESTED -> notInt
    }

    Column(Modifier.fillMaxWidth()) {

        Spacer(Modifier.height(10.dp))

        // Tabs
        ScrollableTabRow(
            selectedTabIndex = selected.ordinal,
            containerColor = Color.Transparent,
            edgePadding = 6.dp,
            divider = {}
        ) {
            LibraryStatus.entries.forEach { status ->
                Tab(
                    selected = selected == status,
                    onClick = { selected = status },
                    text = {
                        Text(
                            text = when (status) {
                                LibraryStatus.WATCHED -> "Watched"
                                LibraryStatus.WANT_TO_WATCH -> "Want"
                                LibraryStatus.CONTINUE_LATER -> "Later"
                                LibraryStatus.NOT_INTERESTED -> "Not Interested"
                            },
                            fontWeight = if (selected == status) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        AnimatedContent(
            targetState = currentList,
            transitionSpec = { fadeIn(spring()) with fadeOut(spring()) },
            label = "library-tabs"
        ) { list ->
            if (list.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No movies here yet.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(list, key = { it.movieId }) { movie ->
                        LibraryRow(
                            movie = movie,
                            isDark = isDark,
                            onClick = { onMovieClick(movie.movieId) },
                            onRemove = { vm.remove(movie.movieId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryRow(
    movie: LibraryMovieUi,
    isDark: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark)
                MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = movie.posterPath,
                contentDescription = movie.title,
                modifier = Modifier
                    .size(width = 62.dp, height = 86.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = when (movie.status) {
                        LibraryStatus.WATCHED -> "Watched"
                        LibraryStatus.WANT_TO_WATCH -> "Want to watch"
                        LibraryStatus.CONTINUE_LATER -> "Continue later"
                        LibraryStatus.NOT_INTERESTED -> "Not interested"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                )
            }

            TextButton(
                onClick = onRemove,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Remove")
            }
        }
    }
}

package com.taha.cinescout.ui
import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.model.Movie
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.components.NeonFavoriteButton
import com.taha.cinescout.ui.components.RateDialog
import com.taha.cinescout.ui.viewmodel.HomeViewModel
import com.taha.cinescout.ui.viewmodel.RatingViewModel
import com.taha.cinescout.ui.viewmodel.RatingsViewModelFactory

// ✅ Movie Library imports (HOOK 3-dot menu)
import com.taha.cinescout.data.local.LibraryStatus
import com.taha.cinescout.ui.viewmodel.MovieLibraryViewModel
import com.taha.cinescout.ui.viewmodel.MovieLibraryViewModelFactory

// ✅ Auth gate
import com.taha.cinescout.ui.auth.AuthSession
import kotlinx.coroutines.launch

// ✅ NEW: Sort enum for Home
enum class HomeSort(val label: String) {
    NEWEST("Newest"),
    POPULAR("Popular"),
    TOP_RATED("Top Rated")
}

private data class GenreChip(
    val id: Int?,          // null = all/trending
    val label: String
)

@Composable
fun HomeScreen(
    onMovieClick: (Int) -> Unit,
    onMenuClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current

    // ✅ Ensure session is loaded (safe even if already called elsewhere)
    LaunchedEffect(Unit) { AuthSession.init(context) }

    val sessionEmail by AuthSession.emailFlow.collectAsState()
    val isLoggedIn = sessionEmail != null

    // ✅ Snackbar for "login required"
    val snackHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val movies by viewModel.movies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    // ✅ NEW: Home feed controls
    val selectedGenreId by viewModel.selectedGenreId.collectAsState()
    val homeSort by viewModel.homeSort.collectAsState()

    var searchText by remember { mutableStateOf("") }

    val app = LocalContext.current.applicationContext as Application

    // ⭐ Ratings VM
    val ratingsVm: RatingViewModel = viewModel(factory = RatingsViewModelFactory(app))
    val ratedUi by ratingsVm.ratedMoviesUi.collectAsState(initial = emptyList())

    // ✅ Movie Library VM - hooks the 3-dot menu into DB
    val libraryVm: MovieLibraryViewModel = viewModel(factory = MovieLibraryViewModelFactory(app))

    // Build map movieId -> rating
    val ratingMap = remember(ratedUi) { ratedUi.associate { it.movieId to it.rating } }

    // ✅ initial load
    LaunchedEffect(Unit) {
        viewModel.loadHomeFeed(sort = HomeSort.NEWEST, genreId = null)
    }

    // keep search box synced with vm
    LaunchedEffect(searchQuery) { searchText = searchQuery }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        snackbarHost = { SnackbarHost(hostState = snackHost) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent)
        ) {
            HeroHeader(
                searchText = searchText,
                onSearchChange = { searchText = it },
                onSearch = {
                    // if user searches -> go search mode
                    viewModel.searchMovies(searchText)
                },
                onClear = {
                    searchText = ""
                    // back to feed mode
                    viewModel.clearSearch()
                    viewModel.loadHomeFeed(sort = homeSort, genreId = selectedGenreId)
                },
                onMenuClick = onMenuClick,
                title = "CineScout",
                subtitle = "Discover your next watch",
                // ✅ we will render our own chip row so it works by genreId
                showQuickChips = false,
                showSearch = true
            )

            // ✅ NEW: Genre chips row (real TMDB genre IDs)
            GenreChipsRow(
                selectedGenreId = selectedGenreId,
                onSelect = { newGenreId ->
                    // If user is in search mode, clear search and switch to feed
                    if (searchText.isNotBlank()) {
                        searchText = ""
                        viewModel.clearSearch()
                    }
                    viewModel.setGenre(newGenreId)
                    viewModel.loadHomeFeed(sort = homeSort, genreId = newGenreId)
                }
            )

            // ✅ NEW: Sort control row (small icon + dropdown)
            SortRow(
                sort = homeSort,
                onSortChange = { newSort ->
                    if (searchText.isNotBlank()) {
                        // searching ignores sort; keep sort saved but stay in search
                        viewModel.setSort(newSort)
                    } else {
                        viewModel.setSort(newSort)
                        viewModel.loadHomeFeed(sort = newSort, genreId = selectedGenreId)
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                when {
                    isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                    !errorMessage.isNullOrEmpty() -> ErrorState(
                        message = errorMessage ?: "Unknown error"
                    ) {
                        // retry feed
                        if (searchText.isNotBlank()) viewModel.searchMovies(searchText)
                        else viewModel.loadHomeFeed(sort = homeSort, genreId = selectedGenreId)
                    }

                    // ✅ NEW: Empty state
                    movies.isEmpty() -> EmptyState(
                        title = if (searchText.isNotBlank()) "No results" else "No movies here",
                        subtitle = if (searchText.isNotBlank())
                            "Try a different keyword."
                        else
                            "Try another genre or sort option.",
                        onAction = {
                            if (searchText.isNotBlank()) viewModel.searchMovies(searchText)
                            else viewModel.loadHomeFeed(sort = homeSort, genreId = selectedGenreId)
                        }
                    )

                    else -> MovieList(
                        movies = movies,
                        favoriteIds = favoriteIds,
                        ratingMap = ratingMap,
                        onMovieClick = onMovieClick,

                        // ✅ Gate favorites
                        onFavoriteToggle = { movie ->
                            if (!isLoggedIn) {
                                scope.launch {
                                    snackHost.showSnackbar("Please login or signup to save favorites.")
                                }
                            } else {
                                viewModel.toggleFavorite(movie)
                            }
                        },

                        // ✅ Gate rating
                        onRateMovie = { movieId, rating ->
                            if (!isLoggedIn) {
                                scope.launch {
                                    snackHost.showSnackbar("Please login or signup to save ratings.")
                                }
                            } else {
                                ratingsVm.setRating(movieId, rating)
                            }
                        },

                        // ✅ Gate library
                        onSetLibraryStatus = { movieId, status ->
                            if (!isLoggedIn) {
                                scope.launch {
                                    snackHost.showSnackbar("Please login or signup to use your Movie Library.")
                                }
                            } else {
                                libraryVm.setStatus(movieId, status)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreChipsRow(
    selectedGenreId: Int?,
    onSelect: (Int?) -> Unit
) {
    // TMDB genre IDs
    val genres = remember {
        listOf(
            GenreChip(null, "Trending"),
            GenreChip(35, "Comedy"),
            GenreChip(10749, "Romance"),
            GenreChip(28, "Action"),
            GenreChip(27, "Horror"),
            GenreChip(878, "Sci-Fi")
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        genres.forEach { chip ->
            val selected = chip.id == selectedGenreId
            FilterChip(
                selected = selected,
                onClick = { onSelect(chip.id) },
                enabled = true,
                label = {
                    Text(
                        chip.label,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                    selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.70f),
                    labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,              // ✅ FIX
                    selected = selected,         // ✅ FIX
                    borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    selectedBorderWidth = 1.dp,
                    borderWidth = 1.dp
                )
            )
        }
    }
}

@Composable
private fun SortRow(
    sort: HomeSort,
    onSortChange: (HomeSort) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Sort: ${sort.label}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        )

        Spacer(Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Sort options",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
                Spacer(Modifier.width(8.dp))
                Text("Change", style = MaterialTheme.typography.labelMedium)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(x = (-8).dp, y = 6.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
        ) {
            HomeSort.entries.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt.label) },
                    onClick = {
                        expanded = false
                        onSortChange(opt)
                    }
                )
            }
        }
    }
}

@Composable
private fun MovieList(
    movies: List<Movie>,
    favoriteIds: Set<Int>,
    ratingMap: Map<Int, Int>,
    onMovieClick: (Int) -> Unit,
    onFavoriteToggle: (Movie) -> Unit,
    onRateMovie: (Int, Int) -> Unit,
    onSetLibraryStatus: (Int, LibraryStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(movies, key = { it.id }) { movie ->
            AnimatedMovieCard(
                movie = movie,
                isFavorite = favoriteIds.contains(movie.id),
                currentRating = ratingMap[movie.id] ?: 0,
                onClick = { onMovieClick(movie.id) },
                onFavorite = { onFavoriteToggle(movie) },
                onRate = { onRateMovie(movie.id, it) },
                onSetLibraryStatus = { status -> onSetLibraryStatus(movie.id, status) }
            )
        }
    }
}

@Composable
private fun AnimatedMovieCard(
    movie: Movie,
    isFavorite: Boolean,
    currentRating: Int,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onRate: (Int) -> Unit,
    onSetLibraryStatus: (LibraryStatus) -> Unit
) {
    var visible by remember(movie.id) { mutableStateOf(false) }
    LaunchedEffect(movie.id) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = spring(stiffness = 360f, dampingRatio = 0.86f)) +
                slideInVertically(
                    animationSpec = spring(stiffness = 360f, dampingRatio = 0.86f),
                    initialOffsetY = { it / 7 }
                ) +
                scaleIn(
                    animationSpec = spring(stiffness = 360f, dampingRatio = 0.86f),
                    initialScale = 0.988f
                ),
        exit = fadeOut()
    ) {
        MovieCard(
            movie = movie,
            isFavorite = isFavorite,
            currentRating = currentRating,
            onClick = onClick,
            onFavorite = onFavorite,
            onRate = onRate,
            onSetLibraryStatus = onSetLibraryStatus
        )
    }
}

@Composable
private fun MovieCard(
    movie: Movie,
    isFavorite: Boolean,
    currentRating: Int,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onRate: (Int) -> Unit,
    onSetLibraryStatus: (LibraryStatus) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }

    val posterHeight = 260.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box {
            AsyncImage(
                model = movie.posterPath,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(posterHeight)
            )

            val overlayBottom = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
                Color.Black.copy(alpha = 0.72f)
            } else {
                Color.Black.copy(alpha = 0.50f)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(posterHeight)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.08f),
                                overlayBottom
                            )
                        )
                    )
            )

            // ⭐ TOP-LEFT rating badge
            RatingBadge(
                hasRating = currentRating > 0,
                onClick = { showRateDialog = true },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            )

            // ❤️ Favorite button
            NeonFavoriteButton(
                isFavorite = isFavorite,
                onClick = onFavorite,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            )

            // ⋮ Menu top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    offset = DpOffset(x = (-8).dp, y = 0.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                ) {
                    Text(
                        text = "Add to Library",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

                    DropdownMenuItem(
                        text = { Text("✅ Watched") },
                        onClick = {
                            menuExpanded = false
                            onSetLibraryStatus(LibraryStatus.WATCHED)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("🔖 Want to Watch") },
                        onClick = {
                            menuExpanded = false
                            onSetLibraryStatus(LibraryStatus.WANT_TO_WATCH)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("⏳ Continue Later") },
                        onClick = {
                            menuExpanded = false
                            onSetLibraryStatus(LibraryStatus.CONTINUE_LATER)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("🚫 Not Interested") },
                        onClick = {
                            menuExpanded = false
                            onSetLibraryStatus(LibraryStatus.NOT_INTERESTED)
                        }
                    )
                }
            }

            // Title + date
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
                    .padding(end = 66.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = movie.releaseDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
        }
    }

    if (showRateDialog) {
        RateDialog(
            initial = currentRating.coerceIn(0, 5),
            onDismiss = { showRateDialog = false },
            onConfirm = { chosen ->
                onRate(chosen.coerceIn(1, 5))
                showRateDialog = false
            }
        )
    }
}

@Composable
private fun RatingBadge(
    hasRating: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.35f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Rate",
                tint = if (hasRating)
                    MaterialTheme.colorScheme.primary
                else
                    Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(22.dp)
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    subtitle: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
                Spacer(Modifier.height(14.dp))
                Button(onClick = onAction) { Text("Refresh") }
            }
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Error", color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Text(message, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

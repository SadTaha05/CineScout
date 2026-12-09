package com.taha.cinescout.ui

import android.app.Application
import android.graphics.BitmapFactory
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.taha.cinescout.data.local.LibraryStatus
import com.taha.cinescout.data.repository.MovieRepository
import com.taha.cinescout.model.Movie
import com.taha.cinescout.ui.auth.AuthSession
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.components.NeonFavoriteButton
import com.taha.cinescout.ui.components.RateDialog
import com.taha.cinescout.ui.viewmodel.RatingViewModel
import com.taha.cinescout.ui.viewmodel.RatingsViewModelFactory
import com.taha.cinescout.util.MoodAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

@Composable
fun MoodMatchScreenV2(
    onMenuClick: (() -> Unit)? = null,
    onGoToLogin: () -> Unit = {},
    onGoToSignup: () -> Unit = {},
    onMovieClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()

    val snackHost = remember { SnackbarHostState() }

    val sessionEmail by AuthSession.emailFlow.collectAsState()
    val isLoggedIn = sessionEmail != null
    val ownerEmail = sessionEmail ?: AuthSession.currentEmailOrGuest(context)

    // Keep these names to avoid breaking anything
    var mood by remember { mutableStateOf<String?>(null) }

    var vibeTitle by remember { mutableStateOf<String?>(null) }
    var vibeSubtitle by remember { mutableStateOf<String?>(null) }
    var genreHint by remember { mutableStateOf<String?>(null) }
    var genreIds by remember { mutableStateOf<List<Int>>(emptyList()) }

    var isWorking by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCameraReady by remember { mutableStateOf(false) }

    // Recommendations
    var recommended by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var recLoading by remember { mutableStateOf(false) }
    var recError by remember { mutableStateOf<String?>(null) }

    // Favorites set
    var favoriteIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    // Ratings VM (same system used in HomeScreen)
    val app = context.applicationContext as Application
    val ratingsVm: RatingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = RatingsViewModelFactory(app)
    )
    val ratedUi by ratingsVm.ratedMoviesUi.collectAsState(initial = emptyList())
    val ratingMap = remember(ratedUi) { ratedUi.associate { it.movieId to it.rating } }

    val repo = remember {
        MovieRepository().apply {
            initDatabase(app.applicationContext)
        }
    }

    // Keep favorites updated from DB
    LaunchedEffect(ownerEmail) {
        repo.getFavorites(ownerEmail).collect { fav ->
            favoriteIds = fav.map { it.movieId }.toSet()
        }
    }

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

    val cardBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surface
            )
        )
    } else lightGoldBrush

    // Must request CAMERA permission
    RequestCameraPermission { }

    fun requireAuthSnack(action: String) {
        scope.launch {
            snackHost.showSnackbar("Please login or signup to $action.")
        }
    }

    fun fetchRecommendedMovies(ids: List<Int>) {
        if (ids.isEmpty()) {
            recommended = emptyList()
            recError = null
            return
        }

        scope.launch(Dispatchers.IO) {
            recLoading = true
            recError = null

            try {
                // Fetch for up to 2 genres, merge, distinct, keep 20
                val idsToUse = ids.take(2)
                val merged = mutableListOf<Movie>()

                for (gid in idsToUse) {
                    val list = repo.discoverMoviesByGenre(gid, page = 1).first()
                    merged.addAll(list)
                }

                val distinct = merged.distinctBy { it.id }.take(20)

                launch(Dispatchers.Main) {
                    recommended = distinct
                    recLoading = false
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    recommended = emptyList()
                    recError = e.message ?: "Failed to load recommendations"
                    recLoading = false
                }
            }
        }
    }

    fun toggleFavorite(movie: Movie) {
        scope.launch(Dispatchers.IO) {
            val isFav = repo.isFavorite(ownerEmail, movie.id)
            if (isFav) repo.removeFavorite(ownerEmail, movie) else repo.addFavorite(ownerEmail, movie)
        }
    }

    fun setLibraryStatus(movieId: Int, status: LibraryStatus) {
        scope.launch(Dispatchers.IO) {
            repo.setLibraryStatus(ownerEmail, movieId, status)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackHost) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HeroHeader(
                    searchText = "",
                    onSearchChange = {},
                    onSearch = {},
                    onClear = {},
                    onMenuClick = onMenuClick,
                    title = "Scene Match",
                    subtitle = if (isLoggedIn)
                        "Scan your surroundings to match the vibe"
                    else
                        "Scan your surroundings (login to save history)",
                    showQuickChips = false,
                    showSearch = false
                )
            }

            if (!isLoggedIn) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Login to save your history",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "You can still use Scene Match without logging in.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            // ✅ Buttons removed (they were not navigating)
                        }
                    }
                }
            }

            item {
                // 🎥 CAMERA PREVIEW
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(320.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()

                                val preview = Preview.Builder().build().apply {
                                    setSurfaceProvider(previewView.surfaceProvider)
                                }

                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()

                                imageCapture = capture

                                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    ctx as androidx.lifecycle.LifecycleOwner,
                                    selector,
                                    preview,
                                    capture
                                )

                                isCameraReady = true
                            }, ContextCompat.getMainExecutor(ctx))

                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            item {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    text = "Tip: Point the camera at your surroundings (room, café, street lights, sunset…).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }

            item {
                Button(
                    onClick = {
                        if (!isCameraReady || isWorking) return@Button

                        isWorking = true
                        mood = null
                        vibeTitle = null
                        vibeSubtitle = null
                        genreHint = null
                        genreIds = emptyList()
                        recommended = emptyList()
                        recError = null

                        val file = File(context.cacheDir, "scene.jpg")
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()

                        imageCapture?.takePicture(
                            outputOptions,
                            Executors.newSingleThreadExecutor(),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                                    val analysis = MoodAnalyzer.analyzeScene(bitmap)

                                    vibeTitle = analysis.vibeTitle
                                    vibeSubtitle = analysis.vibeSubtitle
                                    genreHint = analysis.genreHint
                                    genreIds = analysis.genreIds

                                    mood = analysis.vibeTitle
                                    isWorking = false

                                    fetchRecommendedMovies(analysis.genreIds)
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    vibeTitle = "Camera error"
                                    vibeSubtitle = exception.message ?: "Failed to capture scene."
                                    genreHint = null
                                    genreIds = emptyList()
                                    mood = "Camera error"
                                    recommended = emptyList()
                                    isWorking = false
                                }
                            }
                        )
                    },
                    enabled = isCameraReady && !isWorking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (isWorking) "Scanning..." else "Scan Scene")
                }
            }

            item {
                AnimatedVisibility(
                    visible = mood != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(cardBrush)
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "Scene result",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = vibeTitle ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (!vibeSubtitle.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = vibeSubtitle ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                            }

                            if (!genreHint.isNullOrBlank()) {
                                Spacer(Modifier.height(10.dp))
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            text = genreHint ?: "",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (recLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Loading recommendations…")
                    }
                }
            }

            item {
                recError?.let {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (!recLoading && recError == null && recommended.isNotEmpty()) {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        text = "Recommended for this scene",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(recommended, key = { it.id }) { movie ->
                    AnimatedMovieCard(
                        movie = movie,
                        isFavorite = favoriteIds.contains(movie.id),
                        currentRating = ratingMap[movie.id] ?: 0,

                        // ✅ ALWAYS navigates now
                        onClick = { onMovieClick(movie.id) },

                        // ✅ gate favorite
                        onFavorite = {
                            if (!isLoggedIn) requireAuthSnack("save favorites")
                            else toggleFavorite(movie)
                        },

                        // ✅ gate rating
                        onRate = { rating ->
                            if (!isLoggedIn) requireAuthSnack("save ratings")
                            else ratingsVm.setRating(movie.id, rating)
                        },

                        // ✅ gate library
                        onSetLibraryStatus = { status ->
                            if (!isLoggedIn) requireAuthSnack("save library items")
                            else setLibraryStatus(movie.id, status)
                        }
                    )
                }
            }
        }
    }
}

/* ---------------------------------------------------------------------------------------------
   ✅ Movie Cards (kept inside this file so there’s NO “private RatingBadge” issue)
--------------------------------------------------------------------------------------------- */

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

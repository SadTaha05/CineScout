package com.taha.cinescout.ui

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.taha.cinescout.data.local.LibraryStatus
import com.taha.cinescout.ui.auth.AuthSession
import com.taha.cinescout.ui.components.CosmicBackgroundV2
import com.taha.cinescout.ui.components.HeroHeader
import com.taha.cinescout.ui.viewmodel.MovieLibraryViewModel
import com.taha.cinescout.ui.viewmodel.MovieLibraryViewModelFactory
import com.taha.cinescout.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onMenuClick: () -> Unit,
    onLogout: () -> Unit,
    onOpenRatings: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenFavoriteActors: () -> Unit,
    onMovieClick: (Int) -> Unit = {}
) {
    val context = LocalContext.current

    val vm: ProfileViewModel = viewModel()

    // Old VM email kept (in case you still use it elsewhere), but we will display username from session.
    val emailFromVm by vm.email.collectAsState()

    val sessionEmail by AuthSession.emailFlow.collectAsState()
    val isLoggedIn = sessionEmail != null

    val username by AuthSession.usernameFlow.collectAsState()

    // ✅ display name should be the SIGN-UP username (not email prefix)
    val displayName = when {
        !isLoggedIn -> "Guest"
        !username.isNullOrBlank() -> username!!.trim()
        else -> "User"
    }

    val favoritesCount by vm.favoritesCount.collectAsState()
    val ratingsCount by vm.ratingsCount.collectAsState()
    val favoriteActorsCount by vm.favoriteActorsCount.collectAsState()

    val isDark = isSystemInDarkTheme()

    // Light mode palette
    val peachCard = Color(0xFFF7E6D7)
    val peachRow = Color(0xFFF4DDC9)

    val cardColor = if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.72f) else peachCard
    val innerRowColor =
        if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else peachRow

    // Readable text in dark mode
    val cardTextColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF121212)
    val secondaryTextColor =
        if (isDark) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f) else Color(0xFF1C1C1C)

    val app = context.applicationContext as Application
    val libraryVm: MovieLibraryViewModel =
        viewModel(factory = MovieLibraryViewModelFactory(app))

    val tabs = remember {
        listOf(
            LibraryStatus.WATCHED to "Watched",
            LibraryStatus.WANT_TO_WATCH to "Want to Watch",
            LibraryStatus.CONTINUE_LATER to "Continue Later",
            LibraryStatus.NOT_INTERESTED to "Not Interested"
        )
    }

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var expandedStatus by rememberSaveable { mutableStateOf<LibraryStatus?>(LibraryStatus.WATCHED) }

    val selectedStatus = tabs[selectedTabIndex].first

    // Counts per section (badges)
    val watchedList by libraryVm.library(LibraryStatus.WATCHED).collectAsState(initial = emptyList())
    val wantList by libraryVm.library(LibraryStatus.WANT_TO_WATCH).collectAsState(initial = emptyList())
    val laterList by libraryVm.library(LibraryStatus.CONTINUE_LATER).collectAsState(initial = emptyList())
    val notInterestedList by libraryVm.library(LibraryStatus.NOT_INTERESTED).collectAsState(initial = emptyList())

    fun countFor(status: LibraryStatus): Int = when (status) {
        LibraryStatus.WATCHED -> watchedList.size
        LibraryStatus.WANT_TO_WATCH -> wantList.size
        LibraryStatus.CONTINUE_LATER -> laterList.size
        LibraryStatus.NOT_INTERESTED -> notInterestedList.size
    }

    // Movies list for current tab
    val libraryMovies by libraryVm.library(selectedStatus).collectAsState(initial = emptyList())

    // keep list state
    val listState = rememberLazyListState()

    CosmicBackgroundV2 {
        Scaffold(containerColor = Color.Transparent) { padding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                item {
                    HeroHeader(
                        searchText = "",
                        onSearchChange = {},
                        onSearch = {},
                        onClear = {},
                        onMenuClick = onMenuClick,
                        title = "CineScout",
                        subtitle = "Your profile and library",
                        showQuickChips = false,
                        showSearch = false
                    )
                }

                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // ---------------- Profile Card ----------------
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = cardColor,
                            contentColor = cardTextColor,
                            shadowElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Profile",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = cardTextColor
                                )

                                // ✅ show SIGN-UP username (not email prefix)
                                Text("Username: $displayName", color = secondaryTextColor)

                                // Optional: if you still want to show email when logged in, uncomment:
                                // if (isLoggedIn && sessionEmail != null) {
                                //     Text("Email: $sessionEmail", color = secondaryTextColor)
                                // }

                                Text("Favorite Movies: $favoritesCount", color = secondaryTextColor)
                                Text("Rated Movies: $ratingsCount", color = secondaryTextColor)
                                Text("Favorite Actors: $favoriteActorsCount", color = secondaryTextColor)

                                Spacer(Modifier.height(12.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onOpenFavorites,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp)
                                    ) { Text("Favorite Movies") }

                                    Button(
                                        onClick = onOpenRatings,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp)
                                    ) { Text("Rated Movies") }

                                    Button(
                                        onClick = onOpenFavoriteActors,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp)
                                    ) { Text("Favorite Actors") }
                                }
                            }
                        }

                        // ---------------- Library Card ----------------
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = cardColor,
                            contentColor = cardTextColor,
                            shadowElevation = 6.dp
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {

                                Text(
                                    "My Library",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = cardTextColor
                                )

                                // ✅ Removed the “swipe hint” arrow overlay
                                ScrollableTabRow(
                                    selectedTabIndex = selectedTabIndex,
                                    containerColor = Color.Transparent,
                                    edgePadding = 0.dp,
                                    divider = {}
                                ) {
                                    tabs.forEachIndexed { index, tab ->
                                        val status = tab.first
                                        val isExpanded = expandedStatus == status
                                        val badgeCount = countFor(status)

                                        Tab(
                                            selected = selectedTabIndex == index,
                                            onClick = {
                                                if (selectedTabIndex == index) {
                                                    expandedStatus = if (isExpanded) null else status
                                                } else {
                                                    selectedTabIndex = index
                                                    expandedStatus = status
                                                }
                                            },
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        tab.second,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = cardTextColor
                                                    )

                                                    Spacer(Modifier.width(8.dp))

                                                    if (badgeCount > 0) {
                                                        Badge(
                                                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                                            contentColor = MaterialTheme.colorScheme.primary
                                                        ) {
                                                            Text(
                                                                text = badgeCount.toString(),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        Spacer(Modifier.width(6.dp))
                                                    }

                                                    Icon(
                                                        imageVector = if (isExpanded)
                                                            Icons.Default.KeyboardArrowUp
                                                        else Icons.Default.KeyboardArrowDown,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }

                                // Animated expand/collapse
                                AnimatedVisibility(
                                    visible = expandedStatus == selectedStatus,
                                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(top = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (libraryMovies.isEmpty()) {
                                            Text(
                                                "No movies here yet.",
                                                modifier = Modifier.padding(12.dp),
                                                color = secondaryTextColor
                                            )
                                        } else {
                                            libraryMovies.forEach { movie ->
                                                LibraryMovieRow(
                                                    title = movie.title,
                                                    posterPath = movie.posterPath,
                                                    rowColor = innerRowColor,
                                                    textColor = cardTextColor,
                                                    onOpen = { onMovieClick(movie.movieId) },
                                                    onRemove = { libraryVm.remove(movie.movieId) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ✅ Logout now actually clears session
                        Button(
                            onClick = {
                                AuthSession.logout(context)
                                onLogout()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("Log out", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryMovieRow(
    title: String,
    posterPath: String?,
    rowColor: Color,
    textColor: Color,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = rowColor,
        contentColor = textColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpen() }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = posterPath,
                contentDescription = title,
                modifier = Modifier
                    .size(58.dp, 78.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(Modifier.width(12.dp))

            Text(
                title,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = textColor
            )

            Button(
                onClick = onRemove,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("Remove", color = Color.White)
            }
        }
    }
}

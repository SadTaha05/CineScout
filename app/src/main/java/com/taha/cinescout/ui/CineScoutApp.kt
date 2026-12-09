package com.taha.cinescout.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import com.taha.cinescout.ui.components.AppDrawer
import com.taha.cinescout.ui.components.CosmicBackgroundV2
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.taha.cinescout.ui.auth.AuthSession


@Composable
fun currentRoute(navController: NavHostController): String? =
    navController.currentBackStackEntryAsState().value?.destination?.route

@Composable
fun CineScoutApp() {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AuthSession.init(context)
    }

    val navController = rememberNavController()
    val isDark = isSystemInDarkTheme()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val openDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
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

    CosmicBackgroundV2 {
        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = Color.Black.copy(alpha = 0.45f),
            drawerContent = {
                AppDrawer(
                    currentRoute = currentRoute(navController),
                    onNavigate = { route ->
                        scope.launch { drawerState.close() }
                        navController.navigate(route) { launchSingleTop = true }
                    }
                )
            }
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    val current = currentRoute(navController)

                    val barModifier = if (isDark) {
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .background(lightGoldBrush)
                    }

                    Box(modifier = barModifier) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            NavigationBarItem(
                                selected = current == "home",
                                onClick = {
                                    navController.navigate("home") { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("Home") }
                            )

                            // DISCOVER TAB IS NOW ACTORS
                            NavigationBarItem(
                                selected = current == "discover",
                                onClick = {
                                    navController.navigate("discover") { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.Star   // if you want something visually strong

                                    , contentDescription = null) },
                                label = { Text("Actors") }
                            )

                            NavigationBarItem(
                                selected = current == "profile",
                                onClick = {
                                    navController.navigate("profile") { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.Person, contentDescription = null) },
                                label = { Text("Profile") }
                            )
                        }
                    }
                }
            ) { padding ->

                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.padding(padding)
                ) {

                    composable("home") {
                        HomeScreen(
                            onMovieClick = { movieId ->
                                navController.navigate("details/$movieId")
                            },
                            onMenuClick = openDrawer
                        )
                    }

                    // 👥 ACTORS (replaces DiscoverScreen)
                    composable("discover") {
                        ActorsScreen(
                            onActorClick = { actorId ->
                                navController.navigate("actor_details/$actorId")
                            },
                            onMenuClick = openDrawer
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            onMenuClick = openDrawer,
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },

                                    onOpenFavorites = { navController.navigate("favorites") },
                            onOpenRatings = { navController.navigate("ratings") },
                            onOpenFavoriteActors = { navController.navigate("favorite_actors") }
                        )

                    }

                    composable("mood") {
                        MoodMatchScreenV2(
                            onMenuClick = openDrawer,
                            onMovieClick = { movieId ->
                                navController.navigate("details/$movieId")

                            }
                        )
                    }


                    composable("ratings") {
                        MyRatingsScreen(onMenuClick = openDrawer)
                    }

                    composable("favorites") {
                        FavoritesScreen(
                            onMovieClick = { movieId -> navController.navigate("details/$movieId") },
                            onMenuClick = openDrawer
                        )
                    }

                    // ⭐ Favorite Actors
                    composable("favorite_actors") {
                        FavoriteActorsScreen(
                            onActorClick = { actorId ->
                                navController.navigate("actor_details/$actorId")
                            },
                            onMenuClick = openDrawer
                        )
                    }

                    // 👤 Actor details
                    composable(
                        "actor_details/{actorId}",
                        arguments = listOf(navArgument("actorId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val actorId =
                            backStackEntry.arguments?.getInt("actorId") ?: return@composable
                        ActorDetailsScreen(
                            actorId = actorId,
                            onMenuClick = openDrawer,
                            onMovieClick = { movieId ->
                                navController.navigate("details/$movieId")
                            }
                        )
                    }

                    composable("login") {
                        LoginScreen(
                            onMenuClick = openDrawer,
                            onLoginSuccess = {
                                navController.navigate("home") { launchSingleTop = true }
                            },
                            onGoToSignup = {
                                navController.navigate("signup") { launchSingleTop = true }
                            }
                        )
                    }

                    composable("signup") {
                        SignupScreen(
                            onMenuClick = openDrawer,
                            onSignupSuccess = {
                                navController.navigate("home") { launchSingleTop = true }
                            },
                            onGoToLogin = {
                                navController.navigate("login") { launchSingleTop = true }
                            }
                        )
                    }

                    composable(
                        "details/{movieId}",
                        arguments = listOf(navArgument("movieId") {
                            type = NavType.IntType
                        })
                    ) { backStackEntry ->
                        val movieId =
                            backStackEntry.arguments?.getInt("movieId") ?: return@composable
                        MovieDetailsScreen(movieId)
                    }
                }
            }
        }
    }
}

package com.taha.cinescout.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Favorite // ✅ added
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private data class DrawerItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun AppDrawer(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val sheetColor = if (isDark) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    }

    val items = listOf(
        DrawerItem("Favorite Movies", "favorites", Icons.Default.Favorite),
        DrawerItem("Favorite Actors", "favorite_actors", Icons.Default.Favorite),
        DrawerItem("My Ratings", "ratings", Icons.Default.Star),
        DrawerItem("Mood", "mood", Icons.Default.Add),
        DrawerItem("Login", "login", Icons.Default.ExitToApp),
        DrawerItem("Sign Up", "signup", Icons.Default.Person)
    )

    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = sheetColor,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Spacer(Modifier.height(18.dp))

        Text(
            text = "CineScout",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 24.dp, end = 20.dp)
        )

        Text(
            text = "Explore features",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 24.dp, end = 20.dp, top = 4.dp)
        )

        Spacer(Modifier.height(14.dp))

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))

        items.forEachIndexed { index, item ->
            NavigationDrawerItem(
                label = { Text(item.label) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                    unselectedContainerColor = Color.Transparent
                )
            )

            if (index == 1 || index == 3) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

package com.example.animeapi.ui.screens

import androidx.compose.animation.core.copy
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

// Aquí creamos el Composable reutilizable
@Composable
fun BottomNavigationBar(navController: NavController, currentRoute: String?) {
    BottomAppBar {
        // Ítem para "Home"
        NavigationBarItem(
            selected = currentRoute == "home", // Se selecciona si la ruta actual es "home"
            onClick = {
                if (currentRoute != "home") {
                    navController.navigate("home") {
                        // Limpia el backstack para no acumular pantallas
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            },
            label = { Text("Home") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            colors = NavigationBarItemDefaults.colors(
                // Ítem seleccionado en color de acento (amarillo)
                selectedIconColor = MaterialTheme.colorScheme.secondary,
                selectedTextColor = MaterialTheme.colorScheme.secondary,
                // Ítem no seleccionado en blanco semitransparente
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                // Color del indicador detrás del icono
                indicatorColor = MaterialTheme.colorScheme.surface
            )
        )

        // Ítem para "Favoritos"
        NavigationBarItem(
            selected = currentRoute == "favorites", // Se selecciona si la ruta actual es "favorites"
            onClick = {
                if (currentRoute != "favorites") {
                    navController.navigate("favorites") {
                        launchSingleTop = true
                    }
                }
            },
            label = { Text("Favoritos") },
            icon = { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.secondary,
                selectedTextColor = MaterialTheme.colorScheme.secondary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.surface
            )
        )
    }
}

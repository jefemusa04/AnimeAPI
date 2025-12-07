// En: app/src/main/java/com/example/examenapi/MainActivity.kt

package com.example.animeapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.animeapi.ui.theme.AnimeAPITheme
import com.example.animeapi.ui.screens.DetailScreen
import com.example.animeapi.ui.screens.HomeScreen
import com.example.animeapi.ui.view.FavoritesScreen
import com.example.animeapi.ui.viewmodel.AnimeViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AnimeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnimeAPITheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "home") {
                        // Ruta para la pantalla principal
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                navController = navController,
                                onAnimeClick = { animeId ->
                                navController.navigate("detail/$animeId")
                            })
                        }
                        // Ruta para la pantalla de detalles
                        composable(
                            route = "detail/{animeId}",
                            arguments = listOf(navArgument("animeId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val animeId = backStackEntry.arguments?.getInt("animeId") ?: 0
                            DetailScreen(viewModel = viewModel, animeId = animeId, navController = navController)
                        }

                        composable("favorites") {
                            FavoritesScreen(viewModel = viewModel, navController = navController)
                        }
                    }
                }
            }
        }
    }
}

package com.example.animeapi.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.animeapi.database.Favorite
import com.example.animeapi.ui.screens.BottomNavigationBar
import com.example.animeapi.ui.viewmodel.AnimeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(viewModel: AnimeViewModel, navController: NavHostController) {
    val favorites by viewModel.favoritesList.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Animes Favoritos") }
            )
        },
        bottomBar = {
            BottomNavigationBar(navController = navController, currentRoute = currentRoute)
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            if (favorites.isEmpty()) {
                EmptyFavoritesView()
            } else {
                // --- ¡CAMBIO PRINCIPAL A LazyVerticalGrid! ---
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3), // 3 columnas fijas
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites, key = { it.malId }) { favorite ->
                        FavoriteItem(
                            favorite = favorite,
                            onItemClick = { navController.navigate("detail/${favorite.malId}") }
                        )
                    }
                }
            }
        }
    }
}

// --- ¡NUEVO DISEÑO PARA FavoriteItem! ---
@Composable
fun FavoriteItem(favorite: Favorite, onItemClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick),
        horizontalAlignment = Alignment.Start // Alineamos el texto a la izquierda
    ) {
        // IMAGEN
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(favorite.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = favorite.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f) // Proporción de póster para altura consistente
                .clip(RoundedCornerShape(8.dp)), // Bordes redondeados para la imagen
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(6.dp))

        // TÍTULO
        Text(
            text = favorite.title,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // PUNTUACIÓN
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Puntuación",
                modifier = Modifier.size(16.dp),
                tint = Color(0xFFFFC107) // Color dorado
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${favorite.score ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun EmptyFavoritesView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Aún no has añadido ningún anime a tus favoritos. ¡Empieza a explorar y añade los que más te gusten!",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

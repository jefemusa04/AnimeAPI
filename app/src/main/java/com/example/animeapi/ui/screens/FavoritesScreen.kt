package com.example.animeapi.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.animeapi.database.Favorite
import com.example.animeapi.ui.viewmodel.AnimeViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.animeapi.ui.screens.BottomNavigationBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(viewModel: AnimeViewModel, navController: NavHostController) {
    // Observa la lista de favoritos desde el ViewModel
    val favorites by viewModel.favoritesList.collectAsState()

    // Obtenemos la ruta actual para que la barra sepa qué ícono resaltar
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
                // Mensaje para cuando no hay favoritos
                EmptyFavoritesView()
            } else {
                // Lista de animes favoritos
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(favorites) { favorite ->
                        FavoriteItem(
                            favorite = favorite,
                            onItemClick = { navController.navigate("detail/${favorite.malId}") })
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteItem(favorite: Favorite, onItemClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically

        ) {
            // Imagen del Anime
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(favorite.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Imagen de ${favorite.title}",
                modifier = Modifier
                    .size(100.dp, 150.dp)
                    .weight(1f),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Título y puntuación
            Column(
                modifier = Modifier.weight(2f),
                // 1. Centra verticalmente todo el contenido (Título y Puntuación) en el espacio disponible.
                verticalArrangement = Arrangement.Center,
                // 2. Centra horizontalmente cada elemento (el Text del título y el Text de la puntuación).
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = favorite.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    // 3. Asegura que el texto en sí se alinee al centro si ocupa varias líneas.
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Puntuación: ${favorite.score ?: "N/A"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        }
    }
}

/*@Composable
fun FavoriteItem(favorite: Favorite, onItemClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp), // Espaciado vertical como en HomeScreen
        shape = RoundedCornerShape(8.dp), // Bordes consistentes
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface // Usa el color del tema
        )
    ) {
        // Hacemos la tarjeta clickeable aquí
        Column(modifier = Modifier.clickable(onClick = onItemClick)) {
            // IMAGEN
            AsyncImage(
                model = favorite.imageUrl, // Usa el imageUrl del objeto Favorite
                contentDescription = favorite.title,
                modifier = Modifier
                    .fillMaxWidth()
                    // Proporción de póster 2:3, igual que en HomeScreen
                    .aspectRatio(2f / 3f),
                contentScale = ContentScale.Crop,
                // Usamos el mismo placeholder que en HomeScreen
                placeholder = ColorPainter(MaterialTheme.colorScheme.surface)
            )

            // CONTENIDO DE TEXTO
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp) // Mismo espaciado interno
            ) {
                // TÍTULO
                Text(
                    text = favorite.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge, // Mismo estilo de título
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))

                // FILA PARA PUNTUACIÓN
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star, // Necesitarás importar Icons.Default.Star
                        contentDescription = "Puntuación",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.secondary // Color de acento amarillo
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        // Formato "8.7 / 10" como en IMDb
                        text = "${favorite.score ?: "N/A"} / 10",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
*/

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

package com.example.animeapi.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import com.example.animeapi.R
import com.example.animeapi.data.Anime
import com.example.animeapi.ui.viewmodel.AnimeViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AnimeViewModel, onAnimeClick: (Int) -> Unit, navController: NavController) {
    val animeList by viewModel.animeList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val error by viewModel.error.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var isSearchActive by remember { mutableStateOf(false) }

    // --- CAMBIO: Usamos el estado para Grid ---
    val gridState = rememberLazyGridState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        val focusRequester = remember { FocusRequester() }
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { newQuery -> viewModel.onSearchQueryChange(newQuery) },
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            placeholder = { Text("Buscar...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        if (searchQuery.isNotEmpty()) viewModel.onSearchQueryChange("")
                                        else isSearchActive = false
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, "Limpiar o cerrar búsqueda")
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.onPrimary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.onPrimary,
                                focusedTextColor = MaterialTheme.colorScheme.primary,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        LaunchedEffect(isSearchActive) {
                            if (isSearchActive) focusRequester.requestFocus()
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.letras),
                            contentDescription = "Logo de AnimePedia",
                            modifier = Modifier.height(40.dp)
                        )
                    }
                },
                actions = {
                    if (!isSearchActive) {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, "Activar búsqueda")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(navController = navController, currentRoute = currentRoute)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (isLoading && animeList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Text(text = error!!, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.fetchTopAnime(isFirstLoad = true) }) {
                            Text("Reintentar")
                        }
                    }
                }
            } else {
                // --- ¡CAMBIO PRINCIPAL A LazyVerticalGrid! ---
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3), // 3 columnas fijas
                    state = gridState, // Asigna el estado de la cuadrícula
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp) // Espacio entre filas
                ) {
                    // El título "Animes Populares" ahora se muestra en el TopAppBar, lo quitamos de aquí para un look más limpio.
                    items(animeList, key = { it.malId }) { anime ->
                        AnimeCard(anime = anime, onClick = { onAnimeClick(anime.malId) })
                    }

                    item {
                        if (isLoading && animeList.isNotEmpty()) {
                            // Indicador de carga para el scroll infinito
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }

                // --- Lógica de scroll infinito adaptada para LazyGridState ---
                val isScrolledToEnd by remember {
                    derivedStateOf {
                        val layoutInfo = gridState.layoutInfo
                        val visibleItemsInfo = layoutInfo.visibleItemsInfo
                        if (layoutInfo.totalItemsCount == 0) {
                            false
                        } else {
                            val lastVisibleItemIndex = (visibleItemsInfo.lastOrNull()?.index ?: 0) + 1
                            lastVisibleItemIndex >= layoutInfo.totalItemsCount - 3 // Disparamos la carga un poco antes
                        }
                    }
                }

                LaunchedEffect(isScrolledToEnd) {
                    if (isScrolledToEnd && !isLoading) { // Evita llamadas múltiples si ya está cargando
                        viewModel.fetchTopAnime()
                    }
                }
            }
        }
    }
}


// --- ¡NUEVO DISEÑO PARA AnimeCard! ---
@Composable
fun AnimeCard(anime: Anime, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.Start // Alineamos el texto a la izquierda
    ) {
        // IMAGEN
        AsyncImage(
            model = anime.images.jpg.largeImageUrl,
            contentDescription = anime.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f) // Proporción de póster (todas las imágenes tendrán la misma altura)
                .clip(RoundedCornerShape(8.dp)), // Bordes redondeados para la imagen
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(6.dp))

        // TÍTULO
        Text(
            text = anime.title,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2, // Títulos pueden ocupar hasta 2 líneas
            overflow = TextOverflow.Ellipsis, // Pone "..." si no cabe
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
                text = "${anime.score ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall // Fuente más pequeña para la puntuación
            )
        }
    }
}

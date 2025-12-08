package com.example.animeapi.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.animeapi.data.Anime
import com.example.animeapi.ui.viewmodel.AnimeViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.requestFocus
import androidx.compose.ui.res.painterResource
import com.example.animeapi.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AnimeViewModel, onAnimeClick: (Int) -> Unit, navController: NavController) {
    val animeList by viewModel.animeList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val error by viewModel.error.collectAsState()

    // Obtenemos la ruta actual para pasarla a la barra de navegación
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    //Para saber si la busqueda esta activada
    var isSearchActive by remember { mutableStateOf(false) }


    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        // Estado de busqueda activa
                        val focusRequester = remember { FocusRequester() }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { newQuery -> viewModel.onSearchQueryChange(newQuery) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            placeholder = { Text("Buscar...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            trailingIcon = {
                                //Para limpiar y cerrar la barra de busqueda
                                IconButton(
                                    onClick = {
                                        if (searchQuery.isNotEmpty()) {
                                            // Si hay texto, solo lo borramos.
                                            viewModel.onSearchQueryChange("")
                                        } else {
                                            // Si ya está vacío, cerramos la barra de búsqueda.
                                            isSearchActive = false
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpiar o cerrar búsqueda"
                                    )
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

                        // Usamos LaunchedEffect CON UNA KEY para que se ejecute UNA SOLA VEZ
                        // cuando isSearchActive cambie a true, y no en cada recomposición.
                        LaunchedEffect(isSearchActive) {
                            if (isSearchActive) {
                                focusRequester.requestFocus()
                            }
                        }

                    } else {
                        //Estado normal donde muestra el logo de la app
                        Image(
                            painter = painterResource(id = R.drawable.letras),
                            contentDescription = "Logo de AnimePedia",
                            modifier = Modifier.height(40.dp)
                        )
                    }
                },

                // El icono de la derecha (lupa) solo se muestra si la búsqueda NO está activa
                actions = {
                    if (!isSearchActive) {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Activar búsqueda"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    //El color de fondo es 'surface' (gris), igual que la BottomAppBar.
                    containerColor = MaterialTheme.colorScheme.surface,
                    //Todos los elementos sobre ese fondo (logo, lupa, etc.) deben ser 'onSurface' (blanco).
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),

                scrollBehavior = scrollBehavior
            )
        },

        bottomBar = {
            BottomNavigationBar(navController = navController, currentRoute = currentRoute)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            if (isLoading && animeList.isEmpty()) { // Muestra el indicador solo en la carga inicial
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Text(text = error!!, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.fetchTopAnime(isFirstLoad = true) }) {
                            Text("Reintentar")
                        }
                    }
                }
            }else {
                //Si todo esta bien muestra la lista
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    state = listState // Asigna el estado a la lista
                ) {
                    item {
                        Text(
                            text = "Animes Populares",
                            style = MaterialTheme.typography.titleLarge, // Un estilo de título prominente
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth() // Ocupa todo el ancho disponible
                                .padding(vertical = 16.dp)
                        )
                    }

                    items(animeList) { anime ->
                        AnimeCard(anime = anime, onClick = { onAnimeClick(anime.malId) })
                    }

                    // Opcional: Muestra un pequeño indicador de carga al final mientras busca más
                    item {
                        if (isLoading && animeList.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }

                // --- Lógica para disparar la carga infinita ---
                val isScrolledToEnd by remember {
                    derivedStateOf {
                        val layoutInfo = listState.layoutInfo
                        val visibleItemsInfo = layoutInfo.visibleItemsInfo
                        if (layoutInfo.totalItemsCount == 0) {
                            false
                        } else {
                            // Comprueba si el último elemento visible es el último en la lista
                            val lastVisibleItemIndex = (visibleItemsInfo.lastOrNull()?.index ?: 0) + 1
                            lastVisibleItemIndex == layoutInfo.totalItemsCount
                        }
                    }
                }

                // Cuando `isScrolledToEnd` se vuelve verdadero, llama a la función del ViewModel
                LaunchedEffect(isScrolledToEnd) {
                    if (isScrolledToEnd) {
                        viewModel.fetchTopAnime()
                    }
                }
            }
        }
    }
}

@Composable
fun AnimeCard(anime: Anime, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.height(150.dp),
            // Alineamos la columna entera (que contiene el texto) al centro de la Row
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = anime.images.jpg.largeImageUrl,
                contentDescription = anime.title,
                modifier = Modifier
                    .width(100.dp)
                    // Hacemos que la imagen ocupe toda la altura de la tarjeta
                    .fillMaxHeight(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    // Hacemos que la columna ocupe todo el espacio restante
                    .fillMaxSize(),
                // Centramos verticalmente el texto DENTRO de la columna
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = anime.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2, // Permitimos hasta 2 líneas para títulos largos
                    overflow = TextOverflow.Ellipsis // Añade "..." si el texto es muy largo
                )
                Spacer(modifier = Modifier.height(8.dp)) // Un poco más de espacio

                // --- Fila para la estrella y la puntuación ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star, // Usamos la estrella importada
                        contentDescription = "Puntuación",
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFFFFC107) // Un color amarillo para la estrella
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${anime.score ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium // Un poco más grande
                    )
                }
            }
        }
    }
}

/*@Composable
fun AnimeCard(anime: Anime, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp), // Aumentamos el espacio vertical entre tarjetas
        shape = RoundedCornerShape(8.dp), // Bordes ligeramente menos redondeados, más "serio"
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface // Usa el color del tema
        )
    ) {
        // Hacemos la tarjeta clickeable aquí para un mejor efecto de Ripple
        Column(modifier = Modifier.clickable(onClick = onClick)) {
            // IMAGEN
            AsyncImage(
                model = anime.images.jpg.largeImageUrl,
                contentDescription = anime.title,
                modifier = Modifier
                    .fillMaxWidth()
                    // Proporción de póster de película (aprox. 2:3)
                    .aspectRatio(2f / 3f),
                contentScale = ContentScale.Crop,
                // Un placeholder sutil mientras carga la imagen
                placeholder = painterResource(id = R.drawable.placeholder_image)
            )

            // CONTENIDO DE TEXTO
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp) // Buen espaciado interno
            ) {
                // TÍTULO
                Text(
                    text = anime.title,
                    fontWeight = FontWeight.Bold,
                    // Estilo más grande para el título, como en IMDb
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))

                // FILA PARA PUNTUACIÓN
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Puntuación",
                        modifier = Modifier.size(20.dp),
                        // Usamos el color de acento del tema
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        // Formato "8.7 / 10" como en IMDb
                        text = "${anime.score ?: "N/A"} / 10",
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
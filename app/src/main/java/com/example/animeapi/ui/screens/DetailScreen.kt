package com.example.animeapi.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.animeapi.ui.viewmodel.AnimeViewModel
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(viewModel: AnimeViewModel, animeId: Int, navController: NavHostController) {
    val anime by viewModel.animeDetails.collectAsState()
    // Observa si es favorito
    val isFavorite by viewModel.isFavorite(animeId).collectAsState(initial = false)
    //Datos procesados por AnimeViewModel
    val synopsis by viewModel.processedSynopsis.collectAsState() // Ya viene limpia y traducida
    val trailerUrl by viewModel.trailerUrl.collectAsState() // Ya viene la URL lista
    val genres by viewModel.processedGenres.collectAsState()
    val airedDate by viewModel.processedAiredDate.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(key1 = animeId) {
        viewModel.getAnimeDetails(animeId)
    }


    // Limpia la traducción cuando sales de la pantalla para la siguiente vez
    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearDetails()
        }
    }

    anime?.let { currentAnime ->
        Scaffold(
            topBar = {
                TopAppBar(title = {},
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Regresar"
                            )
                        }
                    },
                ) },
            floatingActionButton = {
                FloatingActionButton(onClick = { viewModel.toggleFavorite(currentAnime) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) Color.Red else Color.Gray
                    )
                }
            },
        ) { padding ->
            Column(modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
            ) {
                //Imagen de anime
                AsyncImage(
                    model = currentAnime.images.jpg.largeImageUrl,
                    contentDescription = currentAnime.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(16.dp))

                //Titulo
                Text(
                    currentAnime.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //Muestra el Puntaje
                    InfoChip(
                        text = "${currentAnime.score ?: "N/A"}",
                        icon = Icons.Default.Star //
                    )
                    //Muestra el numero de episodios
                    InfoChip(
                        text = "${currentAnime.episodes ?: "N/A"}",
                        icon = Icons.Default.OndemandVideo
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Fecha de emision
                if (!airedDate.isNullOrBlank()) {
                    Text(
                        text = "Fecha: $airedDate",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                //Generos
                if (genres.isNotEmpty()) {
                    Text(
                        "Géneros",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(), // Centra el título de "Géneros"
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Envolvemos la LazyRow en un Box para poder centrarla
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        LazyRow(
                            // El espaciado entre los chips
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(genres) { genre ->
                                GenreChip(name = genre.name)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Boton para ver el railer
                if (!trailerUrl.isNullOrBlank()) {
                    Button(
                        onClick = { openYouTubeApp(context, trailerUrl!!) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Trailer")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ver Tráiler en YouTube")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                //Boton para buscar anime
                if (!currentAnime.title.isNullOrBlank()) {
                    Button(
                        onClick = {
                            // Prepara el término de búsqueda.
                            val searchTerm = "${currentAnime.title} donde ver online"

                            // Crea un Intent para realizar una búsqueda web
                            val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                                putExtra("query", searchTerm)
                            }

                            // Lanza la búsqueda en el navegador del usuario
                            try {
                                context.startActivity(searchIntent)
                            } catch (e: ActivityNotFoundException) {

                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        // Usamos el color naranja de Crunchyroll para que sea más intuitivo
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF47521)
                        )
                    ) {
                        // Un ícono de búsqueda es más apropiado aquí
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar Anime")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buscar en Streaming")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                //Boton para compartir
                if (!currentAnime.url.isNullOrBlank()) {
                    Button(
                        onClick = {
                            // Preparamos el texto que se va a compartir.
                            val shareText = "¡Échale un ojo a este anime! Se llama '${currentAnime.title}'.\n\nEncuéntralo aquí: ${currentAnime.url}"

                            // Creamos el Intent para compartir.
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }

                            // Creamos el chooser que le mostrará al usuario las opciones (WhatsApp, etc.).
                            val shareIntent = Intent.createChooser(sendIntent, "Compartir anime vía...")

                            // Iniciamos la actividad de compartir.
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Compartir")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir con amigos")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Sinopsis
                Text("Sinopsis", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                // Muestra la sinopsis procesada directamente desde el ViewModel
                Text(
                    text = synopsis ?: "",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(55.dp)) // Espacio al final del scroll
            }
        }
    } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun InfoChip(text: String, icon: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp) // Pequeño espacio entre ícono y texto
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null, // El texto ya describe el chip
                modifier = Modifier.size(20.dp), // Tamaño del ícono
                tint = MaterialTheme.colorScheme.primary // Color del ícono
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun GenreChip(name: String) {
    Box(
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.secondaryContainer,
                RoundedCornerShape(50)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = name,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun openYouTubeApp(context: Context, youtubeId: String) {
    // Intent para abrir directamente en la app de YouTube
    val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$youtubeId"))
    // Intent de respaldo para abrir en un navegador web si la app no está
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$youtubeId"))

    try {
        // Se intenta lanzar el intent de la app.
        context.startActivity(appIntent)
    } catch (e: ActivityNotFoundException) {
        // Si falla (la app de YouTube no está instalada), se lanza el intent web.
        context.startActivity(webIntent)
    }
}
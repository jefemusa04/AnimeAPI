package com.example.animeapi.ui.viewmodel

import android.app.Application
import android.util.Log
import com.google.mlkit.nl.translate.Translator
import androidx.lifecycle.*
import com.example.animeapi.data.Anime
import com.example.animeapi.data.Genre
import com.example.animeapi.database.*
import com.example.animeapi.network.RetrofitClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

class AnimeViewModel(application: Application) : AndroidViewModel(application) {

    // --- StateFlows para la UI ---
    private val _animeList = MutableStateFlow<List<Anime>>(emptyList())
    val animeList = _animeList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _animeDetails = MutableStateFlow<Anime?>(null)
    val animeDetails: StateFlow<Anime?> = _animeDetails.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _translatedSynopsis = MutableStateFlow<String?>(null)
    val translatedSynopsis: StateFlow<String?> = _translatedSynopsis.asStateFlow()

    // StateFlow para la URL del tráiler
    private val _trailerUrl = MutableStateFlow<String?>(null)
    val trailerUrl: StateFlow<String?> = _trailerUrl.asStateFlow()

    private val _processedSynopsis = MutableStateFlow<String?>("Cargando sinopsis...") // Nuevo estado para la sinopsis procesada
    val processedSynopsis: StateFlow<String?> = _processedSynopsis.asStateFlow()

    private val _processedGenres = MutableStateFlow<List<Genre>>(emptyList())
    val processedGenres: StateFlow<List<Genre>> = _processedGenres.asStateFlow()

    private val _processedAiredDate = MutableStateFlow<String?>("")
    val processedAiredDate: StateFlow<String?> = _processedAiredDate.asStateFlow()


    // --- Paginación ---
    private var currentPage = 1
    private var isFetchingMore = false
    private var canLoadMore = true

    // --- Lógica de la API ---
    init {
        fetchTopAnime(isFirstLoad = true)

        viewModelScope.launch {
            _searchQuery
                .debounce(500L)
                .filter { query -> query.length > 2 || query.isBlank() }
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isNotBlank()) {
                        searchAnimeInternal(query)
                    } else {
                        fetchTopAnime(isFirstLoad = true) // Recargar la lista principal
                    }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun fetchTopAnime(isFirstLoad: Boolean = false) {
        if (isFetchingMore || (!canLoadMore && !isFirstLoad)) return
        isFetchingMore = true
        _error.value = null

        viewModelScope.launch {
            if (isFirstLoad) {
                _isLoading.value = true
                currentPage = 1
                canLoadMore = true
            }
            try {
                val response = RetrofitClient.api.getTopAnime(page = currentPage)
                if (response.data.isNotEmpty()) {
                    if (isFirstLoad) {
                        _animeList.value = response.data
                    } else {
                        _animeList.value = _animeList.value + response.data
                    }
                    currentPage++
                } else {
                    canLoadMore = false
                }
            } catch (e: Exception) {
                _error.value = "No se pudieron cargar los animes. Revisa tu conexión."
            } finally {
                _isLoading.value = false
                isFetchingMore = false
            }
        }
    }

    private fun searchAnimeInternal(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.api.searchAnime(query)
                _animeList.value = response.data
            } catch (e: Exception) {
                _error.value = "La búsqueda falló. Inténtalo de nuevo."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getAnimeDetails(id: Int) {
        viewModelScope.launch {
            //Limpia estados anteriores
            clearDetails()
            try {
                //Obtiene los datos de la API
                val animeData = RetrofitClient.api.getAnimeDetails(id).data
                _animeDetails.value = animeData

                // Extraemos el ID de YouTube de cualquiera de las fuentes posibles
                val youtubeId = animeData.trailer?.youtubeId
                    ?: extractYoutubeIdFromEmbedUrl(animeData.trailer?.embedUrl)

                // Si tenemos un ID, lo publicamos. Si no, publicamos nulo.
                _trailerUrl.value = youtubeId

                processAndTranslateData(animeData)

            } catch (e: Exception) {
                _error.value = "No se pudieron cargar los detalles del anime."
                Log.e("AnimeViewModel", "Error en getAnimeDetails: ${e.message}")
                clearDetails(error = true)
            }
        }
    }
    /*
     * Extrae el ID de un video de YouTube desde una URL de tipo "embed".
     * Ej: "https://www.youtube.com/embed/12345?enablejsapi=1" -> "12345"
     */
    private fun extractYoutubeIdFromEmbedUrl(embedUrl: String?): String? {
        if (embedUrl.isNullOrBlank()) return null
        // El ID está entre "/embed/" y el siguiente "?" o el final de la cadena
        return embedUrl.substringAfterLast("/embed/").substringBefore("?")
    }

    private fun processAndTranslateData(anime: Anime) {
        viewModelScope.launch {
            try {
                // Prepara el traductor
                val translator = getTranslator()

                // --- Traduce la SINOPSIS ---
                val originalSynopsis = anime.synopsis
                if (!originalSynopsis.isNullOrBlank()) {
                    val cleanedSynopsis = originalSynopsis
                        .substringBeforeLast("(Source:")
                        .substringBeforeLast("[Written by MAL Rewrite]")
                        .trim()
                    _processedSynopsis.value = translator.translate(cleanedSynopsis).await()
                } else {
                    _processedSynopsis.value = "No hay sinopsis disponible."
                }
                // --- Traduce los GÉNEROS ---
                if (anime.genres.isNotEmpty()) {
                    val translatedGenres = anime.genres.map { genre ->
                        try {
                            // Traduce cada nombre de género y crea un nuevo objeto Genre
                            val translatedName = translator.translate(genre.name).await()
                            Genre(name = translatedName)
                        } catch (e: Exception) {
                            Log.w("Translate", "Fallo al traducir género: ${genre.name}", e)
                            genre // Si falla, devuelve el original
                        }
                    }
                    _processedGenres.value = translatedGenres
                }

                // --- Traduce la FECHA ---
                anime.aired?.string?.let { airedString ->
                    // Reemplaza palabras clave en inglés por sus equivalentes en español
                    val translatedAired = airedString
                        .replace("Not available", "No disponible", ignoreCase = true)
                        .replace("to", "a", ignoreCase = true)
                    _processedAiredDate.value = translatedAired
                }

            } catch (e: Exception) {
                Log.e("Translate", "Fallo el proceso de traducción completo. Usando datos originales.", e)
                // Si la traducción general falla, muestra los datos originales
                _processedSynopsis.value = anime.synopsis ?: "No hay sinopsis disponible."
                _processedGenres.value = anime.genres
                _processedAiredDate.value = anime.aired?.string
            }
        }
    }

    // Función de ayuda para obtener el traductor
    private suspend fun getTranslator(): Translator {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.SPANISH)
            .build()
        val translator = Translation.getClient(options)
        translator.downloadModelIfNeeded().await() // Espera a que el modelo se descargue
        return translator
    }

    // Función centralizada para limpiar los detalles
    fun clearDetails(error: Boolean = false) {
        _animeDetails.value = null
        _trailerUrl.value = null
        _processedSynopsis.value = if (error) "Error al cargar" else "Cargando..."
        _processedGenres.value = emptyList()
        _processedAiredDate.value = ""
        _error.value = null
    }

    //zLógica de Favoritos
    private val favoriteDao = AppDatabase.getDatabase(application).favoriteDao()

    val favoritesList: StateFlow<List<Favorite>> = favoriteDao.getAllFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun isFavorite(animeId: Int) = favoriteDao.isFavorite(animeId)

    fun toggleFavorite(anime: Anime) {
        viewModelScope.launch {
            val favorite = Favorite(
                malId = anime.malId,
                title = anime.title,
                imageUrl = anime.images.jpg.largeImageUrl,
                score = anime.score
            )
            if (isFavorite(anime.malId).first()) {
                favoriteDao.removeFavorite(favorite)
            } else {
                favoriteDao.addFavorite(favorite)
            }
        }
    }
}

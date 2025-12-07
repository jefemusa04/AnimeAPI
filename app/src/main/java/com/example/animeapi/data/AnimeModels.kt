package com.example.animeapi.data

import com.google.gson.annotations.SerializedName

// Modelo para la respuesta de la API al buscar o pedir tops
data class ApiResponse(
    val data: List<Anime>
)

// Modelo principal para un Anime
data class Anime(
    @SerializedName("mal_id") val malId: Int, // ID de la API
    val title: String, // Para el título
    val images: AnimeImages, // Para las imágenes
    val score: Double?, // Para la puntuación
    val synopsis: String?, // Para la sinopsis
    val year: Int?, // Año de estreno
    @SerializedName("trailer")
    val trailer: Trailer?, // Para el trailer
    @SerializedName("aired")
    val aired: Aired?, // Para la fecha de emision
    val episodes: Int?, // Para el número de episodios
    val genres: List<Genre>, // Para los géneros
    val url: String? // URL completa del anime
)

// Modelo para las imágenes
data class AnimeImages(
    val jpg: ImageUrl
)
data class ImageUrl(
    @SerializedName("large_image_url") val largeImageUrl: String
)
//Modelo para los trailers
data class Trailer(
    @SerializedName("youtube_id")
    val youtubeId: String?,

    @SerializedName("embed_url") // Añade esta anotación
    val embedUrl: String? // Añade esta propiedad
)
data class Aired(
    @SerializedName("string")
    val string: String?
)
data class Genre(
    val name: String // Nos interesa solo el nombre del género
)

data class DetailApiResponse(
    val data: Anime
)
package com.example.animeapi.network
import com.example.animeapi.data.AnimeDetailsResponse
import com.example.animeapi.data.ApiResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApiService {

    // Endpoint para obtener los animes más populares
    @GET("top/anime")
    suspend fun getTopAnime(@Query("filter") filter: String = "bypopularity", @Query("page") page: Int ): ApiResponse

    // Endpoint para buscar animes por nombre
    @GET("anime")
    suspend fun searchAnime(@Query("q") query: String): ApiResponse

    @GET("anime/{id}/full")
    suspend fun getAnimeDetails(@Path("id") animeId: Int): AnimeDetailsResponse

}
    
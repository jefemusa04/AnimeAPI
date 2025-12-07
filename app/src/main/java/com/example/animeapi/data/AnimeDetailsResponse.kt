package com.example.animeapi.data

import com.google.gson.annotations.SerializedName

data class AnimeDetailsResponse(
    @SerializedName("data")
    val data: Anime
)

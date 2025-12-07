package com.example.animeapi.database
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val malId: Int,
    val title: String,
    val imageUrl: String,
    val score: Double?
)
    
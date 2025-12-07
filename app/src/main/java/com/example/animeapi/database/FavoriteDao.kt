package com.example.animeapi.database
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: Favorite)

    @Delete
    suspend fun removeFavorite(favorite: Favorite)

    @Query("SELECT * FROM favorites ORDER BY title ASC")
    fun getAllFavorites(): Flow<List<Favorite>>// Flow para observar cambios en tiempo real

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE malId = :id LIMIT 1)")
    fun isFavorite(id: Int): Flow<Boolean>


}
    
package com.example.recetasapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM favorite_recipes ORDER BY strMeal ASC")
    fun getAllFavorites(): Flow<List<FavoriteRecipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(recipe: FavoriteRecipe)

    @Delete
    suspend fun deleteFavorite(recipe: FavoriteRecipe)

    @Query("SELECT * FROM favorite_recipes WHERE idMeal = :id")
    suspend fun getFavoriteById(id: String): FavoriteRecipe?
}
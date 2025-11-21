package com.example.recetasapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.recetasapp.data.FavoriteRecipe
import com.example.recetasapp.data.Meal
import com.example.recetasapp.data.RecipeDatabase
import com.example.recetasapp.databinding.ActivityMainBinding
import com.example.recetasapp.network.RetrofitInstance
import com.example.recetasapp.ui.FavoritesActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentMeal: Meal? = null
    private lateinit var database: RecipeDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = RecipeDatabase.getDatabase(this)

        setupClickListeners()
        loadRandomRecipe()
    }

    private fun setupClickListeners() {
        binding.btnDiscard.setOnClickListener {
            loadRandomRecipe()
        }

        binding.btnSaveFavorite.setOnClickListener {
            currentMeal?.let { meal ->
                saveFavorite(meal)
            }
        }

        binding.btnViewFavorites.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }
    }

    private fun loadRandomRecipe() {
        showLoading(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getRandomMeal()

                if (response.isSuccessful && response.body()?.meals != null) {
                    currentMeal = response.body()?.meals?.first()
                    displayRecipe(currentMeal!!)
                } else {
                    showError("Error al cargar receta")
                }
            } catch (e: Exception) {
                showError("Error de conexión: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    private fun displayRecipe(meal: Meal) {
        binding.tvRecipeName.text = meal.strMeal
        binding.tvRecipeCategory.text = "${meal.strCategory} • ${meal.strArea}"

        // Mostrar ingredientes
        val ingredients = buildIngredientsList(meal)
        binding.tvIngredients.text = ingredients.ifEmpty { "No disponible" }

        // Mostrar instrucciones (limitadas)
        binding.tvInstructions.text = meal.strInstructions ?: "No disponible"

        Glide.with(this)
            .load(meal.strMealThumb)
            .placeholder(android.R.color.darker_gray)
            .into(binding.ivRecipeImage)
    }

    private fun buildIngredientsList(meal: Meal): String {
        val ingredientsList = mutableListOf<String>()

        addIngredient(ingredientsList, meal.strIngredient1, meal.strMeasure1)
        addIngredient(ingredientsList, meal.strIngredient2, meal.strMeasure2)
        addIngredient(ingredientsList, meal.strIngredient3, meal.strMeasure3)
        addIngredient(ingredientsList, meal.strIngredient4, meal.strMeasure4)
        addIngredient(ingredientsList, meal.strIngredient5, meal.strMeasure5)

        return ingredientsList.joinToString("\n")
    }

    private fun addIngredient(list: MutableList<String>, ingredient: String?, measure: String?) {
        if (!ingredient.isNullOrBlank() && ingredient.trim().isNotEmpty()) {
            val measureText = if (!measure.isNullOrBlank()) measure.trim() else ""
            list.add("• $measureText $ingredient".trim())
        }
    }

    private fun saveFavorite(meal: Meal) {
        lifecycleScope.launch {
            try {
                val favorite = FavoriteRecipe(
                    idMeal = meal.idMeal,
                    strMeal = meal.strMeal,
                    strMealThumb = meal.strMealThumb
                )

                database.recipeDao().insertFavorite(favorite)
                Toast.makeText(
                    this@MainActivity,
                    "Receta guardada en favoritos",
                    Toast.LENGTH_SHORT
                ).show()

                loadRandomRecipe()
            } catch (e: Exception) {
                showError("Error al guardar: ${e.message}")
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.layoutButtons.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
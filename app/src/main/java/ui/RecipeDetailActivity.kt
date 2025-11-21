package com.example.recetasapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.recetasapp.R
import com.example.recetasapp.data.Meal
import com.example.recetasapp.databinding.ActivityRecipeDetailBinding
import com.example.recetasapp.network.RetrofitInstance
import kotlinx.coroutines.launch

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalle de Receta"

        val recipeId = intent.getStringExtra("RECIPE_ID")
        if (recipeId != null) {
            loadRecipeDetail(recipeId)
        } else {
            finish()
        }
    }

    private fun loadRecipeDetail(recipeId: String) {
        showLoading(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMealById(recipeId)

                if (response.isSuccessful && response.body()?.meals != null) {
                    val meal = response.body()?.meals?.first()
                    meal?.let { displayRecipeDetail(it) }
                } else {
                    showError("Error al cargar el detalle")
                }
            } catch (e: Exception) {
                showError("Error de conexión: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    private fun displayRecipeDetail(meal: Meal) {
        binding.tvDetailName.text = meal.strMeal
        binding.tvDetailCategory.text = "${meal.strCategory} • ${meal.strArea}"
        binding.tvInstructions.text = meal.strInstructions ?: "No disponible"

        // Cargar imagen
        Glide.with(this)
            .load(meal.strMealThumb)
            .placeholder(android.R.color.darker_gray)
            .into(binding.ivDetailImage)

        // Construir lista de ingredientes
        val ingredients = buildIngredientsList(meal)
        binding.tvIngredients.text = ingredients.ifEmpty { "No disponible" }
    }

    private fun buildIngredientsList(meal: Meal): String {
        val ingredientsList = mutableListOf<String>()

        // Procesar ingredientes y medidas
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

    private fun showLoading(show: Boolean) {
        binding.progressBarDetail.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
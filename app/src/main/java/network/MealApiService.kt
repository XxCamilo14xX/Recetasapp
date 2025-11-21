package com.example.recetasapp.network

import com.example.recetasapp.data.MealResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MealApiService {

    @GET("random.php")
    suspend fun getRandomMeal(): Response<MealResponse>

    @GET("search.php")
    suspend fun searchMealByName(@Query("s") name: String): Response<MealResponse>

    @GET("lookup.php")
    suspend fun getMealById(@Query("i") id: String): Response<MealResponse>
}
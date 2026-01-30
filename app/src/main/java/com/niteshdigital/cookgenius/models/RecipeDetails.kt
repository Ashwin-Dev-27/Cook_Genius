package com.niteshdigital.cookgenius.models

import java.io.Serializable

data class RecipeDetails(
    val continent: String="",
    val equipment_used: List<String> = listOf(),
    val history: String="",
    val image_url: String="",
    val ingredients: List<IngredientX> = listOf(),
    val rating: Double=0.0,
    val recipe_name: String= "",
    val region: String="",
    val servings: Int=0,
    val short_brief: String="",
    val steps_required: List<String> = listOf(),
    val time_for_cooking: String="",
    val time_for_preparation: String=""
): Serializable
{
    constructor():this("", listOf(),"","", listOf(),0.0,
        "","",0,"", listOf(),"","")
}
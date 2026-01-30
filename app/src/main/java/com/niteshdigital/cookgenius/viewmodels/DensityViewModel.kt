package com.niteshdigital.cookgenius.viewmodels


import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.niteshdigital.cookgenius.models.IngredientWithDensity
import com.niteshdigital.cookgenius.models.Regions
import com.niteshdigital.cookgenius.repositorys.DensityRepository
import java.math.RoundingMode

class DensityViewModel(private val repository: DensityRepository) : ViewModel() {


    private val _ingredients = MutableLiveData<List<IngredientWithDensity>>()
    val ingredients: LiveData<List<IngredientWithDensity>> get() = _ingredients

    private val _regions = MutableLiveData<List<Regions>>()
    val regions: LiveData<List<Regions>> get() = _regions

    private val _regionsNameList = MutableLiveData<List<String>>()
    val regionsNameList: LiveData<List<String>> = _regionsNameList

    private val _ingredientsNameList = MutableLiveData<List<String>>()
    val ingredientsNameList: LiveData<List<String>> = _ingredientsNameList

    init {
        fetchData()
    }

    private fun fetchData() {
        repository.fetchIngredients{ ingredientList ->
            _ingredients.value = ingredientList
            _ingredientsNameList.value = ingredientList.map { it.name }
            Log.d("DensityViewModel", "Fetched Ingredients: $ingredientList")
        }
        repository.fetchRegions { regionList ->
            _regions.value = regionList
            _regionsNameList.value = regionList.map { it.region }
            Log.d("DensityViewModel", "Fetched Regions: $regionList")

        }
    }

    fun convertCupToGram(region:String, ingredientName: String, cupRequired :Double =0.0,
                         tablespoonRequired:Double=0.0, teaspoonRequired:Double=0.0): String {
        val regionsList = _regions.value ?: return "No regions available"
        val ingredientsList = _ingredients.value ?: return "No ingredients available"
        val regionListName = regionsList.map { it.region.lowercase() }

        if (region.lowercase() in regionListName ) {
            val volumeOfCup = regionsList.find { it.region == region }?.cup_volume_ml
            val densityOfIngredient = ingredientsList.find { it.name.lowercase() == ingredientName.lowercase() }?.density
            val extractedValue = densityOfIngredient?.filter { it.isDigit() || it == '.' }

            if (volumeOfCup != null && extractedValue != null) {
                val gramsCup = cupRequired * volumeOfCup * extractedValue.toFloat()
                val gramTeaSpoon=teaspoonRequired * 4.93 * extractedValue.toFloat()
                val gramTableSpoon=tablespoonRequired * 14.79 * extractedValue.toFloat()
                val totalGram=gramsCup+gramTeaSpoon+gramTableSpoon
                val roundedValue = totalGram.toBigDecimal().setScale(2, RoundingMode.HALF_UP).toDouble()
                return "You need $roundedValue grams of $ingredientName"
            }
        }
        return "Invalid region or ingredient"
    }
    fun convertGramToCupTablespoonTeaspoon(region: String, ingredientName: String, gramsRequired: String): String {
        val regionsList = _regions.value ?: return "No regions available"
        val ingredientsList = _ingredients.value ?: return "No ingredients available"
        val regionListName = regionsList.map { it.region.lowercase() }

        if (region.lowercase() in regionListName) {
            val volumeOfCup = regionsList.find { it.region == region }?.cup_volume_ml
            val densityOfIngredient = ingredientsList.find { it.name.lowercase() == ingredientName.lowercase() }?.density
            val extractedValue = densityOfIngredient?.filter { it.isDigit() || it == '.' }

            if (volumeOfCup != null && extractedValue != null) {
                val mlRequired = gramsRequired.toDouble() / extractedValue.toDouble() // Convert grams to milliliters

                // Convert to Cups, Tablespoons, and Teaspoons
                val cups = (mlRequired / volumeOfCup).toInt()
                val remainingMlAfterCups = mlRequired % volumeOfCup
                val tablespoons = (remainingMlAfterCups / 15).toInt()
                val remainingMlAfterTablespoons = remainingMlAfterCups % 15
                val teaspoons = (remainingMlAfterTablespoons / 5).toInt()

                return "You need $cups cups, $tablespoons tablespoons, and $teaspoons teaspoons of $ingredientName."
            }
        }
        return "Invalid region or ingredient"
    }

}

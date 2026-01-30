package com.niteshdigital.cookgenius.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.repositorys.RecipeOperationsRepository

class RecipeDetailsViewModel:ViewModel() {

    private val recipeDetailsRepository = RecipeOperationsRepository()

    private val _recipeDetails = MutableLiveData<List<RecipeDetails>?>()
    val recipeDetails: LiveData<List<RecipeDetails>?> get() = _recipeDetails

    fun featchData(){
        recipeDetailsRepository.fetchRecipes{ recipeList ->
            if (recipeList != null) {
                if (recipeList.isNotEmpty()) {
                    _recipeDetails.value = recipeList
                }
            }
        }
    }

    private val _position =MutableLiveData<Int>()
    val positionCurrent: LiveData<Int> get() = _position
    fun setPosition(position: Int){
        _position.postValue(position)
        Log.d("ViewModel","Position Updated: $position")
    }




}
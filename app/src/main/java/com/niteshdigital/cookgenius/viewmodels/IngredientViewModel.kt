package com.niteshdigital.cookgenius.viewmodels

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.niteshdigital.cookgenius.repositorys.IngredientRepository
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class IngredientViewModel : ViewModel() {
    companion object{
        private const val API_GEMINI_KEY ="AIzaSyDSMlYOjr0WgzkCM24ncK-M3VHIvaYQs3c"
    }

    private val _ingredient = MutableLiveData<String>()
    val ingredient: LiveData<String> get() = _ingredient

    private val _imageIngredient = MutableLiveData<String>()
    val imageIngredient: LiveData<String> get() = _imageIngredient

    private val _recipeBrief = MutableLiveData<String>()
    val recipeBrief: LiveData<String> get() = _recipeBrief




    private val generativeModel = GenerativeModel(modelName = "gemini-1.5-pro", apiKey = API_GEMINI_KEY)

    private val repository = IngredientRepository(generativeModel) // Use repository

    fun getIngredients(prompt: String) {
        viewModelScope.launch(Dispatchers.IO) { // Run API call in background
            val response = repository.getResponseFromAI(prompt)
            _ingredient.postValue(response) // Use postValue() for background thread
        }
    }

    fun classifyImage(bitmap: Bitmap){
        viewModelScope.launch(Dispatchers.IO){
           val response = repository.classifyImage(bitmap)
            _imageIngredient.postValue(response)
        }
    }
    fun classifyRecipeBrief(recipeName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = repository.classifyRecipeBrief(recipeName)
            Log.d("RecipeBrief", "Response: $response")
            _recipeBrief.postValue(response)
        }
    }
    private val _newIngredient = MutableLiveData<String>()
    val newIngredient: LiveData<String> get() = _newIngredient

    fun findIngredients(prompt: String,noOfServing:String,howMany :String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.findIngredientsServing(prompt,noOfServing,howMany) { response ->
                _newIngredient.postValue(response)
            }
        }
    }


    private val _newTimeForPreparation = MutableLiveData<String>()
    val newTimeForPreparation: LiveData<String> get() = _newTimeForPreparation
    fun findTimeForPreparation(recipeName:String,previousTime:String,previousPeople:String,newPeople:String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.newTimeForPreparation(recipeName,previousTime,previousPeople,newPeople) { response ->
                _newTimeForPreparation.postValue(response)
            }
        }
    }

    private val _newTimeForCooking = MutableLiveData<String>()
    val newTimeForCooking: LiveData<String> get() = _newTimeForCooking
    fun findTimeForCooking(recipeName:String,previousTime:String,previousPeople:String,newPeople:String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.newTimeForPreparation(recipeName,previousTime,previousPeople,newPeople) { response ->
                _newTimeForCooking.postValue(response)
            }
        }
    }

    private val _noOfServing = MutableLiveData<String>()
    val noOfServing: LiveData<String> get() = _noOfServing

    fun noOfServing(prompt: String) {
        _noOfServing.postValue(prompt)

    }

    fun newTimeForCooking(time: String) {
        _newTimeForCooking.value = time
    }

    fun newTimeForPreparation(time: String) {
        _newTimeForPreparation.value = time
    }
}

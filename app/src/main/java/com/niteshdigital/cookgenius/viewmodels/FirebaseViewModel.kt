package com.niteshdigital.cookgenius.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshdigital.cookgenius.models.ImageData
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.models.UserDetails
import com.niteshdigital.cookgenius.repositorys.FirebaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FirebaseViewModel():ViewModel() {

    private val repository = FirebaseRepository()

    private val _isDataUploaded = MutableLiveData<Boolean>()
    val isDataUploaded: LiveData<Boolean> get() =  _isDataUploaded

    fun isDataUploaded(user: UserDetails) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.uploadData(user) { success ->
                _isDataUploaded.value = success
            }
        }
    }

    private val _userData = MutableLiveData<UserDetails?>()
    val userData: LiveData<UserDetails?> get() = _userData
    fun fetchUserData(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.fetchUserData(name) { user ->
                _userData.value = user
            }
        }
    }

    private val _userList = MutableLiveData<List<UserDetails>>()
    val userList: LiveData<List<UserDetails>> get() = _userList
    fun fetchAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.fetchAllData { userList ->
                _userList.value = userList
            }
        }
    }

    private val _isRecipeAdded = MutableLiveData<Boolean>()
    val isRecipeAdded: LiveData<Boolean> get() = _isRecipeAdded
    fun addFavouriteRecipe(recipeDetails: RecipeDetails, userName:String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addFavouriteRecipe(recipeDetails, userName) { success ->
                _isRecipeAdded.value = success
            }
        }
    }

    private val _favouriteRecipes = MutableLiveData<List<RecipeDetails>?>()
    val favouriteRecipes: LiveData<List<RecipeDetails>?> get() = _favouriteRecipes
    fun fetchFavouriteRecipes(userName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.fetchFavouriteRecipes(userName) { recipes ->
                _favouriteRecipes.value = recipes
            }
        }
    }

    private val _isImageUploaded = MutableLiveData<Boolean>()
    val isImageUploaded: LiveData<Boolean> get() = _isImageUploaded
    fun uploadImageToFirebase(imageUri: Uri, name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.uploadImageToFirebase(imageUri,name) { success ->
                _isImageUploaded.value = success
            }
        }
    }

    private val _imageData = MutableLiveData<ImageData?>()
    val imageData: LiveData<ImageData?> get() = _imageData
    fun fetchImageToFirebase(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.fetchImageToFirebase(name) { data ->
                _imageData.value = data
            }
        }
    }

    private val _isDateUploaded = MutableLiveData<Boolean>()
    val isDateUploaded: LiveData<Boolean> get() = _isDateUploaded
    fun dateUserData(user: UserDetails,previousName : String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.dateUserData(user,previousName) { success ->
                _isDateUploaded.value = success
            }
        }
    }

}
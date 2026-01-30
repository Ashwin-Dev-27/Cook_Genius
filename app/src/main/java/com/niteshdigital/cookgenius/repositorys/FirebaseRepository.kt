package com.niteshdigital.cookgenius.repositorys

import android.net.Uri
import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.niteshdigital.cookgenius.models.ImageData
import com.niteshdigital.cookgenius.models.IngredientWithDensity
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.models.UserDetails

class FirebaseRepository {
    private  val firebaseDatabase =FirebaseDatabase.getInstance().reference


     fun uploadData(user: UserDetails,callback: (Boolean) -> Unit) {
        try {
            firebaseDatabase.child("users").child(user.name).setValue(user).addOnSuccessListener {
                callback(true)
            }.addOnFailureListener {
                callback(false)
            }

        } catch (e: Exception) {
            callback(false)
        }
    }
    fun dateUserData(user: UserDetails,previousName : String,callback: (Boolean) -> Unit) {
        try {
            firebaseDatabase.child("users").child(previousName).setValue(user).addOnSuccessListener {
                callback(true)
            }.addOnFailureListener {
                callback(false)
            }

        } catch (e: Exception) {
            callback(false)
        }
    }

     fun fetchUserData(name: String, callback: (UserDetails?) -> Unit) {
        try {
            firebaseDatabase.child("users").child(name).get().addOnSuccessListener {
                val user = it.getValue(UserDetails::class.java)
                callback(user)
            }.addOnFailureListener {
                callback(null)
            }
        } catch (e: Exception) {
            callback(null)
            }

    }

     fun fetchAllData(callback: (List<UserDetails>) -> Unit) {
        try {
            firebaseDatabase.child("users").get().addOnSuccessListener{ snapshot ->
                val userList = mutableListOf<UserDetails>()
                for (userSnapshot in snapshot.children) {
                    val user = userSnapshot.getValue(UserDetails::class.java)
                    user?.let { userList.add(it) }
                }
                callback(userList)
            }.addOnFailureListener {
                callback(emptyList())
                Log.e("FirebaseRepository", "Error fetching data: ${it.message}")
            }
        }
        catch (e: Exception) {
            callback(emptyList())
        }

    }

    fun addFavouriteRecipe(recipeDetails: RecipeDetails, userName: String, callback: (Boolean) -> Unit) {
        try {
            val recipeRef = firebaseDatabase.child("favouriteRecipes").child(userName) // Reference to user’s favorites
            recipeRef.orderByChild("recipe_name").equalTo(recipeDetails.recipe_name)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (!snapshot.exists()) { // Only add if recipe is not already in favorites
                            val newRecipeRef = recipeRef.push() // Generate unique ID
                            newRecipeRef.setValue(recipeDetails)
                                .addOnSuccessListener { callback(true) }
                                .addOnFailureListener { callback(false) }
                        } else {
                            callback(false) // Recipe is already in favorites
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        callback(false)
                    }
                })
        } catch (e: Exception) {
            callback(false)
        }
    }



    fun fetchFavouriteRecipes(userName: String, callback: (List<RecipeDetails>?) -> Unit) {
        firebaseDatabase.child("favouriteRecipes").child(userName)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val recipeList = mutableListOf<RecipeDetails>()
                    for (data in snapshot.children) { // Each child is a unique recipe entry
                        val recipe = data.getValue(RecipeDetails::class.java)
                        recipe?.let {
                            recipeList.add(it)
                        }
                    }
                    callback(recipeList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseRepo", "Error fetching recipes: ${error.message}")
                    callback(null)
                }
            })
    }

    suspend fun uploadImageToFirebase(imageUri: Uri,name: String,callback: (Boolean) -> Unit) {
        val data = ImageData(name,imageUri.toString())
        firebaseDatabase.child("UserProfileImage").child(name).setValue(data).addOnSuccessListener {
            callback(true)
        }.addOnFailureListener {
            callback(false)

        }

    }

    suspend fun fetchImageToFirebase(name: String,callback: (ImageData?) -> Unit) {

        firebaseDatabase.child("UserProfileImage").child(name).get().addOnSuccessListener {
            val data = it.getValue(ImageData::class.java)
            callback(data)
        }.addOnFailureListener {
            callback(null)

        }

    }









}
package com.niteshdigital.cookgenius.repositorys

import androidx.appcompat.view.ActionMode.Callback
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.niteshdigital.cookgenius.models.RecipeDetails

class RecipeOperationsRepository {

    private val dataBaseReference =FirebaseDatabase.getInstance().reference.child("recipes")

    fun fetchRecipes(callback: (List<RecipeDetails>?) -> Unit) {
        dataBaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
               if (snapshot.exists()){
                   val recipeList = mutableListOf<RecipeDetails>()
                   for (recipeSnapshot in snapshot.children){
                       val recipe = recipeSnapshot.getValue(RecipeDetails::class.java)
                       recipe?.let {
                           recipeList.add(it)
                       }
                   }
                   callback(recipeList)
               }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null)
            }

        })

    }




}
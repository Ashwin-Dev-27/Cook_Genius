package com.niteshdigital.cookgenius.repositorys

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.niteshdigital.cookgenius.models.IngredientWithDensity
import com.niteshdigital.cookgenius.models.Regions


class DensityRepository (private val dataBaseReference: DatabaseReference){

    fun fetchIngredients(callback: (List<IngredientWithDensity>) -> Unit) {
        dataBaseReference.child("ingredient_density").addListenerForSingleValueEvent(object :
                ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val ingredientsList = mutableListOf<IngredientWithDensity>()
                    for (data in snapshot.children) {
                        val ingredient = data.getValue(IngredientWithDensity::class.java)
                        ingredient?.let { ingredientsList.add(it) }
                    }
                    callback(ingredientsList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DensityRepository", "Error fetching ingredients: ${error.message}")
                }
            })
        }

        fun fetchRegions(callback: (List<Regions>) -> Unit) {
            dataBaseReference.child("regions").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val regionsList = mutableListOf<Regions>()
                    for (data in snapshot.children) {
                        val region = data.getValue(Regions::class.java)
                        region?.let { regionsList.add(it) }
                    }
                    callback(regionsList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DensityRepository", "Error fetching regions: ${error.message}")
                }
            })
        }
}


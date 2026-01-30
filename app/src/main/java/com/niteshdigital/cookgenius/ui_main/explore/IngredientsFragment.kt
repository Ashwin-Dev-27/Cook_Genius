package com.niteshdigital.cookgenius.ui_main.explore

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.niteshdigital.cookgenius.R
import androidx.navigation.fragment.findNavController
import com.niteshdigital.cookgenius.databinding.FragmentIngredientsBinding
import com.niteshdigital.cookgenius.models.IngredientX
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.viewmodels.IngredientViewModel
import com.niteshdigital.cookgenius.viewmodels.RecipeDetailsViewModel
import kotlin.properties.Delegates

class IngredientsFragment : Fragment() {

    private lateinit var binding: FragmentIngredientsBinding
    private val viewModel2: RecipeDetailsViewModel by activityViewModels()
    private var currentPosition :Int? =null
    private val ingredientViewModel: IngredientViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentIngredientsBinding.inflate(inflater, container, false)

        // Fetch data from ViewModel
        viewModel2.featchData()



        // Observe Position (ensure it updates before using it)
        Log.d(TAG,"Position Observation start")
        viewModel2.positionCurrent.observe(viewLifecycleOwner) { position ->
            Log.d(TAG, "Position Updated: $position")
            if (position != null) {
                currentPosition = position
                Log.d(TAG, "Current Position: $position")
            } else {
                Log.e(TAG, "Position is null")
            }
        }

        // Observe Recipe List
        viewModel2.recipeDetails.observe(viewLifecycleOwner) { recipeList ->
            if (!recipeList.isNullOrEmpty()) {
                if (currentPosition != null) {
                    val recipeDetails = recipeList[currentPosition!!]
                    updateUI(recipeDetails)
                }
                else{
                    Log.e(TAG, "Current Position is null")
                }

            } else {
                Log.e(TAG, "Recipe list is empty or null")
            }
        }



        return binding.root
    }

    private fun updateUI(recipeDetails: RecipeDetails) {
        binding.recipeName.text = recipeDetails.recipe_name
        binding.rating.text = "Rating: ${recipeDetails.rating}"

        val statements =recipeDetails.ingredients
        Log.d(TAG, "Ingredients: $statements")
        val formattedString = formatIngredients(statements)

        binding.steps.text =formattedString




        ingredientViewModel.noOfServing("Serving: ${recipeDetails.servings}")
        ingredientViewModel.newTimeForCooking(recipeDetails.time_for_cooking)
        ingredientViewModel.newTimeForPreparation(recipeDetails.time_for_preparation)


        ingredientViewModel.noOfServing.observe(viewLifecycleOwner){
            if (it != null) {
                binding.servingNumber.setText(it)

            }
        }

        ingredientViewModel.newTimeForCooking.observe(viewLifecycleOwner) { time ->
            binding.cookingTime.text = time
        }
        ingredientViewModel.newTimeForPreparation.observe(viewLifecycleOwner) { time ->
            binding.preparationTime.text = time
        }
        binding.reload.setOnClickListener {

            ingredientViewModel.noOfServing(" ${binding.servingNumber.text.toString()}")

            ingredientViewModel.findIngredients(formattedString,
                recipeDetails.servings.toString(), binding.servingNumber.text.toString()
            )

            ingredientViewModel.newIngredient.observe(viewLifecycleOwner) { ingredients ->
                binding.steps.text = ingredients
            }

            ingredientViewModel.findTimeForPreparation(recipeDetails.recipe_name,
                recipeDetails.time_for_preparation,
                recipeDetails.servings.toString(),binding.servingNumber.text.toString())

            ingredientViewModel.newTimeForPreparation.observe(viewLifecycleOwner) { time ->
                binding.preparationTime.text = time
            }

            ingredientViewModel.findTimeForCooking(recipeDetails.recipe_name,
                recipeDetails.time_for_cooking,
                recipeDetails.servings.toString(),binding.servingNumber.text.toString())

            ingredientViewModel.newTimeForCooking.observe(viewLifecycleOwner) { time ->
                binding.cookingTime.text = time
            }




        }
    }

    companion object {
        private const val TAG = "IngredientsFragment"
    }
    private fun formatIngredients(ingredients: List<IngredientX>): String {
        return ingredients.joinToString("\n") { "* ${it.name} - ${it.measurement}" }
    }
}

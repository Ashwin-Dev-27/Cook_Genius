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
import com.niteshdigital.cookgenius.databinding.FragmentEquipmentsBinding
import com.niteshdigital.cookgenius.models.IngredientX
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.ui_main.explore.IngredientsFragment.Companion
import com.niteshdigital.cookgenius.viewmodels.IngredientViewModel
import com.niteshdigital.cookgenius.viewmodels.RecipeDetailsViewModel


class EquipmentsFragment : Fragment() {

    private lateinit var binding: FragmentEquipmentsBinding
    private val viewModel2: RecipeDetailsViewModel by activityViewModels()
    private var currentPosition :Int? =null
    private val ingredientViewModel: IngredientViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding =FragmentEquipmentsBinding.inflate(inflater,container,false)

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

    companion object {
       private const val TAG="EquipmentsFragment"
    }
  /*  private fun formatIngredients(ingredients: List<String>): String {
        return ingredients.joinToString("\n") { "* ${it.name} - ${it.measurement}" }
    }

   */
    private fun updateUI(recipeDetails: RecipeDetails) {
        binding.recipeName.text = recipeDetails.recipe_name
        binding.rating.text = "Rating: ${recipeDetails.rating}"

        val statements =recipeDetails.equipment_used
        Log.d(TAG, "Ingredients: $statements")
      //  val formattedString = formatIngredients(statements)
      val formattedText = statements.joinToString("\n") { "* $it" }

        binding.steps.text = formattedText





      ingredientViewModel.noOfServing.observe(viewLifecycleOwner){
          if (it != null) {
              binding.servingNumber.text =it
          }
      }
      ingredientViewModel.newTimeForCooking.observe(viewLifecycleOwner) { time ->
          binding.cookingTime.text = time
      }
      ingredientViewModel.newTimeForPreparation.observe(viewLifecycleOwner) { time ->
          binding.preparationTime.text = time
      }

    }
}
package com.niteshdigital.cookgenius.ui_main.explore

import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.google.android.material.tabs.TabLayoutMediator
import com.niteshdigital.cookgenius.R

import com.niteshdigital.cookgenius.adapters.RecipePagerAdapter
import com.niteshdigital.cookgenius.databinding.FragmentRecipeDetailsBinding
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel
import com.niteshdigital.cookgenius.viewmodels.RecipeDetailsViewModel
import com.squareup.picasso.Picasso


class RecipeDetailsFragment : Fragment() {

    private var _binding: FragmentRecipeDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel2: RecipeDetailsViewModel by viewModels()
    private val firebaseViewModel: FirebaseViewModel by viewModels()
    private var recipeDetails: RecipeDetails? = null
    private var userName: String = ""
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailsBinding.inflate(inflater, container, false)

        // Fetch username immediately when fragment is created

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val positionCurrent = arguments?.getInt("position")
        Log.d(TAG, "Recipe Details Position: $positionCurrent")

        sharedPreferences = requireActivity().getSharedPreferences("UserData", android.content.Context.MODE_PRIVATE)
        userName = sharedPreferences.getString("name", "") ?: ""

        Log.d(TAG, "User Name $userName")

        viewModel2.featchData()

        viewModel2.recipeDetails.observe(viewLifecycleOwner) { recipes ->
            if (!recipes.isNullOrEmpty() && positionCurrent != null) {
                recipeDetails = recipes[positionCurrent]
                val imageUrl = recipeDetails?.image_url

                imageUrl?.let {
                    Picasso.get()
                        .load(it)
                        .into(binding.recipeImage)
                }
            }
        }

        binding.addToFavourite.setOnClickListener {
            recipeDetails?.let { recipe ->
                binding.addToFavourite.setImageResource(R.drawable.favourite)
                if (userName.isNotEmpty()) {
                    firebaseViewModel.addFavouriteRecipe(recipe, userName)
                    Log.d(TAG, "Username: $userName")
                    Log.d(TAG, "Recipe Added: $recipe")
                }
            }
        }

        firebaseViewModel.favouriteRecipes.observe(viewLifecycleOwner) { favoriteRecipes ->
            favoriteRecipes?.let {
                val recipeNames = it.map { recipe -> recipe.recipe_name }
                if (recipeDetails?.recipe_name in recipeNames) {
                    binding.addToFavourite.setImageResource(R.drawable.favourite)
                }
            }
        }

        val adapter = RecipePagerAdapter(requireActivity())
        binding.viewPager.adapter = adapter

        // Attach TabLayout with ViewPager
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Ingredients"
                1 -> "Directions"
                2 -> "Equipment"
                else -> ""
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Avoid memory leaks
    }

    companion object {
        private const val TAG = "RecipeDetailsFragment"
    }
}


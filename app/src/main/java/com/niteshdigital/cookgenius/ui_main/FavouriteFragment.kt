package com.niteshdigital.cookgenius.ui_main

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.adapters.ExploreAdapter
import com.niteshdigital.cookgenius.adapters.ExploreAdapterHorizontal
import com.niteshdigital.cookgenius.databinding.FragmentFavouriteBinding
import com.niteshdigital.cookgenius.interface_classess.OnRecipeClickListener
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel
import com.niteshdigital.cookgenius.viewmodels.RecipeDetailsViewModel


class FavouriteFragment : Fragment(), OnRecipeClickListener {

    private lateinit var binding : FragmentFavouriteBinding
    private val firebaseViewModel : FirebaseViewModel by viewModels()
    private val recipeDetailsArray :MutableList<RecipeDetails> = mutableListOf()
    private lateinit var sharedPreferences: SharedPreferences
    private var recipeList: MutableList<RecipeDetails> = mutableListOf()
    private  val recipeDetailsViewModel: RecipeDetailsViewModel by activityViewModels()

    @SuppressLint("NotifyDataSetChanged")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentFavouriteBinding.inflate(inflater, container, false)
        sharedPreferences = requireActivity().getSharedPreferences("UserData", android.content.Context.MODE_PRIVATE)
        val name = sharedPreferences.getString("name", "")

        if(name != null){
            firebaseViewModel.fetchFavouriteRecipes(name)
        }


        binding.recyclerViewVertical.layoutManager = LinearLayoutManager(requireContext())
        firebaseViewModel.favouriteRecipes.observe(viewLifecycleOwner){
            if (it != null){
                recipeDetailsArray.clear()
                binding.progressBar.visibility = View.GONE
                recipeDetailsArray.addAll(it)
                val adapter = ExploreAdapter(recipeDetailsArray,requireContext(),this)
                binding.recyclerViewVertical.adapter=adapter
                adapter.notifyDataSetChanged()
            }
        }

        firebaseViewModel.imageData.observe(viewLifecycleOwner){
            if (it !=null){
               // binding.profileImage.setImageURI(it.imageUri.toUri())

            }
        }

        return binding.root
    }

    companion object {
        private const val TAG="FavouriteFragment"
    }

    override fun onRecipeClick(recipe: Int) {
        val bundle = Bundle()
        bundle.putInt("position",recipe)
        findNavController().navigate(R.id.action_favouriteFragment_to_recipeDetailsFragment,bundle)

    }
}
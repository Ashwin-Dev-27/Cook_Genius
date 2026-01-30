package com.niteshdigital.cookgenius.ui_main

import android.annotation.SuppressLint
import android.os.Bundle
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
import com.niteshdigital.cookgenius.databinding.FragmentExploreBinding
import com.niteshdigital.cookgenius.interface_classess.OnRecipeClickListener
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.ui_main.explore.DirectionsFragment
import com.niteshdigital.cookgenius.ui_main.explore.EquipmentsFragment
import com.niteshdigital.cookgenius.ui_main.explore.IngredientsFragment
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel
import com.niteshdigital.cookgenius.viewmodels.RecipeDetailsViewModel


class ExploreFragment : Fragment(),OnRecipeClickListener {

    private lateinit var binding: FragmentExploreBinding
    private var recipeList: MutableList<RecipeDetails> = mutableListOf()
    private  val recipeDetailsViewModel: RecipeDetailsViewModel by activityViewModels()
    private val firebaseViewModel : FirebaseViewModel by viewModels()

    @SuppressLint("NotifyDataSetChanged")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        // Inflate the layout for this fragment
        binding = FragmentExploreBinding.inflate(inflater, container, false)
        binding.progressBar.visibility = View.VISIBLE

        recipeDetailsViewModel.featchData()

        binding.recyclerViewVertical.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewHorizontal1.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerViewHorizontal2.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recipeDetailsViewModel.recipeDetails.observe(viewLifecycleOwner){
            if (it != null){
                recipeList.clear()
                binding.progressBar.visibility = View.GONE
                recipeList.addAll(it)
                val adapter = ExploreAdapter(recipeList,requireContext(),this)
                val horizontalAdapter = ExploreAdapterHorizontal(recipeList,requireContext(),this)
                binding.recyclerViewVertical.adapter=adapter
                binding.recyclerViewHorizontal1.adapter=horizontalAdapter
                binding.recyclerViewHorizontal2.adapter=horizontalAdapter
                adapter.notifyDataSetChanged()
            }
        }

        firebaseViewModel.imageData.observe(viewLifecycleOwner){
            if (it !=null){
          //      binding.profileImage.setImageURI(it.imageUri.toUri())

            }
        }


        return binding.root
    }

    override fun onRecipeClick(recipe: Int) {

        val bundle = Bundle()
        bundle.putInt("position",recipe)
        recipeDetailsViewModel.setPosition(recipe)
        findNavController().navigate(R.id.action_exploreFragment_to_recipeDetailsFragment,bundle)


    }




}
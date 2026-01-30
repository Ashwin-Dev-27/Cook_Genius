package com.niteshdigital.cookgenius.ui_main.home_fragment


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.viewModels
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.viewmodels.IngredientViewModel



class Recipe2IngredientFragment : Fragment() {
    private lateinit var detectRecipeBrief: Button
    private lateinit var recipeBrief: TextView
    private lateinit var inputText:AutoCompleteTextView
    private lateinit var tagLine: TextView
    private lateinit var progressbar: ProgressBar
    private val ingredientViewModel: IngredientViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

         val view = inflater.inflate(R.layout.fragment_recipe2_ingredient, container, false)


        detectRecipeBrief = view.findViewById(R.id.detect_image)
        recipeBrief= view.findViewById(R.id.ingredient_name)
        tagLine = view.findViewById(R.id.tag_line_recipe_gen)
        inputText = view.findViewById(R.id.recipe_name)
        progressbar = view.findViewById(R.id.progress_bar)




        val recipes = listOf("Butter Chicken", "Chicken Biryani", "Paneer Tikka", "Palak Paneer", "Dal Makhani", "Aloo Paratha", "Chole Bhature", "Masala Dosa", "Vada Pav", "Pani Puri",
            "Rajma Chawal", "Samosa", "Hyderabadi Biryani", "Mutton Rogan Josh", "Baingan Bharta", "Kadhi Pakora",
            "Dhokla", "Malai Kofta", "Pav Bhaji", "Gulab Jamun", "Rasgulla", "Jalebi"
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, recipes)
        inputText.setAdapter(adapter)





        detectRecipeBrief.setOnClickListener {
            progressbar.visibility = View.VISIBLE

            val text =inputText.text.toString()
            if (text.isNotEmpty()){
                ingredientViewModel.classifyRecipeBrief(text)
            }
        }


        ingredientViewModel.recipeBrief.observe(viewLifecycleOwner) { response ->
            recipeBrief.text = response
            progressbar.visibility = View.GONE



        }

        return view
    }





}
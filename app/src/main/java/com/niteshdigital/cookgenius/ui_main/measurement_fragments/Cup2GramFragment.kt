package com.niteshdigital.cookgenius.ui_main.measurement_fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.viewModels
import com.google.firebase.database.FirebaseDatabase
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.repositorys.DensityRepository
import com.niteshdigital.cookgenius.viewmodels.DensityViewModel
import com.niteshdigital.cookgenius.viewmodels.DensityViewModelFactory


class Cup2GramFragment : Fragment() {

    companion object{
        private const val TAG ="CUP 2 GRAM FRAGMENT"
    }
    private lateinit var btnConvert:Button
    private lateinit var tvResult:TextView
    private lateinit var etRegion:AutoCompleteTextView
    private lateinit var etIngredientName:AutoCompleteTextView
    private lateinit var etCupRequired:EditText
    private lateinit var etTablespoonRequired:EditText
    private lateinit var etTeaspoonRequired:EditText
    private lateinit var tagLine:TextView
    private lateinit var repository: DensityRepository

    private val viewModel: DensityViewModel by viewModels {
        DensityViewModelFactory(repository)
    }




    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_cup2_gram, container, false)

        // Initialize UI Elements
        btnConvert = view.findViewById(R.id.btn_convert)
        tvResult = view.findViewById(R.id.tv_result)
        etRegion = view.findViewById(R.id.et_region)
        etIngredientName = view.findViewById(R.id.et_ingredient)
        etCupRequired = view.findViewById(R.id.et_cups)
        etTablespoonRequired = view.findViewById(R.id.et_Tablespoon)
        etTeaspoonRequired = view.findViewById(R.id.et_Teaspoon)
        tagLine = view.findViewById(R.id.tag_line_ing_converter)

        // Initialize Firebase Reference and Repository
        val databaseReference = FirebaseDatabase.getInstance().reference
        repository = DensityRepository(databaseReference)

         observeLiveData()
        viewModel.regionsNameList.observe(viewLifecycleOwner){ regionList ->
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, regionList)
            etRegion.setAdapter(adapter)
        }
        viewModel.ingredientsNameList.observe(viewLifecycleOwner){ ingredientList ->
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, ingredientList)
            etIngredientName.setAdapter(adapter)
        }

        btnConvert.setOnClickListener {
            Log.d(TAG, "Button clicked")
            handleConversion()
        }

        return view
    }

    private fun observeLiveData() {

        viewModel.ingredients.observe(viewLifecycleOwner) { ingredientList ->
            Log.d(TAG, "Ingredients List Updated: $ingredientList")
        }

        viewModel.regions.observe(viewLifecycleOwner) { regionList ->
            Log.d(TAG, "Regions List Updated: $regionList")
        }

       return
    }

    private fun handleConversion() {
        val region = etRegion.text.toString().trim()
        val ingredientName = etIngredientName.text.toString().trim()
        var cupRequired = etCupRequired.text.toString().trim()
        var tablespoonRequired = etTablespoonRequired.text.toString().trim()
        var teaspoonRequired = etTeaspoonRequired.text.toString().trim()

        Log.d(TAG, "Inputs: Region=$region, Ingredient=$ingredientName, Cups=$cupRequired ")

        if (region.isEmpty()) {
            etRegion.error = "Region is required"
            return
        }
        if (ingredientName.isEmpty()) {
            etIngredientName.error = "Ingredient name is required"
            return
        }
        if(cupRequired.isEmpty()){
            cupRequired ="0.0"
            }

        if (teaspoonRequired.isEmpty()) {
            teaspoonRequired = "0.0"

        }
        if (tablespoonRequired.isEmpty()) {
            tablespoonRequired= "0.0"
        }
        val result = viewModel.convertCupToGram(region, ingredientName, cupRequired.toDouble(), tablespoonRequired.toDouble(), teaspoonRequired.toDouble())
        tvResult.text = result
    }






}
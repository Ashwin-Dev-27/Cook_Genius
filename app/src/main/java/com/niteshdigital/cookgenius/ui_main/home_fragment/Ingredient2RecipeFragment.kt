package com.niteshdigital.cookgenius.ui_main.home_fragment

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.viewModels
import com.google.android.material.textfield.TextInputLayout
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.viewmodels.IngredientViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class Ingredient2RecipeFragment : Fragment() {
    private lateinit var tvResponse: TextView
    private lateinit var btnGenerate: Button
    private lateinit var etPrompt: EditText
    private lateinit var progressbar: ProgressBar
    private lateinit var tagLine: TextView
    private val ingredientViewModel: IngredientViewModel by viewModels()
    private val handler = Handler(Looper.getMainLooper())

    private val messages = listOf(
        "Got ingredients? We've got a recipe! 🍽️ Let AI cook up something unique! 🤖✨",
        "Turn your leftovers into a masterpiece 🎨—just enter ingredients and let AI do the magic! ✨🍳",
        "Type in what you have ✍️, and let AI whip up a one-of-a-kind recipe just for you! 🧑‍🍳🍲",
        "No recipe? No problem! ❌📖 Enter ingredients and watch AI create a delicious surprise! 🎉🍛",
        "Your ingredients, our AI’s creativity 🤖🎨—let’s cook up something new! 🔥🍜",
        "Magic in the making! ✨ Enter ingredients and get a unique AI-crafted recipe. 🍽️🔮",
        "Don’t know what to cook? 🤔 Just enter your ingredients and let AI invent a dish! 🍕🍝",
        "Your pantry 🏡 + AI 🤖 = A brand-new, never-seen-before recipe! 🍽️🎉",
        "Surprise yourself! 🎁 Enter ingredients and let AI serve up a fresh idea! 🥗🍜",
        "Smart cooking starts here! 🚀 Just enter ingredients and get an exclusive AI recipe. 🍲🧠"
    )

    private var index = 0

    private val textRunnable: Runnable by lazy {
        Runnable {
            if (index >= messages.size) {
                index = 0 // Reset index to loop messages infinitely
            }

            val fadeOut: AlphaAnimation = AlphaAnimation(1f, 0f).apply {
                duration = 2000
                fillAfter = true
            }

            val fadeIn: AlphaAnimation = AlphaAnimation(0f, 1f).apply {
                duration = 2000
                fillAfter = true
            }

            tagLine.startAnimation(fadeOut)

            fadeOut.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {}

                override fun onAnimationEnd(animation: Animation?) {
                    tagLine.text = messages[index++]
                    tagLine.startAnimation(fadeIn)
                    handler.postDelayed(textRunnable, 2000) // Schedule the next text change
                }

                override fun onAnimationRepeat(animation: Animation?) {}
            })
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_ingredient2_recipe, container, false)
        btnGenerate = view.findViewById(R.id.generate_ouput)
        tvResponse = view.findViewById(R.id.output_prompt)
        etPrompt = view.findViewById(R.id.inputPropmt)
        progressbar = view.findViewById(R.id.progress_bar)
        tagLine = view.findViewById(R.id.tag_line_recipe_gen)


        handler.postDelayed(textRunnable, 2000) // Start animation loop

        btnGenerate.setOnClickListener {
            val userInput = etPrompt.text.toString()
            if (userInput.isNotEmpty()) {
                progressbar.visibility = View.VISIBLE
                identifyInputType(userInput)
            }
        }

        ingredientViewModel.ingredient.observe(viewLifecycleOwner) { response ->
            tvResponse.text = response
            progressbar.visibility = View.GONE
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(textRunnable) // Prevent memory leaks when fragment is destroyed
    }

    private fun identifyInputType(input: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val checkPrompt =
                    "Is the following text a list of ingredients? Answer only 'yes' or 'no': $input"
                val response = ingredientViewModel.getIngredients(checkPrompt)

                withContext(Dispatchers.Main) {
                    if (response.equals("yes")) {
                        getRecipeName(input)
                    } else {
                        extractIngredientsAndSuggestRecipe(input)
                    }
                }
            } catch (e: Exception) {
                Log.e("GeminiError", "Error: ${e.message}")
                withContext(Dispatchers.Main) {
                    tvResponse.text = "Error: ${e.message}"
                    progressbar.visibility = View.GONE
                }
            }
        }
    }

    private fun getRecipeName(ingredients: String) {

            ingredientViewModel.getIngredients("Suggest a recipe based on these ingredients: $ingredients")


    }

    private fun extractIngredientsAndSuggestRecipe(input: String) {
        ingredientViewModel.getIngredients("Extract the ingredients from this text: \"$input\" and suggest a recipe name.")
    }



}




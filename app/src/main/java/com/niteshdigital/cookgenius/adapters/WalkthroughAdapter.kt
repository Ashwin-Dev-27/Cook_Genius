package com.niteshdigital.cookgenius.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.ui_main.walk_through.WalkthroughFragment

class WalkthroughAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    private val pages = listOf(
        WalkthroughFragment.newInstance(R.drawable.accurate_mes, "Accurate Measurement Made Simple",
            "Enter your available ingredients, and discover new delicious meal ideas instantly."),
        WalkthroughFragment.newInstance(R.drawable.convert_cup_gram, "Convert Cups to Grams instantly",
            "Convert cups to grams effortlessly with accurate AI-powered measurements."),
        WalkthroughFragment.newInstance(R.drawable.ai_power_recipe, "AI-Generated Recipe Assistance",
            "Get smart, AI-generated recipes with precise ingredient measurements for better cooking."),
        WalkthroughFragment.newInstance(R.drawable.personal, "Personalized Ingredient Suggestions",
            "Enjoy tailored recipe suggestions that match your taste, diet, and preferences."),
        WalkthroughFragment.newInstance(R.drawable.gram_to_cup, "Measure Ingredients with Precision!",
            "Convert cups to grams effortlessly with accurate AI-powered measurements.")
    )

    override fun getItemCount(): Int = pages.size

    override fun createFragment(position: Int): Fragment = pages[position]
}

package com.niteshdigital.cookgenius.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.niteshdigital.cookgenius.ui_main.explore.DirectionsFragment
import com.niteshdigital.cookgenius.ui_main.explore.EquipmentsFragment
import com.niteshdigital.cookgenius.ui_main.explore.IngredientsFragment

class RecipePagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    private val fragments = listOf(
        IngredientsFragment(),
        DirectionsFragment(),
        EquipmentsFragment()
    )

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment = fragments[position]
}
package com.niteshdigital.cookgenius.ui_main.walk_through

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayoutMediator
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.adapters.WalkthroughAdapter
import com.niteshdigital.cookgenius.databinding.FragmentWalkthroughContainerBinding


class WalkthroughContainerFragment : Fragment() {


    private lateinit var binding: FragmentWalkthroughContainerBinding
    private lateinit var adapter: WalkthroughAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentWalkthroughContainerBinding.inflate(inflater, container, false)

        // Setup ViewPager2 Adapter
        adapter = WalkthroughAdapter(this)
        binding.viewPager.adapter = adapter

        // Connect TabLayout with ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        // Handle "Next" button
        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < adapter.itemCount - 1) {
                binding.viewPager.currentItem += 1
            } else {
               navigateToLogin()
            }
        }

        // Handle "Skip" button
        binding.btnSkip.setOnClickListener {
            navigateToLogin()
        }



        return binding.root
    }

    private fun navigateToLogin() {
        findNavController().navigate(R.id.action_walkthroughContainerFragment_to_signInFragment)
    }


}
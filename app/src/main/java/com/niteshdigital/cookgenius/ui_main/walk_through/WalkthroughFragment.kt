package com.niteshdigital.cookgenius.ui_main.walk_through

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.niteshdigital.cookgenius.databinding.FragmentWalkthroughBinding

class WalkthroughFragment : Fragment() {

    companion object {
        private const val ARG_IMAGE = "image_res"
        private const val ARG_TEXT = "text"
        private const val ARG_DES ="description"

        fun newInstance(imageRes: Int, text: String,des:String) = WalkthroughFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_IMAGE, imageRes)
                putString(ARG_TEXT, text)
                putString(ARG_DES,des)
            }
        }
    }

    private lateinit var binding: FragmentWalkthroughBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentWalkthroughBinding.inflate(inflater, container, false)

        // Retrieve arguments and set UI
        arguments?.let {
            binding.imageView.setImageResource(it.getInt(ARG_IMAGE))
            binding.tvTagline.text = it.getString(ARG_TEXT)
            binding.tvBriefLine.text = it.getString(ARG_DES)
        }

        return binding.root
    }
}

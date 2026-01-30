package com.niteshdigital.cookgenius.ui_main

import android.Manifest
import android.app.AlertDialog
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.models.UserDetails
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel

class HomeFragment : Fragment() {

    private lateinit var item1: CardView
    private lateinit var item3: CardView
    private lateinit var item6: CardView
    private lateinit var item5: CardView
    private lateinit var itemMes1: CardView
    private lateinit var itemMes2: CardView
    private lateinit var userName: TextView
    private lateinit var louOut :ImageView
    //private lateinit var profileImageView: ImageView

    private val firebaseViewModel: FirebaseViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var userDetails: UserDetails

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        item1 = view.findViewById(R.id.item_card_1)
        item3 = view.findViewById(R.id.item_card_3)
        item6 = view.findViewById(R.id.item_card_6)
        item5 = view.findViewById(R.id.item_card_5)
        itemMes1 = view.findViewById(R.id.item_card_mesh_1)
        itemMes2 = view.findViewById(R.id.item_card_mes_2)
        userName = view.findViewById(R.id.userName)
        louOut =view.findViewById(R.id.logOut)
      //  profileImageView =view.findViewById(R.id.profileImage)

        checkAndRequestPermission()

        item1.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_ingredient2RecipeFragment)
        }
        item3.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_image2RecipeFragment)
        }
        item6.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_recipe2IngredientFragment)
        }
        item5.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_chatWithAIFragment)
        }
        itemMes1.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_cup2GramFragment)
        }
        itemMes2.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_gramToCupFragment)
        }

        louOut.setOnClickListener {
            showLogoutDialog()
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                requireActivity().finish() // Closes the app when pressing back at HomeFragment
            }
        })

        sharedPreferences = requireActivity().getSharedPreferences("UserData", android.content.Context.MODE_PRIVATE)
        val name = sharedPreferences.getString("name", "")
        firebaseViewModel.fetchUserData(name!!)

        firebaseViewModel.userData.observe(viewLifecycleOwner) {
            if (it != null) {
                userDetails = it
                userName.text = "Hi, ${userDetails.name}"
            }
        }

        firebaseViewModel.imageData.observe(viewLifecycleOwner){
            if(it != null){
             //   profileImageView.setImageURI(it.imageUri.toUri())

            }
        }

        //profileImageView.setOnClickListener {
        //    findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
      //  }



        return view
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(requireContext(), "Permission Granted!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Permission Denied!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkAndRequestPermission() {
        val permission = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> Manifest.permission.READ_MEDIA_IMAGES
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> Manifest.permission.READ_EXTERNAL_STORAGE
            else -> Manifest.permission.WRITE_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permission) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(permission)
        }
    }

    private fun showLogoutDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Logout")
        builder.setMessage("Are you sure you want to log out?")
        builder.setPositiveButton("Yes") { _, _ ->
            logoutUser()
        }
        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    private fun logoutUser() {
        // Clear SharedPreferences
       val editor = sharedPreferences.edit()
        editor.putBoolean("isLoggedIn", false)
        editor.apply()
        // Show Toast Message
        Toast.makeText(requireContext(), "Logged out successfully!", Toast.LENGTH_SHORT).show()
        // Navigate to LoginFragment
        findNavController().navigate(
            R.id.signInFragment,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.homeFragment, true) // Clears HomeFragment and previous fragments
                .setLaunchSingleTop(true) // Ensures only one instance of SignInFragment exists
                .build()
        )
    }
}

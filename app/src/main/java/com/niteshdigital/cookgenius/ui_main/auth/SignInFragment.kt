package com.niteshdigital.cookgenius.ui_main.auth

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.databinding.FragmentSignInBinding
import com.niteshdigital.cookgenius.models.UserDetails
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel


class SignInFragment : Fragment() {

    private lateinit var binding: FragmentSignInBinding
    private val firebaseViewModel: FirebaseViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences
    private var usersList: List<UserDetails> = emptyList()
    private lateinit var etPassword: EditText
    private var isPasswordVisible = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        binding = FragmentSignInBinding.inflate(inflater, container, false)
        sharedPreferences = requireActivity().getSharedPreferences("UserData", android.content.Context.MODE_PRIVATE)

        firebaseViewModel.fetchAllData()
        etPassword=binding.password
        firebaseViewModel.userList.observe(viewLifecycleOwner) { userList ->
            usersList = userList
        }

        binding.buttonSignIn.setOnClickListener {
            binding.progessBat.visibility=View.VISIBLE
            doAction()
        }

        binding.alreadyAccount.setOnClickListener {
            findNavController().navigate(R.id.action_signInFragment_to_signUpFragment)
        }

        etPassword.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawableEnd = etPassword.compoundDrawablesRelative[2] // Get right drawable
                if (drawableEnd != null) {
                    val drawableBounds = drawableEnd.bounds
                    val touchX = event.rawX
                    val editTextRight = etPassword.right

                    // Check if touch is inside the drawable bounds
                    if (touchX >= (editTextRight - drawableBounds.width() - etPassword.paddingEnd)) {
                        togglePasswordVisibility()
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }


        return binding.root
    }

    private fun doAction() {
        val email =binding.email.text.toString()
        val password =binding.password.text.toString()
        if (email.isEmpty()){
            binding.email.error="Empty field"
            binding.progessBat.visibility=View.GONE

        }
        else if (password.isEmpty()){
            binding.password.error="Empty field"
            binding.progessBat.visibility=View.GONE

        }
        else{
            val user  = usersList.find { it.email == email && it.password == password }
            if (user != null) {
                val editor = sharedPreferences.edit()
                editor.putString("name", user.name)
                editor.putBoolean("isLoggedIn", true)
                editor.apply()
                findNavController().navigate(R.id.action_signInFragment_to_homeFragment)
                binding.progessBat.visibility=View.GONE
            } else {
                binding.email.error = "Invalid email or password"
                binding.password.error = "Invalid email or password"
                binding.progessBat.visibility=View.GONE

            }


        }

    }

    companion object {
        private const val TAG="SignInFragment"

    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide Password
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            etPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.password, 0, R.drawable.eye_close, 0)
        } else {
            // Show Password
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            etPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.password, 0, R.drawable.eye_open, 0)
        }
        isPasswordVisible = !isPasswordVisible
        etPassword.setSelection(etPassword.text.length) // Keep cursor at the end
    }
}
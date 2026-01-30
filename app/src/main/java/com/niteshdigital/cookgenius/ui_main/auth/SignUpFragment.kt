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
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.databinding.FragmentSignUpBinding
import com.niteshdigital.cookgenius.models.UserDetails
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel


class SignUpFragment : Fragment() {

    private lateinit var binding: FragmentSignUpBinding
    private val  firebaseViewModel: FirebaseViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false


    @SuppressLint("ClickableViewAccessibility")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSignUpBinding.inflate(inflater, container, false)
        sharedPreferences = requireActivity().getSharedPreferences("UserData", android.content.Context.MODE_PRIVATE)
        etPassword=binding.password
        etConfirmPassword=binding.passwordConform

        binding.buttonSignIn.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            doAction()
        }
        binding.alreadyAccount.setOnClickListener {
            findNavController().navigate(R.id.action_signUpFragment_to_signInFragment)
        }

        // Handle drawableEnd click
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

        etConfirmPassword.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawableEnd = etConfirmPassword.compoundDrawablesRelative[2] // Get right drawable
                if (drawableEnd != null) {
                    val drawableBounds = drawableEnd.bounds
                    val touchX = event.rawX
                    val editTextRight = etConfirmPassword.right

                    // Check if touch is inside the drawable bounds
                    if (touchX >= (editTextRight - drawableBounds.width() - etConfirmPassword.paddingEnd)) {
                        toggleConfPasswordVisibility()
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }

        return binding.root
    }

    private fun doAction() {
        val name =binding.name.text.toString()
        val email =binding.email.text.toString()
        val password =binding.password.text.toString()
        val confirmPassword =binding.passwordConform.text.toString()
        if (name.isEmpty()){
            binding.name.error="Name is required"
            binding.progressBar.visibility =View.GONE

        }
        else if (email.isEmpty()){
            binding.email.error="Email is required"
            binding.progressBar.visibility =View.GONE
        }
        else if (password.isEmpty()){
            binding.password.error="Password is required"
            binding.progressBar.visibility =View.GONE
        }
        else if (confirmPassword.isEmpty()){
            binding.passwordConform.error="Confirm Password is required"
            binding.progressBar.visibility =View.GONE
        }
        else{
            if (password==confirmPassword){
                firebaseViewModel.fetchUserData(name)
                firebaseViewModel.userData.observe(viewLifecycleOwner){
                    if (it != null) {
                        Toast.makeText(requireContext(), "User Already Exist", Toast.LENGTH_SHORT).show()
                        binding.progressBar.visibility =View.GONE
                    }
                    else
                    {
                        val user = UserDetails(name,email,password)
                        firebaseViewModel.isDataUploaded(user)
                        firebaseViewModel.isDataUploaded.observe(viewLifecycleOwner) {result->
                            if (result) {
                                binding.name.text.clear()
                                binding.email.text.clear()
                                binding.password.text.clear()
                                binding.passwordConform.text.clear()
                                Toast.makeText(requireContext(), "Data Uploaded Successfully", Toast.LENGTH_SHORT).show()
                                val editor = sharedPreferences.edit()
                                editor.putString("name", name)
                                editor.putBoolean("isLoggedIn",true)
                                editor.apply()
                                findNavController().navigate(R.id.action_signUpFragment_to_homeFragment)
                                binding.progressBar.visibility =View.GONE
                            }
                        }
                    }

                }
            }

            else{
                binding.passwordConform.error="Password does not match"
                binding.progressBar.visibility =View.GONE
            }

        }

    }




    companion object {
      private const val TAG ="SignUpFragment"
    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide Password
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            etPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.eye_close, 0)
        } else {
            // Show Password
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            etPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.password, 0, R.drawable.eye_open, 0)
        }
        isPasswordVisible = !isPasswordVisible
        etPassword.setSelection(etPassword.text.length) // Keep cursor at the end
    }
    private fun toggleConfPasswordVisibility() {
        if (isConfirmPasswordVisible) {
            // Hide Password
            etConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            etConfirmPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.password, 0, R.drawable.eye_close, 0)
        } else {
            // Show Password
            etConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            etConfirmPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.eye_open, 0)
        }
        isConfirmPasswordVisible = !isConfirmPasswordVisible
        etConfirmPassword.setSelection(etConfirmPassword.text.length) // Keep cursor at the end
    }
}
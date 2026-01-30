package com.niteshdigital.cookgenius.ui_main.profile

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.databinding.FragmentProfileBinding
import com.niteshdigital.cookgenius.models.UserDetails
import com.niteshdigital.cookgenius.ui_main.home_fragment.Image2RecipeFragment.Companion.PICK_IMAGE_REQUEST
import com.niteshdigital.cookgenius.viewmodels.FirebaseViewModel


class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    private lateinit var sharedPreferences: SharedPreferences
    private val firebaseViewModel:FirebaseViewModel by viewModels()
    private val userDetails : UserDetails? = null
    private var bitmap : Bitmap? = null
    private var name: String? = null
    private var imageUri :Uri? =null
    private var previousName :String? =null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        sharedPreferences = requireActivity().getSharedPreferences("UserData", android.content.Context.MODE_PRIVATE)
        name = sharedPreferences.getString("name", "")

        firebaseViewModel.fetchUserData(name!!)
        firebaseViewModel.userData.observe(viewLifecycleOwner) {
            if (it != null) {
                previousName =it.name
                binding.userName.setText(it.name)
                binding.userEmail.setText(it.email)
                binding.userPassword.setText(it.password)
            }
        }

        binding.profileImage.setOnClickListener {
            checkPermissionAndOpenPicker()
        }
        binding.saveButton.setOnClickListener {

            val name =binding.userName.text
            val email =binding.userEmail.text
            val password =binding.userPassword.text
            if (name.isNullOrEmpty() || email.isNullOrEmpty() || password.isNullOrEmpty()) {

            }
            else {
                val userDetails = UserDetails(name.toString(), email.toString(), password.toString())
                firebaseViewModel.dateUserData(userDetails,previousName!!)
                val editor = sharedPreferences.edit()
                editor.putString("name", name.toString())
                editor.apply()
                if (imageUri != null){
                    firebaseViewModel.uploadImageToFirebase(imageUri!!,name.toString())
                }
            }

        }


        return binding.root
    }

    companion object {
        private const val TAG ="ProfileFragment"

    }

    @SuppressLint("IntentReset")
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST) {
            val selectedImageUri: Uri? = data?.data
            if (selectedImageUri != null) {
                // Convert the selected image URI to a Bitmap
                imageUri =selectedImageUri
                bitmap = uriToBitmap(selectedImageUri)
                // Convert the Bitmap to a Base64-encoded string
                binding.profileImage.setImageBitmap(bitmap)






            }
        }
    }

    private fun checkPermissionAndOpenPicker() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) { // Android 9 (Pie) and below
            if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(requireActivity(),
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 100)
            } else {
                openImagePicker()
            }
        } else {
            openImagePicker()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openImagePicker()
        } else {
            Toast.makeText(requireActivity(), "Permission Denied!", Toast.LENGTH_SHORT).show()
        }
    }
    private fun uriToBitmap(imageUri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // For Android 9 (Pie) and above
                val source = context?.contentResolver?.let { ImageDecoder.createSource(it, imageUri) }
                ImageDecoder.decodeBitmap(source!!)
            } else {
                // For Android 8 (Oreo) and below
                MediaStore.Images.Media.getBitmap(context?.contentResolver, imageUri)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
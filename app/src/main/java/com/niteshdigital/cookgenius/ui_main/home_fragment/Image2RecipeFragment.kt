package com.niteshdigital.cookgenius.ui_main.home_fragment

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.google.firebase.vertexai.FirebaseVertexAI
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.viewmodels.IngredientViewModel
import java.io.ByteArrayOutputStream


class Image2RecipeFragment : Fragment() {
    private lateinit var imageIngredient: ImageView
    private lateinit var detectImage: Button
    private lateinit var uploadImage: Button
    private lateinit var ingredientName: TextView
    private lateinit var tagLine: TextView
    private lateinit var progressbar: ProgressBar
    private val ingredientViewModel: IngredientViewModel by viewModels()
    private var bitmap : Bitmap? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        val view =inflater.inflate(R.layout.fragment_image2_recipe, container, false)
        imageIngredient = view.findViewById(R.id.image_ingredient)
        detectImage = view.findViewById(R.id.detect_image)
        uploadImage = view.findViewById(R.id.upload_image)
        progressbar = view.findViewById(R.id.progress_bar)

        ingredientName = view.findViewById(R.id.ingredient_name)
        tagLine = view.findViewById(R.id.tag_line_recipe_gen)




        uploadImage.setOnClickListener {
            checkPermissionAndOpenPicker()

        }


        detectImage.setOnClickListener {
            progressbar.visibility = View.VISIBLE
            ingredientViewModel.classifyImage(bitmap!!)

        }


        ingredientViewModel.imageIngredient.observe(viewLifecycleOwner) { response ->
            ingredientName.text = response
            progressbar.visibility = View.GONE
            detectImage.visibility=View.GONE

        }



        return view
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
                bitmap = uriToBitmap(selectedImageUri)
                // Convert the Bitmap to a Base64-encoded string
                imageIngredient.setImageBitmap(bitmap)
                uploadImage.visibility =View.GONE
                detectImage.visibility = View.VISIBLE// Display selected image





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
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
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




    companion object{
        const val PICK_IMAGE_REQUEST = 1

    }

}
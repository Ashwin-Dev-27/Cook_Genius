package com.niteshdigital.cookgenius.repositorys



import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content


class IngredientRepository(private val generativeModel: GenerativeModel) {



        suspend fun getResponseFromAI(prompt: String): String {
            return try {
                generativeModel.generateContent(prompt).text ?: "No response"
            } catch (e: Exception) {
                "Error: ${e.message}"
            }
      }

      suspend fun classifyImage(bitmap: Bitmap):String {
          var response: String =""
          val inputContent = content {
              image(bitmap)
              text(" Describe the ingredient name only present in this image and recipe name .")
          }
          response = generativeModel.generateContent(inputContent).text ?: "No response"
          return  response

      }
    suspend fun classifyRecipeBrief(recipeName: String):String {
        val inputContent = content {
            text("Describe the ingredients used in the $recipeName with step to make it with measurement in cups")
        }
        var response: String =""
        response = generativeModel.generateContent(inputContent).text ?: "No response"
        return  response

    }

    suspend fun findIngredientsServing(prompt: String,noOfServing:String,howMany :String,callback: (String) -> Unit){
        val inputContent = content {
            text("I have ingredients as $prompt,for $noOfServing people and i need to calculate for $howMany people.Answer in same format as i give to the ingredients with quantity")
        }
        generativeModel.generateContent(inputContent).text?.let { callback(it) }

    }
    suspend fun newTimeForPreparation(recipeName:String,previousTime:String,previousPeople:String,newPeople:String,callback: (String) -> Unit){
        val inputContent = content {
            text("I know the preparation time for making $recipeName as $previousTime for $previousPeople people and know i need to calculate new time for $newPeople people.Answer in same format as i give to the time")
        }
        generativeModel.generateContent(inputContent).text?.let { callback(it) }

    }

    suspend fun newTimeForCooking(recipeName:String,previousTime:String,previousPeople:String,newPeople:String,callback: (String) -> Unit){
        val inputContent = content {
            text("I know the cooking time for making $recipeName as $previousTime for $previousPeople people and know i need to calculate new time for $newPeople people.Answer in same format as i give to the time")
        }
        generativeModel.generateContent(inputContent).text?.let { callback(it) }

    }





}






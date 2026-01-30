package com.niteshdigital.cookgenius.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.interface_classess.OnRecipeClickListener
import com.niteshdigital.cookgenius.models.RecipeDetails
import com.niteshdigital.cookgenius.viewmodels.RecipeDetailsViewModel
import com.squareup.picasso.Picasso

class ExploreAdapter(private val recipeList: List<RecipeDetails>,
                     private val context: Context,
                     private val listener: OnRecipeClickListener
): RecyclerView.Adapter<ExploreAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dishName: TextView =itemView.findViewById(R.id.recipe_name)
        val recipeImage: ImageView =itemView.findViewById(R.id.recipe_image)
        val recipeDescription: TextView =itemView.findViewById(R.id.recipe_description)


        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val clickedRecipe = recipeList[position]
                    listener.onRecipeClick(position)

                }
            }
        }



    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.items_for_recycler_view, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
       return recipeList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
      val currentItem = recipeList[position]
        holder.dishName.text = currentItem.recipe_name
        holder.recipeDescription.text = currentItem.short_brief
        val imageURl = currentItem.image_url
        Picasso.get()
            .load(imageURl)
            .placeholder(R.drawable.third_image)
            .into(holder.recipeImage)



    }
}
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
import com.squareup.picasso.Picasso

class ExploreAdapterHorizontal (private val recipeList: List<RecipeDetails>,
                     private val context: Context,
                     private val listener: OnRecipeClickListener
): RecyclerView.Adapter<ExploreAdapterHorizontal.ViewHolderHorizontal>() {


    inner class ViewHolderHorizontal(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dishName: TextView =itemView.findViewById(R.id.recipe_name)
        val recipeImage: ImageView =itemView.findViewById(R.id.recipe_image)


        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    listener.onRecipeClick(position)
                }
            }
        }



    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderHorizontal {
        val view = LayoutInflater.from(context).inflate(R.layout.item_recycler_2, parent, false)
        return ViewHolderHorizontal(view)
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }

    override fun onBindViewHolder(holder: ViewHolderHorizontal, position: Int) {
        val currentItem = recipeList[position]
        holder.dishName.text = currentItem.recipe_name
        val imageURl = currentItem.image_url
        Picasso.get()
            .load(imageURl)
            .placeholder(R.drawable.third_image)
            .into(holder.recipeImage)



    }
}
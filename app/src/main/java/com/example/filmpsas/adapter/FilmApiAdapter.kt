package com.example.filmpsas.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.R

class FilmApiAdapter(
    private val films: List<FilmModel>,
    private val onClick: (FilmModel) -> Unit
) : RecyclerView.Adapter<FilmApiAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPoster: ImageView = view.findViewById(R.id.imgPoster)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_film, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val film = films[position]
        Glide.with(holder.itemView.context)
            .load(film.thumbnail)
            .placeholder(R.drawable.poster2)
            .error(R.drawable.poster2)
            .into(holder.imgPoster)

        holder.itemView.setOnClickListener {
            onClick(film)
        }
    }

    override fun getItemCount() = films.size
}
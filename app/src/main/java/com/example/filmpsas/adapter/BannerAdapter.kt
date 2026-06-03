package com.example.filmpsas.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.R

class BannerAdapter(
    private val films: List<FilmModel>,
    private val onClick: (FilmModel) -> Unit
) : RecyclerView.Adapter<BannerAdapter.BannerVH>() {

    inner class BannerVH(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgBannerSlide)
        val title: TextView = view.findViewById(R.id.tvBannerSlideTitle)
        val desc: TextView = view.findViewById(R.id.tvBannerSlideDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner_slide, parent, false)
        return BannerVH(view)
    }

    override fun onBindViewHolder(holder: BannerVH, position: Int) {
        val film = films[position]
        Glide.with(holder.img.context)
            .load(film.thumbnail)
            .placeholder(R.drawable.banner_fast8)
            .centerCrop()
            .into(holder.img)
        holder.title.text = film.judul
        holder.desc.text = film.deskripsi
        holder.itemView.setOnClickListener { onClick(film) }
    }

    override fun getItemCount() = films.size
}
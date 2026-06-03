package com.example.filmpsas.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.filmpsas.R
import com.example.filmpsas.model.HistoryModel

class HistoryAdapter(
    private var items: List<HistoryModel>,
    private val onLanjutkan: (HistoryModel) -> Unit = {}
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgThumbnail: ImageView = view.findViewById(R.id.imgThumbnail)
        val tvJudul: TextView = view.findViewById(R.id.tvJudul)
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktu)
        val tvDurasi: TextView = view.findViewById(R.id.tvDurasi)
        val btnLanjutkan: AppCompatButton = view.findViewById(R.id.btnLanjutkan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvJudul.text = item.film?.judul ?: "Film tidak tersedia"

        // Format waktu
        holder.tvWaktu.text = "Ditonton: ${item.watched_at?.take(10) ?: "-"}"

        // Format durasi
        val durasi = item.film?.durasi
        if (durasi != null && durasi > 0) {
            val jam = durasi / 60
            val menit = durasi % 60
            holder.tvDurasi.text = "${jam}j ${menit}m"
        } else {
            holder.tvDurasi.visibility = View.GONE
        }

        // Load thumbnail
        Glide.with(holder.itemView.context)
            .load(item.film?.thumbnail)
            .centerCrop()
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.imgThumbnail)

        holder.btnLanjutkan.setOnClickListener {
            onLanjutkan(item)
        }
    }

    override fun getItemCount() = items.size
}
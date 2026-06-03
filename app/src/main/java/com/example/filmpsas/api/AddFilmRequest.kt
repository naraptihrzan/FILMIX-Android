package com.example.filmpsas.Api

import com.google.gson.annotations.SerializedName

data class AddFilmRequest(
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("judul")       val judul: String,
    @SerializedName("thumbnail")   val thumbnail: String,
    @SerializedName("video_url")   val videoUrl: String,
    @SerializedName("trailer_url") val trailerUrl: String?,
    @SerializedName("durasi")      val durasi: Int,
    @SerializedName("tahun_rilis") val tahunRilis: Int?,
    @SerializedName("deskripsi")   val deskripsi: String
)
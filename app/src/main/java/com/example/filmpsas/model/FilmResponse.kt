package com.example.filmpsas.Api

import com.google.gson.annotations.SerializedName

data class FilmResponse(
    val status: Boolean,
    val message: String,
    val count: Int? = null,
    val data: List<FilmModel>? = null
)

data class FilmModel(
    val id: Int,
    val judul: String,
    val thumbnail: String,
    @SerializedName("video_url")    val videoUrl: String?,
    @SerializedName("trailer_url")  val trailerUrl: String?,
    val deskripsi: String,
    val durasi: Int?,
    @SerializedName("tahun_rilis")  val tahunRilis: Int?,
    @SerializedName("is_available") val isAvailable: Int? = 0,
    val categories: List<CategoryModel> = emptyList()
)
data class FilmAdmin(
    val id: Int,
    val judul: String,
    val tahun_rilis: Int
)

data class DeleteResponse(
    val status: Boolean,
    val message: String
)


data class CategoryModel(
    val id: Int,
    val name: String
)

data class CategoryResponse(
    val status: Boolean,
    val message: String,
    val data: List<CategoryModel>
)
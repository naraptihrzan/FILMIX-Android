package com.example.filmpsas.model

data class CategoryModel(
    val id: Int,
    val name: String
)

data class CategoryResponse(
    val status: Boolean,
    val message: String,
    val data: List<CategoryModel>
)
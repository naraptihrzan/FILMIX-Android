package com.example.filmpsas.model

import com.example.filmpsas.Api.FilmModel

data class HistoryModel(
    val id: Int,
    val film_id: Int,
    val watched_at: String,
    val film: FilmModel? = null
)

data class HistoryResponse(
    val success: Boolean,
    val data: List<HistoryModel>
)
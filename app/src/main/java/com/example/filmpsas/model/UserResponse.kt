package com.example.filmpsas.model

data class UserResponse(
    val status: Boolean?,
    val data: UserData?
)

data class UserData(
    val id: Int?,
    val name: String?,
    val email: String?,
    val role: String?,
    val foto: String?
)
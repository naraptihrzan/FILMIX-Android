package com.example.filmpsas.Api

data class LoginResponse(
    val status: Boolean,
    val message: String,
    val access_token: String?,
    val token_type: String?,
    val data: UserData?
)

data class UserData(
    val name: String,
    val email: String,
    val foto: String? = null,
    val role: String? = null,
    val histories_count: Int? = null,
    val bookmarks_count: Int? = null
)

data class Register(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String
)
// Response khusus untuk GET /user/me
data class ProfileResponse(
    val id: Int,
    val name: String,
    val email: String,
    val foto: String? = null,
    val role: String? = null,
    val histories_count: Int? = null,
    val bookmarks_count: Int? = null
)

data class AuthResponse(
    val status: String,
    val message: String,
    val token: String?
)
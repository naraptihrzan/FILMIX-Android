package com.example.filmpsas.Api

import com.example.filmpsas.model.HistoryResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("user/update")
    fun updateProfile(
        @Header("Authorization") token: String,
        @Field("name") name: String,
        @Field("password") password: String?
    ): Call<LoginResponse>

    @Multipart
    @POST("user/update")
    fun updateAvatar(
        @Header("Authorization") token: String,
        @Part foto: MultipartBody.Part
    ): Call<LoginResponse>

    // ✅ Ganti return type getUserProfile
    @GET("user/me")
    fun getUserProfile(
        @Header("Authorization") token: String
    ): Call<ProfileResponse> // ← ganti dari LoginResponse

    @Headers("Content-Type: application/json")
    @POST("login")
    fun login(@Body request: Map<String, String>): Call<LoginResponse>

    @Headers("Content-Type: application/json")
    @POST("register")
    fun register(@Body request: Map<String, String>): Call<LoginResponse>

    @GET("films")
    fun getFilms(
        @Header("Authorization") token: String,
        @Query("search") query: String? = null
    ): Call<FilmResponse>

    @POST("bookmarks/toggle")
    fun toggleBookmark(
        @Header("Authorization") token: String,
        @Body body: Map<String, Int>
    ): Call<Void>

    @GET("bookmarks")
    fun getBookmarks(
        @Header("Authorization") token: String
    ): Call<List<FilmModel>>

    @GET("history")
    fun getHistory(
        @Header("Authorization") token: String
    ): Call<HistoryResponse>

    @POST("history")
    fun storeHistory(
        @Header("Authorization") token: String,
        @Body body: Map<String, Int>
    ): Call<Void>

    @DELETE("history-all")
    fun clearHistory(
        @Header("Authorization") token: String
    ): Call<Void>



    @GET("categories")
    fun getCategories(
        @Header("Authorization") token: String
    ): Call<CategoryResponse>

    @Headers("Content-Type: application/json")
    @POST("films")
    fun storeFilm(
        @Header("Authorization") token: String,
        @Body body: AddFilmRequest
    ): Call<FilmResponse>
}
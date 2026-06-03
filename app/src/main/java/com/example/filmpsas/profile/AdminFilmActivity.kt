package com.example.filmpsas.profile

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.filmpsas.Api.AddFilmRequest
import com.example.filmpsas.Api.CategoryModel
import com.example.filmpsas.Api.CategoryResponse
import com.example.filmpsas.Api.FilmResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminFilmActivity : AppCompatActivity() {

    private var kategoriList = listOf<CategoryModel>()
    private lateinit var token: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val role = prefs.getString("USER_ROLE", "member")
        if (role != "admin") {
            Toast.makeText(this, "Akses ditolak!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_admin_film)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        token = "Bearer " + prefs.getString("TOKEN_KEY", "")

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        loadKategori()

        val etThumbnail = findViewById<EditText>(R.id.etThumbnail)
        val imgPreview = findViewById<ImageView>(R.id.imgPreview)
        etThumbnail.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val url = etThumbnail.text.toString().trim()
                if (url.isNotEmpty()) {
                    imgPreview.visibility = View.VISIBLE
                    Glide.with(this).load(url).centerCrop().into(imgPreview)
                }
            }
        }

        findViewById<Button>(R.id.btnSimpanFilm).setOnClickListener {
            simpanFilm()
        }
    }

    private fun loadKategori() {
        RetrofitClient.instance.getCategories(token)
            .enqueue(object : Callback<CategoryResponse> {
                override fun onResponse(
                    call: Call<CategoryResponse>,
                    response: Response<CategoryResponse>
                ) {
                    if (response.isSuccessful) {
                        kategoriList = response.body()?.data ?: emptyList()
                        val namaKategori = kategoriList.map { it.name }
                        val adapter = ArrayAdapter(
                            this@AdminFilmActivity,
                            android.R.layout.simple_spinner_item,
                            namaKategori
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        findViewById<Spinner>(R.id.spinnerKategori).adapter = adapter
                    }
                }

                override fun onFailure(call: Call<CategoryResponse>, t: Throwable) {
                    Toast.makeText(
                        this@AdminFilmActivity,
                        "Gagal load kategori",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun simpanFilm() {
        val judul      = findViewById<EditText>(R.id.etJudul).text.toString().trim()
        val thumbnail  = findViewById<EditText>(R.id.etThumbnail).text.toString().trim()
        val videoUrl   = findViewById<EditText>(R.id.etVideoUrl).text.toString().trim()
        val trailerUrl = findViewById<EditText>(R.id.etTrailerUrl).text.toString().trim()
        val durasiStr  = findViewById<EditText>(R.id.etDurasi).text.toString().trim()
        val tahunStr   = findViewById<EditText>(R.id.etTahun).text.toString().trim()
        val deskripsi  = findViewById<EditText>(R.id.etDeskripsi).text.toString().trim()
        val spinner    = findViewById<Spinner>(R.id.spinnerKategori)

        if (judul.isEmpty() || thumbnail.isEmpty() || videoUrl.isEmpty() ||
            durasiStr.isEmpty() || deskripsi.isEmpty() || kategoriList.isEmpty()
        ) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val durasi = durasiStr.toIntOrNull()
        if (durasi == null) {
            Toast.makeText(this, "Durasi harus berupa angka!", Toast.LENGTH_SHORT).show()
            return
        }

        val tahunRilis = if (tahunStr.isNotEmpty()) {
            tahunStr.toIntOrNull().also {
                if (it == null) {
                    Toast.makeText(this, "Tahun rilis harus berupa angka!", Toast.LENGTH_SHORT).show()
                    return
                }
            }
        } else null

        val selectedKategori = kategoriList[spinner.selectedItemPosition]

        val body = AddFilmRequest(
            categoryId = selectedKategori.id,
            judul = judul,
            thumbnail = thumbnail,
            videoUrl = videoUrl,
            trailerUrl = if (trailerUrl.isNotEmpty()) trailerUrl else null,
            durasi = durasi,
            tahunRilis = tahunRilis,
            deskripsi = deskripsi
        )

        RetrofitClient.instance.storeFilm(token, body)
            .enqueue(object : Callback<FilmResponse> {
                override fun onResponse(
                    call: Call<FilmResponse>,
                    response: Response<FilmResponse>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@AdminFilmActivity,
                            "Film berhasil ditambahkan!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        val error = response.errorBody()?.string()
                        Toast.makeText(
                            this@AdminFilmActivity,
                            "Gagal: $error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<FilmResponse>, t: Throwable) {
                    Toast.makeText(
                        this@AdminFilmActivity,
                        "Error koneksi: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
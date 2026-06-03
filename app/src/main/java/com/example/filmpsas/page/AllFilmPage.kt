package com.example.filmpsas.page

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.Api.FilmResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.page.DetailActivity
import com.example.filmpsas.R
import com.example.filmpsas.page.SignInActivity
import com.example.filmpsas.adapter.FilmApiAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllFilmPage : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_all_film_page)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Tombol back
        findViewById<ImageView>(R.id.arrowBack).setOnClickListener { finish() }

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = prefs.getString("TOKEN_KEY", "") ?: ""

        if (token.isEmpty()) {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
            return
        }

        loadAllFilms("Bearer $token")
    }

    private fun loadAllFilms(token: String) {
        RetrofitClient.instance.getFilms(token).enqueue(object : Callback<FilmResponse> {
            override fun onResponse(call: Call<FilmResponse>, response: Response<FilmResponse>) {
                if (response.isSuccessful) {
                    val films = response.body()?.data ?: emptyList()

                    if (films.isEmpty()) {
                        Toast.makeText(this@AllFilmPage, "Belum ada film", Toast.LENGTH_SHORT).show()
                        return
                    }

                    // Setup grid semua film
                    val rvAllFilm = findViewById<RecyclerView>(R.id.rvAllFilm)
                    rvAllFilm.layoutManager = GridLayoutManager(this@AllFilmPage, 3)
                    rvAllFilm.adapter = FilmApiAdapter(films) { film -> bukaDetail(film) }

                    // Section per kategori
                    setupSection(R.id.rvTrending, films)
                    setupSection(R.id.rvAction, films.filter { film ->
                        film.categories.any { it.name.equals("Action", ignoreCase = true) }
                    })
                    setupSection(R.id.rvRomance, films.filter { film ->
                        film.categories.any {
                            it.name.contains("Romance", ignoreCase = true) ||
                                    it.name.contains("Drama", ignoreCase = true)
                        }
                    })
                    setupSection(R.id.rvHorror, films.filter { film ->
                        film.categories.any { it.name.contains("Horror", ignoreCase = true) }
                    })
                    setupSection(R.id.rvScifi, films.filter { film ->
                        film.categories.any { it.name.contains("Sci-Fi", ignoreCase = true) }
                    })

                } else {
                    Log.e("AllFilmPage", "Error: ${response.code()}")
                    Toast.makeText(this@AllFilmPage, "Gagal memuat film", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<FilmResponse>, t: Throwable) {
                Toast.makeText(this@AllFilmPage, "Cek koneksi internet!", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupSection(rvId: Int, films: List<FilmModel>) {
        if (films.isEmpty()) return
        try {
            val rv = findViewById<RecyclerView>(rvId)
            rv.layoutManager = LinearLayoutManager(
                this, LinearLayoutManager.HORIZONTAL, false
            )
            rv.adapter = FilmApiAdapter(films) { film -> bukaDetail(film) }
            rv.isNestedScrollingEnabled = false
        } catch (e: Exception) {
            Log.e("AllFilmPage", "RecyclerView $rvId tidak ditemukan")
        }
    }

    private fun bukaDetail(film: FilmModel) {
        val urlToPlay = when {
            !film.trailerUrl.isNullOrEmpty() -> film.trailerUrl
            !film.videoUrl.isNullOrEmpty()   -> film.videoUrl
            else                             -> ""
        }

        val kategoriList = ArrayList(film.categories.map { it.name })

        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra("FILM_ID",        film.id)
            putExtra("FILM_JUDUL",     film.judul)
            putExtra("FILM_DESKRIPSI", film.deskripsi)
            putExtra("VIDEO_URL",      urlToPlay)
            putExtra("FILM_THUMBNAIL", film.thumbnail)
            putExtra("FILM_TAHUN",     film.tahunRilis ?: 0)
            putExtra("FILM_DURASI",    film.durasi ?: 0)
            putStringArrayListExtra("FILM_KATEGORI", kategoriList)
        }
        startActivity(intent)
    }
}
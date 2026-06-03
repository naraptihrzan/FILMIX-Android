package com.example.filmpsas.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.page.DetailActivity
import com.example.filmpsas.page.HomePage
import com.example.filmpsas.R
import com.example.filmpsas.SearchPage
import com.example.filmpsas.adapter.FilmApiAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyList : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_list)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.tosearch).setOnClickListener {
            startActivity(Intent(this, SearchPage::class.java))
        }
        findViewById<ImageView>(R.id.tohouse).setOnClickListener {
            startActivity(Intent(this, HomePage::class.java))
        }
        findViewById<ImageView>(R.id.tosaya).setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
        }
        findViewById<ImageView>(R.id.arrowBack).setOnClickListener {
            finish()
        }

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = prefs.getString("TOKEN_KEY", "") ?: ""

        if (token.isNotEmpty()) {
            fetchBookmarkedFilms(token)
        } else {
            Toast.makeText(this, "Kamu belum login!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchBookmarkedFilms(token: String) {
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val rvBookmark = findViewById<RecyclerView>(R.id.rvTrending)

        RetrofitClient.instance.getBookmarks("Bearer $token")
            .enqueue(object : Callback<List<FilmModel>> {
                override fun onResponse(
                    call: Call<List<FilmModel>>,
                    response: Response<List<FilmModel>>
                ) {
                    if (response.isSuccessful) {
                        val listFilm = response.body() ?: emptyList()

                        if (listFilm.isEmpty()) {
                            tvEmpty.visibility = View.VISIBLE
                            rvBookmark.visibility = View.GONE
                        } else {
                            tvEmpty.visibility = View.GONE
                            rvBookmark.visibility = View.VISIBLE
                            setupGrid(listFilm)
                        }
                    } else {
                        Log.e("MyList", "Error: ${response.code()}")
                        Toast.makeText(
                            this@MyList,
                            "Gagal memuat daftar simpanan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<FilmModel>>, t: Throwable) {
                    Log.e("MyList", "Koneksi Error: ${t.message}")
                    Toast.makeText(
                        this@MyList,
                        "Koneksi bermasalah: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun setupGrid(data: List<FilmModel>) {
        val recycler = findViewById<RecyclerView>(R.id.rvTrending)
        recycler.layoutManager = GridLayoutManager(this, 3)
        recycler.adapter = FilmApiAdapter(data) { film ->

            // ✅ FIX: Pakai trailerUrl dan videoUrl (camelCase)
            val urlToPlay = when {
                !film.trailerUrl.isNullOrEmpty() -> film.trailerUrl
                !film.videoUrl.isNullOrEmpty() -> film.videoUrl
                else -> ""
            }

            val kategoriList = ArrayList<String>()
            film.categories.forEach { kategoriList.add(it.name) }

            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("FILM_ID", film.id)
                putExtra("FILM_JUDUL", film.judul)
                putExtra("FILM_DESKRIPSI", film.deskripsi)
                putExtra("VIDEO_URL", urlToPlay)
                putExtra("FILM_THUMBNAIL", film.thumbnail)
                putExtra("FILM_TAHUN", film.tahunRilis ?: 0)  // ✅ FIX: tahunRilis
                putExtra("FILM_DURASI", film.durasi ?: 0)
                putStringArrayListExtra("FILM_KATEGORI", kategoriList)
            }
            startActivity(intent)
        }
        recycler.isNestedScrollingEnabled = false
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = prefs.getString("TOKEN_KEY", "") ?: ""
        if (token.isNotEmpty()) {
            fetchBookmarkedFilms(token)
        }
    }
}
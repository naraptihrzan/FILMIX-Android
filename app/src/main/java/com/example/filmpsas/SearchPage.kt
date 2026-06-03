package com.example.filmpsas

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.Api.FilmResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.adapter.FilmApiAdapter
import com.example.filmpsas.page.DetailActivity
import com.example.filmpsas.page.HomePage
import com.example.filmpsas.profile.MyList
import com.example.filmpsas.profile.Profile
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchPage : AppCompatActivity() {

    private var searchCall: Call<FilmResponse>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_page)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = prefs.getString("TOKEN_KEY", "") ?: ""

        findViewById<ImageView>(R.id.backhome).setOnClickListener {
            startActivity(Intent(this, HomePage::class.java))
        }
        findViewById<ImageView>(R.id.todaftar).setOnClickListener {
            startActivity(Intent(this, MyList::class.java))
        }
        findViewById<ImageView>(R.id.toprofile).setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
        }

        setupGenreButtons(token)

        val searchBar = findViewById<EditText>(R.id.searchBar)
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length >= 2) {
                    cariFilm(token, query)
                } else if (query.isEmpty()) {
                    sembunyikanHasil()
                }
            }
        })
    }

    private fun setupGenreButtons(token: String) {
        val genreMap = mapOf(
            R.id.btnAksi     to "Action",
            R.id.btnDrama    to "Drama",
            R.id.btnKomedi   to "Komedi",
            R.id.btnHoror    to "Horror",
            R.id.btnScifi    to "Sci-Fi",
            R.id.btnRomantis to "Romance"
        )

        genreMap.forEach { (id, genre) ->
            try {
                findViewById<android.widget.Button>(id).setOnClickListener {
                    findViewById<EditText>(R.id.searchBar).setText(genre)
                    cariFilm(token, genre)
                }
            } catch (e: Exception) { /* skip jika id tidak ada */ }
        }
    }

    private fun cariFilm(token: String, query: String) {
        searchCall?.cancel()

        val tvHasil = findViewById<TextView>(R.id.tvHasilLabel)
        val rvHasil = findViewById<RecyclerView>(R.id.rvHasil)

        tvHasil.text = "Mencari \"$query\"..."

        searchCall = RetrofitClient.instance.getFilms("Bearer $token", query)
        searchCall!!.enqueue(object : Callback<FilmResponse> {
            override fun onResponse(
                call: Call<FilmResponse>,
                response: Response<FilmResponse>
            ) {
                if (response.isSuccessful) {
                    val films = response.body()?.data ?: emptyList()
                    if (films.isEmpty()) {
                        tvHasil.text = "Tidak ada hasil untuk \"$query\""
                        rvHasil.adapter = null
                    } else {
                        tvHasil.text = "Hasil untuk \"$query\" (${films.size} film)"
                        tampilkanHasil(films)
                    }
                } else {
                    tvHasil.text = "Gagal mencari film"
                }
            }

            override fun onFailure(call: Call<FilmResponse>, t: Throwable) {
                if (!call.isCanceled) {
                    Toast.makeText(this@SearchPage, "Koneksi bermasalah", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun tampilkanHasil(films: List<FilmModel>) {
        val rvHasil = findViewById<RecyclerView>(R.id.rvHasil)
        rvHasil.layoutManager = GridLayoutManager(this, 3)
        rvHasil.adapter = FilmApiAdapter(films) { film ->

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
    }

    private fun sembunyikanHasil() {
        findViewById<TextView>(R.id.tvHasilLabel).text = "Film Populer"
        findViewById<RecyclerView>(R.id.rvHasil).adapter = null
    }
}
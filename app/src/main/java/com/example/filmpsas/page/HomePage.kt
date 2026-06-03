package com.example.filmpsas.page

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.Api.FilmResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.page.DetailActivity
import com.example.filmpsas.R
import com.example.filmpsas.SearchPage
import com.example.filmpsas.page.SignInActivity
import com.example.filmpsas.adapter.BannerAdapter
import com.example.filmpsas.adapter.FilmApiAdapter
import com.example.filmpsas.profile.MyList
import com.example.filmpsas.profile.Profile
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomePage : AppCompatActivity() {

    private lateinit var bannerViewPager: ViewPager2
    private lateinit var dotsContainer: LinearLayout
    private val autoSlideHandler = Handler(Looper.getMainLooper())
    private var autoSlideRunnable: Runnable? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_page)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = prefs.getString("TOKEN_KEY", "") ?: ""

        if (token.isEmpty()) {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
            return
        }

        loadFilms("Bearer $token")

        findViewById<TextView>(R.id.lihatSemua).setOnClickListener {
            startActivity(Intent(this, AllFilmPage::class.java))
        }
        findViewById<ImageView>(R.id.rvSearch).setOnClickListener {
            startActivity(Intent(this, SearchPage::class.java))
        }
        findViewById<ImageView>(R.id.rvDaftar).setOnClickListener {
            startActivity(Intent(this, MyList::class.java))
        }
        findViewById<ImageView>(R.id.rvProfile).setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
        }
    }

    private fun loadFilms(token: String) {
        RetrofitClient.instance.getFilms(token).enqueue(object : Callback<FilmResponse> {
            override fun onResponse(call: Call<FilmResponse>, response: Response<FilmResponse>) {
                if (response.isSuccessful) {
                    val films = response.body()?.data ?: emptyList()
                    if (films.isEmpty()) {
                        Toast.makeText(this@HomePage, "Belum ada film tersedia", Toast.LENGTH_SHORT).show()
                        return
                    }

                    tampilkanBanner(films)
                    setupRV(R.id.rvTrending, films)

                    val aksi = films.filter { film ->
                        film.categories.any { it.name.equals("Action", ignoreCase = true) }
                    }
                    val romance = films.filter { film ->
                        film.categories.any {
                            it.name.contains("Romance", ignoreCase = true) ||
                                    it.name.contains("Romantis", ignoreCase = true) ||
                                    it.name.contains("Drama", ignoreCase = true)
                        }
                    }
                    val horror = films.filter { film ->
                        film.categories.any {
                            it.name.contains("Horror", ignoreCase = true) ||
                                    it.name.contains("Horor", ignoreCase = true)
                        }
                    }
                    val komedi = films.filter { film ->
                        film.categories.any {
                            it.name.contains("Komedi", ignoreCase = true) ||
                                    it.name.contains("Comedy", ignoreCase = true)
                        }
                    }
                    val scifi = films.filter { film ->
                        film.categories.any {
                            it.name.contains("Sci-Fi", ignoreCase = true) ||
                                    it.name.contains("Sci Fi", ignoreCase = true)
                        }
                    }

                    // Tampilkan per genre, fallback ke semua film jika genre kosong
                    setupRV(R.id.rvAction,  if (aksi.isNotEmpty())   aksi   else films)
                    setupRV(R.id.rvRomance, if (romance.isNotEmpty()) romance else films)
                    setupRV(R.id.rvHorror,  if (horror.isNotEmpty())  horror  else films)
                    setupRV(R.id.rvKomedi,  if (komedi.isNotEmpty())  komedi  else films)
                    setupRV(R.id.rvScifi,   if (scifi.isNotEmpty())   scifi   else films)
                    setupRV(R.id.rvFilm1,   films)
                    setupRV(R.id.rvFilm2,   films)

                } else {
                    if (response.code() == 401) {
                        getSharedPreferences("FILMIX_PREF", MODE_PRIVATE).edit().clear().apply()
                        startActivity(Intent(this@HomePage, SignInActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@HomePage, "Gagal memuat film: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<FilmResponse>, t: Throwable) {
                Toast.makeText(this@HomePage, "Cek koneksi internet server!", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun tampilkanBanner(films: List<FilmModel>) {
        bannerViewPager = findViewById(R.id.bannerViewPager)
        dotsContainer = findViewById(R.id.dotsContainer)

        // Ambil maksimal 5 film untuk banner
        val bannerFilms = films.take(5)

        val adapter = BannerAdapter(bannerFilms) { film -> bukaDetail(film) }
        bannerViewPager.adapter = adapter

        // Buat dots
        setupDots(bannerFilms.size, 0)

        bannerViewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                setupDots(bannerFilms.size, position)
                resetAutoSlide(bannerFilms.size)
            }
        })

        // Mulai auto-slide
        resetAutoSlide(bannerFilms.size)
    }

    private fun setupDots(total: Int, active: Int) {
        dotsContainer.removeAllViews()
        for (i in 0 until total) {
            val dot = TextView(this).apply {
                text = "●"
                textSize = 10f
                setTextColor(if (i == active) 0xFFDAA520.toInt() else 0x88FFFFFF.toInt())
                setPadding(4, 0, 4, 0)
            }
            dotsContainer.addView(dot)
        }
    }

    private fun resetAutoSlide(total: Int) {
        autoSlideRunnable?.let { autoSlideHandler.removeCallbacks(it) }
        autoSlideRunnable = Runnable {
            val next = (bannerViewPager.currentItem + 1) % total
            bannerViewPager.setCurrentItem(next, true)
            resetAutoSlide(total)
        }
        autoSlideHandler.postDelayed(autoSlideRunnable!!, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        autoSlideRunnable?.let { autoSlideHandler.removeCallbacks(it) }
    }

    private fun tampilkanBannerGenre(imgId: Int, titleId: Int, film: FilmModel) {
        val imgView   = findViewById<ImageView>(imgId)
        val titleView = findViewById<TextView>(titleId)

        Glide.with(this)
            .load(film.thumbnail)
            .placeholder(R.drawable.banner_fast8)
            .centerCrop()
            .into(imgView)

        titleView.text = film.judul
        imgView.setOnClickListener { bukaDetail(film) }
    }

    private fun setupRV(rvId: Int, films: List<FilmModel>) {
        val rv = findViewById<RecyclerView>(rvId)
        rv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rv.adapter       = FilmApiAdapter(films) { film -> bukaDetail(film) }
    }

    private fun bukaDetail(film: FilmModel) {
        // ✅ FIX: Pakai trailerUrl dan videoUrl (camelCase sesuai FilmModel)
        val urlToPlay = when {
            !film.trailerUrl.isNullOrEmpty() -> film.trailerUrl
            !film.videoUrl.isNullOrEmpty()   -> film.videoUrl
            else                             -> ""
        }

        val kategoriList = ArrayList<String>()
        film.categories.forEach { kategoriList.add(it.name) }

        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra("FILM_ID",        film.id)
            putExtra("FILM_JUDUL",     film.judul)
            putExtra("FILM_DESKRIPSI", film.deskripsi)
            putExtra("VIDEO_URL",      urlToPlay)
            putExtra("FILM_THUMBNAIL", film.thumbnail)
            putExtra("FILM_TAHUN",     film.tahunRilis ?: 0)  // ✅ Fix: tahunRilis
            putExtra("FILM_DURASI",    film.durasi ?: 0)
            putStringArrayListExtra("FILM_KATEGORI", kategoriList)
        }
        startActivity(intent)
    }
}
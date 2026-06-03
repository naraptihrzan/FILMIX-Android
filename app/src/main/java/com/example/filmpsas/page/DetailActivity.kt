package com.example.filmpsas.page

import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.filmpsas.Api.FilmModel
import com.example.filmpsas.Api.FilmResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.R
import com.example.filmpsas.adapter.FilmApiAdapter
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.StyledPlayerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: StyledPlayerView
    private var videoUrl: String? = null
    private var judulFilm: String? = null
    private var filmId: Int = -1
    private var isBookmarked = false

    // Variabel untuk mengunci dan menyimpan nilai padding sistem portrait
    private var systemBarsInsets: androidx.core.graphics.Insets? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_activity)

        // Ambil referensi ke layout utama 'main'
        val mainView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            systemBarsInsets = systemBars // Simpan cadangan padding bawaan HP di sini
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Ambil data dari Intent
        filmId        = intent.getIntExtra("FILM_ID", -1)
        judulFilm     = intent.getStringExtra("FILM_JUDUL") ?: "Judul Tidak Tersedia"
        val deskripsi = intent.getStringExtra("FILM_DESKRIPSI") ?: "Deskripsi tidak tersedia."
        videoUrl      = intent.getStringExtra("VIDEO_URL")
        val posterUrl = intent.getStringExtra("FILM_THUMBNAIL") ?: ""
        val tahun     = intent.getIntExtra("FILM_TAHUN", 0)
        val durasi    = intent.getIntExtra("FILM_DURASI", 0)
        val kategori  = intent.getStringArrayListExtra("FILM_KATEGORI") ?: arrayListOf()

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = prefs.getString("TOKEN_KEY", "") ?: ""

        // 2. Set data ke UI
        findViewById<TextView>(R.id.tvTitle).text = judulFilm
        findViewById<TextView>(R.id.tvSynopsis).text = deskripsi
        if (tahun > 0) findViewById<TextView>(R.id.tvYear).text = tahun.toString()
        if (durasi > 0) {
            val jam = durasi / 60
            val menit = durasi % 60
            findViewById<TextView>(R.id.tvDuration).text = "${jam}j ${menit}m"
        }

        // 3. Load poster ke ImageView
        val imgBanner = findViewById<ImageView>(R.id.imgBanner)
        if (posterUrl.isNotEmpty()) {
            Glide.with(this).load(posterUrl).centerCrop()
                .placeholder(R.drawable.jumanji).into(imgBanner)
        }

        // 4. Set chip kategori
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)
        chipGroup.removeAllViews()
        kategori.forEach { nama ->
            val chip = Chip(this).apply {
                text = nama
                setTextColor(Color.WHITE)
                chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#1A1A1A"))
                chipStrokeColor = ColorStateList.valueOf(Color.parseColor("#333333"))
                chipStrokeWidth = 1f
                isClickable = false
            }
            chipGroup.addView(chip)
        }

        // 5. Simpan history
        simpanHistory(token, filmId)

        // 6. Tombol bookmark
        val btnBookmark = findViewById<ImageButton>(R.id.btnBookmark)
        isBookmarked = prefs.getBoolean("BOOKMARK_$filmId", false)
        updateBookmarkIcon(btnBookmark)

        btnBookmark.setOnClickListener {
            if (token.isEmpty() || filmId == -1) {
                Toast.makeText(this, "Sesi login habis", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            RetrofitClient.instance.toggleBookmark(
                "Bearer $token", mapOf("film_id" to filmId)
            ).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        isBookmarked = !isBookmarked
                        updateBookmarkIcon(btnBookmark)
                        val editor = prefs.edit()
                        if (isBookmarked) {
                            editor.putBoolean("BOOKMARK_$filmId", true)
                            Toast.makeText(this@DetailActivity, "Ditambahkan ke Daftar Saya", Toast.LENGTH_SHORT).show()
                        } else {
                            editor.remove("BOOKMARK_$filmId")
                            Toast.makeText(this@DetailActivity, "Dihapus dari Daftar Saya", Toast.LENGTH_SHORT).show()
                        }
                        editor.apply()
                    } else {
                        Toast.makeText(this@DetailActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@DetailActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            })
        }

        // 7. Inisialisasi player
        playerView = findViewById(R.id.playerView)

        // 8. Fullscreen handler (SUDAH FIX PADDING DAN FULL SCREEN NGEBLANK)
        playerView.setFullscreenButtonClickListener { isFullscreen ->
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

            val posterContainer = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.posterContainer)
            val scrollViewContent = findViewById<android.widget.ScrollView>(R.id.scrollViewContent)
            val btnBack = findViewById<ImageButton>(R.id.btnBack)
            val gradientOverlay = findViewById<android.view.View>(R.id.gradientOverlay)

            val params = posterContainer.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams

            if (isFullscreen) {
                // A. Masuk Mode Fullscreen (Landscape)
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
                windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

                scrollViewContent.visibility = View.GONE
                btnBack.visibility = View.GONE
                gradientOverlay.visibility = View.GONE

                // PAKSA PADDING MAIN JADI 0 AGAR VIDEO MENTOK KANAN-KIRI LAYAR
                mainView.setPadding(0, 0, 0, 0)

                // Atur ukuran kontainer video menjadi mentok full screen (0dp / MATCH_CONSTRAINT)
                params.width = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_CONSTRAINT
                params.height = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_CONSTRAINT
                params.dimensionRatio = null
                params.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                posterContainer.layoutParams = params

            } else {
                // B. Keluar dari Fullscreen (Kembali ke Portrait)
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars())

                scrollViewContent.visibility = View.VISIBLE
                btnBack.visibility = View.VISIBLE
                gradientOverlay.visibility = View.VISIBLE

                // KEMBALIKAN PADDING ASLI AMAN DARI PONI/NOTCH KAMERA
                systemBarsInsets?.let { insets ->
                    mainView.setPadding(insets.left, insets.top, insets.right, insets.bottom)
                }

                // Kembalikan ke susunan rasio 16:9 awal
                params.width = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_CONSTRAINT
                params.height = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.MATCH_CONSTRAINT
                params.dimensionRatio = "16:9"
                params.bottomToBottom = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
                posterContainer.layoutParams = params
            }
        }

        // 9. Tombol Aksi Akhir
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnPlay).setOnClickListener { initializePlayer() }

        // 10. Film serupa dari API
        loadFilmSerupa(token)
    }

    private fun updateBookmarkIcon(btn: ImageButton) {
        if (isBookmarked) {
            btn.setImageResource(R.drawable.tambah)
            btn.setColorFilter(Color.parseColor("#DAA520"))
        } else {
            btn.setImageResource(R.drawable.tambah)
            btn.clearColorFilter()
        }
    }

    private fun simpanHistory(token: String, filmId: Int) {
        if (token.isEmpty() || filmId == -1) return
        RetrofitClient.instance.storeHistory("Bearer $token", mapOf("film_id" to filmId))
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    Log.d("DetailActivity", "History: ${response.code()}")
                }
                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Log.e("DetailActivity", "History gagal: ${t.message}")
                }
            })
    }

    private fun loadFilmSerupa(token: String) {
        if (token.isEmpty()) return
        RetrofitClient.instance.getFilms("Bearer $token").enqueue(object : Callback<FilmResponse> {
            override fun onResponse(call: Call<FilmResponse>, response: Response<FilmResponse>) {
                if (response.isSuccessful) {
                    val films = response.body()?.data
                        ?.filter { it.id != filmId }
                        ?.take(10) ?: emptyList()

                    val rv = findViewById<RecyclerView>(R.id.rvTrending)
                    rv.layoutManager = LinearLayoutManager(
                        this@DetailActivity, LinearLayoutManager.HORIZONTAL, false
                    )
                    rv.adapter = FilmApiAdapter(films) { film -> bukaDetail(film) }
                }
            }
            override fun onFailure(call: Call<FilmResponse>, t: Throwable) {
                Log.e("DetailActivity", "Film serupa gagal: ${t.message}")
            }
        })
    }

    private fun bukaDetail(film: FilmModel) {
        val urlToPlay = when {
            !film.trailerUrl.isNullOrEmpty() -> film.trailerUrl
            !film.videoUrl.isNullOrEmpty()   -> film.videoUrl
            else -> ""
        }
        val intent = android.content.Intent(this, DetailActivity::class.java).apply {
            putExtra("FILM_ID",        film.id)
            putExtra("FILM_JUDUL",     film.judul)
            putExtra("FILM_DESKRIPSI", film.deskripsi)
            putExtra("VIDEO_URL",      urlToPlay)
            putExtra("FILM_THUMBNAIL", film.thumbnail)
            putExtra("FILM_TAHUN",     film.tahunRilis ?: 0)
            putExtra("FILM_DURASI",    film.durasi ?: 0)
            putStringArrayListExtra("FILM_KATEGORI", ArrayList(film.categories.map { it.name }))
        }
        startActivity(intent)
    }

    private fun initializePlayer() {
        if (videoUrl.isNullOrEmpty()) {
            Toast.makeText(this, "Link video tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            if (player != null) { player?.playWhenReady = true; return }
            player = ExoPlayer.Builder(this).build()
            playerView.player = player

            player?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    when (state) {
                        Player.STATE_BUFFERING -> Toast.makeText(this@DetailActivity, "Memuat...", Toast.LENGTH_SHORT).show()
                        Player.STATE_READY -> Toast.makeText(this@DetailActivity, "Memutar: $judulFilm", Toast.LENGTH_SHORT).show()
                        else -> {}
                    }
                }
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(this@DetailActivity, "Gagal memutar video", Toast.LENGTH_LONG).show()
                }
            })

            player?.apply {
                setMediaItem(MediaItem.fromUri(Uri.parse(videoUrl)))
                prepare()
                playWhenReady = true
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onStop() { super.onStop(); player?.pause() }
    override fun onDestroy() { super.onDestroy(); player?.release(); player = null }
}
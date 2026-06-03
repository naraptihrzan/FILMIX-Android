package com.example.filmpsas

import android.content.pm.ActivityInfo
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.MediaController
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class PlayerActivity : AppCompatActivity() {

    private lateinit var videoView: VideoView
    private lateinit var loadingContainer: FrameLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var mediaController: MediaController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Paksa landscape dan fullscreen
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

        // Sembunyikan status bar dan navigation bar
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )

        setContentView(R.layout.activity_player)

        val videoUrl  = intent.getStringExtra("VIDEO_URL") ?: ""
        val filmJudul = intent.getStringExtra("FILM_JUDUL") ?: ""

        if (videoUrl.isEmpty()) {
            Toast.makeText(this, "Video tidak tersedia", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Set judul
        findViewById<TextView>(R.id.tvJudulPlayer).text = filmJudul

        // Tombol back
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        videoView        = findViewById(R.id.videoView)
        loadingContainer = findViewById(R.id.loadingContainer)
        progressBar      = findViewById(R.id.progressBar)

        setupVideoPlayer(videoUrl)
        setupBackHandler()
    }

    private fun setupVideoPlayer(url: String) {
        // Tampilkan loading dulu
        loadingContainer.visibility = View.VISIBLE

        // Setup media controller (kontrol play/pause/seek)
        mediaController = MediaController(this)
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)

        // Set URL video dari Laravel
        videoView.setVideoPath(url)

        // Ketika video siap → sembunyikan loading, langsung play
        videoView.setOnPreparedListener { mediaPlayer ->
            loadingContainer.visibility = View.GONE

            // Paksa video isi seluruh layar
            mediaPlayer.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)

            // Langsung play
            videoView.start()
        }

        // Kalau ada error
        videoView.setOnErrorListener { _, what, extra ->
            loadingContainer.visibility = View.GONE
            Toast.makeText(
                this,
                "Gagal memuat video. Pastikan server Laravel menyala.",
                Toast.LENGTH_LONG
            ).show()
            false
        }

        // Ketika video selesai
        videoView.setOnCompletionListener {
            finish()
        }

        // Mulai buffer/load video
        videoView.requestFocus()
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    videoView.stopPlayback()
                    finish()
                }
            }
        )
    }

    override fun onPause() {
        super.onPause()
        if (videoView.isPlaying) videoView.pause()
    }

    override fun onResume() {
        super.onResume()
        if (!videoView.isPlaying) videoView.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        videoView.stopPlayback()
    }
}
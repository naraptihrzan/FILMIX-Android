package com.example.filmpsas.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.page.DetailActivity
import com.example.filmpsas.R
import com.example.filmpsas.adapter.HistoryAdapter
import com.example.filmpsas.model.HistoryModel
import com.example.filmpsas.model.HistoryResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class History : AppCompatActivity() {

    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_history)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val token = "Bearer " + prefs.getString("TOKEN_KEY", "")

        // Tombol back
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // Setup RecyclerView
        val rvHistory = findViewById<RecyclerView>(R.id.rvHistory)
        rvHistory.layoutManager = LinearLayoutManager(this)
        adapter = HistoryAdapter(emptyList())
        rvHistory.adapter = adapter

        // Load data
        fetchHistory(token)

        // Tombol hapus semua
        findViewById<Button>(R.id.btnHapusRiwayat).setOnClickListener {
            hapusSemuaRiwayat(token)
        }
    }

    private fun fetchHistory(token: String) {
        RetrofitClient.instance.getHistory(token).enqueue(object : Callback<HistoryResponse> {
            override fun onResponse(call: Call<HistoryResponse>, response: Response<HistoryResponse>) {
                if (response.isSuccessful) {
                    val data = response.body()?.data ?: emptyList()

                    if (data.isEmpty()) {
                        // Tampilkan empty state
                        findViewById<LinearLayout>(R.id.layoutEmpty).visibility = View.VISIBLE
                        findViewById<RecyclerView>(R.id.rvHistory).visibility = View.GONE
                    } else {
                        // Sembunyikan empty state, tampilkan list
                        findViewById<LinearLayout>(R.id.layoutEmpty).visibility = View.GONE
                        findViewById<RecyclerView>(R.id.rvHistory).visibility = View.VISIBLE

                        adapter = HistoryAdapter(data) { history ->
                            bukaDetail(history)
                        }
                        findViewById<RecyclerView>(R.id.rvHistory).adapter = adapter
                    }
                } else {
                    Toast.makeText(this@History, "Gagal memuat riwayat", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<HistoryResponse>, t: Throwable) {
                Toast.makeText(this@History, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun bukaDetail(history: HistoryModel) {
        val film = history.film ?: return
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra("FILM_ID", film.id)
            putExtra("FILM_JUDUL", film.judul)
            putExtra("FILM_DESKRIPSI", film.deskripsi)
            putExtra("VIDEO_URL", film.videoUrl)
            putExtra("FILM_THUMBNAIL", film.thumbnail)
            putExtra("FILM_TAHUN", film.tahunRilis ?: 0)
            putExtra("FILM_DURASI", film.durasi ?: 0)
        }
        startActivity(intent)
    }

    private fun hapusSemuaRiwayat(token: String) {
        RetrofitClient.instance.clearHistory(token).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    // Reset list dan tampilkan empty state
                    adapter = HistoryAdapter(emptyList())
                    findViewById<RecyclerView>(R.id.rvHistory).adapter = adapter
                    findViewById<LinearLayout>(R.id.layoutEmpty).visibility = View.VISIBLE
                    findViewById<RecyclerView>(R.id.rvHistory).visibility = View.GONE
                    Toast.makeText(this@History, "Riwayat berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@History, "Gagal menghapus riwayat", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
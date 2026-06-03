package com.example.filmpsas.profile

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.filmpsas.Api.LoginResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Settings : AppCompatActivity() {

    // 1. Deklarasikan komponen UI (Samakan ID ini dengan yang ada di activity_settings.xml kamu)
    private lateinit var etNamaLengkap: EditText
    private lateinit var etKataSandi: EditText
    private lateinit var btnSimpan: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        // Mengatur padding agar tidak tertutup notch/status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 2. Inisialisasi komponen UI dari XML
        etNamaLengkap = findViewById(R.id.etNamaLengkap) // sesuaikan ID XML // sesuaikan ID XML
        etKataSandi = findViewById(R.id.etKataSandi)     // sesuaikan ID XML
        btnSimpan = findViewById(R.id.btnSimpan)         // sesuaikan ID XML

        // 3. Picu fungsi simpan saat tombol diklik
        btnSimpan.setOnClickListener {
            simpanPerubahanProfil()
        }
    }

    // 4. Fungsi dipindah ke luar onCreate agar strukturnya benar
    private fun simpanPerubahanProfil() {
        // Ambil inputan dari komponen layout XML
        val namaBaru = etNamaLengkap.text.toString().trim()
        val kataSandiBaru = etKataSandi.text.toString().trim()

        // Validasi input standar sebelum kirim ke backend
        if (namaBaru.isEmpty()) {
            Toast.makeText(this, "Nama tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        // Ambil token user aktif dari SharedPreferences
        val sharedPref = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        // ✅ Samakan dengan key yang dipakai di Profile.kt
        val token = "Bearer " + sharedPref.getString("TOKEN_KEY", "")

        // Panggil Retrofit Service
        val apiService = RetrofitClient.instance

        // Kirim password sebagai null jika kolom kata sandi tidak diisi oleh user
        val passwordParam = if (kataSandiBaru.isEmpty()) null else kataSandiBaru

        // Ganti Callback<Profile> menjadi Callback<LoginResponse>
        apiService.updateProfile(token, namaBaru, passwordParam)
            .enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        Toast.makeText(this@Settings, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        // Simpan nama baru ke SharedPreferences supaya Profile bisa baca langsung
                        val editor = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE).edit()
                        editor.putString("USER_NAME", namaBaru)
                        editor.apply()

                        finish() // ← Tambahkan ini, otomatis balik ke Profile
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("LARAVEL_ERROR", "Penyebab Eror 422: $errorBody")
                        Toast.makeText(this@Settings, "Gagal 422! Silakan cek tab Logcat di bawah", Toast.LENGTH_LONG).show()
                    }
                }



                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    Toast.makeText(this@Settings, "Eror Koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
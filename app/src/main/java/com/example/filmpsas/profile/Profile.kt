package com.example.filmpsas.profile

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.filmpsas.Api.LoginResponse
import com.example.filmpsas.Api.ProfileResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.page.HomePage
import com.example.filmpsas.profile.MyList
import com.example.filmpsas.R
import com.example.filmpsas.SearchPage
import com.example.filmpsas.page.SignInActivity
import com.example.filmpsas.profile.Support
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class Profile : AppCompatActivity() {

    // Deklarasikan variabel secara global agar bisa diakses dari fungsi luar
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var profileAvatar: ImageView

    // 1. Launcher untuk menangkap sinyal balik dari halaman Settings (Auto-Refresh)
    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Jika halaman Settings mengirim sinyal sukses, ambil ulang data terbaru dari API Laravel
            muatDataProfilDariApi()
        }
    }

    // 2. Launcher untuk menangkap file gambar yang dipilih dari Galeri HP
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val imageUri = result.data?.data
            if (imageUri != null) {
                // Tampilkan langsung di lingkaran foto profil (Local preview)
                Glide.with(this).load(imageUri).into(profileAvatar)

                // Kirim gambarnya ke backend Laravel kamu
                uploadFotoKeBackend(imageUri)
            }
        }
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inisialisasi komponen UI (profileAvatar sekarang berbentuk ImageView)
        tvProfileName  = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        profileAvatar  = findViewById(R.id.profileAvatar)

        // Muat data profil saat halaman pertama kali dibuka
        muatDataProfilDariApi()

        // 3. Logika klik foto profil untuk ganti foto langsung dari halaman utama profil
        profileAvatar.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            imagePickerLauncher.launch(intent)
        }

        // 4. Ubah cara berpindah ke Settings agar menggunakan launcher pintar kita
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        btnSettings.setOnClickListener {
            val intent = Intent(this, Settings::class.java)
            settingsLauncher.launch(intent) // Jalankan menggunakan launcher agar bisa auto-refresh
        }

        // --- SISANYA TETAPKAN LOGIKA TOMBOL KAMU YANG LAIN DI SINI ---
        val btnKeluar = findViewById<Button>(R.id.btnKeluar)
        btnKeluar.setOnClickListener {
            val sharedPref = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
            sharedPref.edit().remove("TOKEN_KEY").apply()
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }

        val btnBantuan = findViewById<Button>(R.id.btnBantuan)
        btnBantuan.setOnClickListener { startActivity(Intent(this, Support::class.java)) }

        val btnNotif = findViewById<Button>(R.id.btnNotification)
        btnNotif.setOnClickListener { startActivity(Intent(this, Notification::class.java)) }

        val btnHistory = findViewById<Button>(R.id.btnHistory)
        btnHistory.setOnClickListener { startActivity(Intent(this, History::class.java)) }

        val prefs = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val role = prefs.getString("USER_ROLE", "member") // ✅ tambahkan di sini
        val btnAdminFilm = findViewById<Button>(R.id.btnAdminFilm)
        if (role == "admin") {
            btnAdminFilm.visibility = View.VISIBLE
            btnAdminFilm.setOnClickListener {
                startActivity(Intent(this, AdminFilmActivity::class.java))
            }
        } else {
            btnAdminFilm.visibility = View.GONE
        }





        findViewById<ImageView>(R.id.rumah).setOnClickListener { startActivity(
            Intent(
                this,
                HomePage::class.java
            )
        ) }
        findViewById<ImageView>(R.id.cariaja).setOnClickListener { startActivity(
            Intent(
                this,
                SearchPage::class.java
            )
        ) }
        findViewById<ImageView>(R.id.paporit).setOnClickListener { startActivity(
            Intent(
                this,
                MyList::class.java
            )
        ) }
    }

    // Fungsi fetch data bawaan kamu, dibungkus rapi agar bisa dipanggil berulang kali
    private fun muatDataProfilDariApi() {
        val sharedPref = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
        val tokenHeader = "Bearer " + sharedPref.getString("TOKEN_KEY", "")

        tvProfileName.text = sharedPref.getString("USER_NAME", "Nama Pengguna")
        tvProfileEmail.text = sharedPref.getString("USER_EMAIL", "email@anda.com")

        // ✅ TAMBAHAN: Load foto dari cache lokal dulu supaya tidak kosong
        val savedFoto = sharedPref.getString("USER_FOTO", "")
        if (!savedFoto.isNullOrEmpty()) {
            Glide.with(this).load(savedFoto).into(profileAvatar)
        }

        if (sharedPref.getString("TOKEN_KEY", "").isNullOrEmpty()) return

        RetrofitClient.instance.getUserProfile(tokenHeader)
            .enqueue(object : Callback<ProfileResponse> {
                override fun onResponse(
                    call: Call<ProfileResponse>,
                    response: Response<ProfileResponse>
                ) {
                    if (response.isSuccessful) {
                        val user = response.body()
                        if (user != null) {
                            tvProfileName.text = user.name
                            tvProfileEmail.text = user.email

                            // ✅ Update statistik
                            findViewById<TextView>(R.id.rvFilmDitonton).text =
                                (user.histories_count ?: 0).toString()
                            findViewById<TextView>(R.id.rvDaftarSaya).text =
                                (user.bookmarks_count ?: 0).toString()

                            // Simpan ke SharedPreferences
                            val editor = sharedPref.edit()
                            editor.putString("USER_NAME", user.name)
                            editor.putString("USER_EMAIL", user.email)
                            editor.putString("USER_FOTO", user.foto ?: "")
                            editor.putString("USER_ROLE", user.role ?: "member")
                            editor.apply()

                            // Load foto
                            if (!user.foto.isNullOrEmpty()) {
                                Glide.with(this@Profile).load(user.foto).into(profileAvatar)
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                    Toast.makeText(
                        this@Profile,
                        "Gagal memuat data terbaru dari server",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

        // Fungsi Multipart untuk mengunggah file gambar ke Laravel temanmu
        // ✅ GANTI fungsi ini - pakai InputStream, bukan FILE PATH
        private fun uploadFotoKeBackend(imageUri: Uri) {
            val sharedPref = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
            val token = "Bearer " + sharedPref.getString("TOKEN_KEY", "")

            try {
                // Salin file ke internal storage dulu (aman di semua versi Android)
                val inputStream = contentResolver.openInputStream(imageUri) ?: run {
                    Toast.makeText(this, "Gagal membaca file gambar", Toast.LENGTH_SHORT).show()
                    return
                }

                val tempFile = File(cacheDir, "upload_foto_${System.currentTimeMillis()}.jpg")
                tempFile.outputStream().use { output ->
                    inputStream.copyTo(output)
                }

                val requestFile = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("foto", tempFile.name, requestFile)

                RetrofitClient.instance.updateAvatar(token, body)
                    .enqueue(object : Callback<LoginResponse> {
                        override fun onResponse(
                            call: Call<LoginResponse>,
                            response: Response<LoginResponse>
                        ) {
                            if (response.isSuccessful) {
                                val fotoUrl = response.body()?.data?.foto

                                // ✅ Simpan URL foto ke SharedPreferences agar tidak hilang saat pindah halaman
                                if (!fotoUrl.isNullOrEmpty()) {
                                    sharedPref.edit().putString("USER_FOTO", fotoUrl).apply()
                                }

                                Toast.makeText(
                                    this@Profile,
                                    "Foto profil diperbarui!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                muatDataProfilDariApi()

                                // Hapus file temp
                                tempFile.delete()
                            } else {
                                Toast.makeText(
                                    this@Profile,
                                    "Server menolak upload (${response.code()})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                            Toast.makeText(
                                this@Profile,
                                "Gagal mengunggah foto: ${t.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    })

            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }


    }
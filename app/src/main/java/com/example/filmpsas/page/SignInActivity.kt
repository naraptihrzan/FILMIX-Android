package com.example.filmpsas.page

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.filmpsas.Api.LoginResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.databinding.ActivitySignInBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignInBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✨ FITUR TAMPILKAN / SEMBUNYIKAN PASSWORD
        binding.cbShowPassword.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Jika dicentang, password terlihat berupa teks biasa
                binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            } else {
                // Jika centang dilepas, password disembunyikan kembali (jadi bintang/bulat)
                binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            }
            // PENTING: Pindahkan kursor ke karakter paling ujung agar tidak reset ke awal kata saat diklik
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }

        binding.btnMasuk.setOnClickListener {
            loginUser()
        }

        // Tombol ke halaman Register
        binding.tvDaftarSekarang.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validasi input kosong
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi!",
                Toast.LENGTH_SHORT).show()
            return
        }

        // Mengirim data menggunakan Map agar sesuai dengan @Body Map di ApiService
        val request = mapOf(
            "email" to email,
            "password" to password
        )

        // Gunakan RetrofitClient.instance langsung
        RetrofitClient.instance.login(request).enqueue(object : Callback<LoginResponse> {

            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                if (response.isSuccessful) {
                    val loginResponse = response.body()

                    if (loginResponse?.status == true) {
                        // Simpan token dan data penting ke SharedPreferences
                        val prefs: SharedPreferences = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
                        with(prefs.edit()) {
                            putString("TOKEN_KEY", loginResponse.access_token)
                            putString("USER_NAME", loginResponse.data?.name)
                            putString("USER_EMAIL", loginResponse.data?.email)
                            putString("USER_ROLE", loginResponse.data?.role ?: "member")
                            apply()
                        }

                        Toast.makeText(this@SignInActivity, "Login berhasil! Halo, ${loginResponse.data?.name}", Toast.LENGTH_SHORT).show()

                        // Pindah ke halaman utama
                        startActivity(Intent(this@SignInActivity, HomePage::class.java))
                        finish()
                    }
                } else {
                    Toast.makeText(this@SignInActivity, "Email atau password salah!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Toast.makeText(this@SignInActivity, "Koneksi gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
package com.example.filmpsas.page

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.filmpsas.Api.LoginResponse
import com.example.filmpsas.Api.RetrofitClient
import com.example.filmpsas.databinding.ActivityRegisterBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol Daftar
        binding.btnDaftar.setOnClickListener {
            registerUser()
        }

        // Kembali ke Halaman Login
        binding.tvMasuk.setOnClickListener {
            finish()
        }

        // Fitur Toggle Tampilkan/Sembunyikan Password
        binding.cbShowPasswordRegister.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.etPassword2.transformationMethod = HideReturnsTransformationMethod.getInstance()
            } else {
                binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.etPassword2.transformationMethod = PasswordTransformationMethod.getInstance()
            }

            // Mempertahankan posisi kursor ketikan di paling kanan
            binding.etPassword.setSelection(binding.etPassword.text.length)
            binding.etPassword2.setSelection(binding.etPassword2.text.length)
        }
    }

    private fun registerUser() {
        val username = binding.etUsername.text.toString().trim()
        val email    = binding.etEmail.text.toString().trim()
        val pass     = binding.etPassword.text.toString().trim()
        val pass2    = binding.etPassword2.text.toString().trim()

        if (username.isEmpty() || email.isEmpty() || pass.isEmpty() || pass2.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (pass != pass2) {
            Toast.makeText(this, "Konfirmasi kata sandi tidak cocok!", Toast.LENGTH_SHORT).show()
            return
        }

        val request = mapOf(
            "name"                  to username,
            "email"                 to email,
            "password"              to pass,
            "password_confirmation" to pass2
        )

        RetrofitClient.instance.register(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful) {
                    val registerResponse = response.body()

                    if (registerResponse?.status == true) {
                        val prefs: SharedPreferences = getSharedPreferences("FILMIX_PREF", MODE_PRIVATE)
                        with(prefs.edit()) {
                            putString("TOKEN_KEY", registerResponse.access_token)
                            putString("USER_NAME", registerResponse.data?.name)
                            putString("USER_EMAIL", registerResponse.data?.email)
                            apply()
                        }

                        Toast.makeText(
                            this@RegisterActivity,
                            "Registrasi berhasil! Selamat datang, ${registerResponse.data?.name}",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(this@RegisterActivity, HomePage::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@RegisterActivity, registerResponse?.message ?: "Registrasi gagal", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("REGISTER_ERROR", "Code: ${response.code()} - $errorBody")
                    Toast.makeText(this@RegisterActivity, "Registrasi gagal! Kode: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Log.e("REGISTER_ERROR", "Failure: ${t.message}")
                Toast.makeText(this@RegisterActivity, "Koneksi gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
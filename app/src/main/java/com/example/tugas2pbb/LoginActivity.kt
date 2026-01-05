package com.example.tugas2pbb

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tugas2pbb.api.LoginRequest
import com.example.tugas2pbb.api.LoginResponse
import com.example.tugas2pbb.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val savedToken = sharedPref.getString("TOKEN", null)

        if (savedToken != null) {
            // Jika token ada, berarti user SUDAH PERNAH login.
            // Langsung lempar ke MainActivity, jangan tampilkan Login lagi.
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Tutup LoginActivity agar kalau di-back tidak balik ke sini
            return // Stop eksekusi kode di bawah
        }

        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        // --- 1. DEKLARASI TEKS LINK REGISTER ---
        // Pastikan ID 'tvRegisterLink' sudah ada di activity_login.xml
        val tvRegisterLink = findViewById<TextView>(R.id.tvRegisterLink)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi dulu semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            doLogin(email, password)
        }

        // --- 2. LOGIKA PINDAH HALAMAN ---
        tvRegisterLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun doLogin(email: String, pass: String) {
        val request = LoginRequest(email, pass)

        RetrofitClient.instance.login(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    val token = loginResponse?.token
                    val user = loginResponse?.user // Ambil OBJECT user lengkap (bukan cuma nama)

                    if (token != null && user != null) {
                        // Simpan Token & Data User Lengkap
                        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)

                        // Siapkan Gson untuk mengubah Objek User jadi String JSON
                        val gson = com.google.gson.Gson()
                        val userJson = gson.toJson(user)

                        with(sharedPref.edit()) {
                            putString("TOKEN", token)
                            putString("USER_NAME", user.name) // Tetap simpan ini buat cadangan
                            putString("USER", userJson) // <--- INI KUNCINYA (Simpan seluruh data user termasuk saldo)
                            apply()
                        }

                        Toast.makeText(this@LoginActivity, "Login Sukses! Halo ${user.name}", Toast.LENGTH_SHORT).show()

                        // Pindah ke Dashboard
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "Login Gagal: Cek Email/Password", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
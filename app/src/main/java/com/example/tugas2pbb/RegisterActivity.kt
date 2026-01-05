package com.example.tugas2pbb

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tugas2pbb.api.RegisterRequest
import com.example.tugas2pbb.api.RegisterResponse
import com.example.tugas2pbb.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLoginLink = findViewById<TextView>(R.id.tvLoginLink)

        // Tombol Daftar
        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi semua data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // VALIDASI TAMBAHAN
            if (password.length < 6) {
                etPassword.error = "Password minimal 6 karakter"
                Toast.makeText(this, "Password terlalu pendek!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            doRegister(name, email, password)
        }


        // Link ke Login (Jika ternyata sudah punya akun)
        tvLoginLink.setOnClickListener {
            finish() // Kembali ke halaman Login
        }
    }

    private fun doRegister(name: String, email: String, pass: String) {
        val request = RegisterRequest(name, email, pass)

        RetrofitClient.instance.register(request).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@RegisterActivity, "Registrasi Berhasil! Silakan Login.", Toast.LENGTH_LONG).show()
                    finish() // Tutup halaman register, balik ke login
                } else {
                    Toast.makeText(this@RegisterActivity, "Gagal Daftar: Email mungkin sudah dipakai.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Toast.makeText(this@RegisterActivity, "Error Koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
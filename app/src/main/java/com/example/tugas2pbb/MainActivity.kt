package com.example.tugas2pbb

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.tugas2pbb.api.RetrofitClient
import com.example.tugas2pbb.api.UserData
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvBalance: TextView
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- 1. SETUP MUSIK (Opsional) ---
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.lobby_music)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        } catch (e: Exception) {
            Log.e("MUSIC", "Error: ${e.message}")
        }

        // --- 2. INISIALISASI UI ---
        tvName = findViewById(R.id.tvName)
        tvBalance = findViewById(R.id.tvBalance) // Ini ID yang benar

        val btnPlayGame = findViewById<android.widget.LinearLayout>(R.id.btnPlayGame)
        val btnMultiplayer = findViewById<android.widget.LinearLayout>(R.id.btnMultiplayer)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnHistory = findViewById<ImageButton>(R.id.btnHistory)

        // Cek Login
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null)

        if (token == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // --- 3. LOGIKA KLIK TOMBOL ---

        // Main vs Bot
        btnPlayGame.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("IS_ONLINE", false)
            startActivity(intent)
        }

        // Main Multiplayer
        btnMultiplayer.setOnClickListener {
            startActivity(Intent(this, MultiplayerMenuActivity::class.java))
        }

        // Buka History
        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        // Logout
        btnLogout.setOnClickListener {
            // Hapus semua data (Token & Data User)
            sharedPref.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    // --- 4. LIFECYCLE (Agar data update saat kembali ke menu) ---

    override fun onResume() {
        super.onResume()

        // A. Tampilkan data dari HP (Instan & Bisa Offline)
        updateUIFromLocal()

        // B. Coba update dari Server (Jika ada internet)
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null)

        if (token != null) {
            getProfile("Bearer $token")
        }

        // Lanjutkan musik jika sempat pause
        if (mediaPlayer != null && !mediaPlayer!!.isPlaying) {
            mediaPlayer?.start()
        }
    }

    private fun updateUIFromLocal() {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val userJson = sharedPref.getString("USER", null)

        if (userJson != null) {
            try {
                val gson = com.google.gson.Gson()
                val user = gson.fromJson(userJson, UserData::class.java)

                // PERBAIKAN DI SINI: Ganti tvXp jadi tvBalance
                tvBalance.text = "${user.balance} XP"
                tvName.text = "Halo, ${user.name}"
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.stop()
        mediaPlayer?.release()
    }

    // --- 5. AMBIL DATA USER DARI SERVER ---
    private fun getProfile(token: String) {
        RetrofitClient.instance.getUser(token).enqueue(object : Callback<UserData> {
            override fun onResponse(call: Call<UserData>, response: Response<UserData>) {
                if (response.isSuccessful) {
                    val user = response.body()
                    if (user != null) {
                        // Update UI
                        tvName.text = "${user.name}"
                        tvBalance.text = "${user.balance} XP"

                        // PENTING: Update juga data di Lokal (HP) agar sinkron
                        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
                        val gson = com.google.gson.Gson()
                        val userJson = gson.toJson(user)

                        sharedPref.edit().putString("USER", userJson).apply()
                    }
                }
            }
            override fun onFailure(call: Call<UserData>, t: Throwable) {
                // Silent fail: Gak perlu lapor user, pakai data lokal saja
            }
        })
    }
}
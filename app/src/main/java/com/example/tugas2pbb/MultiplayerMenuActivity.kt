package com.example.tugas2pbb

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tugas2pbb.api.JoinRoomRequest
import com.example.tugas2pbb.api.RetrofitClient
import com.example.tugas2pbb.api.RoomResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MultiplayerMenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_multiplayer_menu)

        val btnCreateRoom = findViewById<Button>(R.id.btnCreateRoom)
        val btnJoinRoom = findViewById<Button>(R.id.btnJoinRoom)
        val etRoomCode = findViewById<EditText>(R.id.etRoomCode)

        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null)

        if (token == null) {
            Toast.makeText(this, "Login dulu!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // --- 1. LOGIKA BUAT ROOM ---
        btnCreateRoom.setOnClickListener {
            Toast.makeText(this, "Membuat Room...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.createRoom("Bearer $token").enqueue(object : Callback<RoomResponse> {
                override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                    if (response.isSuccessful) {
                        val roomCode = response.body()?.data?.room_code
                        val intent = Intent(this@MultiplayerMenuActivity, WaitingRoomActivity::class.java)
                        intent.putExtra("ROOM_CODE", roomCode)
                        startActivity(intent)
                    } else {
                        // --- PERBAIKAN UTAMA DI SINI ---
                        // Kita ambil pesan error asli dari server
                        try {
                            val errorBody = response.errorBody()?.string()
                            Toast.makeText(this@MultiplayerMenuActivity, "Gagal: $errorBody", Toast.LENGTH_LONG).show()
                            // Print ke Logcat juga biar bisa dibaca lengkap
                            println("DEBUG_ERROR: $errorBody")
                        } catch (e: Exception) {
                            Toast.makeText(this@MultiplayerMenuActivity, "Gagal: Error ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                override fun onFailure(call: Call<RoomResponse>, t: Throwable) {
                    Toast.makeText(this@MultiplayerMenuActivity, "Error Koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }

        // --- 2. LOGIKA GABUNG ROOM ---
        btnJoinRoom.setOnClickListener {
            val code = etRoomCode.text.toString().uppercase()
            if (code.isEmpty()) {
                Toast.makeText(this, "Masukkan kode room dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = JoinRoomRequest(code)
            RetrofitClient.instance.joinRoom("Bearer $token", request).enqueue(object : Callback<RoomResponse> {
                override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@MultiplayerMenuActivity, "Berhasil Masuk Room!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@MultiplayerMenuActivity, GameActivity::class.java)
                        intent.putExtra("IS_ONLINE", true)
                        intent.putExtra("ROOM_CODE", code)
                        startActivity(intent)
                    } else {
                        // Tampilkan error asli juga di sini
                        try {
                            val errorBody = response.errorBody()?.string()
                            Toast.makeText(this@MultiplayerMenuActivity, "Gagal Join: $errorBody", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(this@MultiplayerMenuActivity, "Gagal Join: Error ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                override fun onFailure(call: Call<RoomResponse>, t: Throwable) {
                    Toast.makeText(this@MultiplayerMenuActivity, "Error Koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
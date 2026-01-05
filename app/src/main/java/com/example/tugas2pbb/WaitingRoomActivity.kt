package com.example.tugas2pbb

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tugas2pbb.api.RetrofitClient
import com.example.tugas2pbb.api.RoomResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WaitingRoomActivity : AppCompatActivity() {

    private lateinit var tvRoomCode: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnCancel: Button

    private var roomCode: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isPolling = true

    // Tugas berulang untuk cek status room
    private val checkRoomRunnable = object : Runnable {
        override fun run() {
            if (isPolling && roomCode != null) {
                checkRoomStatus()
                // Ulangi lagi dalam 3 detik
                handler.postDelayed(this, 3000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_waiting_room)

        tvRoomCode = findViewById(R.id.tvRoomCode)
        tvStatus = findViewById(R.id.tvStatus)
        btnCancel = findViewById(R.id.btnCancel)

        // Ambil Kode Room dari halaman sebelumnya
        roomCode = intent.getStringExtra("ROOM_CODE")
        tvRoomCode.text = roomCode ?: "???"

        // Tombol Batal
        btnCancel.setOnClickListener {
            isPolling = false
            handler.removeCallbacks(checkRoomRunnable)
            finish() // Kembali ke menu
        }
    }

    override fun onResume() {
        super.onResume()
        // Mulai polling saat layar muncul
        isPolling = true
        checkRoomRunnable.run()
    }

    override fun onPause() {
        super.onPause()
        // Stop polling biar hemat baterai/kuota saat keluar aplikasi
        isPolling = false
        handler.removeCallbacks(checkRoomRunnable)
    }

    private fun checkRoomStatus() {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null) ?: return
        val code = roomCode ?: return

        RetrofitClient.instance.checkRoom("Bearer $token", code).enqueue(object : Callback<RoomResponse> {
            override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                if (response.isSuccessful) {
                    val roomData = response.body()?.data

                    // CEK STATUS: Jika 'playing', berarti Guest sudah masuk!
                    if (roomData?.status == "playing") {
                        tvStatus.text = "Lawan Ditemukan! Memulai Game..."
                        isPolling = false // Stop polling

                        // Pindah ke Game Online (Nanti kita buat OnlineGameActivity)
                        // Untuk sementara kita arahkan ke GameActivity biasa dulu sebagai tes
                        Toast.makeText(this@WaitingRoomActivity, "Game Dimulai!", Toast.LENGTH_SHORT).show()

                        // TODO: Ganti ini ke OnlineGameActivity nanti
                        val intent = Intent(this@WaitingRoomActivity, GameActivity::class.java)
                        intent.putExtra("IS_ONLINE", true)
                        intent.putExtra("ROOM_CODE", code)
                        startActivity(intent)
                        finish()
                    }
                }
            }
            override fun onFailure(call: Call<RoomResponse>, t: Throwable) {
                // Silent fail (biar gak spam toast kalau koneksi putus nyambung)
            }
        })
    }
}
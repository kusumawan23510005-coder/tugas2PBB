package com.example.tugas2pbb

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tugas2pbb.api.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HistoryActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var tvEmpty: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        listView = findViewById(R.id.listViewHistory)
        tvEmpty = findViewById(R.id.tvEmpty)
        progressBar = findViewById(R.id.progressBar)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnClearHistory).setOnClickListener { confirmClearHistory() }

        loadAllHistory()
    }

    private fun loadAllHistory() {
        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE
        listView.visibility = View.GONE

        val combinedList = mutableListOf<HistoryItem>()

        // 1. AMBIL DATA LOKAL DULU (Agar data offline muncul)
        val localHelper = LocalHistoryHelper(this)
        combinedList.addAll(localHelper.getHistory())

        // Cek Token untuk ambil data server
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = "Bearer " + sharedPref.getString("TOKEN", "")

        // Fungsi kecil untuk update UI
        fun updateListUI() {
            progressBar.visibility = View.GONE
            if (combinedList.isEmpty()) {
                tvEmpty.visibility = View.VISIBLE
            } else {
                listView.visibility = View.VISIBLE

                // Urutkan biar yang terbaru (timestamp besar/terakhir dibuat) ada di atas
                // Kita gabungkan dulu lalu sort berdasarkan waktu/id
                // Note: ID lokal pakai timestamp, jadi pasti unik dan urut
                // combinedList.sortByDescending { it.id }

                val adapter = HistoryAdapter(this@HistoryActivity, combinedList)
                listView.adapter = adapter
            }
        }

        // Kalau Token tidak ada (Offline total/Belum Login), tampilkan lokal saja
        if (token == "Bearer null" || token == "Bearer ") {
            updateListUI()
            return
        }

        // 2. AMBIL DATA SERVER (Game & Topup)
        var apiCount = 0
        fun checkApiFinished() {
            apiCount++
            // Tunggu sampai kedua API (Game & Topup) selesai
            if (apiCount >= 2) {
                updateListUI()
            }
        }

        // Panggil API Game (Server)
        RetrofitClient.instance.getGameHistory(token).enqueue(object : Callback<HistoryResponse> {
            override fun onResponse(call: Call<HistoryResponse>, response: Response<HistoryResponse>) {
                response.body()?.data?.let { combinedList.addAll(it) }
                checkApiFinished()
            }
            override fun onFailure(call: Call<HistoryResponse>, t: Throwable) { checkApiFinished() }
        })

        // Panggil API Topup (Server)
        RetrofitClient.instance.getTopupHistory(token).enqueue(object : Callback<HistoryResponse> {
            override fun onResponse(call: Call<HistoryResponse>, response: Response<HistoryResponse>) {
                response.body()?.data?.let { combinedList.addAll(it) }
                checkApiFinished()
            }
            override fun onFailure(call: Call<HistoryResponse>, t: Throwable) { checkApiFinished() }
        })
    }

    private fun confirmClearHistory() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Semua?")
            .setMessage("Semua catatan kemenangan dan quest akan dihapus permanen.")
            .setPositiveButton("Hapus") { _, _ -> executeClearHistory() }
            .setNegativeButton("Batal", null)
            .show()
    }

    // --- INI VERSI YANG BENAR (MENGHAPUS LOKAL & SERVER) ---
    private fun executeClearHistory() {
        // 1. Hapus Penyimpanan HP (Lokal)
        LocalHistoryHelper(this).clearHistory()

        // 2. Hapus Penyimpanan Server
        val token = "Bearer " + getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE).getString("TOKEN", "")
        RetrofitClient.instance.deleteGameHistory(token).enqueue(object : Callback<GeneralResponse> {
            override fun onResponse(call: Call<GeneralResponse>, response: Response<GeneralResponse>) {
                // Sukses hapus di server, tidak perlu toast lagi karena di bawah sudah ada
            }
            override fun onFailure(call: Call<GeneralResponse>, t: Throwable) {
                // Gagal hapus server (mungkin offline), tapi lokal sudah bersih.
            }
        })

        // 3. Update Tampilan
        Toast.makeText(this, "Riwayat Bersih!", Toast.LENGTH_SHORT).show()
        loadAllHistory() // Reload list jadi kosong
    }
}
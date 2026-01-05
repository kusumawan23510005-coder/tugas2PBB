package com.example.tugas2pbb

import android.content.Context
import com.example.tugas2pbb.api.HistoryItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalHistoryHelper(private val context: Context) {
    private val PREF_NAME = "LocalHistoryPrefs"
    private val KEY_DATA = "offline_history_data"
    private val gson = Gson()

    // 1. Ambil Semua History dari Memori HP
    fun getHistory(): MutableList<HistoryItem> {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val jsonString = sharedPref.getString(KEY_DATA, null)

        return if (jsonString != null) {
            val type = object : TypeToken<MutableList<HistoryItem>>() {}.type
            gson.fromJson(jsonString, type)
        } else {
            mutableListOf()
        }
    }

    // 2. Simpan 1 History Baru (Menimpa/Menambah)
    fun addHistory(item: HistoryItem) {
        val currentList = getHistory()
        // Tambahkan data baru di urutan paling atas (index 0)
        currentList.add(0, item)

        // Simpan balik ke SharedPref sebagai teks JSON
        val jsonString = gson.toJson(currentList)
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString(KEY_DATA, jsonString)
            apply()
        }
    }

    // 3. Bersihkan History Lokal (Saat user tekan tombol hapus)
    fun clearHistory() {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            clear()
            apply()
        }
    }
}
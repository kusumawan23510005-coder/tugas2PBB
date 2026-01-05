package com.example.tugas2pbb

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.tugas2pbb.api.HistoryItem

class HistoryAdapter(context: Context, private val historyList: List<HistoryItem>) :
    ArrayAdapter<HistoryItem>(context, 0, historyList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false)
        val item = getItem(position) ?: return view

        val text1 = view.findViewById<TextView>(android.R.id.text1)
        val text2 = view.findViewById<TextView>(android.R.id.text2)

        // LOGIKA PINTAR: Cek apakah ini Game atau Quest?

        // 1. Jika ada 'result', berarti ini MATCH GAME
        if (item.result != null) {
            val status = if (item.result == "win") "MENANG" else if (item.result == "lose") "KALAH" else "SERI"
            val color = if (item.result == "win") "#4CAF50" else "#F44336" // Hijau/Merah

            text1.text = "🎮 $status (${item.desc})"
            text1.setTextColor(Color.parseColor(color))

            text2.text = "XP Didapat: ${item.xp_change} | ${item.created_at}"
        }
        // 2. Jika ada 'method', berarti ini QUEST/TOPUP
        else if (item.method != null) {
            text1.text = "🏆 QUEST / BONUS (${item.description})"
            text1.setTextColor(Color.parseColor("#FFD700")) // Warna Emas

            text2.text = "Hadiah: +${item.amount} XP | ${item.created_at}"
        }

        // Styling tambahan biar teks bawah putih/terbaca di background gelap
        text2.setTextColor(Color.LTGRAY)

        return view
    }
}
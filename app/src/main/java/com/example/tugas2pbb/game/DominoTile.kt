package com.example.tugas2pbb.game

data class DominoTile(
    val top: Int,
    val bottom: Int
) {
    // Fungsi untuk memutar kartu (jika perlu dicocokkan ujungnya)
    fun flip(): DominoTile {
        return DominoTile(bottom, top)
    }

    // Untuk menampilkan teks di Logcat (Debugging)
    override fun toString(): String {
        return "[$top|$bottom]"
    }
}
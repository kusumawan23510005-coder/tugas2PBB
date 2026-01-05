package com.example.tugas2pbb.api

// --- 1. OTENTIKASI ---
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val message: String, val token: String?, val user: UserData?)
data class RegisterRequest(val name: String, val email: String, val password: String)
data class RegisterResponse(val message: String, val user: UserData?)

// --- 2. DATA USER (XP PROFILE) ---
data class UserData(val id: Int, val name: String, val email: String, val balance: Int)

// --- 3. GAME RESULT ---
data class GameResultRequest(val result: String) // "win", "lose", "draw"

data class GameResultResponse(
    val message: String,
    val current_xp: Int
)

// --- 4. HISTORY (GABUNGAN GAME & TOPUP) ---
data class HistoryResponse(
    val success: Boolean?, // Tambahan success (optional biar aman)
    val message: String,
    val data: List<HistoryItem>
)

data class HistoryItem(
    val id: Int,
    val user_id: Int,

    // KITA GABUNGKAN FIELD DARI KEDUA TABEL (Nullable semua)
    // Supaya model ini "sakti" bisa dipakai untuk response Topup maupun Game

    // Versi TopupHistory
    val amount: Int?,
    val method: String?,
    val description: String?,

    // Versi MatchHistory
    val xp_change: Int?,
    val result: String?,
    val desc: String?,

    val created_at: String
)

data class GeneralResponse(val message: String)

// --- 5. MULTIPLAYER ROOM ---
data class RoomResponse(
    val success: Boolean,
    val message: String?,
    val data: RoomData?
)

data class RoomData(
    val id: Int,
    val room_code: String,
    val host_id: Int,
    val guest_id: Int?,
    val status: String,
    val current_turn_id: Int?,
    val board_cards: List<DominoCard>?,
    val host_hand: List<DominoCard>?,
    val guest_hand: List<DominoCard>?,

    // PENTING: Pemenang Game Online
    val winner_id: Int? = null
)

data class DominoCard(
    val top: Int,
    val bottom: Int
)

data class JoinRoomRequest(val room_code: String)
data class PlayCardRequest(val card_index: Int, val side: String)
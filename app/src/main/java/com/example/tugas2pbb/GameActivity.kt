package com.example.tugas2pbb

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// Import Engine Offline
import com.example.tugas2pbb.game.DominoEngine
// Import API Models & Client
import com.example.tugas2pbb.api.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GameActivity : AppCompatActivity() {

    // --- KOMPONEN UI UTAMA ---
    private lateinit var layoutBotHand: LinearLayout
    private lateinit var layoutTable: LinearLayout
    private lateinit var layoutPlayerHand: LinearLayout
    private lateinit var tvStatus: TextView
    private lateinit var btnPass: Button
    private lateinit var scrollTable: HorizontalScrollView

    // --- VARIABEL OFFLINE ---
    private val engine = DominoEngine()
    private var consecutivePassCount = 0

    // --- VARIABEL ONLINE ---
    private var isOnlineMode = false
    private var roomCode: String? = null
    private var myUserId: Int = 0
    private var isGameFinished = false

    private val handler = Handler(Looper.getMainLooper())
    private val pollGameRunnable = object : Runnable {
        override fun run() {
            if (isOnlineMode && !isGameFinished) {
                fetchGameState()
                handler.postDelayed(this, 2000) // Polling tiap 2 detik
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        layoutBotHand = findViewById(R.id.layoutBotHand)
        layoutTable = findViewById(R.id.layoutTable)
        layoutPlayerHand = findViewById(R.id.layoutPlayerHand)
        tvStatus = findViewById(R.id.tvStatus)
        btnPass = findViewById(R.id.btnPass)
        scrollTable = findViewById(R.id.scrollTable)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        isOnlineMode = intent.getBooleanExtra("IS_ONLINE", false)
        roomCode = intent.getStringExtra("ROOM_CODE")

        if (isOnlineMode) {
            tvStatus.text = "Menghubungkan ke Room $roomCode..."
            btnPass.isEnabled = false
            fetchMyProfile()
        } else {
            startGameOffline()
        }

        btnPass.setOnClickListener {
            if (isOnlineMode) {
                passTurnOnline()
            } else {
                if (!isGameFinished) {
                    Toast.makeText(this, "Anda Lewat", Toast.LENGTH_SHORT).show()
                    consecutivePassCount++
                    if (consecutivePassCount >= 2) {
                        handleGameBlocked()
                    } else {
                        botTurn()
                    }
                }
            }
        }
    }

    // ==========================================
    // AUTO SCROLL LOGIC
    // ==========================================
    private fun autoScrollTable(isRightSide: Boolean) {
        scrollTable.post {
            if (isRightSide) {
                scrollTable.fullScroll(HorizontalScrollView.FOCUS_RIGHT)
            } else {
                scrollTable.fullScroll(HorizontalScrollView.FOCUS_LEFT)
            }
        }
    }

    // ==========================================
    // RENDERING KARTU
    // ==========================================
    private fun renderCard(
        parentLayout: LinearLayout,
        top: Int,
        bottom: Int,
        isFaceDown: Boolean = false,
        onClick: (() -> Unit)? = null
    ) {
        val cardView = layoutInflater.inflate(R.layout.item_domino_card, parentLayout, false)
        val imgTop = cardView.findViewById<android.widget.ImageView>(R.id.imgTop)
        val imgBottom = cardView.findViewById<android.widget.ImageView>(R.id.imgBottom)
        val container = cardView.findViewById<LinearLayout>(R.id.cardContainer)

        if (isFaceDown) {
            imgTop.setImageResource(0)
            imgBottom.setImageResource(0)
            container.setBackgroundResource(R.drawable.bg_cyber_tile)
            container.alpha = 0.5f
        } else {
            container.alpha = 1.0f
            imgTop.setImageResource(getDrawableId(top))
            imgBottom.setImageResource(getDrawableId(bottom))
        }

        if (onClick != null) {
            cardView.setOnClickListener { onClick() }
        }
        parentLayout.addView(cardView)
    }

    private fun getDrawableId(value: Int): Int {
        return when (value) {
            0 -> R.drawable.p0
            1 -> R.drawable.p1
            2 -> R.drawable.p2
            3 -> R.drawable.p3
            4 -> R.drawable.p4
            5 -> R.drawable.p5
            6 -> R.drawable.p6
            else -> R.drawable.p0
        }
    }

    // ==========================================
    // LOGIKA ONLINE
    // ==========================================

    private fun fetchMyProfile() {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null) ?: return

        RetrofitClient.instance.getUser("Bearer $token").enqueue(object : Callback<UserData> {
            override fun onResponse(call: Call<UserData>, response: Response<UserData>) {
                if (response.isSuccessful) {
                    myUserId = response.body()?.id ?: 0
                    handler.post(pollGameRunnable)
                }
            }
            override fun onFailure(call: Call<UserData>, t: Throwable) {
                tvStatus.text = "Gagal memuat profil"
            }
        })
    }

    private fun fetchGameState() {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null) ?: return
        val code = roomCode ?: return

        RetrofitClient.instance.getGameState("Bearer $token", code).enqueue(object : Callback<RoomResponse> {
            override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                if (response.isSuccessful) {
                    val room = response.body()?.data
                    if (room != null) {
                        renderOnlineUI(room)
                    }
                }
            }
            override fun onFailure(call: Call<RoomResponse>, t: Throwable) {}
        })
    }

    private fun renderOnlineUI(room: RoomData) {
        layoutPlayerHand.removeAllViews()
        layoutBotHand.removeAllViews()
        layoutTable.removeAllViews()

        val isHost = (room.host_id == myUserId)
        val myHand = if (isHost) room.host_hand else room.guest_hand
        val opponentHand = if (isHost) room.guest_hand else room.host_hand
        val boardCards = room.board_cards ?: emptyList()
        val isMyTurn = (room.current_turn_id == myUserId)

        // 1. Update Status
        if (isMyTurn) {
            tvStatus.text = "🎮 GILIRAN ANDA!"
            tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_dark))
            btnPass.isEnabled = true
        } else {
            tvStatus.text = "⏳ Menunggu Lawan..."
            tvStatus.setTextColor(resources.getColor(android.R.color.darker_gray))
            btnPass.isEnabled = false
        }

        // 2. Render Kartu
        if (myHand != null) {
            for ((index, card) in myHand.withIndex()) {
                renderCard(layoutPlayerHand, card.top, card.bottom) {
                    if (isMyTurn) playCardOnline(index) // Klik untuk jalan
                    else Toast.makeText(this, "Bukan giliranmu!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        if (opponentHand != null) {
            for (card in opponentHand) {
                renderCard(layoutBotHand, 0, 0, isFaceDown = true)
            }
        }
        for (card in boardCards) {
            renderCard(layoutTable, card.top, card.bottom)
        }

        // 3. Cek Game Over (Dari Server)
        if (room.winner_id != null) {
            handler.removeCallbacks(pollGameRunnable) // STOP POLLING
            isGameFinished = true

            val resultKey = if (room.winner_id == myUserId) "win" else if (room.winner_id == 0) "draw" else "lose"

            if (resultKey == "win") {
                Toast.makeText(this, "🎉 ANDA MENANG! (+100 XP)", Toast.LENGTH_LONG).show()
            } else if (resultKey == "draw") {
                Toast.makeText(this, "🤝 SERI / DRAW!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "😭 ANDA KALAH!", Toast.LENGTH_LONG).show()
            }

            // SIMPAN HISTORY ONLINE KE HP (Biar XP di Menu Utama nambah)
            saveOnlineHistoryToLocal(resultKey)

            handler.postDelayed({ finish() }, 4000)
            return
        }
    }

    // --- LOGIKA JALAN KARTU ONLINE (SMART MOVE) ---

    // 1. Coba Taruh KANAN dulu
    private fun playCardOnline(index: Int) {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null) ?: return
        val code = roomCode ?: return

        btnPass.isEnabled = false

        val request = PlayCardRequest(index, "right")

        RetrofitClient.instance.playCardOnline("Bearer $token", code, request).enqueue(object : Callback<RoomResponse> {
            override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                if (response.isSuccessful) {
                    // SUKSES DI KANAN
                    Toast.makeText(this@GameActivity, "Jalan (Kanan)", Toast.LENGTH_SHORT).show()
                    fetchGameState() // Refresh Langsung
                    autoScrollTable(isRightSide = true)
                } else {
                    // GAGAL DI KANAN -> COBA KIRI OTOMATIS
                    playCardOnlineRetryLeft(index)
                }
            }
            override fun onFailure(call: Call<RoomResponse>, t: Throwable) { btnPass.isEnabled = true }
        })
    }

    // 2. Coba Taruh KIRI (Plan B)
    private fun playCardOnlineRetryLeft(index: Int) {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null) ?: return
        val code = roomCode ?: return

        val request = PlayCardRequest(index, "left")

        RetrofitClient.instance.playCardOnline("Bearer $token", code, request).enqueue(object : Callback<RoomResponse> {
            override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                if (response.isSuccessful) {
                    // SUKSES DI KIRI
                    Toast.makeText(this@GameActivity, "Jalan (Kiri)", Toast.LENGTH_SHORT).show()
                    fetchGameState() // Refresh Langsung
                    autoScrollTable(isRightSide = false)
                } else {
                    // GAGAL KIRI & KANAN -> EMANG GAK COCOK
                    Toast.makeText(this@GameActivity, "Kartu tidak cocok!", Toast.LENGTH_SHORT).show()
                    fetchGameState() // Refresh biar tombol pass benar
                }
            }
            override fun onFailure(call: Call<RoomResponse>, t: Throwable) { btnPass.isEnabled = true }
        })
    }

    private fun passTurnOnline() {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null) ?: return
        val code = roomCode ?: return

        RetrofitClient.instance.passTurn("Bearer $token", code).enqueue(object : Callback<RoomResponse> {
            override fun onResponse(call: Call<RoomResponse>, response: Response<RoomResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@GameActivity, "Anda Pass", Toast.LENGTH_SHORT).show()
                    fetchGameState() // Refresh Langsung
                } else {
                    Toast.makeText(this@GameActivity, "Gagal Pass", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<RoomResponse>, t: Throwable) {}
        })
    }

    // --- FUNGSI TAMBAHAN: Simpan Hasil Online ke Lokal (Biar XP Nambah) ---
    private fun saveOnlineHistoryToLocal(result: String) {
        val xpChange = if (result == "win") 100 else if (result == "lose") 10 else 25
        val desc = "Ranked Match (Online)"

        try {
            val historyItem = HistoryItem(
                id = (System.currentTimeMillis() / 1000).toInt(),
                user_id = myUserId,
                amount = null,
                xp_change = xpChange,
                method = null,
                result = result,
                description = null,
                desc = desc,
                created_at = "Baru saja (Online)"
            )
            // Simpan ke List History
            LocalHistoryHelper(this).addHistory(historyItem)
            // Update Saldo XP di HP
            updateLocalUserBalance(xpChange)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ==========================================
    // LOGIKA OFFLINE
    // ==========================================
    private fun startGameOffline() {
        engine.generateDeck()
        engine.shuffleAndDeal()
        updateUIOffline(isRightSide = true)
        tvStatus.text = "🎮 Mode: vs Komputer"
    }

    private fun updateUIOffline(isRightSide: Boolean = true) {
        layoutPlayerHand.removeAllViews()
        layoutBotHand.removeAllViews()
        layoutTable.removeAllViews()

        for ((index, card) in engine.playerHand.withIndex()) {
            renderCard(layoutPlayerHand, card.top, card.bottom) {
                if (!isGameFinished && engine.isValidMove(card)) {
                    val prevRight = engine.rightEnd
                    engine.playCard(engine.playerHand, index)
                    consecutivePassCount = 0

                    val movedRight = (card.top == prevRight || card.bottom == prevRight)
                    updateUIOffline(isRightSide = movedRight)

                    Handler(Looper.getMainLooper()).postDelayed({ botTurn() }, 1000)
                } else if (!isGameFinished) {
                    Toast.makeText(this, "Kartu tidak cocok!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        for (card in engine.botHand) { renderCard(layoutBotHand, 0, 0, isFaceDown = true) }
        for (card in engine.tableCards) { renderCard(layoutTable, card.top, card.bottom) }

        autoScrollTable(isRightSide)
        checkWinConditionOffline()
    }

    private fun botTurn() {
        if (isGameFinished) return
        val botMoveIndex = engine.getBotMoveIndex()

        if (botMoveIndex != -1) {
            engine.playCard(engine.botHand, botMoveIndex)
            consecutivePassCount = 0
            updateUIOffline(isRightSide = true)
            checkWinConditionOffline()
        } else {
            Toast.makeText(this, "Bot Lewat", Toast.LENGTH_SHORT).show()
            consecutivePassCount++
            if (consecutivePassCount >= 2) handleGameBlocked()
        }
    }

    private fun checkWinConditionOffline() {
        if (isGameFinished) return
        var resultString = ""
        if (engine.playerHand.isEmpty()) {
            isGameFinished = true
            resultString = "win"
            tvStatus.text = "MENANG! (+100 XP)"
            sendResultToServer(resultString)
        } else if (engine.botHand.isEmpty()) {
            isGameFinished = true
            resultString = "lose"
            tvStatus.text = "KALAH! (+10 XP)"
            sendResultToServer(resultString)
        }
    }

    private fun handleGameBlocked() {
        isGameFinished = true
        var playerDots = 0
        for (card in engine.playerHand) { playerDots += (card.top + card.bottom) }
        var botDots = 0
        for (card in engine.botHand) { botDots += (card.top + card.bottom) }

        var resultString = ""
        if (playerDots < botDots) {
            resultString = "win"
            tvStatus.text = "GAME BERAKHIR: ANDA MENANG"
        } else if (playerDots > botDots) {
            resultString = "lose"
            tvStatus.text = "GAME BERAKHIR: ANDA KALAH"
        } else {
            resultString = "draw"
            tvStatus.text = "SERI!"
        }
        sendResultToServer(if (resultString == "draw") "win" else resultString)
    }

    // Logika Simpan Hasil Offline
    private fun sendResultToServer(result: String) {
        val xpChange = when (result) {
            "win" -> 100
            "lose" -> 10
            else -> 25
        }
        val desc = when (result) {
            "win" -> "Menang VS Bot (Offline)"
            "lose" -> "Kalah VS Bot (Offline)"
            else -> "Seri VS Bot (Offline)"
        }

        try {
            val offlineItem = HistoryItem(
                id = (System.currentTimeMillis() / 1000).toInt(),
                user_id = myUserId,
                amount = null,
                xp_change = xpChange,
                method = null,
                result = result,
                description = null,
                desc = desc,
                created_at = "Baru saja"
            )
            val localHelper = LocalHistoryHelper(this)
            localHelper.addHistory(offlineItem)
            updateLocalUserBalance(xpChange) // Update Saldo

            Toast.makeText(this, "Data tersimpan di HP", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", null)

        if (token != null) {
            val request = GameResultRequest(result)
            RetrofitClient.instance.submitGameResult("Bearer $token", request).enqueue(object : Callback<GameResultResponse> {
                override fun onResponse(call: Call<GameResultResponse>, response: Response<GameResultResponse>) {}
                override fun onFailure(call: Call<GameResultResponse>, t: Throwable) {}
            })
        }

        Handler(Looper.getMainLooper()).postDelayed({ finish() }, 3000)
    }

    private fun updateLocalUserBalance(addXp: Int) {
        val sharedPref = getSharedPreferences("MyAppsPrefs", Context.MODE_PRIVATE)
        val gson = com.google.gson.Gson()
        val userJson = sharedPref.getString("USER", null)

        if (userJson != null) {
            try {
                val user = gson.fromJson(userJson, UserData::class.java)
                val newBalance = user.balance + addXp
                val newUser = user.copy(balance = newBalance)
                val newUserJson = gson.toJson(newUser)
                with(sharedPref.edit()) {
                    putString("USER", newUserJson)
                    apply()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(pollGameRunnable)
    }
}
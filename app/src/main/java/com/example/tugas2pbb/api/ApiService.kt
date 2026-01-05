package com.example.tugas2pbb.api

import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // --- AUTH ---
    @POST("login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("register")
    fun register(@Body request: RegisterRequest): Call<RegisterResponse>

    // PENTING: Logout butuh Token, jadi harus ada @Header Authorization
    @POST("logout")
    fun logout(@Header("Authorization") token: String): Call<GeneralResponse>

    @GET("profile")
    fun getUser(@Header("Authorization") token: String): Call<UserData>

    // --- GAMEPLAY & RESULT ---
    @POST("game/result")
    fun submitGameResult(
        @Header("Authorization") token: String,
        @Body request: GameResultRequest
    ): Call<GameResultResponse>

    // --- HISTORY ---
    // 1. History Pertandingan (VS Bot)
    @GET("history/game")
    fun getGameHistory(@Header("Authorization") token: String): Call<HistoryResponse>

    // 2. History Quest/Topup (Pendapatan XP lain)
    @GET("history/topup")
    fun getTopupHistory(@Header("Authorization") token: String): Call<HistoryResponse>

    @DELETE("history")
    fun deleteGameHistory(@Header("Authorization") token: String): Call<GeneralResponse>

    // --- MULTIPLAYER ROOMS (Tetap Sama) ---
    @POST("rooms/create")
    fun createRoom(@Header("Authorization") token: String): Call<RoomResponse>

    @POST("rooms/join")
    fun joinRoom(@Header("Authorization") token: String, @Body request: JoinRoomRequest): Call<RoomResponse>

    @GET("rooms/{code}")
    fun checkRoom(@Header("Authorization") token: String, @Path("code") code: String): Call<RoomResponse>

    @GET("rooms/{code}/state")
    fun getGameState(@Header("Authorization") token: String, @Path("code") code: String): Call<RoomResponse>

    @POST("rooms/{code}/play")
    fun playCardOnline(
        @Header("Authorization") token: String,
        @Path("code") code: String,
        @Body request: PlayCardRequest
    ): Call<RoomResponse>

    @POST("rooms/{code}/pass")
    fun passTurn(
        @Header("Authorization") token: String,
        @Path("code") roomCode: String
    ): Call<RoomResponse>
}
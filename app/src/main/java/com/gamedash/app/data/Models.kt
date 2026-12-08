package com.gamedash.app.data

import com.gamedash.app.performance.PerformanceMode

data class GameProfile(
    val doNotDisturb: Boolean = true,
    val showOverlay: Boolean = true,
    val performanceMode: PerformanceMode = PerformanceMode.BALANCED,
)

data class Game(
    val packageName: String,
    val name: String,
    val lastPlayed: String,
    val totalMinutes: Int,
    val avgFps: Int,
    val profile: GameProfile = GameProfile(),
)

data class LiveStats(
    val fps: Int,
    val frameTimeMs: Float,
    val cpuPercent: Int,
    val gpuPercent: Int,
    val batteryPercent: Int,
    val tempC: Float,
)

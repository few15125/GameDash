package com.gamedash.app.data

import kotlin.math.sin
import kotlin.random.Random

/** Data contoh untuk Fase 2. Akan diganti pembaca statistik nyata (root) di Fase 4. */
object DummyData {
    val games = listOf(
        Game("com.miHoYo.GenshinImpact", "Genshin Impact", "Hari ini", 5120, 58),
        Game("com.mobile.legends", "Mobile Legends", "Kemarin", 12430, 60),
        Game("com.tencent.ig", "PUBG Mobile", "3 hari lalu", 3980, 57),
        Game("com.activision.callofduty.shooter", "Call of Duty: Mobile", "Minggu lalu", 1860, 59),
    )

    val liveStats = LiveStats(
        fps = 60,
        frameTimeMs = 16.7f,
        cpuPercent = 42,
        gpuPercent = 61,
        batteryPercent = 76,
        tempC = 39.4f,
    )

    fun statsFor(game: Game) = LiveStats(
        fps = game.avgFps,
        frameTimeMs = 1000f / game.avgFps,
        cpuPercent = 38 + game.avgFps % 17,
        gpuPercent = 52 + game.avgFps % 23,
        batteryPercent = 76,
        tempC = 38.5f + (game.avgFps % 5),
    )

    fun fpsSamples(seed: String, count: Int = 60): List<Int> {
        val random = Random(seed.hashCode())
        return List(count) { i ->
            (58 + 6 * sin(i / 4.0) + random.nextInt(-6, 3)).toInt().coerceIn(20, 120)
        }
    }
}

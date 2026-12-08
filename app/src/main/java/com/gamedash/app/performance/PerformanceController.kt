package com.gamedash.app.performance

enum class PerformanceMode(val label: String) {
    POWER_SAVE("Hemat"),
    BALANCED("Seimbang"),
    PERFORMANCE("Performa"),
}

/**
 * Placeholder Fase 5. Implementasi nyata (root: governor, frekuensi, cpuset, refresh rate)
 * akan menggantikan [NoOpPerformanceController] tanpa mengubah UI.
 */
interface PerformanceController {
    val isAvailable: Boolean
    suspend fun apply(packageName: String, mode: PerformanceMode): Result<Unit>
    suspend fun restore(packageName: String): Result<Unit>
}

class NoOpPerformanceController : PerformanceController {
    override val isAvailable: Boolean = false

    override suspend fun apply(packageName: String, mode: PerformanceMode): Result<Unit> =
        Result.failure<Unit>(UnsupportedOperationException("Belum diimplementasikan"))

    override suspend fun restore(packageName: String): Result<Unit> = Result.success(Unit)
}

package com.gamedash.app.data

import android.os.Build
import java.io.File
import java.util.Locale

/** Informasi dasar perangkat. Tidak membutuhkan permission atau root. */
data class DeviceInfo(
    val model: String,
    val soc: String,
    val androidVersion: String,
    val kernel: String,
    val architecture: String,
) {
    companion object {
        private const val UNKNOWN = "Tidak diketahui"

        fun read(): DeviceInfo = DeviceInfo(
            model = readModel(),
            soc = readSoc(),
            androidVersion = "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
            kernel = System.getProperty("os.version")?.takeIf { it.isNotBlank() } ?: UNKNOWN,
            architecture = Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { UNKNOWN },
        )

        private fun readModel(): String {
            val maker = Build.MANUFACTURER.orEmpty().trim()
            val model = Build.MODEL.orEmpty().trim()
            return when {
                model.isEmpty() -> maker.ifEmpty { UNKNOWN }
                maker.isEmpty() || model.startsWith(maker, ignoreCase = true) -> model
                else -> "${maker.replaceFirstChar { it.titlecase(Locale.ROOT) }} $model"
            }
        }

        private fun readSoc(): String {
            // Android 12+ menyediakan nama SoC secara resmi.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val maker = Build.SOC_MANUFACTURER
                val model = Build.SOC_MODEL
                if (isValid(model)) {
                    return if (isValid(maker) && !model.startsWith(maker, ignoreCase = true)) {
                        "$maker $model"
                    } else {
                        model
                    }
                }
            }
            // Android 11 ke bawah: coba /proc/cpuinfo, lalu Build.HARDWARE.
            cpuInfoHardware()?.let { return it }
            return Build.HARDWARE.takeIf { isValid(it) } ?: UNKNOWN
        }

        private fun isValid(value: String?): Boolean =
            !value.isNullOrBlank() && !value.equals("unknown", ignoreCase = true)

        private fun cpuInfoHardware(): String? = try {
            File("/proc/cpuinfo").useLines { lines ->
                lines
                    .firstOrNull { it.startsWith("Hardware", ignoreCase = true) }
                    ?.substringAfter(":")
                    ?.trim()
                    ?.takeIf { isValid(it) }
            }
        } catch (_: Exception) {
            null
        }
    }
}
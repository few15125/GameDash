package com.gamedash.app.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.gamedash.app.data.DummyData
import com.gamedash.app.data.Game
import com.gamedash.app.data.GameProfile
import com.gamedash.app.performance.PerformanceMode
import com.gamedash.app.ui.components.SectionCard
import com.gamedash.app.ui.components.StatsGrid
import com.gamedash.app.ui.components.SwitchRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    game: Game,
    onBack: () -> Unit,
    onProfileChange: (GameProfile) -> Unit,
) {
    val samples = remember(game.packageName) { DummyData.fpsSamples(game.packageName) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(game.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionCard("Statistik sesi terakhir") {
                    StatsGrid(DummyData.statsFor(game))
                }
            }
            item {
                SectionCard("Grafik FPS") {
                    FpsChart(samples)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Min ${samples.min()}", style = MaterialTheme.typography.labelMedium)
                        Text("Rata-rata ${samples.average().toInt()}", style = MaterialTheme.typography.labelMedium)
                        Text("Maks ${samples.max()}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            item {
                SectionCard("Profil game") {
                    SwitchRow(
                        title = "Jangan Ganggu",
                        description = "Blokir notifikasi saat bermain",
                        checked = game.profile.doNotDisturb,
                        onCheckedChange = { onProfileChange(game.profile.copy(doNotDisturb = it)) },
                    )
                    SwitchRow(
                        title = "Tampilkan overlay",
                        description = "Bubble dashboard di atas game",
                        checked = game.profile.showOverlay,
                        onCheckedChange = { onProfileChange(game.profile.copy(showOverlay = it)) },
                    )
                    Text("Mode performa", style = MaterialTheme.typography.labelLarge)
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        val modes = PerformanceMode.entries
                        modes.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = game.profile.performanceMode == mode,
                                onClick = { onProfileChange(game.profile.copy(performanceMode = mode)) },
                                shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                enabled = false,
                                label = { Text(mode.label) },
                            )
                        }
                    }
                    Text(
                        "Segera hadir. Kontrol performa diaktifkan setelah fitur inti selesai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FpsChart(samples: List<Int>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier = modifier.fillMaxWidth().height(140.dp)) {
        if (samples.size < 2) return@Canvas
        val maxValue = 120f
        listOf(30, 60, 90, 120).forEach { v ->
            val y = size.height - (v / maxValue) * size.height
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        val path = Path()
        samples.forEachIndexed { i, v ->
            val x = i * size.width / (samples.size - 1)
            val y = size.height - (v / maxValue) * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

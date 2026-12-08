package com.gamedash.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

object FloatingNavBarDefaults {
    /** Tinggi total bar (item 52dp + padding 5dp atas/bawah). */
    val Height = 62.dp

    /** Jarak bar dari tepi bawah (di atas area navigation bar sistem). */
    val BottomMargin = 16.dp

    internal val ItemHeight = 52.dp
}

data class FloatingNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * Bar navigasi melayang berbentuk pil:
 * - item aktif: ikon terisi + label di dalam pil indikator
 * - item tidak aktif: hanya ikon outline
 * - indikator bergeser halus (spring) mengikuti item aktif, lebar bar ikut menyesuaikan
 */
@Composable
fun FloatingNavBar(
    items: List<FloatingNavItem>,
    selectedRoute: String?,
    onItemClick: (FloatingNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }

    // Posisi & lebar tiap item (px) relatif terhadap Row.
    val lefts = remember(items.size) { mutableStateListOf<Float>().apply { repeat(items.size) { add(0f) } } }
    val widths = remember(items.size) { mutableStateListOf<Float>().apply { repeat(items.size) { add(0f) } } }

    // Hindari animasi "tumbuh dari nol" saat pertama kali diukur.
    val measured = widths.isNotEmpty() && widths.all { it > 0f }
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(measured) { if (measured) ready = true }

    val spec = if (ready) {
        spring<Float>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
    } else {
        snap()
    }
    val targetLeft = if (selectedIndex >= 0) lefts[selectedIndex] else 0f
    val targetWidth = if (selectedIndex >= 0) widths[selectedIndex] else 0f
    val indicatorLeft by animateFloatAsState(targetLeft, spec, label = "indicatorLeft")
    val indicatorWidth by animateFloatAsState(targetWidth, spec, label = "indicatorWidth")

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Box(Modifier.padding(5.dp)) {
            if (selectedIndex >= 0 && indicatorWidth > 0f) {
                Box(
                    Modifier
                        .offset { IntOffset(indicatorLeft.roundToInt(), 0) }
                        .width(with(density) { indicatorWidth.toDp() })
                        .height(FloatingNavBarDefaults.ItemHeight)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                items.forEachIndexed { index, item ->
                    NavBarEntry(
                        item = item,
                        selected = index == selectedIndex,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.onGloballyPositioned {
                            lefts[index] = it.positionInParent().x
                            widths[index] = it.size.width.toFloat()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun NavBarEntry(
    item: FloatingNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "navContentColor",
    )
    Row(
        modifier = modifier
            .height(FloatingNavBarDefaults.ItemHeight)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = if (selected) null else item.label,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally(),
        ) {
            Text(
                text = item.label,
                modifier = Modifier.padding(start = 8.dp),
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

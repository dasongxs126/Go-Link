package com.da.golink.shared.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import kotlinx.coroutines.launch

internal val Ink = Color(0xFF141413)
internal val Snow = Color(0xFFFAF9F6)
internal val Amber = Color(0xFFFFB351)
internal val Panel = RoundedCornerShape(22.dp)

/** 用明暗中性色承托照片，琥珀色只标注可交互状态。 */
@Composable
internal fun LinkTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(
        primary = Amber, onPrimary = Ink, background = Color(0xFF101010),
        onBackground = Snow, surface = Color(0xFF232322), onSurface = Snow,
        onSurfaceVariant = Color(0xFFBDBBB6), surfaceVariant = Color(0xFF333331),
        primaryContainer = Color(0xFF49341E), onPrimaryContainer = Amber,
        surfaceContainer = Color(0xFF292927), surfaceContainerHigh = Color(0xFF323230),
        surfaceContainerHighest = Color(0xFF3D3C39), surfaceTint = Color.Transparent,
        outline = Color(0xFF93928E), outlineVariant = Color(0xFF41413E),
    ) else lightColorScheme(
        primary = Color(0xFF934700), onPrimary = Snow, background = Color(0xFFF1F0EC),
        onBackground = Ink, surface = Snow, onSurface = Ink,
        onSurfaceVariant = Color(0xFF625F59), surfaceVariant = Color(0xFFE5E3DD),
        primaryContainer = Color(0xFFFFE6C2), onPrimaryContainer = Color(0xFF783900),
        surfaceContainer = Snow, surfaceContainerHigh = Snow,
        surfaceContainerHighest = Color(0xFFE0DFDA), surfaceTint = Color.Transparent,
        outline = Color(0xFF797670), outlineVariant = Color(0xFFD9D7D0),
    )
    MaterialTheme(colorScheme = colors) {
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
}

/** 顶缘接光、下缘收暗的半透亚克力面板。 */
@Composable
internal fun Modifier.acrylic(shape: Shape = Panel): Modifier {
    val surface = MaterialTheme.colorScheme.surface
    val dark = surface.luminance() < 0.5f
    val highlight = Snow.copy(alpha = if (dark) 0.15f else 0.85f)
    val edge = if (dark) Snow.copy(alpha = 0.04f) else Ink.copy(alpha = 0.08f)
    return clip(shape)
        .background(Brush.verticalGradient(listOf(surface.copy(alpha = 0.96f), surface.copy(alpha = 0.66f))))
        .border(1.dp, Brush.verticalGradient(listOf(highlight, edge)), shape)
}

/** 玻璃层单独采样背景，使上层文字和图标保持锐利。 */
@Composable
internal fun Glass(haze: HazeState, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val style = remember {
        GlassStyle {
            fallbackColor(Ink.copy(alpha = 0.88f))
            shape(RoundedCornerShape(34.dp))
            tint(Ink.copy(alpha = 0.52f))
            rimHighlight(intensity = 0.55f, width = 1.dp, sides = 0.55f)
        }
    }
    Box(modifier.clip(RoundedCornerShape(34.dp)).background(Ink.copy(alpha = 0.36f))) {
        Box(Modifier.matchParentSize().hazeGlass(input = HazeInput.Sources(haze), style = style))
        CompositionLocalProvider(LocalContentColor provides Snow) { content() }
    }
}

/** 紧凑的单选控件，窄屏允许横向滚动。 */
@Composable
internal fun Choices(items: List<String>, value: String, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.horizontalScroll(rememberScrollState()).clip(CircleShape)
            .background(colors.surfaceVariant).padding(3.dp),
    ) {
        items.forEach { label ->
            val active = value == label
            val fill by animateColorAsState(
                if (active) colors.surface else Color.Transparent, tween(180), label = "分段选中背景",
            )
            val text by animateColorAsState(
                if (active) colors.onSurface else colors.onSurfaceVariant, tween(180), label = "分段文字",
            )
            val marker by animateFloatAsState(if (active) 1f else 0f, tween(160), label = "刻度显隐")
            Box(
                Modifier.clip(CircleShape).background(fill)
                    .semantics { selected = active }.clickable { onSelect(label) }
                    .heightIn(min = 44.dp).padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = text,
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                    .size(12.dp, 2.dp).alpha(marker).background(Amber, CircleShape))
            }
        }
    }
}

/** 统一底部面板的拖动和退出行为，按钮操作在收起后执行。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LinkSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.(close: (() -> Unit) -> Unit) -> Unit) {
    val state = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = state, sheetMaxWidth = 500.dp,
        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = Ink.copy(alpha = 0.48f),
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content { action ->
                scope.launch {
                    state.hide()
                    if (!state.isVisible) {
                        onDismiss()
                        action()
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun GlassPreview() {
    LinkTheme(false) {
        Glass(dev.chrisbanes.haze.rememberHazeState()) {
            Choices(listOf("相机", "本地"), "本地") {}
        }
    }
}

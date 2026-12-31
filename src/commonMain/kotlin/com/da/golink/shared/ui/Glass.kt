package com.da.golink.shared.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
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
internal val Panel = RoundedCornerShape(20.dp)

/** 玻璃组件根据所处背景选择透光基调。 */
internal enum class GlassContext { Light, Dark, Image }

/** 快速滑动保持当前色调，慢速停留时才完成玻璃色调渐变。 */
internal enum class GlassMotion { Immediate, Settled }

/** 组件库中的三种材质角色。 */
internal enum class GlassMaterial { Transparent, Acrylic, Glow }

@Composable
private fun glassColor(target: Color, motion: GlassMotion, label: String) =
    animateColorAsState(
        target,
        animationSpec = if (motion == GlassMotion.Immediate) snap() else tween(220),
        label = label,
    )

/** 移动端底部系统区域，手势栏至少预留 34dp，三键导航使用真实 inset。 */
@Composable
internal fun mobileSystemBottomInset(mobile: Boolean): Dp {
    if (!mobile) return 0.dp
    return maxOf(34.dp, WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
}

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
    MaterialTheme(
        colorScheme = colors,
        shapes = Shapes(
            extraSmall = CircleShape,
            small = CircleShape,
            medium = CircleShape,
            large = Panel,
            extraLarge = Panel,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
}

/** 顶缘接光、下缘收暗的半透玻璃面板，不使用投影表达层级。 */
@Composable
internal fun Modifier.acrylic(
    shape: Shape = Panel,
    context: GlassContext = GlassContext.Light,
    selected: Boolean = false,
): Modifier {
    val colors = MaterialTheme.colorScheme
    val darkTheme = colors.surface.luminance() < 0.5f
    val base = when (context) {
        GlassContext.Light -> colors.surface
        GlassContext.Dark -> colors.surfaceContainerHigh
        GlassContext.Image -> if (darkTheme) Snow else Ink
    }
    // 选中状态只改变透光强度，不给玻璃表面染上品牌色。
    val tint = base
    val surfaceAlpha = when (context) {
        GlassContext.Light -> if (darkTheme) 0.18f else 0.28f
        GlassContext.Dark -> 0.16f
        GlassContext.Image -> if (darkTheme) 0.08f else 0.12f
    }
    val rim = Snow.copy(alpha = if (darkTheme) 0.34f else 0.58f)
    return clip(shape)
        .background(tint.copy(alpha = surfaceAlpha))
        .border(1.dp, rim, shape)
}

/** 发光液态玻璃，用于浅灰背景上的顶部选项。 */
@Composable
internal fun Modifier.glowGlass(
    shape: Shape = CircleShape,
    active: Boolean = false,
    dark: Boolean = false,
): Modifier {
    val fill = if (dark) Snow.copy(alpha = if (active) 0.28f else 0.18f)
    else Color(0xFFA9A9A7).copy(alpha = if (active) 0.5f else 0.42f)
    val rim = Snow.copy(alpha = if (dark) 0.34f else 0.68f)
    return clip(shape)
        .background(fill, shape)
        .border(1.dp, rim, shape)
}

/** 底栏高亮材质，遮住后方文字，只保留模糊后的背景轮廓。 */
@Composable
internal fun Modifier.bottomHighlightGlass(shape: Shape = RoundedCornerShape(50)): Modifier =
    clip(shape)
        .background(Color(0xFFF0F0EE).copy(alpha = 0.86f), shape)
        .border(1.dp, Snow.copy(alpha = 0.78f), shape)

/** 半透浅灰亚克力，用于底栏当前选中项。 */
@Composable
internal fun Modifier.selectedAcrylic(shape: Shape = CircleShape): Modifier =
    clip(shape)
        .background(Color(0xFFD9D9D7).copy(alpha = 0.62f), shape)
        .border(1.dp, Snow.copy(alpha = 0.42f), shape)

/** 玻璃层单独采样背景，使上层文字和图标保持锐利。 */
@Composable
internal fun Glass(
    haze: HazeState,
    modifier: Modifier = Modifier,
    context: GlassContext = GlassContext.Light,
    selected: Boolean = false,
    material: GlassMaterial = GlassMaterial.Transparent,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    // GlassStyle.clear is the Haze material. Do not paint an opaque acrylic fill below it,
    // otherwise the source capture is covered before the glass renderer can show through.
    val style = remember(context, selected, dark, shape) {
        GlassStyle.clear.then {
            fallbackColor(Color.Transparent)
            backgroundColor(Color.Transparent)
            tint(
                if (material == GlassMaterial.Glow) {
                    Color(0xFFE8E8E6).copy(alpha = if (selected) 0.38f else 0.32f)
                } else {
                    Color.Transparent
                },
            )
            shape(shape)
            // The reference material is neutral and evenly lit. Remove Haze's default
            // directional rim, edge shadow, and specular highlight.
            specularIntensity(0f)
            ambientResponse(0f)
            edgeShadow(Color.Transparent)
            edgeOutline(Color.Transparent, 0.dp)
            rimHighlight(0f, 0.dp, 0f)
        }
    }
    val surfaceModifier = when (material) {
        GlassMaterial.Glow -> modifier.bottomHighlightGlass(shape)
        GlassMaterial.Transparent,
        GlassMaterial.Acrylic,
        -> modifier
            .clip(shape)
            .border(0.5.dp, Snow.copy(alpha = if (dark) 0.22f else 0.3f), shape)
    }
    Box(surfaceModifier) {
        Box(
            Modifier.matchParentSize()
                .hazeGlass(input = HazeInput.Sources(haze), style = style),
        )
        if (material == GlassMaterial.Glow) {
            Box(
                Modifier.matchParentSize()
                    .background(Color(0xFFE8E8E6).copy(alpha = 0.9f), shape),
            )
        }
        CompositionLocalProvider(LocalContentColor provides Snow) { content() }
    }
}

/** 紧凑的单选控件，窄屏允许横向滚动。 */
@Composable
internal fun Choices(
    items: List<String>,
    value: String,
    motion: GlassMotion = GlassMotion.Settled,
    onSelect: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val effectiveMotion = if (scroll.isScrollInProgress) GlassMotion.Immediate else motion
    Row(
        Modifier.horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEach { label ->
            val active = value == label
            val fill by glassColor(
                if (active) colors.surface.copy(alpha = 0.26f) else Color.Transparent,
                effectiveMotion,
                "分段选中背景",
            )
            val text by glassColor(
                if (active) colors.onSurface else colors.onSurfaceVariant,
                effectiveMotion,
                "分段文字",
            )
            Box(
                Modifier.glowGlass(CircleShape, active)
                    .background(fill, CircleShape)
                    .semantics { selected = active }.clickable { onSelect(label) }
                    .heightIn(min = 48.dp).padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = text,
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}

/** 独立的液态玻璃操作件，避免把多个入口包在一颗巨大胶囊里。 */
@Composable
internal fun GlassControl(
    label: String,
    active: Boolean = false,
    enabled: Boolean = true,
    motion: GlassMotion = GlassMotion.Settled,
    context: GlassContext = GlassContext.Light,
    material: GlassMaterial = GlassMaterial.Glow,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fill by glassColor(
        when {
            !enabled -> Color.Transparent
            active -> colors.surface.copy(alpha = 0.22f)
            else -> colors.surface.copy(alpha = 0.06f)
        }, motion, "玻璃控件背景",
    )
    Box(
        Modifier.height(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.height(36.dp)
                .then(
                    when (material) {
                        GlassMaterial.Glow -> Modifier.glowGlass(CircleShape, active, context == GlassContext.Dark)
                        GlassMaterial.Acrylic -> Modifier.acrylic(CircleShape, context, active)
                        GlassMaterial.Transparent -> Modifier.clip(CircleShape)
                    },
                )
                .background(if (material == GlassMaterial.Glow) Color.Transparent else fill, CircleShape)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                color = when {
                    !enabled -> colors.onSurface.copy(alpha = 0.38f)
                    active -> colors.primary
                    material == GlassMaterial.Glow -> if (context == GlassContext.Dark) Snow else Ink
                    else -> colors.onSurfaceVariant
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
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
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = Ink.copy(alpha = 0.48f),
        tonalElevation = 0.dp,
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

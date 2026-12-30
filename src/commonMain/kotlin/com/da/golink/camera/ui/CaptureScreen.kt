package com.da.golink.camera.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.da.golink.camera.model.*
import com.da.golink.shared.ui.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

private val parameters = mapOf(
    "光圈" to listOf("ƒ/2.8", "ƒ/4", "ƒ/5.6", "ƒ/8", "ƒ/11", "ƒ/16"),
    "快门" to listOf("1/500", "1/250", "1/125", "1/60", "1/30", "1″", "5″"),
    "ISO" to listOf("100", "200", "400", "800", "1600", "3200", "自动"),
    "曝光补偿" to listOf("0.0", "−2.0", "−1.0", "−0.3", "+0.3", "+1.0", "+2.0"),
    "白平衡" to listOf("自动", "晴天", "阴天", "白炽灯", "荧光灯"),
    "对焦" to listOf("AF-S", "AF-C", "MF"),
    "测光" to listOf("矩阵", "中央重点", "点测光", "亮部重点"),
    "曝光模式" to listOf("M", "A", "S", "P", "自动"),
    "画质" to listOf("RAW", "JPEG", "RAW + JPEG"),
    "优化校准" to listOf("标准", "自然", "鲜艳", "单色", "人像", "风景"),
)

/** 桌面并排展示监看与控制，窄屏将快门放在画面下方。 */
@Composable
internal fun CaptureScreen(
    state: CameraUiState,
    bottom: Dp,
    full: Boolean,
    fullscreen: (Boolean) -> Unit,
    capture: () -> Unit,
    expose: (Map<String, String>) -> Unit,
    presets: (List<Map<String, String>>) -> Unit,
    camera: (Body?) -> Unit,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = full,
    ) { fullscreen(false) }
    val body = state.current
    if (body == null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = bottom),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            CameraArt(state.history.firstOrNull() ?: Body.Z8, Modifier.size(164.dp, 120.dp))
            Text("连接相机后开始取景", Modifier.padding(16.dp))
            Button(onClick = { camera(state.history.firstOrNull()) }) { Text("连接相机") }
        }
        return
    }
    var grid by remember { mutableStateOf(state.preferences["构图网格"] != "关") }
    var focus by remember(body) { mutableStateOf(Offset(0.5f, 0.5f)) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var manualFocus by remember { mutableFloatStateOf(0.5f) }
    var mode by remember { mutableStateOf("单张") }
    var seconds by remember { mutableIntStateOf(5) }
    var running by remember(body) { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    var edit by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    val count = state.captures[body] ?: 0
    val values = parameters.mapValues { (key, options) -> state.exposure[key] ?: options.first() }
    val shoot: () -> Unit = {
        if (running && mode == "B 门") capture()
        running = !running
    }
    LaunchedEffect(running, body) {
        if (!running) {
            feedback = if (count > 0) "已拍摄  ·  ${Photo(body, -count).name}" else ""
            delay(1200)
            feedback = ""
            return@LaunchedEffect
        }
        var timer = 0
        when (mode) {
            "B 门" -> while (true) {
                feedback = "曝光中  ${timer}s"
                delay(1000)
                timer++
            }
            "单张" -> {
                feedback = "对焦中"
                delay(350)
                capture()
                running = false
            }
            else -> do {
                for (i in seconds downTo 1) {
                    feedback = "$mode  ·  ${i}s"
                    delay(1000)
                }
                capture()
                delay(150)
            } while (mode == "间隔")
        }
        running = false
    }
    val focusX by animateFloatAsState(focus.x, tween(150), label = "对焦横坐标")
    val focusY by animateFloatAsState(focus.y, tween(150), label = "对焦纵坐标")
    val shutter: @Composable () -> Unit = {
        val press by animateFloatAsState(if (running) 1f else 0f, tween(165), label = "快门行程")
        Box(Modifier.size(76.dp).clip(CircleShape).background(Ink)
            .clickable(onClickLabel = if (running) "停止" else "拍摄", onClick = shoot),
            contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                repeat(48) { mark ->
                    rotate(mark * 7.5f) {
                        val major = mark % 4 == 0
                        drawLine(
                            if (mark == 0) Amber else Snow.copy(alpha = if (major) 0.88f else 0.45f),
                            Offset(center.x, 1.dp.toPx()), Offset(center.x, (if (major) 6.dp else 4.dp).toPx()),
                            if (mark == 0) 2.dp.toPx() else 1.dp.toPx(),
                        )
                    }
                }
            }
            val face = if (running) listOf(Amber, Color(0xFFE97B26)) else listOf(Snow, Color(0xFFD6D4CE))
            Box(Modifier.size(56.dp - 28.dp * press)
                .background(Brush.verticalGradient(face), RoundedCornerShape(28.dp - 21.dp * press)))
        }
    }
    val monitor: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier.clip(RoundedCornerShape(if (full) 0.dp else 22.dp)).background(Ink)) {
            Image(painterResource(samples[3]), "取景画面",
                Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, scale, _ -> zoom = (zoom * scale).coerceIn(1f, 4f) }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { focus = Offset(it.x / size.width, it.y / size.height) },
                            onDoubleTap = { zoom = if (zoom > 1f) 1f else 2f })
                    }.graphicsLayer { scaleX = zoom; scaleY = zoom }
                    .blur(if (values["对焦"] == "MF") kotlin.math.abs(manualFocus - 0.5f).dp * 12 else 0.dp),
                contentScale = ContentScale.Crop,
            )
            Canvas(Modifier.fillMaxSize()) {
                if (grid) for (i in 1..2) {
                    val x = size.width * i / 3
                    val y = size.height * i / 3
                    drawLine(Snow.copy(alpha = 0.58f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    drawLine(Snow.copy(alpha = 0.58f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
                val point = Offset(focusX * size.width, focusY * size.height)
                val radius = 22.dp.toPx()
                repeat(4) { corner ->
                    rotate(90f * corner, point) {
                        val start = point - Offset(radius, radius)
                        val arm = radius * 0.62f
                        for (line in listOf(Offset(arm, 0f), Offset(0f, arm))) {
                            drawLine(Ink.copy(alpha = 0.58f), start, start + line, 4.dp.toPx())
                            drawLine(Amber, start, start + line, 2.dp.toPx())
                        }
                    }
                }
                drawCircle(Amber, 1.8.dp.toPx(), point)
            }
            Row(Modifier.align(Alignment.TopEnd).padding(10.dp).clip(CircleShape).background(Ink.copy(alpha = 0.72f))) {
                TextButton(onClick = { grid = !grid }) { Text(if (grid) "隐藏网格" else "网格", color = Snow) }
                TextButton(onClick = { fullscreen(!full) }) { Text(if (full) "退出全屏" else "全屏", color = Snow) }
            }
            Text(if (feedback.isEmpty()) "${values["对焦"]}   ·   ${(zoom * 10).toInt() / 10.0}×" else feedback,
                Modifier.align(Alignment.BottomStart).padding(12.dp).clip(CircleShape)
                    .background(Ink.copy(alpha = 0.72f)).clickable { zoom = if (zoom > 1f) 1f else 2f }
                    .padding(horizontal = 14.dp, vertical = 10.dp), color = Snow, fontSize = 13.sp)
            if (values["对焦"] == "MF") {
                Slider(manualFocus, { manualFocus = it }, Modifier.align(Alignment.CenterEnd)
                    .width(136.dp).background(Ink.copy(alpha = 0.7f), CircleShape).padding(horizontal = 12.dp))
            }
            if (full) Box(Modifier.align(Alignment.BottomEnd).padding(14.dp).background(Ink, CircleShape)) {
                shutter()
            }
        }
    }
    val controls: @Composable (Modifier, Boolean) -> Unit = { modifier, wide ->
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AnimatedContent(running, label = "快门状态") { active ->
                Box(Modifier.heightIn(min = 50.dp), contentAlignment = Alignment.Center) {
                    if (active) Text("拍摄中，轻点快门停止", color = colors.primary)
                    else Choices(listOf("单张", "定时", "间隔", "B 门"), mode) { mode = it }
                }
            }
            if (mode == "定时" || mode == "间隔") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { seconds-- }, enabled = !running && seconds > 1) { Text("−") }
                    Text("$seconds 秒")
                    TextButton(onClick = { seconds++ }, enabled = !running) { Text("＋") }
                }
            }
            val parameter: @Composable (String, Modifier) -> Unit = { key, cell ->
                Column(cell.acrylic(RoundedCornerShape(15.dp))
                    .clickable { edit = key }.padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(key, color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
                    AnimatedContent(values.getValue(key), label = "拍摄参数") { value ->
                        Text(value, color = if (key in state.exposure && value != parameters.getValue(key).first())
                            colors.primary else colors.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }
            if (wide) values.keys.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { parameter(it, Modifier.weight(1f)) }
                }
            } else {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    values.keys.forEach { parameter(it, Modifier.width(78.dp)) }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = { focus = Offset(0.5f, 0.5f); manualFocus = 0.5f }) { Text("对焦") }
                shutter()
                TextButton(onClick = { edit = "预设" }) { Text("预设") }
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = if (full) 0.dp else bottom)) {
        when {
            full -> monitor(Modifier.fillMaxSize())
            maxWidth >= 690.dp -> Row(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                monitor(Modifier.weight(1f).fillMaxHeight())
                controls(Modifier.width(316.dp).padding(start = 12.dp).acrylic().verticalScroll(rememberScrollState()).padding(12.dp), true)
            }
            else -> {
                val timed = mode == "定时" || mode == "间隔"
                val height by animateDpAsState(
                    (maxHeight - if (timed) 290.dp else 232.dp).coerceAtLeast(190.dp),
                    tween(210), label = "取景框高度",
                )
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    monitor(Modifier.fillMaxWidth().height(height))
                    controls(Modifier.fillMaxWidth().animateContentSize(tween(210)), false)
                }
            }
        }
    }
    edit?.let { key ->
        LinkSheet({ edit = null }) { close ->
            Text(key, style = MaterialTheme.typography.titleLarge)
            if (key == "预设") {
                state.presets.forEachIndexed { i, preset ->
                    OutlinedButton(onClick = { close { expose(preset) } }, Modifier.fillMaxWidth()) {
                        Text("预设 ${i + 1}    ${preset["光圈"]}    ${preset["快门"]}    ISO ${preset["ISO"]}")
                    }
                }
                Button(onClick = { close { presets(state.presets + listOf(values)) } },
                    enabled = values !in state.presets) { Text("保存当前参数") }
            } else {
                parameters.getValue(key).forEach { choice ->
                    TextButton(onClick = { close { expose(values + (key to choice)) } }, Modifier.fillMaxWidth()) {
                        Text(if (choice == values[key]) "✓  $choice" else choice)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun CapturePreview() {
    LinkTheme(true) { CaptureScreen(CameraUiState(), 96.dp, false, {}, {}, {}, {}, {}) }
}

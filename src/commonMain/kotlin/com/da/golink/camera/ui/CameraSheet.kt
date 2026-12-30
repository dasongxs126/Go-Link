package com.da.golink.camera.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.da.golink.camera.model.*
import com.da.golink.shared.ui.*
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** 以统一坐标绘制机身、滚花镜筒和镜片反光，复古机型使用银色顶盖。 */
@Composable
internal fun CameraArt(body: Body, modifier: Modifier) {
    Canvas(modifier) {
        val factor = minOf(size.width / 200f, size.height / 145f)
        val metal = if (body == Body.Zf) Color(0xFFC6CBD0) else Color(0xFF535352)
        val charcoal = Color(0xFF181818)
        val lens = Offset(110f, 79f)
        withTransform({
            translate(center.x - 100f * factor, center.y - 72f * factor)
            scale(factor, factor, Offset.Zero)
        }) {
            drawOval(Brush.radialGradient(listOf(Ink.copy(alpha = 0.4f), Color.Transparent),
                Offset(100f, 130f), 84f), Offset(14f, 123f), Size(172f, 16f))
            drawRoundRect(charcoal, Offset(21f, 24f), Size(34f, 12f), CornerRadius(3f))
            drawRoundRect(charcoal, Offset(147f, 24f), Size(26f, 12f), CornerRadius(3f))
            drawRoundRect(Brush.verticalGradient(listOf(metal, charcoal), 32f, 65f),
                Offset(9f, 32f), Size(182f, if (body == Body.Z9) 104f else 88f), CornerRadius(10f))
            drawPath(Path().apply {
                moveTo(68f, 47f)
                lineTo(85f, 12f)
                lineTo(134f, 12f)
                lineTo(150f, 47f)
                close()
            }, Brush.verticalGradient(listOf(metal, charcoal), 12f, 48f))
            drawRoundRect(Brush.horizontalGradient(listOf(charcoal, Color(0xFF444341), Ink), 7f, 57f),
                Offset(7f, 39f), Size(50f, 84f), CornerRadius(11f))
            drawLine(Amber, Offset(20f, 41f), Offset(45f, 41f), 3f)
            drawRoundRect(Snow.copy(alpha = 0.8f), Offset(98f, 23f), Size(22f, 3f), CornerRadius(1f))
            drawCircle(Color(0xFF949CA4), 4f, Offset(170f, 57f))
            drawCircle(Brush.linearGradient(listOf(Color.Gray, Ink, metal), Offset(70f, 40f), Offset(133f, 116f)), 51f, lens)
            drawCircle(charcoal, 48f, lens)
            repeat(96) {
                val angle = it * Math.PI / 48
                val dir = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(metal.copy(alpha = 0.52f), lens + dir * 42f, lens + dir * 47f, 1f)
            }
            drawCircle(Color(0xFF080E15), 40f, lens)
            drawCircle(metal, 36f, lens, style = Stroke(1f))
            drawCircle(Brush.radialGradient(listOf(Ink, Color(0xFF355361), Color(0xFF111827),
                Color(0xFF466078)), lens, 31f), 31f, lens)
            drawCircle(Color(0xFF070C14), 17f, lens)
            drawCircle(Snow.copy(alpha = 0.35f), 8f, Offset(97f, 65f))
            drawCircle(Snow.copy(alpha = 0.68f), 3f, Offset(105f, 69f))
            drawArc(Snow.copy(alpha = 0.6f), 15f, 62f, false, Offset(84f, 53f), Size(52f, 52f), style = Stroke(2f))
        }
    }
}

/** 抽屉和桌面侧栏共用的最近连接列表。 */
@Composable
internal fun CameraHistory(state: CameraUiState, open: (Body?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text("我的相机", Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 17.sp)
    state.history.forEach { body ->
        val active = state.current == body
        Row(Modifier.fillMaxWidth().clip(Panel)
            .background(if (active) colors.surfaceVariant.copy(alpha = 0.72f) else Color.Transparent)
            .clickable { open(body) }.padding(horizontal = 10.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CameraArt(body, Modifier.size(48.dp, 40.dp))
            Column {
                Text(body.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(if (active) "${state.channel.label}  ·  ${body.battery}%" else "轻点重新连接",
                    fontSize = 12.sp, color = if (active) colors.primary else colors.onSurfaceVariant)
            }
        }
    }
    OutlinedButton(onClick = { open(null) }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Text("＋  添加相机")
    }
}

private enum class Step { Search, Ready, Pair, Linking, Done, Details, Remove }

/** 以同一张底部面板演示发现、配对、重连和设备管理。 */
@Composable
internal fun CameraSheet(
    state: CameraUiState,
    target: Body?,
    dismiss: () -> Unit,
    connect: (Body?, LinkMode) -> Unit,
    forget: (Body) -> Unit,
) {
    var step by remember {
        mutableStateOf(when (target) {
            null -> Step.Search
            state.current -> Step.Details
            else -> Step.Ready
        })
    }
    val nearby = Body.entries.filter { it !in state.history }.ifEmpty { Body.entries.toList() }
    var body by remember { mutableStateOf(target ?: nearby.first()) }
    var channel by remember {
        val preferred = when (state.preferences["传输通道"]) {
            "优先 USB" -> LinkMode.USB
            "优先 Wi-Fi" -> if (state.channel == LinkMode.USB) LinkMode.AP else state.channel
            else -> state.channel
        }
        mutableStateOf(if (target == state.current && target != null) state.channel else preferred)
    }
    var network by remember { mutableStateOf("同一 Wi-Fi") }
    val colors = MaterialTheme.colorScheme
    LinkSheet(dismiss) { close ->
        LaunchedEffect(step) {
            when (step) {
                Step.Search -> { delay(1100); step = Step.Ready }
                Step.Linking -> { delay(1450); step = Step.Done }
                Step.Done -> { delay(900); close { connect(body, channel) } }
                else -> Unit
            }
        }
        var revealed by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { revealed = true }
        val spread by animateFloatAsState(
            when {
                !revealed -> 0.45f
                step == Step.Linking -> 0.64f
                else -> 1f
            },
            animationSpec = tween(620),
        )
        Box(Modifier.fillMaxWidth().height(164.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension * spread
                drawCircle(Brush.radialGradient(listOf(Amber.copy(alpha = 0.18f),
                    Color.Transparent), radius = r), r)
                repeat(3) { ring ->
                    drawCircle(colors.onSurface.copy(alpha = 0.09f), r * (0.46f + ring * 0.16f),
                        style = Stroke(1.dp.toPx()))
                }
                repeat(60) { mark ->
                    val angle = mark * Math.PI / 30
                    val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                    val major = mark % 5 == 0
                    val start = center + direction * (r * 0.61f)
                    drawLine(if (major) Amber else colors.onSurface.copy(alpha = 0.24f),
                        start, start + direction * (if (major) 7.dp else 3.dp).toPx(), 1.dp.toPx())
                }
            }
            Crossfade(body, animationSpec = tween(220), label = "配对机身") { model ->
                CameraArt(model, Modifier.size(174.dp, 132.dp))
            }
        }
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (fadeIn(tween(170, 65)) + slideInVertically(tween(235)) { it / 10 })
                    .togetherWith(fadeOut(tween(110)) + slideOutVertically(tween(145)) { -it / 12 })
            },
            contentAlignment = Alignment.TopCenter,
            label = "连接步骤",
        ) { phase ->
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (phase == Step.Search) "正在查找相机" else body.title,
                    fontSize = 26.sp, fontWeight = FontWeight.Bold)
                when (phase) {
                    Step.Search -> Text("请打开相机并启用配对模式")
                    Step.Ready -> {
                        if (target == null && nearby.size > 1) {
                            Choices(nearby.map { it.title }, body.title) { name -> body = nearby.first { it.title == name } }
                        }
                        Choices(LinkMode.entries.map { it.label }, channel.label) { label ->
                            channel = LinkMode.entries.first { it.label == label }
                        }
                        AnimatedContent(channel, label = "连接方式引导") { mode ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (mode == LinkMode.STA) {
                                    Choices(listOf("同一 Wi-Fi", "手机热点"), network) { network = it }
                                }
                                val hint = when (mode) {
                                    LinkMode.AP -> "开启相机热点，直连相机 Wi-Fi"
                                    LinkMode.STA -> if (network == "同一 Wi-Fi") "让相机和本机加入同一 Wi-Fi"
                                        else "让相机和本机接入手机热点"
                                    LinkMode.USB -> "使用 USB 数据线连接相机"
                                }
                                Text(hint, color = colors.onSurfaceVariant)
                            }
                        }
                        Button(onClick = {
                            step = if (body in state.history || channel == LinkMode.USB) Step.Linking else Step.Pair
                        }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                            Text(when {
                                body == state.current && channel != state.channel -> "切换连接"
                                body in state.history -> "重新连接"
                                else -> "连接相机"
                            })
                        }
                        if (target != null) TextButton(onClick = { step = Step.Remove }) { Text("移除相机") }
                    }
                    Step.Pair -> {
                        Text("请核对相机屏幕上的配对码")
                        Text("581 206", fontWeight = FontWeight.Bold, fontSize = 30.sp, letterSpacing = 4.sp)
                        Button(onClick = { step = Step.Linking }, Modifier.fillMaxWidth()) { Text("配对码一致，继续") }
                    }
                    Step.Linking -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("正在建立 ${channel.label} 连接")
                    }
                    Step.Done -> Text("已连接  ·  ${channel.label}", color = colors.primary)
                    Step.Details -> {
                        Text("${state.channel.label} 已连接  ·  电量 ${body.battery}%", color = colors.primary)
                        listOf("镜头" to body.lens, "快门次数" to body.shutter, "存储卡" to "剩余 78.6 GB",
                            "固件" to "C 2.10", "序列号" to "602408${body.ordinal}", "连接时长" to "12 分钟").forEach { (key, value) ->
                            Row(Modifier.fillMaxWidth()) {
                                Text(key, Modifier.weight(1f), color = colors.onSurfaceVariant)
                                Text(value)
                            }
                        }
                        Button(onClick = { step = Step.Ready }, Modifier.fillMaxWidth()) { Text("切换连接方式") }
                        OutlinedButton(onClick = { close { connect(null, state.channel) } }, Modifier.fillMaxWidth()) { Text("断开连接") }
                        TextButton(onClick = { step = Step.Remove }) { Text("移除相机") }
                    }
                    Step.Remove -> {
                        Text("从我的相机中移除？本地照片将保留。")
                        Button(onClick = { close { forget(body) } }) { Text("确认移除") }
                    }
                }
            }
        }
        if (step != Step.Done) TextButton(onClick = { close {} }) { Text(if (step == Step.Details) "完成" else "取消") }
    }
}

@Preview
@Composable
private fun CameraPreview() {
    LinkTheme(false) { Column { CameraHistory(CameraUiState()) {} } }
}

@Preview
@Composable
private fun SheetPreview() {
    LinkTheme(true) { CameraSheet(CameraUiState(), Body.Z8, {}, { _, _ -> }, {}) }
}

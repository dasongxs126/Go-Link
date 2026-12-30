package com.da.golink.camera.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.da.golink.camera.model.*
import com.da.golink.resources.*
import com.da.golink.shared.ui.*
import org.jetbrains.compose.resources.painterResource

internal val samples = listOf(
    Res.drawable.landscape_00, Res.drawable.landscape_01, Res.drawable.landscape_02,
    Res.drawable.landscape_03, Res.drawable.landscape_04, Res.drawable.landscape_05,
    Res.drawable.landscape_06, Res.drawable.landscape_07, Res.drawable.landscape_08,
    Res.drawable.landscape_09, Res.drawable.landscape_10, Res.drawable.landscape_11,
)

/** 让预览和网格始终显示同一张样片。 */
internal val Photo.image get() = when {
    id < 0 -> samples[3]
    else -> samples[(id + body.ordinal * 3 + id / samples.size * 5) % samples.size]
}

/** 机身卡与本地相册共用筛选、预览和多选工具。 */
@Composable
internal fun AlbumScreen(
    state: CameraUiState,
    bottom: Dp,
    enqueue: (List<Photo>) -> Unit,
    pause: (Boolean) -> Unit,
    cancel: () -> Unit,
    camera: (Body?) -> Unit,
) {
    var source by remember { mutableStateOf("相机") }
    var filter by remember(source) { mutableStateOf("全部") }
    var menu by remember { mutableStateOf(false) }
    var selecting by remember(source, filter, state.current) { mutableStateOf(false) }
    var selected by remember(source, filter, state.current) { mutableStateOf(setOf<Photo>()) }
    var preview by remember { mutableStateOf<Photo?>(null) }
    var share by remember { mutableStateOf(emptyList<Photo>()) }
    var queue by remember { mutableStateOf(false) }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = selecting && preview == null && !queue && share.isEmpty(),
    ) { selecting = false }
    val body = state.current
    val local = source == "本地"
    val colors = MaterialTheme.colorScheme
    val photos = remember(local, filter, body, state.local, state.captures) {
        val all = when {
            local -> state.local.sortedBy { it.id }
            body == null -> emptyList()
            else -> (-(state.captures[body] ?: 0) until 36).map { Photo(body, it) }
        }
        all.filter {
            when (filter) {
                "全部" -> true
                "照片" -> it.format != "MOV"
                "视频" -> it.format == "MOV"
                else -> it.format == filter
            }
        }
    }
    val sync: (List<Photo>) -> Unit = {
        enqueue(it)
        selecting = false
        queue = true
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Choices(listOf("相机", "本地"), source) { source = it }
        Spacer(Modifier.weight(1f))
        Box {
            TextButton(onClick = { menu = true }, contentPadding = PaddingValues(4.dp)) { Text(if (filter == "全部") "筛选" else filter, color = if (filter == "全部") colors.onSurfaceVariant else colors.primary) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                listOf("全部", "照片", "视频", "RAW", "JPG").forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { filter = option; menu = false })
                }
            }
        }
        TextButton(onClick = { selected = emptySet(); selecting = !selecting }, enabled = photos.isNotEmpty(), contentPadding = PaddingValues(4.dp)) {
            Text(if (selecting) "取消" else "选择")
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        val info = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        val grid = key(source, filter, body) { rememberLazyGridState() }
        LazyVerticalGrid(
            columns = if (wide) GridCells.Adaptive(166.dp) else GridCells.Fixed(3),
            state = grid, modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = bottom + if (selecting) 76.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(if (wide) 9.dp else 5.dp),
            verticalArrangement = Arrangement.spacedBy(if (wide) 9.dp else 5.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(info.heightIn(min = 50.dp), verticalAlignment = Alignment.CenterVertically) {
                    val summary = when {
                        selecting -> "已选 ${selected.size} 项"
                        local -> "此设备  ·  ${photos.size} 项"
                        body == null -> "未连接"
                        else -> "存储卡  ·  ${photos.size} 项"
                    }
                    AnimatedContent(summary, Modifier.weight(1f), label = "相册数量") { label ->
                        Text(label, color = colors.onSurfaceVariant, fontSize = 13.sp, maxLines = 1)
                    }
                    if (selecting) {
                        TextButton(onClick = { selected = if (selected.size == photos.size) emptySet() else photos.toSet() }) {
                            Text(if (selected.size == photos.size) "取消全选" else "全选")
                        }
                    }
                    TextButton(onClick = { queue = true }) {
                        if (state.queue.isNotEmpty()) {
                            CircularProgressIndicator(
                                progress = { state.progress / 100f },
                                modifier = Modifier.size(15.dp), strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(when {
                            state.interrupted -> "同步中断"
                            state.queue.isEmpty() -> "同步队列"
                            state.paused -> "已暂停 · ${state.queue.size}"
                            else -> "同步中 · ${state.queue.size}"
                        }, fontSize = 13.sp, color = if (state.queue.isEmpty()) colors.onSurfaceVariant else colors.primary)
                    }
                }
            }
            if (photos.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Column(info.padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (body == null && !local) {
                        CameraArt(state.history.firstOrNull() ?: Body.Z8, Modifier.size(144.dp, 100.dp))
                        Text("相机未连接", Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                        Button(onClick = { camera(state.history.firstOrNull()) }) { Text("连接相机") }
                        TextButton(onClick = { source = "本地" }) { Text("查看本地照片") }
                    } else {
                        Text("没有符合条件的照片")
                        TextButton(onClick = { filter = "全部" }) { Text("清除筛选") }
                    }
                }
            }
            items(photos, key = { "${it.body.ordinal}_${it.id}" }) { photo ->
                val checked = photo in selected
                val scale by animateFloatAsState(if (checked) 0.92f else 1f, tween(160), label = "选片缩放")
                val corners = RoundedCornerShape(if (wide) 13.dp else 8.dp)
                Box(Modifier.animateItem().aspectRatio(1f)
                    .graphicsLayer { scaleX = scale; scaleY = scale }.clip(corners)
                    .combinedClickable(
                        onLongClick = { selecting = true; selected = setOf(photo) },
                        onClick = {
                            if (!selecting) preview = photo
                            else selected = if (checked) selected - photo else selected + photo
                        },
                    )) {
                    Image(painterResource(photo.image), photo.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    if (checked) Box(Modifier.matchParentSize().background(Ink.copy(alpha = 0.22f)).border(2.dp, Amber, corners))
                    if (photo.format != "JPG") {
                        Text(if (photo.format == "MOV") "▶ 0:24" else "RAW",
                            Modifier.align(Alignment.BottomStart).padding(6.dp)
                                .background(Ink.copy(alpha = 0.7f), RoundedCornerShape(5.dp)).padding(horizontal = 5.dp),
                            color = Snow, fontSize = 11.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (selecting || (!local && photo in state.local)) {
                        Box(Modifier.align(Alignment.TopEnd).padding(7.dp).size(if (selecting) 24.dp else 18.dp)
                            .background(if (checked) Amber else Ink.copy(alpha = 0.56f), CircleShape)
                            .border(1.dp, Snow.copy(alpha = 0.85f), CircleShape), contentAlignment = Alignment.Center) {
                            if (checked || !selecting) Text("✓", color = if (checked) Ink else Snow, fontSize = 12.sp, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = selecting,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottom),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
        ) {
            Row(Modifier.clip(CircleShape).background(colors.surface).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { share = selected.toList() }, enabled = selected.isNotEmpty()) { Text("分享") }
                if (!local) Button(onClick = { sync(selected.toList()) }, enabled = selected.isNotEmpty()) {
                    Text("同步 ${selected.size} 项")
                }
            }
        }
    }
    preview?.let { photo ->
        val index = photos.indexOf(photo)
        var zoom by remember(photo) { mutableStateOf(false) }
        Dialog(onDismissRequest = { preview = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            LinkTheme(true) {
                Column(Modifier.fillMaxSize().background(Ink).safeDrawingPadding().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(photo.name, Modifier.weight(1f))
                        TextButton(onClick = { preview = null }) { Text("关闭") }
                    }
                    Crossfade(photo, Modifier.weight(1f).fillMaxWidth().clip(androidx.compose.ui.graphics.RectangleShape),
                        animationSpec = tween(230), label = "预览切片") { frame ->
                        val magnification by animateFloatAsState(if (zoom) 2f else 1f, tween(220), label = "照片放大")
                        Image(painterResource(frame.image), frame.name, Modifier.fillMaxSize()
                            .pointerInput(frame) { detectTapGestures(onDoubleTap = { zoom = !zoom }) }
                            .graphicsLayer { scaleX = magnification; scaleY = magnification },
                            contentScale = ContentScale.Fit)
                    }
                    Text("${photo.body.title}    ·    35 mm    ƒ/2.8    1/500    ISO 100", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        TextButton(enabled = index > 0, onClick = { preview = photos[index - 1] }) { Text("上一张") }
                        TextButton(onClick = { preview = null; share = listOf(photo) }) { Text("分享") }
                        if (!local) TextButton(onClick = { preview = null; sync(listOf(photo)) }) { Text("同步") }
                        TextButton(enabled = index < photos.lastIndex, onClick = { preview = photos[index + 1] }) { Text("下一张") }
                    }
                }
            }
        }
    }
    if (share.isNotEmpty()) {
        var quality by remember { mutableStateOf("预览图") }
        var destination by remember { mutableStateOf<String?>(null) }
        LinkSheet({ share = emptyList() }) { close ->
            Text("分享 ${share.size} 项", style = MaterialTheme.typography.titleLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(share.size) { Image(painterResource(share[it].image), share[it].name, Modifier.size(84.dp).clip(Panel)) }
            }
            Choices(listOf("预览图", "原图"), quality) { quality = it; destination = null }
            if (destination == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("微信", "邮件", "更多").forEach { app ->
                        OutlinedButton(onClick = { destination = app }) { Text(app) }
                    }
                }
            } else {
                Text("已为$destination 准备好$quality，演示模式不会发送文件")
                Button(onClick = { close { selecting = false } }) { Text("完成") }
            }
        }
    }
    if (queue) LinkSheet({ queue = false }) { close ->
        Text("同步队列", style = MaterialTheme.typography.titleLarge)
        val next = state.queue.firstOrNull()
        if (next == null) {
            Text("没有待同步的文件 · 本地共 ${state.local.size} 项")
            Button(onClick = { close { source = "本地"; filter = "全部" } }) { Text("查看本地相册") }
        } else {
            Text("${next.name}   ·   剩余 ${state.queue.size} 项   ·   ${state.progress}%")
            LinearProgressIndicator(progress = { state.progress / 100f }, modifier = Modifier.fillMaxWidth())
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.queue.size) { index ->
                    val photo = state.queue[index]
                    Image(painterResource(photo.image), photo.name, Modifier.size(68.dp).clip(RoundedCornerShape(10.dp)))
                }
            }
            if (state.interrupted) {
                Text("请重新连接 ${next.body.title} 以继续同步")
                Button(onClick = { close { camera(next.body) } }) { Text("重试连接") }
            } else {
                Button(onClick = { pause(!state.paused) }) { Text(if (state.paused) "继续同步" else "暂停同步") }
            }
            TextButton(onClick = { close { cancel() } }) { Text("取消全部") }
        }
    }
}

@Preview
@Composable
private fun AlbumPreview() {
    LinkTheme(false) { Column { AlbumScreen(CameraUiState(), 96.dp, {}, {}, {}, {}) } }
}

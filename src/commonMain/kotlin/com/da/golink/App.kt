package com.da.golink

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.da.golink.camera.model.*
import com.da.golink.camera.ui.*
import com.da.golink.camera.viewmodel.CameraViewModel
import com.da.golink.resources.*
import com.da.golink.shared.ui.*
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

/** 各平台共用的工作区入口，桌面宿主通过 [verticalTabs] 启用侧栏。 */
@Composable
fun App(verticalTabs: Boolean = false) {
    val vm = viewModel { CameraViewModel() }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val dark = when (state.preferences["外观"]) {
        "浅色" -> false
        "深色" -> true
        else -> isSystemInDarkTheme()
    }
    LinkTheme(dark) {
        Workspace(verticalTabs, state, vm::connect, vm::forget, vm::enqueue, vm::pause,
            vm::cancel, vm::capture, vm::expose, vm::presets, vm::preference)
    }
}

@Composable
private fun Workspace(
    desktop: Boolean,
    state: CameraUiState,
    connect: (Body?, LinkMode) -> Unit,
    forget: (Body) -> Unit,
    enqueue: (List<Photo>) -> Unit,
    pause: (Boolean) -> Unit,
    cancel: () -> Unit,
    capture: () -> Unit,
    expose: (Map<String, String>) -> Unit,
    presets: (List<Map<String, String>>) -> Unit,
    preference: (String, String) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    var collapsed by remember { mutableStateOf(false) }
    var full by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<Body?>(null) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val haze = rememberHazeState()
    val colors = MaterialTheme.colorScheme
    val tabs = listOf(
        "相册" to Res.drawable.ic_nav_album_filled,
        "拍摄" to Res.drawable.ic_nav_camera,
        "设置" to Res.drawable.ic_nav_settings,
    )
    val showCamera: (Body?) -> Unit = { body ->
        scope.launch {
            if (drawer.isOpen) drawer.close()
            target = body
            panel = true
        }
    }
    val cameraList: @Composable () -> Unit = {
        CameraHistory(state, showCamera)
    }
    val background = Brush.verticalGradient(listOf(colors.surface, colors.background, colors.surfaceVariant))
    BoxWithConstraints(Modifier.fillMaxSize().background(background)) {
        val rail = desktop && maxWidth >= 540.dp
        val compact = collapsed || maxWidth < 850.dp
        val canCollapse = maxWidth >= 850.dp
        val nav: @Composable (Int, Modifier) -> Unit = { index, modifier ->
            val active = tab == index
            val (label, icon) = tabs[index]
            val tint by animateColorAsState(
                when {
                    rail && active -> colors.onSurface
                    rail -> colors.onSurfaceVariant
                    active -> Amber
                    else -> Snow
                },
                tween(180), label = "导航图标",
            )
            val fill by animateColorAsState(
                if (rail && active) colors.surfaceVariant else Color.Transparent,
                tween(200), label = "侧栏选中",
            )
            Box(
                modifier.clip(CircleShape).background(fill).semantics { selected = active }
                    .clickable { tab = index }.heightIn(min = 54.dp),
                contentAlignment = Alignment.Center,
            ) {
                val symbol: @Composable () -> Unit = {
                    Image(painterResource(icon), if (rail && compact) label else null,
                        Modifier.size(23.dp), colorFilter = ColorFilter.tint(tint))
                }
                if (rail) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        horizontalArrangement = if (compact) Arrangement.Center else Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        symbol()
                        if (!compact) {
                            Text(label, Modifier.weight(1f), color = tint, fontWeight = FontWeight.SemiBold)
                            AnimatedVisibility(active) {
                                Box(Modifier.size(7.dp).background(Amber, CircleShape))
                            }
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        symbol()
                        Text(label, color = tint, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
        val history: () -> Unit = {
            if (rail && !compact && tab == 0) showCamera(state.current)
            else scope.launch { drawer.open() }
        }
        ModalNavigationDrawer(
            drawerState = drawer,
            gesturesEnabled = !full && (!rail || drawer.isOpen),
            drawerContent = {
                ModalDrawerSheet(drawer, Modifier.widthIn(max = 320.dp).fillMaxWidth(0.88f),
                    drawerContainerColor = colors.surface.copy(alpha = 0.85f),
                    drawerContentColor = colors.onSurface) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(18.dp)) {
                        cameraList()
                        TextButton(onClick = { scope.launch { drawer.close() } }) { Text("收起") }
                    }
                }
            },
        ) {
            val frost by animateDpAsState(
                if (drawer.targetValue == DrawerValue.Open) 14.dp else 0.dp,
                tween(200), label = "抽屉背景模糊",
            )
            Row(Modifier.fillMaxSize().safeDrawingPadding().blur(frost)) {
                if (rail && !full) {
                    Column(
                        Modifier.padding(12.dp).width(if (compact) 72.dp else 224.dp).fillMaxHeight()
                            .acrylic()
                            .verticalScroll(rememberScrollState()).padding(10.dp),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            if (!compact) Text("友连", Modifier.weight(1f).padding(start = 12.dp),
                                fontWeight = FontWeight.Bold, fontSize = 22.sp)
                            if (canCollapse) {
                                TextButton(onClick = { collapsed = !collapsed }, contentPadding = PaddingValues(4.dp)) { Text(if (compact) "展开" else "收起", maxLines = 1) }
                            }
                        }
                        tabs.indices.forEach { nav(it, Modifier.fillMaxWidth()) }
                        HorizontalDivider(Modifier.padding(vertical = 20.dp))
                        if (compact || tab != 0) {
                            TextButton(onClick = history, contentPadding = PaddingValues(0.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CameraArt(state.current ?: Body.Z8, Modifier.size(42.dp))
                                    Text(if (compact) "相机" else "我的相机", fontSize = 12.sp)
                                }
                            }
                        } else cameraList()
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    val backdrop by animateColorAsState(
                        if (tab == 1) Ink else Ink.copy(alpha = 0f), tween(240), label = "取景底色",
                    )
                    Column(Modifier.fillMaxSize().background(backdrop)) {
                        CameraHeader(state, compact = tab == 1, visible = !full && tab != 2, open = history)
                        val bottom = if (rail || full) 12.dp else 96.dp
                        AnimatedContent(
                            targetState = tab,
                            modifier = Modifier.fillMaxSize().hazeSource(haze),
                            transitionSpec = {
                                val sign = if (targetState > initialState) 1 else -1
                                (fadeIn(tween(190, 45)) + slideInHorizontally(tween(260)) { sign * it / 18 })
                                    .togetherWith(fadeOut(tween(120)) + slideOutHorizontally(tween(190)) { -sign * it / 24 })
                            },
                            label = "工作区切换",
                        ) { page ->
                            Column(Modifier.fillMaxSize()) {
                                when (page) {
                                    0 -> AlbumScreen(state, bottom, enqueue, pause, cancel, showCamera)
                                    1 -> LinkTheme(dark = true) {
                                        CaptureScreen(state, bottom, full, { full = it }, capture, expose, presets, showCamera)
                                    }
                                    2 -> SettingsScreen(state, bottom, preference, presets, showCamera)
                                }
                            }
                        }
                    }
                    if (!rail && !full) {
                        Glass(haze, Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
                            .widthIn(max = 330.dp).fillMaxWidth(0.91f)) {
                            BoxWithConstraints(Modifier.fillMaxWidth().padding(6.dp)) {
                                val cell = maxWidth / tabs.size
                                val position by animateDpAsState(cell * tab, tween(245), label = "玻璃选中位置")
                                Box(Modifier.offset(x = position).width(cell).height(54.dp)
                                    .background(Brush.verticalGradient(listOf(
                                        Snow.copy(alpha = 0.20f), Snow.copy(alpha = 0.08f),
                                    )), CircleShape)
                                    .border(1.dp, Snow.copy(alpha = 0.15f), CircleShape))
                                Row(Modifier.fillMaxWidth()) {
                                    tabs.indices.forEach { nav(it, Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (panel) CameraSheet(state, target, { panel = false }, connect, forget)
}

@Preview
@Composable
private fun WorkspacePreview() {
    LinkTheme(false) {
        Workspace(false, CameraUiState(), { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, { _, _ -> })
    }
}

package com.da.golink.camera.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.da.golink.camera.model.*
import com.da.golink.shared.ui.*

private val options = mapOf(
    "外观" to listOf("跟随系统", "浅色", "深色"),
    "同步画质" to listOf("原图", "预览图"),
    "RAW 处理" to listOf("保留原片", "提取 JPEG", "原片与 JPEG"),
    "传输通道" to listOf("自动", "优先 USB", "优先 Wi-Fi"),
)
private val groups = mapOf(
    "通用" to listOf("外观", "构图网格", "拍摄预设"),
    "照片与同步" to listOf("同步画质", "RAW 处理", "拍摄后自动同步", "跳过已同步", "同步完成通知"),
    "连接" to listOf("管理相机", "传输通道", "断线自动重连", "后台保持连接", "同步位置信息"),
)

/** 仅在工作区内保留偏好，系统级选项不会触发授权或后台服务。 */
@Composable
internal fun SettingsScreen(
    state: CameraUiState,
    bottom: Dp,
    preference: (String, String) -> Unit,
    presets: (List<Map<String, String>>) -> Unit,
    camera: (Body?) -> Unit,
) {
    var editing by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottom),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        groups.forEach { (group, keys) ->
            item {
                Column(Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                    Text(group, Modifier.padding(start = 12.dp, top = 22.dp, bottom = 8.dp),
                        fontSize = 14.sp, color = colors.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Column(Modifier.acrylic()) {
                        keys.forEachIndexed { i, key ->
                            val toggle = key !in options && key != "拍摄预设" && key != "管理相机"
                            val defaultOn = key in listOf("构图网格", "跳过已同步", "同步完成通知", "断线自动重连")
                            val checked = state.preferences[key]?.let { it == "开" } ?: defaultOn
                            val action = {
                                if (key == "管理相机") camera(state.current ?: state.history.firstOrNull())
                                else if (toggle) preference(key, if (checked) "关" else "开")
                                else editing = key
                            }
                            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = colors.outlineVariant.copy(alpha = 0.62f))
                            Row(Modifier.fillMaxWidth().heightIn(min = 58.dp).clickable(onClick = action)
                                .padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(key, Modifier.weight(1f))
                                if (toggle) {
                                    Switch(checked, null, colors = SwitchDefaults.colors(
                                        checkedTrackColor = Amber, checkedThumbColor = Ink,
                                        uncheckedTrackColor = colors.surfaceVariant, uncheckedThumbColor = colors.onSurfaceVariant,
                                    ))
                                } else if (key == "管理相机") {
                                    Text("›", color = colors.onSurfaceVariant, fontSize = 20.sp)
                                } else {
                                    val label = state.preferences[key] ?: options[key]?.first() ?: "${state.presets.size} 组"
                                    AnimatedContent(label, label = "设置选项") { choice ->
                                        Text("$choice   ›", color = colors.onSurfaceVariant, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("友连  ·  演示模式", Modifier.padding(22.dp), color = colors.onSurfaceVariant, fontSize = 13.sp)
        }
    }
    editing?.let { key ->
        LinkSheet({ editing = null }) { close ->
            Text(key, style = MaterialTheme.typography.titleLarge)
            if (key == "拍摄预设") {
                if (state.presets.isEmpty()) Text("在拍摄页点「预设」保存当前参数")
                state.presets.forEachIndexed { i, preset ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${preset["光圈"]}   ${preset["快门"]}   ISO ${preset["ISO"]}", Modifier.weight(1f))
                        TextButton(onClick = { presets(state.presets.filterIndexed { index, _ -> index != i }) }) {
                            Text("移除")
                        }
                    }
                }
                TextButton(onClick = { close {} }) { Text("完成") }
            } else {
                val choices = options.getValue(key)
                choices.forEach { value ->
                    val active = value == (state.preferences[key] ?: choices.first())
                    TextButton(onClick = { close { preference(key, value) } },
                        modifier = Modifier.fillMaxWidth().then(
                            if (active) Modifier.background(colors.primaryContainer, CircleShape) else Modifier)) {
                        Text(value)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsPreview() {
    LinkTheme(false) { SettingsScreen(CameraUiState(), 96.dp, { _, _ -> }, {}, {}) }
}

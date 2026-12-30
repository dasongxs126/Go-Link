package com.da.golink.camera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.da.golink.camera.model.Body
import com.da.golink.camera.model.CameraUiState
import com.da.golink.camera.model.LinkMode
import com.da.golink.camera.model.Photo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 驱动相机工作区的演示状态，不访问设备、网络或本地文件。 */
internal class CameraViewModel : ViewModel() {
    private val state = MutableStateFlow(CameraUiState())
    val uiState = state.asStateFlow()
    private var transfer: Job? = null

    /** 切换机身时保留原机身未完成的传输。 */
    fun connect(body: Body?, channel: LinkMode) {
        state.update {
            it.copy(
                current = body,
                history = if (body == null) it.history else listOf(body) + (it.history - body),
                channel = channel,
                interrupted = it.queue.isNotEmpty() && it.queue.first().body != body,
            )
        }
        runQueue()
    }

    /** 从历史列表移除机身。 */
    fun forget(body: Body) {
        if (state.value.current == body) connect(null, state.value.channel)
        state.update { it.copy(history = it.history - body) }
    }

    /** 记录本次演示的选项。 */
    fun preference(key: String, value: String) {
        state.update { it.copy(preferences = it.preferences + (key to value)) }
    }

    /** 应用拍摄参数。 */
    fun expose(values: Map<String, String>) {
        state.update { it.copy(exposure = values) }
    }

    /** 保存或移除拍摄预设。 */
    fun presets(values: List<Map<String, String>>) {
        state.update { it.copy(presets = values) }
    }

    /** 在当前机身的相册顶部插入一张样片。 */
    fun capture() {
        val body = state.value.current ?: return
        val count = (state.value.captures[body] ?: 0) + 1
        state.update { it.copy(captures = it.captures + (body to count)) }
        if (state.value.preferences["拍摄后自动同步"] == "开") enqueue(listOf(Photo(body, -count)))
    }

    /** 合并同步任务，同一张照片只排队一次。 */
    fun enqueue(photos: List<Photo>) {
        state.update { s ->
            val fresh = photos.filter { it !in s.local || s.preferences["跳过已同步"] == "关" }
            s.copy(queue = (s.queue + fresh).distinct())
        }
        runQueue()
    }

    /** 暂停或继续模拟传输。 */
    fun pause(value: Boolean) {
        state.update { it.copy(paused = value) }
        runQueue()
    }

    /** 清空待同步任务，保留已同步的照片。 */
    fun cancel() {
        transfer?.cancel()
        state.update { it.copy(queue = emptyList(), progress = 0, paused = false, interrupted = false) }
    }

    private fun runQueue() {
        transfer?.cancel()
        transfer = viewModelScope.launch {
            while (state.value.queue.isNotEmpty() && !state.value.paused) {
                val next = state.value.queue.first()
                if (next.body != state.value.current) {
                    state.update { it.copy(interrupted = true) }
                    break
                }
                delay(100)
                state.update {
                    if (it.progress < 95) it.copy(progress = it.progress + 5)
                    else it.copy(queue = it.queue.drop(1), local = it.local + next, progress = 0)
                }
            }
        }
    }
}

package com.da.golink

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * MVVM 演示 ViewModel。
 *
 * UI 状态只通过 [StateFlow] 暴露，不使用 LiveData；Compose 侧用 collectAsState() 收集。
 */
class GreetingViewModel : ViewModel() {
    private val _greeting = MutableStateFlow("Hello, 友连!")
    val greeting: StateFlow<String> = _greeting.asStateFlow()

    private var counter = 0

    fun nextGreeting() {
        counter++
        _greeting.value = "Hello #$counter"
    }
}

# 跨平台状态与异步架构约束

适用于新增或修改 Repository、设备连接/协议数据层、ViewModel、业务状态、跨功能通知或异步任务的实现与评审。沿用对应业务包的分层和接口约定。共享代码使用 Kotlin Coroutines 和 Flow/StateFlow。

## 1. Repository 或数据层异步入口必须可从主线程安全调用

- 在实际执行阻塞 I/O 的 Repository、设备连接层或数据源内部切换到 I/O 调度器；CPU 密集型工作使用 `Dispatchers.Default`。调用方不负责为内部实现切换调度器。
- 声明 `suspend` 本身不会把阻塞操作移出主线程；文件读写、数据库等等待与阻塞操作必须在实现内部切到合适的调度器或使用可取消的挂起 API。
- 因既有调用方需要保留的同步阻塞接口仅限后台线程调用，并须明确标注线程约束。新增协程入口优先直接使用可取消的挂起 API，不通过阻塞等待方式桥接回调。

正例：底层读取会阻塞时，数据层内部负责切换调度器。

```kotlin
suspend fun readProfile(): Profile = withContext(ioDispatcher) {
    readBlocking()
}
```

## 2. 异步任务必须有生命周期所有者

- Repository/数据层提供可等待、可取消的操作；页面发起的业务任务由调用方的生命周期作用域管理，例如 ViewModel 使用 `viewModelScope`。Repository 内需要并行时，子任务必须随本次调用取消。
- 禁止在 Repository 内临时创建独立作用域并启动无人管理的任务。确需超出调用方生命周期的任务（例如应用级同步、前台服务中的连接任务），由明确的长期所有者（如 Service、WorkManager 或应用级管理器）管理，明确取消条件、失败处理及重复触发策略。

反例：Repository 自建作用域，调用方无法等待结果，也不拥有任务的取消权。

```kotlin
class DeviceRepository {
    fun refresh() {
        CoroutineScope(Dispatchers.IO).launch {
            // 刷新设备状态
        }
    }
}
```

正例：ViewModel 发起任务并拥有生命周期，`repository.refresh()` 是挂起操作。

```kotlin
class DeviceViewModel(private val repository: DeviceRepository) : ViewModel() {
    fun refresh() {
        viewModelScope.launch {
            repository.refresh()
        }
    }
}
```

## 3. 每份业务状态必须有唯一事实来源

- 为每份业务数据确定权威来源和写入入口；其他层观察或派生展示状态，不维护另一份可独立写入的同一业务数据。
- 已有本地存储作为事实来源时，由 Repository 写入，UI 经由 ViewModel 观察更新。根据业务选择状态持有者，无需为每份状态引入数据库。

## 4. 异步接口按语义选型

- 新增 Kotlin 业务接口时，一次操作等待一个结果用 `suspend`，持续观察数据变化用 `Flow`，需要随时读取当前值的 UI 状态通常用 `StateFlow`。
- 回调接口在数据层边界适配为挂起或流式接口，同一操作保持一个语义匹配的业务入口；一次性 UI 效果按页面约定及其生命周期、重放需求选择传递方式，不把它当作持续状态，也不为统一接口把单次请求包装成 `Flow`。
- 接口数据在数据层边界解析，共享逻辑使用跨平台类型。

## 5. 禁止用全局事件总线隐藏业务依赖

- 必须执行的业务操作通过显式接口调用；状态同步通过观察事实来源完成。不得依赖全局事件总线的隐式订阅者或订阅顺序完成业务流程。
- 系统广播或确需一对多的跨功能通知可以使用事件机制，须明确事件来源、订阅生命周期和交付语义。

反例：连接流程通过全局事件隐式依赖另一个模块更新状态。

```kotlin
FlowBus.post(DeviceConnectedEvent())

// 另一个模块
FlowBus.subscribe<DeviceConnectedEvent> {
    // 更新设备信息
}
```

## 6. 失败和取消必须有明确语义

- 数据层按需将底层异常转换为可识别的错误，业务层定义失败语义，UI 决定如何反馈。禁止空捕获、把失败当成功返回，或让需要处理失败的调用方无从感知。
- 协程代码捕获宽泛异常或使用 `runCatching` 转换错误时，必须继续传播协程取消，不得把 `CancellationException` 当作业务失败。

反例：空捕获吞掉失败，也可能吞掉协程取消。

```kotlin
try {
    repository.readProfile()
} catch (e: Exception) {
}
```

正例：确需捕获宽泛异常时，先传播取消，再处理业务失败。

```kotlin
try {
    repository.readProfile()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    // 按当前层约定处理或传递失败
}
```

## 7. 异步等待优先挂起

- 协程内优先使用已有挂起 API 等待结果；禁止在主线程用 `Future.get()`、`CountDownLatch.await()`、`BlockingQueue.take()` 等阻塞等待。无法替换的阻塞 API 在执行处切换到合适的后台调度器。
- 将单次回调适配为挂起接口时，优先使用 `suspendCancellableCoroutine`，传递成功和失败；底层支持取消或解绑时，将其接到协程取消。
- 无法替换阻塞 API 时，将调用移到 I/O 调度器；这仍会阻塞执行该调用的后台线程。

```kotlin
suspend fun connectDevice(): DeviceSession = suspendCancellableCoroutine { continuation ->
    device.connect { session ->
        continuation.resume(session)
    }
}
```

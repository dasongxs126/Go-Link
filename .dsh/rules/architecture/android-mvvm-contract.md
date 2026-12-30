# 跨平台 MVVM 契约

适用于 Compose 中新增或重构的业务 ViewModel。 [Compose 页面开发规范](../conventions/compose-page-development.md)

## 结构与注入

- 业务 ViewModel 继承 AndroidX `ViewModel`，通过构造函数注入依赖，由宿主按生命周期提供实例。ViewModel 以具体类实现，需要复用状态或操作时再提取共享基类。
- ViewModel 持有页面状态并暴露业务操作；Repository、设备连接层或数据源负责数据读写，页面只观察状态并调用 ViewModel 方法。不要为单次使用的逻辑提前拆分无意义父类或接口。
- 页面只依赖 ViewModel 暴露的状态和操作，不直接把设备连接对象、Adapter 或 Android `Context` 放进 ViewModel。需要资源的文案由页面侧或资源持有方处理，ViewModel 不持有 Activity/View 引用。

## 状态与效果

- 业务 UI 状态由 ViewModel 写入，调用方读取同一份状态。新增页面优先使用 `StateFlow` + 生命周期感知收集。
- 持续状态与一次性效果分开，如提示、关闭、导航等已消费效果在重新收集时不得重放；使用 `Channel`/`SharedFlow` 或现有回调机制，不把一次性效果当作持续状态。
- 页面参数、平台能力和依赖通过构造参数或方法参数传入，不在 ViewModel 中保存 Fragment、View 或 Activity 实例。

## 生命周期与作用域

- ViewModel 作用域跟随页面或导航图，页面退出时释放；异步任务统一使用 `viewModelScope` 或明确的生命周期所有者。
- 新增或重构页面时，页面重建需要保留的输入、选项或状态通过 `SavedStateHandle` 或现有恢复机制保存。
- 异步所有权、失败语义和取消处理遵守 [跨平台状态与异步架构约束](android-state-and-async.md)。

## 交付核对

- 核对依赖注入可用，状态由单一来源写入，一次性效果只消费一次。
- 页面重建后必要状态可恢复；页面销毁后协程任务随作用域取消。
- 构建和测试按项目根规则及当前任务的明确要求执行。

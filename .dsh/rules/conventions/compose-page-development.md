# Compose 页面开发规范

适用于共享 Compose 业务页面。依赖由版本目录声明并在对应模块引用。已有页面的局部 UI 修改沿用所在区域的实现方式。

## 动手前核对

1. 新增、迁移或修改 Compose UI 时，先按 [Compose UI 落地规则](../ui/android-ui-implementation-rules.md) 核对本次涉及的共享 UI、颜色和资源，再确定页面布局。修改已有组件调用时，从当前调用和组件实现查起。
2. 开发和迁移业务页面都要先确定业务归属包，并按同一套要求接通页面宿主/路由、Screen、UiState、ViewModel 和依赖注入。只要任务要求迁移业务页面，即使任务描述只提到界面，也要完成整条接入链。 [跨平台 MVVM 契约](../architecture/android-mvvm-contract.md)

## 页面分层与宿主

| 位置 | 职责 |
| :--- | :--- |
| androidApp、desktopApp、iosApp | 作为页面宿主承载 Compose 页面，提供导航、平台能力与生命周期；接入业务时只在边界处理 Intent/Bundle 参数并转成类型化参数。 |
| 业务包 `ui/` | 持有业务 `Route`、`Screen`、UI model 和拆出的组件；页面只接收状态与回调。 |
| 业务包 `viewmodel/` | 持有 ViewModel，用构造函数注入 Repository/连接层依赖。 |
| `shared/ui/` | 跨功能复用的 Compose 组件与通用视觉能力；仅当前功能使用的组件留在所属业务包。 |

- 独立全屏页面复用各平台宿主及已有导航；需要引入 Compose Navigation 或新的宿主体系时，先说明方案并与用户确认。
- 页面内切换/步骤弹窗等局部返回先由当前页面处理；涉及系统返回时明确由宿主还是 Compose 页面消费。
- 宿主将平台启动参数转换为类型安全的页面参数。
- Android 端的权限请求和文件选择使用 `rememberLauncherForActivityResult`，权限结果按业务处理允许、拒绝、不再询问及设置页返回。

## 页面目录与文件

新页面对应的代码放在所属业务包下，按实际需要创建文件，简单页面不硬拆：

```text
src/commonMain/kotlin/com/da/golink/<业务包>/
├── ui/
│   ├── <Page>Route.kt           # 需要独立路由或宿主接入时
│   ├── <Page>Screen.kt
│   └── <Page>Components.kt      # 拆出的组件与预览
├── model/
│   ├── <Page>UiState.kt
│   └── <Page>Effect.kt          # 有一次性效果时
└── viewmodel/
    └── <Page>ViewModel.kt
```

- 页面资源放在 `src/commonMain/composeResources/`，平台专用资源由各宿主管理。
- 需要数据访问或平台桥接职责时在现有业务包下增加 `data/`，按实际需要放 Repository、数据入口、平台接口或 mapper；不要为简单页面强行分层。

## 组件复用、拆分与预览

- 完成现有共享 UI/控件（`shared/ui`、`shared/ui/widget`、`shared/ui/glass` 及现有 Drawable/颜色资源）的核对后，再决定业务组件如何拆分。能满足需求的现有能力直接复用，不重复实现。
- 拆出的页头、内容区、列表项、操作区等业务组件各自在 `ui/` 下使用一个同名 Kotlin 文件；文件可包含该组件的预览和专用辅助代码，简单布局留在所属组件内。
- 每个独立实现的 Compose 组件在同一文件提供至少一个可单独渲染的 `@Preview`，预览直接调用组件并使用项目主题、样例数据和回调。

## ViewModel 注入

- 业务 ViewModel 继承 AndroidX `ViewModel`，由宿主按生命周期提供实例。具体契约见 [跨平台 MVVM 契约](../architecture/android-mvvm-contract.md)。
- 构造依赖由宿主提供；页面运行时参数在边界解析后传入 ViewModel 方法或 `SavedStateHandle`，不把原始 Intent/Bundle 留到 Screen。
- `Route` 按页面生命周期收集状态并消费一次性效果，再将状态和回调交给 `Screen`。`Screen` 只接收状态与回调，管理焦点、滚动、动画等局部 UI 状态；首次加载绑定到页面实例或加载条件，避免重组重复发起请求。

## 请求与界面

- 页面用 UI state 表达首次加载、内容、空态、首次失败、保留内容的刷新和刷新失败；沿用现有 ViewModel 的 `StateFlow` 状态契约。异步所有权、失败和取消遵守 [跨平台状态与异步架构约束](../architecture/android-state-and-async.md)。
- 系统栏/edge-to-edge、键盘和输入框避让遵守 [Compose UI 落地规则](../ui/android-ui-implementation-rules.md) 与 [输入框与软键盘协同规则](../ui/keyboard-ime-rules.md)。明确由宿主或页面容器处理 Insets，避免重复消费。
- 页面重建后需要保留的选项或输入，通过 `SavedStateHandle` 或现有恢复机制保存。

## 交付核对

- 对照本次 diff 核对共享 UI 的实际调用参数与颜色引用；新增业务组件或外层容器时确认现有能力缺口或说明原因。检查 Screen 按组件组装，每个拆出的组件都有可单独渲染的 `@Preview`。
- 核对 ViewModel 的依赖注入、状态由单一来源写入、一次性效果只消费一次、页面销毁后异步任务随作用域取消。
- 核对首次加载、空态、失败重试、刷新与重复请求，以及权限结果、系统栏和 IME 避让。
- 编写测试、执行测试、编译、安装和运行按项目根规则及当前任务的明确要求执行。 [项目规则入口](../../../AGENTS.md) · [构建流程](../processes/build.md)

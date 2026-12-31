# Product

<!-- impeccable:product-schema 1 -->

## Platform

adaptive

## Users

摄影爱好者和需要远程控制相机的人，在拍摄现场、移动中或桌面前整理照片时使用友连。移动端偏向现场快速操作，PC 端偏向更宽的监看、控制和整理工作。

## Product Purpose

友连连接相机，提供取景、拍摄、相册查看和照片同步能力。成功意味着用户能在不离开拍摄节奏的情况下完成控制和整理。

## Positioning

把相机控制和照片同步放在同一个轻量工作区中，并在移动端和桌面端保持一致的操作模型。

## Operating Context

移动端主要在拍摄现场或移动中使用，用户需要快速查看状态、调整参数、拍摄并处理照片。PC 端用于更宽的监看、相机控制和照片整理布局，支持 Windows、Linux 和 macOS 桌面发行包。桌面工作区使用左侧导航栏，窗口布局会根据可用宽度在展开与紧凑状态间调整。

## Capabilities and Constraints

现有产品包含相册、拍摄、设置、相机连接、曝光参数、预设和同步队列。共享层使用 Compose Multiplatform，移动端需要遵循 Android 的触控尺寸、系统返回和明暗模式约束，PC 端使用窗口化工作区、左侧导航和桌面输入方式。移动端与 PC 端共享主要工作流和操作模型，并根据屏幕宽度调整导航与布局。

## Brand Commitments

产品名为“友连”。跨端保持一致的工作区语言，移动端视觉改造采用透明液态玻璃作为主要材质，减少无必要的大圆形按钮，动画保持自然、克制并服务于状态变化。PC 端保留同一套品牌色彩、控件语义和状态表达，同时适配更宽的工作区。

## Evidence on Hand

现有 Compose 页面和演示截图位于 `src/commonMain/kotlin/com/da/golink/` 与 `androidApp/src/screenshotTestDebug/reference/`。PC 入口位于 `desktopApp/src/main/kotlin/com/da/golink/main.kt`，共享工作区包含桌面左侧导航和宽屏预览。没有提供真实相机或用户照片素材，当前页面使用演示样片。

## Product Principles

- 拍摄现场优先保证状态和操作清晰
- 相册整理保持连续、低打扰的浏览节奏
- 移动端与 PC 端共享工作流，同时尊重各自的屏幕尺寸和输入方式
- 玻璃材质服务于层级和上下文，不遮挡内容
- 动画解释状态变化，不制造额外等待

## Accessibility & Inclusion

移动端交互控件保持 Android 最小触控尺寸，系统返回和明暗模式需要可用。PC 端需要适配鼠标、键盘和可调整窗口尺寸。文字和图标需要在浅色与深色模式下保持可读。

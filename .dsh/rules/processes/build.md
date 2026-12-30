# Go-Link 构建流程

授权范围见[工程地图](../../../AGENTS.md)。默认由用户编译、安装、编写和执行测试。下列命令仅在用户明确授权相应操作后使用。在独立工程根目录执行，等待命令退出。

## 平台与命令

- Android 诊断用 `jugg version` 和 `jugg status`。确认 IDE 关联本工程的 `androidApp` 后，增量编译用 `jugg compile`。没有待编译文件时说明没有新产物。
- Android 全量构建或恢复基线优先 `jugg gradle-build`，它可能安装和启动应用，需先核对授权。Jugg 无法完成目标或需要独立 APK 时用 `./gradlew :androidApp:assembleDebug`。先查第一条错误，源码错误本身不构成切换理由。
- PC 启动选择 IDE 的 Desktop 配置或 `./gradlew :desktopApp:run`。为当前系统打包用 `./gradlew :desktopApp:packageDistributionForCurrentOS`。
- iOS 在 macOS 打开 `iosApp/GoLink.xcodeproj`。Xcode 构建阶段通过本工程 Wrapper 生成 `GoLinkShared`，目标为 ARM64 真机和 Apple Silicon 模拟器。
- 只运行单测时按目标用 `./gradlew :desktopTest`、`./gradlew :desktopApp:test` 或 `./gradlew :androidApp:testDebugUnitTest`，不附带部署。
- 依赖版本以本仓库版本目录为准，Android SDK 路径只放在本地 `local.properties`。

## 构建结束后的资源处理

- 构建、测试或发布命令结束后，如果发现系统内存使用过高，应主动检查仍在运行的构建相关进程。
- 对已经不再承担当前任务的 Gradle Daemon、Kotlin 编译守护进程等构建进程，应主动停止或清理，释放内存。
- 停止进程前需要确认其属于当前构建链路或已空闲，避免误杀用户正在使用的 IDE、调试器、模拟器或其它无关任务。
- 优先正常停止空闲进程，只有确认普通停止无效且进程确属构建残留时，才考虑按 PID 终止。

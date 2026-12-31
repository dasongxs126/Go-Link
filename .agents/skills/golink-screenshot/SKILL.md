---
name: golink-screenshot
description: "为 Go-Link 导出 Compose 页面截图。根据用户选择的 Android、Desktop 或 iOS 平台调用对应的本地主机截图任务，并说明输出目录与平台限制。"
metadata:
  short-description: "按平台导出 Go-Link Compose 页面截图"
---

# Go-Link 截图导出

用于导出 Go-Link 的 Compose 页面截图。先确认目标平台，再运行同目录下的 `scripts/export-screenshot.sh`。不要把 Android 的截图任务用于 Desktop 或 iOS。

## 平台路由

| 用户选择 | 渲染链路 | 命令 | 输出位置 |
| --- | --- | --- | --- |
| Android | `com.android.compose.screenshot` | `scripts/export-screenshot.sh android` | `androidApp/src/screenshotTestDebug/reference/` |
| Desktop / PC | Roborazzi Compose Desktop | `scripts/export-screenshot.sh desktop` | `build/outputs/roborazzi/` |
| iOS | Roborazzi Compose iOS（需单独接入 iOS 测试源集） | `scripts/export-screenshot.sh ios` | `build/outputs/roborazzi/` |

Android 和 Desktop 任务可在 PC 主机执行，不需要连接手机。iOS 任务必须在 macOS 上运行，并使用 iOS Simulator 的 Kotlin/Native 测试目标。

## 使用流程

1. 用户明确平台时直接使用对应参数。用户只说“截图”时，询问 `android`、`desktop` 或 `ios`，不要自行猜测。
2. 运行脚本前检查当前目录是项目根目录。脚本会拒绝在错误目录执行。
3. 需要生成基准图时使用默认记录模式。需要核对已有基准图时使用 `--verify`。
4. 任务失败时先报告 Gradle 的第一条实际错误。不要为了绕过错误切换到另一平台或自动修改业务代码。
5. 完成后报告平台、执行的任务和截图目录。截图文件属于生成产物，是否纳入版本控制由用户决定。

## 命令示例

```bash
scripts/export-screenshot.sh android
scripts/export-screenshot.sh desktop
scripts/export-screenshot.sh ios
scripts/export-screenshot.sh desktop --verify
```

Android 使用 `updateDebugScreenshotTest` 生成或更新参考截图，使用 `validateDebugScreenshotTest` 校验。Desktop 使用 `recordRoborazziDesktop` 生成、`verifyRoborazziDesktop` 校验。当前项目尚未接入 iOS Roborazzi 测试源集，iOS 入口会报告未接入状态。

## 当前范围

截图入口扫描 `com.da.golink` 下的 Compose `@Preview`。Android 的 screenshotTest 与 Desktop/iOS 的 Roborazzi 是独立渲染链路，同一页面在不同平台的字体、密度和抗锯齿结果可能不同，因此不要跨平台直接比较像素。

# 命名规范与代码风格

## 代码风格

- Kotlin 代码遵循 Android Studio 默认格式。
- 使用 4 空格缩进，禁止 Tab。
- 保持 import 有序。
- Java 与 Kotlin 的目标版本均为 17。

## 命名规范

- 类名使用 `PascalCase`。
- 方法和字段使用 `camelCase`。
- 包名保持小写，例如 `com.da.golink.camera.gallery`。
- Android 资源统一使用 `snake_case`。
- Compose 资源使用小写下划线命名，图标沿用 `ic_*` 前缀。
- 优先复用本工程已有主题和资源，避免在业务页面重复硬编码颜色。

## 测试命名

- 共享测试放 `src/commonTest/`，桌面专用测试放 `src/desktopTest/`，宿主模块测试放对应的 `src/test/`。测试文件以 `Test` 结尾。
- 新增 `androidTest` 插桩测试时先补充测试依赖与构建配置。

## 文档语言

- 使用计划文档（`task_plan.md`、`findings.md`、`progress.md` 等）时使用中文书写。

# Go-Link（友连）工程地图

## 项目简介
独立的 Compose Multiplatform 工程。应用中文名为「友连」，Kotlin 基础包、Android applicationId 和 iOS Bundle ID 均为 `com.da.golink`。支持 Android、iOS、PC（Windows、Linux、macOS），不包含 Web。当前演示页面使用 Haze，移动端底部导航，PC 左侧竖向导航。

## 技术栈
- Kotlin 2.4.21、JVM 17、Compose Multiplatform 1.13.0、Haze 2.3.0。版本以 `gradle/libs.versions.toml` 为准。
- Gradle Wrapper 9.6.0、AGP 9.5.3，Android minSdk 24、compileSdk 37.1。独立打开本目录，使用兼容的 Android Studio 和 JDK 17 或更高版本。
- MVVM + Repository，使用协程与 StateFlow。共享层通过构造函数接收依赖，各平台宿主装配具体实现。`commonMain` 不引入 Android 专用依赖注入框架。
- 本机命令输出规则见 [.dsh/RTK.md](.dsh/RTK.md)。

## 全局红线
1. **Git 操作**: 遵守 `.dsh/rules/processes/git/git.md`；未经用户明确要求，不执行 `git commit`、`git push`、`git rebase`、`git reset`。
2. **构建与验证**：默认由用户编译、安装、编写和执行测试。仅在用户明确要求时执行相应操作。Android 本地构建优先用全局 `jugg`，确认它无法完成目标后再用本工程 Wrapper。PC 用 Wrapper，iOS 用 Xcode。仅 JVM 单测可直接用 Wrapper。技能和插件遵循相同授权范围。
3. **防过度设计**：
   - **防过度防御**：几乎不会发生的边界/并发问题，讲清概率并经用户确认后再加，严禁为“理论上更稳”私自膨胀代码
   - **入口单次校验**：外部数据只在边界校验一次，内部靠类型系统流转，禁止层层重复判断
   - **拒绝提前抽象**：单次使用逻辑就近内联，不随意提前拆分无意义 helper。业务 ViewModel 按现有页面习惯直接用具体类实现，详见下方 MVVM 契约
   - **控制复杂度**：非必要不用 try/catch，能单函数清晰搞定的别硬拆
4. **接口实体防混淆**：Android 端新增或修改由 Gson 等通过反射序列化或反序列化的接口请求、响应实体，必须为实际参与读写的类添加 `androidx.annotation.Keep`，包括嵌套对象及集合元素类型。无法使用注解时，才为具体类型添加 `-keep` 规则；同一类型只使用一种防混淆方式。用于声明 JSON 字段名或兼容别名的 `@SerializedName` 按接口契约保留。按固定 JSON 键手工读写的内部模型无需加保护。
5. 默认用简单易懂的中文讲解，用户要求时再深入展开。
6. **任务范围**：只做用户提出的任务。超出任务范围的修改，非必要不做。若判断某项额外工作确有必要，先说明原因，等用户确认后再执行
7. **代码检索**：优先使用 CodeGraph MCP。MCP 不可用时先用本机 `codegraph` CLI。查询未命中或结果过期时，按下方流程核对并更新索引，再用 CodeGraph 重查。

## CodeGraph 检索与索引更新

- 在本项目根目录用 `codegraph status --json` 检查索引。首次缺少索引时，先用 `codegraph init --local-only --yes` 建立本地索引。
- 符号未命中时，用 `codegraph files --pattern '<文件路径或模式>'` 核对目标文件。文件已收录时，优先用 `codegraph node --file <路径>` 定向读取，字符串和配置键可能未作为符号收录。
- 目标文件缺失或结果过期时，先执行一次 `codegraph sync`，再用 CodeGraph 重查目标。仅在索引明确建议重建，或确认应收录的源码在同步后仍缺失、过期时，执行 `codegraph index` 全量重建并复查。不要因无关待更新项或关键词未命中反复重建。
- 仅当 CodeGraph 不可用、文件不在索引支持范围、更新失败或重查仍无法取得所需信息时，使用本地搜索或读取补足缺口。后续代码检索仍优先使用 CodeGraph。

## 模块与目录约定

- 根模块托管共享代码 `src/commonMain/kotlin/com/da/golink/` 和资源 `src/commonMain/composeResources/`。平台启动入口在 `androidApp/`、`desktopApp/`、`iosApp/GoLink.xcodeproj`，iOS 桥接代码在 `src/iosMain/`。
- 根据实际功能划分业务包。跨功能复用才放 `shared/`，按需建包。共享代码不得直接引用 Android 专用类。
- 依赖在 `gradle/libs.versions.toml` 统一声明，由对应的 `build.gradle.kts` 引用。

## 规则导航

| 任务场景 | 查阅文件 |
| :--- | :--- |
| 本地构建、构建诊断、JVM 单元测试 | `.dsh/rules/processes/build.md` |
| 新增或修改业务状态、异步任务、Repository 或跨功能通知 | `.dsh/rules/architecture/android-state-and-async.md` |
| 新增或重构业务 ViewModel（Compose） | `.dsh/rules/architecture/android-mvvm-contract.md` |
| 新增、迁移或修改 Compose 业务页面 | `.dsh/rules/conventions/compose-page-development.md` |
| Compose UI 布局/尺寸/资源落地 | `.dsh/rules/ui/android-ui-implementation-rules.md` |
| 输入框与软键盘协同（Compose） | `.dsh/rules/ui/keyboard-ime-rules.md` |
| 安全配置与依赖调整 | `.dsh/rules/processes/resource-security.md` |
| Git 与 PR 规范 | `.dsh/rules/processes/git/git.md` |
| 命名规范与代码风格 | `.dsh/rules/conventions/naming.md` |
| 生成或修改 Java/Kotlin 类、字段、方法及其注释 | `.dsh/rules/conventions/comment-rules.md` |

## 规则机制

- 根目录 `AGENTS.md` 只保留常驻工程地图、全局红线和导航；详细约束按主题拆分在 `.dsh/rules/`，命中对应任务场景时再按路径查阅，不预先全部读入。
- 规则文件之间使用相对链接，导航和跨文件引用以当前路径为准。

## 模块专属规则
编辑各模块时，优先读取目标目录下的 `AGENTS.md`（如有）。新增子目录规则时同步更新本导航。

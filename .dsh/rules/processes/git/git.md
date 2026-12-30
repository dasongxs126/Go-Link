# 提交与 Pull Request 规范

提交信息使用中文，标题采用 Conventional Commits 前缀：`<type>(<scope>): <简述>`，使用现在时，单次提交只聚焦一个变更点。常用 type：`feat`、`fix`、`refactor`、`docs`、`chore`、`ci`、`test`；scope 取涉及范围（如 `shared`、`android`、`ios`、`desktop`、`build`）。

示例：

```text
feat(desktop): 支持调整窗口大小
fix(android): 修复底部导航遮挡
```

## 关联信息

- 提交信息可只写标题；需要说明原因时在空行后使用中文正文简述，不罗列本次全部改动（改动内容以 `git show` 为准）。
- 有任务或 issue 链接时可在正文附上。
- Pull Request 需说明影响范围（共享层 / androidApp / iosApp / desktopApp）、目标构建类型与验证方式（如 `./gradlew :androidApp:testDebugUnitTest`）；涉及 UI 的改动应附截图或录屏；涉及依赖、签名或构建配置调整时单独说明。

## Git 操作授权

代理默认不得执行任何 `git commit`、`git push`、`git rebase`、`git reset` 等会改写或推进版本库历史、远端状态的操作。只有在用户明确下达相关指令后，才可以执行对应的 Git 提交或历史改动命令。

## 防止漏提文件

- 开发时默认不自动暂存。交付前对照本次新增、修改、删除和重命名的文件清单，检查 `git status --short --untracked-files=all`，包括 `??` 标记的代码、资源和配置。应提交的新文件未出现时，用 `git check-ignore -v -- <路径>` 排查。手动提交时提醒用户仍未跟踪的任务文件。
- 用户要求暂存或提交时，只对本次范围内的文件按精确路径执行 `git add -- <路径>`。禁止 `git add .`、`git add -A` 或夹带无关改动。保留用户已有的暂存内容，文档仅在用户明确要求纳入时暂存。
- 提交前用 `git diff --cached --name-status` 对照任务清单核查待提交内容。提交后用 `git show --name-status --format= HEAD` 核对实际提交，再检查工作区和未跟踪文件。若有遗漏，明确列出，不能将任务报告为已全部提交。

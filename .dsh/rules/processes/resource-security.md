# 安全配置规范

- 本地 SDK 路径、发布签名信息（`RELEASE_STORE_FILE`、`RELEASE_STORE_PASSWORD`、`RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`）只写入 `local.properties`，不要入库。
- 不要新增密钥、签名文件（`*.jks` / `.signing/`）、环境专用地址或服务凭据到版本库。
- 调试签名只用于本地开发，发布签名和凭据不得入库。
- 修改 `gradle/libs.versions.toml`、各模块的 `build.gradle.kts` 中的依赖，或 `tools/` 下脚本时，按依赖/工具变更说明原因与影响。

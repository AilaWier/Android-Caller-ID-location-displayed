# CallLocation

为没有中国大陆手机号归属地数据的手机（例如部分欧版三星设备）提供来电归属地悬浮显示。

## 功能

- **离线归属地查询**：内置中国大陆手机号码前 7 位号段数据库，显示省份、城市和运营商（数据库有记录时）。
- **不联网查询**：应用不声明 `INTERNET` 权限；数据库在构建 APK 时下载并打包，安装后查询完全离线。
- **不干预通话**：只显示悬浮窗，不拦截、不静音、不挂断来电。
- **Android 兼容性**：保留当前稳定构建配置；Android 17 设备仍需实际来电测试验证系统角色和悬浮窗行为。

## 使用

1. 从 [Releases](https://github.com/AilaWier/Android-Caller-ID-location-displayed/releases) 下载 APK。
2. 安装并打开应用，授予悬浮窗权限，并将应用设为来电识别应用（如果系统提供该选项）。
3. 使用“测试解析”输入 `+8613800138000` 验证；测试号码的数据库结果取决于数据记录。
4. 用真实的中国大陆手机来电进一步验证。

## 数据来源与许可

- 数据库来源：[hiwjd/phonedata](https://github.com/hiwjd/phonedata)，固定到提交 `9777f23d9b78b751be030db6f477e5ebb375bea6`（数据项目 README 标注为 2025 年 11 月更新，约 517,878 条号段记录）。
- 该项目采用 GNU GPL v3；构建时会将其 LICENSE 放入 APK 的 assets 目录。数据库来自公开数据汇整，作者不保证每条记录绝对准确。
- APK 构建流程会在构建阶段下载数据库并检查文件大小。下载失败时构建会失败，不会静默生成缺少数据库的 APK。

## 自动构建

推送到 `main` 后，GitHub Actions 自动构建 APK 并更新 `latest` Release，也可在 Actions 页面手动运行。未配置签名密钥时生成 debug 签名 APK；覆盖安装可能需要先卸载旧版本。要支持覆盖升级，请配置仓库 Actions Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。

## 已知限制

归属地数据库只覆盖中国大陆手机号号段；海外号码、非手机号、未收录号段会显示“未找到归属地”。归属地是号码号段信息，不代表来电者当前所在位置。

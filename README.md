# CallLocation

给没有国内归属地数据的手机（如欧版三星）在来电时显示号码归属地。

- 离线：基于 Google libphonenumber 的号段数据
- 不联网：Manifest 里没有声明 INTERNET 权限
- 不拦截、不静音，只弹悬浮窗

## 使用
1. 从 [Releases](https://github.com/AilaWier/Android-Caller-ID-location-displayed-/releases) 下载 APK 安装
2. 打开应用，依次点“授予悬浮窗权限”和“设为来电识别应用”
3. 用“测试解析”输入 `+8613800138000` 验证数据正常

## 自动构建
推送到 `main` 后，GitHub Actions 自动构建 APK 并更新 Releases 的 `latest` 版本。也可在 Actions 页面手动运行构建。

> 未配置签名密钥时生成 debug 签名 APK；安装新构建前，可能需要先卸载旧版本。若要支持覆盖升级，请在仓库 Actions Secrets 中配置 `KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。

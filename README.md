# 反重力安卓 Remote

Google Antigravity 官方 Remote Control 的安卓专属增强客户端（Android 8.0+）。

## 核心功能

- **全量简体中文汉化**：基于 AndroidX WebKit 跨源 `iframe` 原生全框架注入，内置 6,276 条精确词条 + 338 条动态正则规则（致谢 [Antigravity-Chinese-Localization](https://github.com/antigravity-cn-community/Antigravity-Chinese-Localization)），自动跳过代码块与输入框；支持在线一键热更新词典，无需重装 APK。
- **应用内自动升级**：原生接入 GitHub Releases API，5G / VPN / Wi-Fi 下均可应用内自动检测新版本、一键下载并覆盖安装（完整保留 Google 登录态，无需重新登录）；也支持在对话内直接点击 `.apk` 链接下载安装。
- **浅色 / 深色 / 跟随系统三态皮肤**：状态栏、导航栏、工具栏与网页主题同步切换，内置移动端代码块横向滑动优化与 85%～110% 字号缩放。
- **多账号一键切号**：顶部「切号」基于 Google 原生多会话机制一键切换账号，自动识别并收录新登录的 Google 账号；可选开启断连自动跟切。
- **模型额度一键直达**：顶部「额度」按钮快速打开模型与账号额度面板，支持剩余额度与重置倒计时汉化。
- **快捷指令条 & 沉浸全屏**：支持自定义常用快捷指令一键填入对话框；一键隐藏顶栏进入全屏对话视野。
- **任务提醒 & 连接保活**：任务完成或等待授权审批时触发手机通知栏 + 震动提醒；支持屏幕常亮防息屏、网络切换自动唤醒与断连自动重连看门狗。

## 下载与升级

前往 [Releases 页面](https://github.com/707717997/antigravity-remote-android/releases/latest) 下载最新签名版 APK，安装后后续版本可直接在 App 内 **设置 → 立即检查 APK 更新** 一键原地升级。

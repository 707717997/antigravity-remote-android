<div align="center">

<img src="docs/banner.svg" alt="反重力安卓 Remote" width="100%" />

<br/>

[![Latest Release](https://img.shields.io/github/v/release/707717997/antigravity-remote-android?style=for-the-badge&color=2563EB&label=%E6%9C%80%E6%96%B0%E7%89%88%E6%9C%AC)](https://github.com/707717997/antigravity-remote-android/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/707717997/antigravity-remote-android/releases/latest)
[![i18n](https://img.shields.io/badge/%E4%B8%AD%E6%96%87%E8%AF%8D%E6%9D%A1-6276%2B%20%2F%20338%E6%AD%A3%E5%88%99-0EA5E9?style=for-the-badge)](#核心特性)
[![Auto Update](https://img.shields.io/badge/%E5%BA%94%E7%94%A8%E5%86%85%E5%8D%87%E7%BA%A7-GitHub%20Releases-0F766E?style=for-the-badge)](#安装与自动升级)

<p align="center">
  <a href="#核心特性">核心特性</a> •
  <a href="#安装与自动升级">安装与自动升级</a> •
  <a href="#架构与原理">架构与原理</a> •
  <a href="#使用技巧">使用技巧</a> •
  <a href="#版本历程">版本历程</a>
</p>

</div>

---

## 简介

**反重力安卓 Remote** 是专为 **Google Antigravity** 官方 Remote Control 打造的轻量级 Android 客户端（体积仅 ~1 MB，无广告、无后台常驻冗余服务）。  
它解决了手机浏览器访问 Antigravity 网页端时的**全英文菜单、切后台断连、多账号切换繁琐、缺少审批提醒、升级麻烦**等高频痛点。

---

## 核心特性

| 模块 | 能力说明 |
| :--- | :--- |
| **全量简体中文汉化** | 基于 AndroidX WebKit `DocumentStartJavaScript` 穿透跨源 `iframe` 与 Closed Shadow DOM，内置 **6,276 条精确词条 + 338 条动态正则规则**，自动跳过代码块与输入框；支持**在线热更新词典**，补词条免重装 APK。 |
| **应用内自动升级** | 原生对接 GitHub Releases API，支持 5G / VPN / Wi-Fi 一键检查、进度条下载并覆盖安装（**同签名保留登录态，无需重新登录**）；同时支持在对话中直接点击 `.apk` 链接下载安装。 |
| **多账号一键切号** | 顶部「切号」基于 Google 原生多会话机制一键切换账号，**自动识别并收录**新登录的 Google 账号邮箱；可选开启断连自动跟切。 |
| **模型额度直达** | 顶部「额度」一键直达模型与账号额度面板，完整汉化剩余额度、用量与重置倒计时提示。 |
| **快捷指令 & 沉浸全屏** | 可折叠/自定义的顶部快捷指令条，一键填入常用提示词（如「继续」「总结进度」「`/plan`」「`/compact`」）；一键隐藏顶栏进入沉浸全屏。 |
| **三态皮肤 & 阅读优化** | 支持 **浅色 / 深色 / 跟随系统** 主题同步切换，支持 `85%～110%` 字号缩放与移动端代码块横向顺滑滚动。 |
| **提醒 & 连接保活** | Agent 任务完成或弹出「批准 / 允许」授权确认时，触发手机**通知栏弹窗 + 震动提醒**；内置断连自动重连看门狗、网络切换唤醒、防息屏常亮开关与电池优化快捷入口。 |

---

## 安装与自动升级

> [!TIP]
> **首次安装**：直接前往 [**Releases 最新版本**](https://github.com/707717997/antigravity-remote-android/releases/latest) 下载 `AntigravityRemote-v*.apk` 安装即可（支持 Android 8.0+）。

### 后续升级（无需卸载、免重新登录）
1. **自动检测**：每次打开 App 会自动静默检查 GitHub 最新版本，有新版直接弹窗提示。
2. **手动检查**：点击顶部 **「设置」→「立即检查 APK 更新」**，下载完成后直接覆盖安装。
3. **对话内直装**：在对话中点击任意 `.apk` 下载链接，自动弹出进度条下载并调起系统安装器。
4. **词典热更新**：点击 **「设置」→「在线热更新汉化词典」**，实时拉取本仓库最新的 `zh_patch.js`，无需重装 APK。

---

## 架构与原理

```mermaid
flowchart LR
    A["反重力安卓 Remote<br/>(Native Android + WebView)"] -->|DocumentStartJavaScript| B["跨源 iframe / Shadow DOM<br/>zh_patch.js 实时汉化与守护"]
    B -->|postMessage + AndroidBridge| A
    A -->|Notification + Vibrator| C["任务完成 / 等待审批提醒"]
    A -->|AppUpdater + FileProvider| D["GitHub Releases<br/>应用内一键覆盖升级"]
    A -->|Hot Reload| E["GitHub Raw zh_patch.js<br/>汉化词典免装热更新"]
```

---

## 使用技巧

> [!NOTE]
> **保持远程连接稳定的 3 个建议**：
> 1. **电脑端**：在 Antigravity 桌面端进入 **设置 → 应用程序**，开启 **Enable Remote Control** 与 **Prevent sleep（防止休眠）**，并将 Windows 电源睡眠设为「从不」。
> 2. **手机端防杀后台**：在 App 右上角 **设置 → 关闭系统省电限制**，将本应用与 VPN 应用的电池策略均设为「无限制」。
> 3. **代理节点**：远程控制走长连接 WebSocket，建议电脑和手机均选择**固定单节点**（避免自动轮询/负载均衡切 IP 导致会话断开）。

---

## 版本历程

| 版本 | 核心更新 |
| :--- | :--- |
| **`v1.7.0`** | 顶栏精简重设计（5 个清爽按钮）；合并「账号与额度」统一页面；汉化开关移入设置；修复快捷操作失效并新增「✓ 一键批准」「↓ 滚到底部」与可选一键自动发送 |
| **`v1.6.0`** | 全新原生独立「模型额度看板」页面，展示全部账号的 5 小时/每周剩余额度进度条、重置倒计时与「电脑当前」标记，支持一键对齐切号 |
| **`v1.5.3`** | 安装包原生内置 6,276+ 完整社区汉化词典与 338 条动态正则规则，完善仓库主页与 README |
| **`v1.5.2`** | 优化断连防误切号策略，遇到 `Go to Instance Selector` 卡片自动点回实例列表重连 |
| **`v1.5.1`** | 自动识别并收录新登录的 Google 账号邮箱，修复顶栏标题换行问题 |
| **`v1.5.0`** | 新增顶部「切号」多账号一键切换、新增登录新账号入口与可选断连自动跟切 |
| **`v1.4.1`** | 支持在对话中直接点击 `.apk` 链接自动下载并调起安装 |
| **`v1.4.0`** | 额度一键直达、自定义快捷指令条、沉浸全屏、任务/审批通知震动、三态主题、字号缩放、多书签、词典热更新 |
| **`v1.3.x`** | 引入 AndroidX WebKit 跨源 iframe 全框架汉化、GitHub Releases 自动升级与断连重连看门狗 |
| **`v1.0.0 - v1.2.x`** | 初始发布、浅色皮肤、应用内更新框架与签名验证 |

---

## 致谢

* 客户端全量简体中文词典基于开源项目 [Antigravity-Chinese-Localization](https://github.com/antigravity-cn-community/Antigravity-Chinese-Localization)（MIT License），特此致谢社区贡献者。

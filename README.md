<div align="center">
  <img src="media-resources/app_icon.png" width="140" alt="Komi Store 图标" />

# Komi Store（Windows 11 / Android 精简版）

基于 [komi-store/komi-store](https://github.com/komi-store/komi-store) 的第三方精简分支：仅保留 Windows 11 绿色便携版与 Android 端，清理日文装饰文案与日语本地化，统一标准无衬线字体，主界面中文说明。

</div>

![Windows 桌面端界面](media-resources/screenshots/desktop/portable-windows.png)

## 简介

Komi Store 是一个用于发现和安装开源软件的应用商店，支持 GitHub、Codeberg、Forgejo/Gitea 等平台发布的 Release。本仓库在原项目基础上做了面向 Windows 11 与 Android 的裁剪和整理，桌面端以免安装的绿色文件夹形式分发。

> 本仓库是社区修改分支，与 Komi Store 官方无关；相关问题请在本仓库反馈，不要提交给上游。

## 功能

- 发现 / 排行榜 / 搜索 GitHub、Codeberg、Forgejo（含 Gitea）等平台的开源应用发布
- 浏览版本、下载与安装 Release 资源，管理本地应用与更新
- README 与发布说明 Markdown 渲染、代码语法高亮
- 自动翻译 README / 发布说明
- 收藏、应用管理、外观与行为调整（Tweaks）
- Windows 桌面端：窗口状态记忆、系统代理、深色标题栏、系统菜单与托盘等
- Android 端：Material 3 界面、后台下载通知等

## 平台支持

- **Windows 11 x64**：绿色便携文件夹，解压/拷贝即用，不产生安装记录，不依赖本机安装 JDK
- **Android**：构建调试 APK 或使用 Android Studio 安装

已移除：Linux（Flatpak / deb / rpm / AppImage）、macOS、Homebrew、WinGet 及 Exe/Msi 安装器。

## 相对上游的主要改动

1. **平台精简**：只保留 Windows 11 + Android 的编译目标、打包脚本、图标与平台枚举，移除 macOS / Linux / iOS 分支与安装器。
2. **日文清理**：删除全部日式装饰文案（侧栏、标题副标题、导航 kicker、平台选择标题、列表结尾等）及源码中硬编码的片假名；移除日语界面资源与语言选项（保留其余 13 种语言）。
3. **字体标准化**：两套外观的标题与正文统一使用 Noto Sans 系列（中文 Noto Sans SC、日文 Noto Sans JP、韩文 Noto Sans KR 等），移除 Anton、Dela Gothic One、ZCOOL 黄油体、Oswald、Black Han Sans 等花体字体。
4. **文案资源化**：`NO.` / `New Release`、剪贴板提示、分享与导入对话框标题、Android 通知渠道名等硬编码文案迁入字符串资源。
5. **桌面端绿色分发**：由安装器（Exe / Msi）改为 Compose Desktop `createDistributable` app-image；`Komi-Store.exe` 只作为入口读取 `app/Komi-Store.cfg`，内置 JDK 21 运行时。

## 下载与运行

### Windows 11 绿色版

产物目录结构：

```text
Komi-Store/
├── Komi-Store.exe      # 启动入口，读取 app/Komi-Store.cfg
├── app/                # 配置文件与全部依赖 jar
└── runtime/            # 内置 Java 21 运行时
```

双击 `Komi-Store.exe` 即可启动，可整体拷贝到任意目录，不会自解压安装。首次运行会在 `%APPDATA%\Komi-Store` 保存设置与缓存，在 `%LOCALAPPDATA%\Komi-Store\logs` 写入日志。

### Android

使用 Android 设备安装构建出的 APK 即可。

## 从源码构建

环境要求：

- **JDK 21**（必须。依赖按 Java 21 编译，使用 JDK 17 打包会报 `class file version 65.0 ... up to 61.0`）
- Android SDK（构建 Android 时使用，并配置 `ANDROID_HOME`）

Windows 桌面绿色版：

```powershell
.\gradlew.bat :composeApp:createDistributable
```

产物目录：`composeApp\build\compose\binaries\main\app\Komi-Store\`

Android 调试包：

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

产物路径：`androidApp\build\outputs\apk\debug\androidApp-debug.apk`

## 项目结构

- `composeApp/`：跨平台 UI 入口与桌面端启动逻辑
- `androidApp/`：Android 应用壳与资源
- `core/`：domain / data / presentation 等共享基础模块
- `feature/`：发现、排行榜、搜索、详情、认证、设置等业务模块
- `build-logic/`：Gradle 约定插件
- `core/presentation/src/commonMain/composeResources/`：多语言字符串、字体与图片资源
- `media-resources/`：图标、横幅与界面截图

## 贡献者

- 本精简分支的修改与维护：**豆包 + Qwen4-35B-A3B**
- 上游原作者与社区贡献者：rainxchzed 及 [komi-store/komi-store](https://github.com/komi-store/komi-store) 的贡献者

## 致谢与许可

- 基于 [komi-store/komi-store](https://github.com/komi-store/komi-store)（作者 rainxchzed 及贡献者），依据 [Apache License 2.0](LICENSE) 分发。
- 本仓库的修改部分同样遵循 Apache-2.0；原项目名称、图标及商标归其原作者所有。

## 免责声明

Komi Store 仅用于发现和下载第三方开发者在 GitHub、Codeberg 等平台公开发布的 Release 资源。下载内容的安全性、合法性及行为由对应作者和分发者负责。使用本软件下载、安装的任何程序风险自负；本项目不审查、不验证、不保证任何安装包的安全性、无恶意代码或适用性。
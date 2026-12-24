# 世界时钟 Android 工程

本目录是“世界时钟”的完整 Android 工程（Kotlin + Jetpack Compose）。应用只包含本地时间、世界城市时钟、搜索添加与移除城市、选择持久化；不包含闹钟、秒表、计时器、天气、定位或联网功能。

- 完整交付说明：[../README.md](../README.md)
- 开发文档：[../docs/开发文档.md](../docs/开发文档.md)
- 使用说明：[../docs/使用说明.md](../docs/使用说明.md)
- 已构建 APK：[dist/WorldClock-v1.0.0.apk](dist/WorldClock-v1.0.0.apk)

## 构建

环境要求：Windows、Android SDK（`ANDROID_HOME=D:\Android\Sdk`）、JDK 21（`JAVA_HOME=D:\Android\jdk-21`）、JDK 17（Gradle 编译工具链）、Gradle 缓存（`GRADLE_USER_HOME=D:\Android\.gradle`）。

```powershell
cd "D:\DSH-Desktop\任务一\WorldClock"
.\scripts\build.cmd
```

脚本会执行 JVM 单元测试与 `assembleDebug`，并把 APK 复制到 `dist\WorldClock-v1.0.0.apk`。可选参数：

```powershell
.\scripts\build.cmd -SkipTests          # 只构建
.\scripts\build.cmd -ConnectedTests     # 额外在已启动的模拟器/设备上运行 UI 测试
```

为什么需要构建脚本：本工程位于含中文的工作区路径下，AGP 对非 ASCII 路径支持有限，且本机 JDK 17 测试进程无法从中文类路径加载测试类。`scripts/build.ps1` 会把源码同步到纯 ASCII 暂存目录（默认 `D:\Android\Build\WorldClock`）再构建和测试，之后把产物复制回来。参见[开发文档的“构建与打包”章节](../docs/开发文档.md#8-构建与打包)。

如果 PowerShell 报“脚本未签名”，请使用 `build.cmd`，或执行：

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build.ps1
```

## 主要目录

```text
app/src/main/kotlin/com/example/worldclock/   应用源码（data / ui）
app/src/test/kotlin/                          26 个 JVM 单元测试
app/src/androidTest/kotlin/                   2 个模拟器 UI 测试
app/src/main/res/                             中文字符串、主题、矢量/自适应图标
gradle/libs.versions.toml                     依赖与插件版本
scripts/                                      构建脚本
dist/WorldClock-v1.0.0.apk                    已构建 APK
```

# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

**DeepSeekBalanceWidget** 是一个 Android 桌面小组件应用，用于实时显示 DeepSeek API 账户余额。用户可以配置 API Key，通过桌面小组件快速查看余额状态，并支持定时自动刷新。

## 技术栈

- **语言**: Kotlin (JDK 11)
- **构建系统**: Gradle (Kotlin DSL)
- **最低 SDK**: 24 (Android 7.0)
- **目标/编译 SDK**: 37 (Android 15)
- **UI 框架**: 
  - 传统 View 系统 (ConstraintLayout + Material3)
  - Jetpack Glance (桌面小组件)
- **依赖管理**: Gradle Version Catalog (`gradle/libs.versions.toml`)

## 核心依赖

| 依赖 | 用途 |
|------|------|
| Jetpack Glance | Android 桌面小组件开发 |
| WorkManager | 后台定时任务调度 |
| OkHttp | HTTP 网络请求 |
| Material3 | UI 组件库 |

## 常用命令

### 构建与运行

```bash
# 编译调试版 APK
./gradlew assembleDebug

# 编译发布版 APK
./gradlew assembleRelease

# 安装到已连接的设备/模拟器
./gradlew installDebug

# 清理构建产物
./gradlew clean
```

### 测试

```bash
# 运行单元测试（本地 JVM 测试，无需设备）
./gradlew test

# 运行单个单元测试类
./gradlew test --tests "com.example.deepseekbalancewidget.ExampleUnitTest"

# 运行 Android 仪器化测试（需要连接设备/模拟器）
./gradlew connectedAndroidTest

# 运行单个仪器化测试
./gradlew connectedAndroidTest --tests "com.example.deepseekbalancewidget.ExampleInstrumentedTest"
```

### 代码质量

```bash
# 运行 Lint 检查
./gradlew lint
```

## 项目结构

```
app/src/main/java/com/example/deepseekbalancewidget/
├── MainActivity.kt              # 主界面：API Key 配置 + 余额预览
├── data/
│   ├── api/
│   │   └── DeepSeekApiClient.kt # DeepSeek API 客户端
│   ├── local/
│   │   └── PreferencesManager.kt # SharedPreferences 封装
│   └── model/
│       └── BalanceData.kt       # 余额数据模型
├── worker/
│   └── BalanceRefreshWorker.kt  # WorkManager 定时刷新任务
└── widget/
    ├── BalanceWidget.kt         # Glance 桌面小组件
    ├── BalanceWidgetAction.kt   # Widget 点击回调
    ├── BalanceWidgetReceiver.kt # Widget 广播接收器
    └── BalanceWidgetState.kt    # Widget 状态管理

app/src/main/res/
├── layout/activity_main.xml     # 主界面布局
├── xml/balance_widget_info.xml  # Widget 配置信息
├── values/strings.xml           # 字符串资源
├── values/themes.xml            # Material3 DayNight 主题
├── values-night/themes.xml      # 深色主题
├── drawable/ic_refresh.xml      # 刷新图标
└── mipmap-*/                    # 启动图标（各密度）
```

## 功能特性

| 功能 | 描述 |
|------|------|
| API Key 管理 | 保存/清除 DeepSeek API Key |
| 余额查询 | 通过 DeepSeek API 获取账户余额 |
| 桌面小组件 | 实时显示余额，支持点击刷新 |
| 定时刷新 | WorkManager 每 30 分钟自动刷新 |
| 错误处理 | 网络异常、API 错误的友好提示 |
| 数据缓存 | 本地缓存余额数据，离线也能查看 |

## 关键配置说明

- **阿里云 Maven 镜像**: `settings.gradle.kts` 中配置了阿里云公共 Maven 仓库镜像
- **Gradle 配置缓存**: `gradle.properties` 中启用了 `org.gradle.configuration-cache=true`
- **Lint 禁用**: 禁用了 `ResourceType` 检查（Glance padding 误判问题）
- **Release 优化**: `optimization.enable = false`（开发期临时配置）

## 核心流程

```
┌─────────────────────────────────────────────────────────────┐
│                      用户交互流程                           │
├─────────────────────────────────────────────────────────────┤
│  1. 用户打开应用                                           │
│  2. 输入并保存 DeepSeek API Key                            │
│  3. 应用调用 API 查询余额                                   │
│  4. 余额数据缓存到 SharedPreferences                        │
│  5. 更新主界面显示 + 更新桌面小组件                          │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                      定时刷新流程                           │
├─────────────────────────────────────────────────────────────┤
│  1. WorkManager 每 30 分钟触发 BalanceRefreshWorker        │
│  2. Worker 读取 API Key                                    │
│  3. 调用 DeepSeekApiClient.fetchBalance()                  │
│  4. 更新缓存 + 调用 BalanceWidget.updateAll()              │
│  5. 所有 Widget 实例自动刷新显示                            │
└─────────────────────────────────────────────────────────────┘
```

## 注意事项

1. **API Key 安全**: API Key 存储在 SharedPreferences 中（明文存储，建议生产环境加密）
2. **网络权限**: 应用需要 `INTERNET` 和 `ACCESS_NETWORK_STATE` 权限
3. **Widget 更新**: 调用 `BalanceWidget().updateAll(context)` 更新所有 Widget 实例
4. **Glance 兼容性**: Glance padding(Int) 被 Lint 误判为 @DimenRes，已在 build.gradle.kts 中禁用相关检查

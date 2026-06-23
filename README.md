# DeepSeekBalanceWidget

一个简洁优雅的 Android 桌面小组件应用，用于实时显示 DeepSeek API 账户余额。

## ✨ 功能特性

- 📊 **实时余额查询** - 通过 DeepSeek API 获取账户余额
- 🎯 **桌面小组件** - 在桌面上快速查看余额状态
- 🔄 **定时刷新** - 自动每 30 分钟刷新一次余额
- 🎨 **蓝白简约风格** - 符合 DeepSeek 品牌设计风格
- 📱 **圆润设计** - 适配小米 HyperOS 桌面风格

## 🛠️ 技术栈

- **语言**: Kotlin (JDK 11)
- **框架**: Android Jetpack
- **小组件**: Jetpack Glance
- **后台任务**: WorkManager
- **网络请求**: OkHttp
- **UI**: Material3

## 📱 截图预览

### 桌面小组件
![Widget Preview](https://via.placeholder.com/400x200?text=Widget+Preview)

### 应用界面
![App Preview](https://via.placeholder.com/300x600?text=App+Preview)

## 🚀 快速开始

### 安装方式

1. **下载 APK** - 从 [Releases](https://github.com/Teslaofeizao/DeepSeekBalance/releases) 页面下载最新版本
2. **安装到设备** - 在 Android 设备上安装 APK 文件
3. **添加小组件** - 长按桌面空白处，选择 "DeepSeek Balance" 小组件

### 使用方法

1. 打开应用
2. 输入你的 DeepSeek API Key
3. 点击保存
4. 余额将自动显示在小组件上

## 🔧 构建项目

### 环境要求

- JDK 21
- Android Studio Hedgehog (2023.1.1) 或更高版本
- Android SDK 37

### 构建命令

```bash
# 编译调试版 APK
./gradlew assembleDebug

# 编译发布版 APK
./gradlew assembleRelease

# 安装到已连接的设备
./gradlew installDebug

# 清理构建产物
./gradlew clean
```

## 📁 项目结构

```
app/src/main/
├── java/com/example/deepseekbalancewidget/
│   ├── MainActivity.kt              # 主界面
│   ├── data/
│   │   ├── api/DeepSeekApiClient.kt # API 客户端
│   │   ├── local/PreferencesManager.kt # 本地存储
│   │   └── model/BalanceData.kt     # 数据模型
│   ├── worker/BalanceRefreshWorker.kt # 定时刷新任务
│   └── widget/
│       ├── BalanceWidget.kt         # 桌面小组件
│       └── BalanceWidgetState.kt    # 状态管理
└── res/
    ├── layout/activity_main.xml     # 主界面布局
    ├── values/colors.xml            # 配色方案
    ├── values/themes.xml            # 主题配置
    └── xml/balance_widget_info.xml  # 小组件配置
```

## 🔑 API Key 获取

1. 访问 [DeepSeek Console](https://platform.deepseek.com/)
2. 注册并登录账户
3. 在 API Keys 页面创建新的 API Key
4. 将 API Key 复制到应用中

## ⚠️ 注意事项

- API Key 存储在本地 SharedPreferences 中
- 建议定期更换 API Key 以保证安全
- 网络请求需要 INTERNET 权限
- 支持 Android 7.0 (API 24) 及以上版本

## 📄 许可证

MIT License - 详见 [LICENSE](LICENSE) 文件

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

Made with ❤️ for DeepSeek

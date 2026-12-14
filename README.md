# FocusFlow

FocusFlow 是一个围绕 Android 16 `Notification.ProgressStyle` 富进度通知展开的学习专注 App。

GitHub 仓库：

https://github.com/chengming866/FocusFlow-Android16-LiveUpdates

## 项目内容

- Android 16 API 36 富进度通知
- 前台服务计时
- Compose 首页、统计页和设置页
- Android 15 及以下版本通知回退
- 5 张真实运行截图

## 技术栈

- Kotlin 2.2.10
- Jetpack Compose
- Android 16 API 36
- `Notification.ProgressStyle`
- Foreground Service
- Material 3

## 运行环境

- Android Studio 2026.1.3
- Gradle 9.5
- AGP 9.3.0
- JDK 25
- Android 16 API 36 模拟器或真机

## 构建

```powershell
.\gradlew.bat assembleDebug
```

## 安装

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell pm grant com.example.focusflow android.permission.POST_NOTIFICATIONS
adb shell am start -n com.example.focusflow/.MainActivity
```

## 文档

完整 CSDN 文章见：

`CSDN-FocusFlow-Android16-LiveUpdates.md`

运行截图见 `screenshots/`。

## 验证说明

项目在 Android 16、API 36 模拟器中实际安装运行。验证确认了 `Notification$ProgressStyle` 模板、通知栏进度更新、轨道图标和前台服务行为。

模拟器没有暴露系统实时活动提升设置页，因此仓库不会把 `canPostPromotedNotifications() == true` 或 `FLAG_PROMOTED_ONGOING` 写成已经验证的结论。

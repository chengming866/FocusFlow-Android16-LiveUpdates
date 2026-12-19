# Android 16 Live Updates 实战：基于 Jetpack Compose 打造 FocusFlow 学习专注 App

> 项目关键词：Android Studio、Kotlin、Jetpack Compose、Android 16、API 36、Live Updates、ProgressStyle、前台服务、Material 3
>
> 技术时间节点：2025 年 6 月，Android 16 稳定版正式发布
>
> 开发环境：Android Studio 2026.1.3、Gradle 9.5、AGP 9.3.0、Kotlin 2.2.10、JDK 25
>
> 项目源码：[GitHub 仓库：FocusFlow-Android16-LiveUpdates](https://github.com/chengming866/FocusFlow-Android16-LiveUpdates)

## 一、项目背景

在移动应用开发课程中，很多 Android 项目最终都会落到“列表 + 登录 + 数据库 + 增删改查”这套固定模式。这样的项目虽然功能完整，但技术展示比较普通，很难体现 Android 平台在 2025 年的新变化。

因此，我选择了 Android 16 在 2025 年 6 月稳定版中带来的 **Live Updates** 能力，完成了一个名为 **FocusFlow** 的学习专注记录 App。

FocusFlow 不是单纯的学习计时器。它把用户正在进行的专注任务同步到系统通知栏，并通过 Android 16 的 `Notification.ProgressStyle` 展示倒计时、进度条、进度轨道图标和快捷操作。

项目的主要技术主线非常明确：

> **围绕 Android 16 Live Updates 展开，Compose、Material 3 和本地存储仅作为项目的支撑技术。**

## 二、技术时间节点

Android 16 的稳定版发布于 2025 年 6 月 10 日，对应 API 36。Live Updates 是 Android 16 面向持续性任务推出的一种富通知形态，适合导航、运动记录、倒计时和配送进度等用户主动发起的长期任务。

与普通常驻通知相比，Live Updates 更强调以下几点：

| 对比项 | 普通常驻通知 | Android 16 Live Updates |
|---|---|---|
| 表达方式 | 标题、正文和普通进度条 | 富进度、颜色、轨道图标、关键短文本 |
| 适用任务 | 一般后台任务 | 用户主动发起的持续性任务 |
| 展示位置 | 通知栏 | 通知栏、锁屏和系统提升后的展示区域 |
| 技术入口 | `NotificationCompat.Builder` | Android 16 `Notification.ProgressStyle` |
| 用户感知 | “应用在后台运行” | “任务正在实时进行” |

需要特别说明的是，本文把 `Notification.ProgressStyle` 作为主要技术入口，重点验证 Android 16 通知栏中的富进度展示能力。系统是否进一步把通知提升为 promoted ongoing 通知，还取决于设备实现、用户通知设置和系统策略。本文不会把“系统提升状态”写成已经验证的结论。

本项目的核心目标，是把一次 25 分钟或 5 分钟的学习专注，从 App 内部状态扩展为通知栏中可持续更新的进度状态。

## 三、项目功能

FocusFlow 主要包含以下功能：

1. 选择 5 分钟、25 分钟或 45 分钟专注时长。
2. 输入本次专注任务名称。
3. 开始、暂停、继续和结束专注。
4. 使用前台服务保证计时进度持续更新。
5. 在 Android 16 通知栏中基于 `ProgressStyle` 展示富进度通知。
6. 展示今日专注分钟、完成次数和连续天数。
7. 展示最近 7 天的专注统计图。
8. 记录最近几次专注明细。
9. 提供通知权限和实时活动状态说明。
10. 使用浅色和深色主题适配系统外观。

## 四、运行效果

### 4.1 首页

首页采用深色计时卡片，配合亮绿色进度环和简洁的统计区域。

![FocusFlow 首页](https://cdn.jsdelivr.net/gh/chengming866/FocusFlow-Android16-LiveUpdates@main/screenshots/01-home.png)

### 4.2 专注进行中

开始 5 分钟专注后，倒计时、进度环和按钮状态同步更新。

![专注进行中](https://cdn.jsdelivr.net/gh/chengming866/FocusFlow-Android16-LiveUpdates@main/screenshots/05-focus-running.png)

### 4.3 Android 16 ProgressStyle 富进度通知

下图为 Android 16、API 36 模拟器中的实际通知栏截图。通知使用 `Notification.ProgressStyle`，显示实时剩余时间、进度轨道、进度位置图标以及暂停、结束操作。它是实际运行结果，不是界面设计稿。

![Android 16 Live Updates 通知](https://cdn.jsdelivr.net/gh/chengming866/FocusFlow-Android16-LiveUpdates@main/screenshots/04-live-update-notification.png)

本次实测确认了 `Notification$ProgressStyle` 模板和通知栏富进度效果。由于模拟器没有暴露系统实时活动提升设置页，本文不把 `FLAG_PROMOTED_ONGOING` 或 `canPostPromotedNotifications() == true` 作为已验证结论。

### 4.4 专注统计

统计页展示累计分钟、完成次数、连续天数以及最近 7 天的专注柱状图。

![专注统计](https://cdn.jsdelivr.net/gh/chengming866/FocusFlow-Android16-LiveUpdates@main/screenshots/02-stats.png)

### 4.5 设置页

设置页展示通知权限、平台能力说明、运行设备和本项目使用的 Android 16 技术节点。系统是否将通知提升到更高展示层级，由设备实现和用户通知设置决定。

![应用设置](https://cdn.jsdelivr.net/gh/chengming866/FocusFlow-Android16-LiveUpdates@main/screenshots/03-settings.png)

## 五、开发环境与工程配置

本项目是在以下环境中实际编译并运行的：

```text
Android Studio：2026.1.3
Gradle：9.5
Android Gradle Plugin：9.3.0
Kotlin：2.2.10
JDK：25
compileSdk：37
targetSdk：36
minSdk：26
模拟器：Pixel 6，Android 16，API 36
```

项目的 `app/build.gradle.kts` 核心配置如下：

```kotlin
android {
    namespace = "com.example.focusflow"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.focusflow"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}
```

这里将 `targetSdk` 设置为 36，是为了让应用直接运行在 Android 16 的目标行为下。

## 六、项目结构

```text
FocusFlow/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/focusflow/
│       │   ├── MainActivity.kt
│       │   ├── data/SessionRepository.kt
│       │   ├── model/FocusModels.kt
│       │   ├── service/FocusTimerService.kt
│       │   ├── service/TimerManager.kt
│       │   ├── service/FocusNotificationFactory.kt
│       │   └── ui/
│       │       ├── FocusFlowApp.kt
│       │       ├── components/FocusIcons.kt
│       │       ├── screens/FocusScreen.kt
│       │       ├── screens/StatsScreen.kt
│       │       ├── screens/SettingsScreen.kt
│       │       └── theme/Theme.kt
│       └── res/
├── screenshots/
└── README.md
```

项目采用单 Activity + Compose 的结构。计时逻辑放在前台服务中，UI 通过 `StateFlow` 观察计时状态。

## 七、核心技术实现

### 7.1 声明前台服务和权限

Live Updates 需要前台服务持续更新通知，因此首先在 Manifest 中声明通知权限、前台服务权限和 `specialUse` 类型。

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />

<service
    android:name=".service.FocusTimerService"
    android:exported="false"
    android:foregroundServiceType="specialUse">
    <property
        android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
        android:value="User initiated focus timer with live progress notification" />
</service>
```

对于学习计时器，`specialUse` 是比较合适的类型，因为任务本身由用户主动发起，而且需要在前台持续展示进度。

### 7.2 创建 Android 16 ProgressStyle

`FocusNotificationFactory` 是本项目最关键的代码。Android 16 分支中使用系统 `Notification.ProgressStyle`，低版本则回退到普通通知样式。

```kotlin
fun buildOngoingNotification(
    context: Context,
    state: TimerSnapshot
): Notification {
    val progress = (state.progress * 100f).toInt().coerceIn(0, 100)

    val builder = Notification.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_focus)
        .setContentTitle("专注进行中")
        .setContentText("${state.displayTime} · ${state.task}")
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setCategory(Notification.CATEGORY_PROGRESS)
        .setColor(ACCENT)
        .setColorized(true)
        .setProgress(100, progress, false)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
        val progressStyle = Notification.ProgressStyle()
            .setStyledByProgress(true)
            .setProgress(progress)
            .addProgressSegment(
                Notification.ProgressStyle.Segment(100).setColor(ACCENT)
            )
            .setProgressTrackerIcon(
                Icon.createWithResource(
                    context,
                    R.drawable.ic_notification_focus
                )
            )

        builder
            .setShortCriticalText(state.displayTime)
            .setStyle(progressStyle)
    }

    return builder.build()
}
```

这里的几个参数需要重点理解：

| API | 作用 |
|---|---|
| `setColorized(true)` | 让通知使用强调色卡片样式 |
| `ProgressStyle` | Android 16 的富进度通知模板 |
| `setStyledByProgress(true)` | 让通知外观随进度变化 |
| `setProgressSegments` | 定义进度轨道颜色和长度 |
| `setProgressTrackerIcon` | 设置当前进度位置的轨道图标 |
| `setShortCriticalText` | 设置通知收起时显示的关键短文本 |

### 7.3 前台服务驱动计时

计时器不能只依赖 Activity。用户返回桌面后，Activity 可能暂停，因此计时逻辑由 `FocusTimerService` 负责。

```kotlin
private fun startTicker() {
    tickerJob?.cancel()
    tickerJob = serviceScope.launch {
        while (isActive && TimerManager.state.value.isRunning) {
            delay(1_000)

            val stillRunning = TimerManager.tick()
            val state = TimerManager.state.value
            notifyState(state)

            if (!stillRunning) {
                completeSession(state)
                break
            }
        }
    }
}
```

服务启动时使用 Android 14 之后的显式前台服务类型：

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
    startForeground(
        NOTIFICATION_ID,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
    )
} else {
    startForeground(NOTIFICATION_ID, notification)
}
```

### 7.4 TimerManager 管理状态

计时状态统一保存在 `TimerManager` 中，UI 和 Service 通过 `StateFlow` 通信。

```kotlin
object TimerManager {
    private val _state = MutableStateFlow(TimerSnapshot())
    val state: StateFlow<TimerSnapshot> = _state.asStateFlow()

    fun start(durationSeconds: Int, task: String) {
        val safeDuration = durationSeconds.coerceAtLeast(60)
        _state.value = TimerSnapshot(
            totalSeconds = safeDuration,
            remainingSeconds = safeDuration,
            isRunning = true,
            isPaused = false,
            task = task.ifBlank { "专注学习" },
            startedAt = System.currentTimeMillis()
        )
    }

    fun tick(): Boolean {
        val current = _state.value
        if (!current.isRunning || current.remainingSeconds <= 0) {
            return false
        }

        val next = current.remainingSeconds - 1
        return if (next <= 0) {
            _state.value = current.copy(
                remainingSeconds = 0,
                isRunning = false,
                isPaused = false
            )
            false
        } else {
            _state.value = current.copy(remainingSeconds = next)
            true
        }
    }
}
```

### 7.5 Compose 页面观察状态

UI 部分使用 `collectAsStateWithLifecycle()` 观察计时状态。这样 Activity 生命周期变化时，不会继续无意义地收集状态。

```kotlin
val timer by TimerManager.state.collectAsStateWithLifecycle()

FocusScreen(
    timer = timer,
    sessions = sessions,
    onStart = { minutes, task ->
        FocusTimerService.start(context, minutes * 60, task)
    },
    onPause = { FocusTimerService.pause(context) },
    onResume = { FocusTimerService.resume(context) },
    onStop = { FocusTimerService.stop(context) }
)
```

计时环使用 Compose Canvas 绘制：

```kotlin
drawCircle(
    color = Color.White.copy(alpha = 0.1f),
    radius = radius,
    style = Stroke(width = strokeWidth)
)

drawArc(
    color = Lime,
    startAngle = -90f,
    sweepAngle = 360f * animatedProgress,
    useCenter = false,
    style = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round
    )
)
```

### 7.6 方案权衡与边界分析

本项目没有把“能显示一个通知”当作结束，而是在实现过程中比较了几种方案。

| 计时方案 | 优点 | 局限 | 本项目选择 |
|---|---|---|---|
| Activity 内协程计时 | 实现最简单 | 退到后台后容易受到生命周期影响 | 不采用 |
| WorkManager | 适合延迟任务和可延迟的后台工作 | 不适合秒级连续 UI 进度 | 不采用 |
| 前台服务 | 可持续运行，并能绑定持续通知 | 需要显式声明前台服务类型和通知权限 | 采用 |

前台服务类型选择 `specialUse`，原因是本项目的任务由用户主动点击开始，并且需要在前台持续展示专注进度。项目没有使用 `dataSync`，因为学习计时不属于数据同步；也没有使用 `mediaPlayback`，因为应用并不播放媒体。

通知刷新频率也存在权衡。当前实现每秒更新一次，是为了让倒计时、进度条和锁屏状态保持一致；如果放到更强调省电的生产场景，可以评估把通知刷新降低到每 2～5 秒一次，同时保留 App 内部每秒计时。

还需要区分两个层次：

1. **通知样式层**：使用 `Notification.ProgressStyle` 构建彩色进度卡片、轨道和关键文本。本项目已通过截图和 `dumpsys notification` 验证。
2. **系统提升层**：系统是否把常驻通知提升为 promoted ongoing，并显示到更多系统展示区域，受 `canPostPromotedNotifications()`、用户设置和设备实现影响。本项目没有把这一层写成已经验证的事实。

## 八、通知权限与 Android 版本适配

Android 13 之后，通知需要动态申请 `POST_NOTIFICATIONS` 权限。Android 16 提供 `NotificationManager.canPostPromotedNotifications()`，用于查询调用方是否有资格展示 promoted notifications；但系统最终是否提升通知，还会受到用户设置和设备实现影响。

因此项目中做了三层处理：

1. 首次启动时检查并申请通知权限。
2. Android 16 直接使用 `ProgressStyle` 构建富通知。
3. Android 15 及以下版本回退到普通进度通知。

在本次 Android 16 API 36 模拟器中，对应系统设置页没有暴露，`canPostPromotedNotifications()` 也没有作为成功条件参与截图验证。因此项目对启动系统设置失败的情况做了回退，保证用户仍然可以进入应用通知设置页。这个限制不影响通知栏中 `ProgressStyle` 富进度卡片的实际展示，但会影响“系统提升状态”的验证结论。

## 九、开发过程中遇到的问题

### 问题一：普通模拟器无法展示 Android 16 特性

最开始机器上只有 Android 10 的 Pixel 4 AVD。虽然项目可以在该模拟器中运行，但无法看到 Android 16 `ProgressStyle` 的真实效果。

解决方法：

1. 安装 Android 16 Google APIs x86_64 系统镜像。
2. 创建 Pixel 6 API 36 AVD。
3. 将系统镜像和 AVD 都放在 D 盘。
4. 使用 `-no-window` 启动模拟器，通过 ADB 截图。

创建 AVD：

```powershell
avdmanager create avd `
  --force `
  --name FocusFlow_API36 `
  --package "system-images;android-36;google_apis;x86_64" `
  --device pixel_6
```

确认设备版本：

```powershell
adb shell getprop ro.build.version.sdk
# 36

adb shell getprop ro.build.version.release
# 16
```

### 问题二：Windows 中文项目路径导致构建失败

Android Gradle Plugin 在 Windows 下会拒绝包含非 ASCII 字符的项目路径，因此不能直接放在包含中文的桌面目录。

解决方法：

```text
D:\AndroidProjects\FocusFlow
```

这个路径全英文，可以正常执行 Gradle 构建。

### 问题三：前台服务通知和普通通知的差异

仅仅调用 `NotificationCompat.Builder` 并不能自动得到 Android 16 Live Updates 的富进度效果。必须在 API 36 分支中使用：

```kotlin
Notification.ProgressStyle()
```

并结合：

```kotlin
setColorized(true)
setShortCriticalText(...)
setOngoing(true)
setCategory(Notification.CATEGORY_PROGRESS)
```

否则通知仍然只是普通常驻通知。

### 问题四：Activity 退到后台后计时不能停

如果把计时逻辑放在 Composable 或 Activity 中，用户离开应用后状态就可能停止更新。

最终方案：

1. Activity 只负责发起开始、暂停和结束指令。
2. Service 持有计时循环。
3. Service 每秒更新一次通知。
4. UI 通过 `StateFlow` 观察服务状态。

### 问题五：通知设置页在不同系统镜像中可能不一致

Android 16 的实时活动提升设置入口依赖系统实现。本次使用的 Android 16 API 36 模拟器镜像没有暴露对应设置页，因此代码需要：

```kotlin
runCatching { startActivity(intent) }
    .onFailure { openNotificationSettings() }
```

回退逻辑可以保证用户仍然能够进入应用通知设置页。与此同时，文章不会因为通知栏中出现了富进度卡片，就直接推断系统一定授予了 promoted ongoing 状态。

### 问题六：把通知样式和系统提升混为一谈

最初我把“通知栏显示富进度卡片”和“系统把通知提升为 promoted ongoing”当成同一件事。查看 `dumpsys notification` 后才确认，本次实测可以证明的是：

```text
android.template=String (android.app.Notification$ProgressStyle)
android.progress=Integer (13)
android.progressTrackerIcon=Icon (...)
```

通知记录中并没有把 `FLAG_PROMOTED_ONGOING` 作为已验证结果。因此项目最终把结论拆成两层：

1. `ProgressStyle` 富进度通知已经实际运行并截图。
2. 系统 promoted 状态依赖设备实现和用户设置，本次模拟器没有完成这一层验证。

这种区分让文章结论和实际证据保持一致，也避免把 API 存在误写成平台状态已经授予。

## 十、验证记录

### 10.1 构建验证

项目使用 Gradle Wrapper 在 Windows 环境完成构建：

```powershell
.\gradlew.bat assembleDebug
```

构建结果：

```text
BUILD SUCCESSFUL
```

生成的调试 APK 约 11.7 MB，说明项目不是只展示代码片段，而是可以实际编译的完整 Android 工程。

### 10.2 运行环境验证

通过 ADB 读取模拟器系统属性：

```powershell
adb shell getprop ro.build.version.release
# 16

adb shell getprop ro.build.version.sdk
# 36
```

应用配置为 `minSdk 26`、`targetSdk 36`，在 Pixel 6 Android 16 API 36 模拟器中安装并运行。

### 10.3 通知模板核验

使用以下命令查看通知记录：

```powershell
adb shell dumpsys notification --noredact
```

与 FocusFlow 相关的关键输出包括：

```text
pkg=com.example.focusflow
category=progress
android.template=String (android.app.Notification$ProgressStyle)
android.progress=Integer (13)
android.progressTrackerIcon=Icon (...)
```

这些输出与通知栏截图相互对应，可以核查：

1. 通知使用 Android 16 `Notification.ProgressStyle`。
2. 进度值会随着计时更新。
3. 通知轨道图标和操作按钮已经显示。
4. 通知由前台服务持续维护。

### 10.4 截图核查

文章使用的以下 5 张图片均来自本次运行环境：

| 图片 | 内容 |
|---|---|
| `screenshots/01-home.png` | 应用首页 |
| `screenshots/05-focus-running.png` | 专注进行中 |
| `screenshots/04-live-update-notification.png` | Android 16 通知栏富进度通知 |
| `screenshots/02-stats.png` | 专注统计页 |
| `screenshots/03-settings.png` | 应用设置页 |

### 10.5 验证边界

本次验证能够证明 `ProgressStyle` 富进度通知、前台服务和通知栏实时更新有效。

本次验证没有证明以下内容：

1. `canPostPromotedNotifications()` 返回 `true`。
2. 通知被系统赋予 `FLAG_PROMOTED_ONGOING`。
3. 通知出现在 Always On Display 等额外提升区域。

把这些边界写清楚，比笼统声称“完整实现系统 Live Updates 提升”更符合实际运行结果。

## 十一、参考资料

1. Android Developers. [Android 16 版本说明](https://developer.android.com/about/versions/16).
2. Android Developers. [Progress-centric notifications](https://developer.android.com/about/versions/16/features/progress-centric-notifications).
3. Android Developers. [`Notification.ProgressStyle` API Reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle).
4. Android Developers. [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types).
5. Android Developers. [Jetpack Compose 文档](https://developer.android.com/develop/ui/compose).
6. Kotlin Documentation. [Kotlin Docs](https://kotlinlang.org/docs/home.html).

资料访问日期：2026 年 12 月 14 日。

## 十二、AI 使用说明

本项目在开发过程中使用 AI 工具作为辅助，作者与 AI 的具体分工如下：

| 参与方 | 主要工作 |
|---|---|
| 作者 | 参与选题与技术方案确定，撰写技术需求；参与代码与测试代码编写；完成文档初版撰写、最终效果验收和校对。 |
| AI 工具 | 辅助部分代码和测试用例生成，协助排查构建环境问题，并对文档结构、技术表述和引用规范进行审核建议。 |

AI 辅助生成的内容均经过作者检查、修改和实际运行验证。项目构建结果、运行截图和验证结论均来自实际 Android 16 API 36 模拟器环境，作者对项目代码、文档内容和最终提交版本负责。

## 十三、编码历程

整个项目大致分为以下几个阶段。

### 第一阶段：技术调研

先梳理 Android 16 的新特性，最终确定以 Live Updates 作为核心。没有把 Compose 或 Material 3 当作主角，而是把它们作为 UI 层。

### 第二阶段：搭建项目骨架

创建 Kotlin + Compose 项目，设置 `compileSdk 37`、`targetSdk 36`、`minSdk 26`，并将 Gradle、AGP、Kotlin 版本与现有 Android Studio 环境统一。

### 第三阶段：完成计时服务

先实现 `TimerManager`，再实现 `FocusTimerService`，最后接入前台服务通知。这个阶段重点是理解 Service 生命周期和通知更新频率。

### 第四阶段：实现 ProgressStyle 富进度通知

通过 Android 16 SDK 源码确认 `Notification.ProgressStyle` 的实际方法，最终使用进度分段、轨道图标、关键短文本和颜色卡片组合出实时进度通知。

### 第五阶段：完成 Compose 界面

完成首页、统计页和设置页。首页使用 Canvas 绘制计时环，统计页使用 Compose 柱状图展示最近 7 天专注数据。

### 第六阶段：模拟器和截图验证

在 Android 16 API 36 模拟器上安装 APK，使用 ADB 截图，并通过 `dumpsys notification` 核对通知模板是否为 `android.app.Notification$ProgressStyle`。

常用截图命令：

```powershell
adb shell screencap -p /sdcard/focusflow.png
adb pull /sdcard/focusflow.png screenshots/01-home.png
```

## 十四、个人心得与收获

这次项目让我第一次真正把 Android 系统能力接入到 Compose 项目中，而不只是完成一个页面展示。

第一，Live Updates 不是简单地把通知改成绿色。它的本质是把“用户正在进行的持续性任务”抽象为系统可理解的进度状态。因此需要同时考虑进度、颜色、图标、关键文本、服务生命周期和用户权限。

第二，Android 版本适配不能只写在文章里。`if (Build.VERSION.SDK_INT >= ...)` 背后是真实的行为差异。没有 Android 16 环境时，代码可能能编译，但无法证明效果真的可用。

第三，前台服务并不等于后台无限运行。服务需要合适的权限、通知和生命周期处理，否则很容易出现通知不更新、服务被系统回收或用户无法结束任务的问题。

第四，项目结构和路径同样重要。中文路径导致 Gradle 构建失败、模拟器镜像版本不一致、通知设置页面不可用，这些问题都不是业务代码错误，但都会直接影响项目交付。

第五，写 CSDN 文章时不能只贴代码。技术时间节点、选型理由、核心 API、运行截图、踩坑过程和最终心得，才是让项目看起来完整的关键。

## 十五、后续可扩展方向

1. 使用 Room 替代 SharedPreferences，支持更复杂的统计查询。
2. 增加专注标签、周计划、月目标和成就系统。
3. 增加桌面小组件，展示今日专注进度。
4. 接入锁屏实时活动展示，并适配 Always On Display。
5. 使用 WorkManager 处理跨进程恢复。
6. 增加专注白噪音和番茄钟自动循环。
7. 适配平板和折叠屏，构建分栏布局。
8. 增加导出 CSV 和专注报告功能。

## 十六、运行方式

GitHub 仓库：

https://github.com/chengming866/FocusFlow-Android16-LiveUpdates

克隆项目：

```powershell
git clone https://github.com/chengming866/FocusFlow-Android16-LiveUpdates.git
cd FocusFlow-Android16-LiveUpdates
```

项目目录：

```text
D:\AndroidProjects\FocusFlow
```

构建 APK：

```powershell
cd D:\AndroidProjects\FocusFlow
.\gradlew.bat assembleDebug
```

安装到 Android 16 模拟器：

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

启动应用：

```powershell
adb shell am start -n com.example.focusflow/.MainActivity
```

授权通知：

```powershell
adb shell pm grant com.example.focusflow android.permission.POST_NOTIFICATIONS
```

## 十七、总结

FocusFlow 以 Android 16 在 2025 年 6 月稳定版中带来的 Live Updates 为主线，完成了从技术调研、服务设计、通知实现、Compose 界面到实际运行截图的完整流程。

项目的重点不是做了一个复杂业务系统，而是证明了一项新平台能力如何落到真实应用中：

> 用户可以开始一段专注，应用可以把这段专注转化为系统级的实时进度，并在通知栏中持续反馈。

对于大三阶段的项目实践来说，这种方式比单纯堆叠页面更有价值。它同时覆盖了平台新特性、前台服务、状态管理、Compose UI、权限适配和真实设备验证，也让 CSDN 文章有了明确的技术主线。

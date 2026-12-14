package com.example.focusflow.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.focusflow.data.SessionRepository
import com.example.focusflow.service.FocusTimerService
import com.example.focusflow.service.TimerManager
import com.example.focusflow.ui.components.FocusIcons
import com.example.focusflow.ui.screens.FocusScreen
import com.example.focusflow.ui.screens.SettingsScreen
import com.example.focusflow.ui.screens.StatsScreen
import com.example.focusflow.ui.theme.Ink
import com.example.focusflow.ui.theme.Lime

private enum class AppTab(val label: String) {
    Focus("专注"),
    Stats("统计"),
    Settings("设置")
}

@Composable
fun FocusFlowApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val timer by TimerManager.state.collectAsStateWithLifecycle()
    val sessions by SessionRepository.sessions.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Focus) }
    var notificationsEnabled by remember { mutableStateOf(context.notificationsEnabled()) }
    var promotionEnabled by remember { mutableStateOf(context.liveUpdatesAvailable()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = context.notificationsEnabled()
                promotionEnabled = context.liveUpdatesAvailable()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            FocusBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                AppTab.Focus -> FocusScreen(
                    modifier = Modifier.fillMaxSize(),
                    timer = timer,
                    sessions = sessions,
                    notificationsEnabled = notificationsEnabled,
                    promotionEnabled = promotionEnabled,
                    onStart = { minutes, task ->
                        if (!notificationsEnabled &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        FocusTimerService.start(context, minutes * 60, task)
                    },
                    onPause = { FocusTimerService.pause(context) },
                    onResume = { FocusTimerService.resume(context) },
                    onStop = { FocusTimerService.stop(context) },
                    onOpenPromotionSettings = { context.openPromotionSettings() }
                )

                AppTab.Stats -> StatsScreen(
                    modifier = Modifier.fillMaxSize(),
                    sessions = sessions
                )

                AppTab.Settings -> SettingsScreen(
                    modifier = Modifier.fillMaxSize(),
                    notificationsEnabled = notificationsEnabled,
                    promotionEnabled = promotionEnabled,
                    onOpenPromotionSettings = { context.openPromotionSettings() },
                    onOpenNotificationSettings = { context.openNotificationSettings() },
                    onClearDemoData = { SessionRepository.clearDemoData(context) }
                )
            }
        }
    }
}

@Composable
private fun FocusBottomBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 0.dp
    ) {
        AppTab.entries.forEach { tab ->
            val icon = when (tab) {
                AppTab.Focus -> FocusIcons.Timer
                AppTab.Stats -> FocusIcons.Chart
                AppTab.Settings -> FocusIcons.Settings
            }
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (selectedTab == tab) Ink else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        color = if (selectedTab == tab) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Lime,
                    selectedIconColor = Ink,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

private fun Context.notificationsEnabled(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}

private fun Context.liveUpdatesAvailable(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA && notificationsEnabled()

private fun Context.openPromotionSettings() {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
        Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    }
    runCatching { startActivity(intent) }
        .onFailure { openNotificationSettings() }
}

private fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    runCatching { startActivity(intent) }
}

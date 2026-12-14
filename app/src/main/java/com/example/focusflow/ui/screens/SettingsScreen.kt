package com.example.focusflow.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.ui.components.FocusIcons
import com.example.focusflow.ui.theme.Blue
import com.example.focusflow.ui.theme.Coral
import com.example.focusflow.ui.theme.Ink
import com.example.focusflow.ui.theme.Lime
import com.example.focusflow.ui.theme.Mint
import com.example.focusflow.ui.theme.SoftLine

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    notificationsEnabled: Boolean,
    promotionEnabled: Boolean,
    onOpenPromotionSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onClearDemoData: () -> Unit
) {
    LazyColumn(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 18.dp,
            bottom = 24.dp
        )
    ) {
        item {
            Column {
                Text(
                    text = "SETTINGS",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "应用设置",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            LiveUpdateSettingsCard(
                notificationsEnabled = notificationsEnabled,
                promotionEnabled = promotionEnabled,
                onOpenPromotionSettings = onOpenPromotionSettings
            )
        }
        item {
            SettingsGroup(
                title = "系统权限",
                content = {
                    SettingRow(
                        icon = FocusIcons.Notifications,
                        title = "通知权限",
                        subtitle = if (notificationsEnabled) "已允许发送通知" else "通知被关闭，实时进度无法展示",
                        active = notificationsEnabled,
                        action = onOpenNotificationSettings
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(SoftLine)
                    )
                    SettingRow(
                        icon = FocusIcons.Live,
                        title = "实时活动",
                        subtitle = if (promotionEnabled) "Android 16 Live Updates 已启用" else "在系统设置中允许提升常驻通知",
                        active = promotionEnabled,
                        action = onOpenPromotionSettings
                    )
                }
            )
        }
        item {
            SettingsGroup(
                title = "技术信息",
                content = {
                    InfoRow("运行设备", "Android ${Build.VERSION.RELEASE} / API ${Build.VERSION.SDK_INT}")
                    InfoRow("目标版本", "Android 16 / API 36")
                    InfoRow("核心技术", "Android 16 Live Updates")
                    InfoRow("技术节点", "2025 年 6 月")
                }
            )
        }
        item {
            OutlinedButton(
                onClick = onClearDemoData,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Coral),
                border = androidx.compose.foundation.BorderStroke(1.dp, Coral.copy(alpha = 0.35f))
            ) {
                Text("清除演示数据")
            }
        }
        item {
            Text(
                text = "FocusFlow 1.0 · CSDN 课程项目",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun LiveUpdateSettingsCard(
    notificationsEnabled: Boolean,
    promotionEnabled: Boolean,
    onOpenPromotionSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Ink),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Lime),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FocusIcons.Live,
                        contentDescription = null,
                        tint = Ink,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Android 16 Live Updates",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "2025 年 6 月稳定版平台特性",
                        color = Color.White.copy(alpha = 0.58f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = when {
                    promotionEnabled -> "实时活动已开启。专注计时会以更高层级、更丰富的形式显示在通知栏和锁屏。"
                    notificationsEnabled -> "通知权限已开启。还需要允许系统把 FocusFlow 的常驻通知提升为 Live Updates。"
                    else -> "先开启通知权限，再允许实时活动。Android 15 及以下设备会自动使用普通通知样式。"
                },
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onOpenPromotionSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Lime,
                    contentColor = Ink
                )
            ) {
                Text(
                    text = if (promotionEnabled) "打开系统设置" else "开启实时活动",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    action: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (active) Mint.copy(alpha = 0.13f) else Blue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Mint else Blue,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            onClick = action,
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "设置",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

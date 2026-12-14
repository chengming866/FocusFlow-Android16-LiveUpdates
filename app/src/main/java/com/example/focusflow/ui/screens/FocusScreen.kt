package com.example.focusflow.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.model.FocusSession
import com.example.focusflow.model.TimerSnapshot
import com.example.focusflow.model.formatTimer
import com.example.focusflow.model.minutesLabel
import com.example.focusflow.service.TimerManager
import com.example.focusflow.ui.components.FocusIcons
import com.example.focusflow.ui.theme.Blue
import com.example.focusflow.ui.theme.Coral
import com.example.focusflow.ui.theme.Ink
import com.example.focusflow.ui.theme.Lime
import com.example.focusflow.ui.theme.Mint
import com.example.focusflow.ui.theme.SoftLine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FocusScreen(
    modifier: Modifier = Modifier,
    timer: TimerSnapshot,
    sessions: List<FocusSession>,
    notificationsEnabled: Boolean,
    promotionEnabled: Boolean,
    onStart: (minutes: Int, task: String) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onOpenPromotionSettings: () -> Unit
) {
    var selectedMinutes by rememberSaveable { mutableIntStateOf(25) }
    var task by rememberSaveable { mutableStateOf("数学复习") }

    LaunchedEffect(selectedMinutes, task, timer.isRunning, timer.isPaused) {
        if (!timer.isRunning && !timer.isPaused) {
            TimerManager.prepare(selectedMinutes * 60, task)
        }
    }

    val today = LocalDate.now()
    val todaySessions = remember(sessions, today) {
        sessions.filter { it.startedAt.toLocalDate() == today }
    }
    val todayMinutes = todaySessions.sumOf { it.durationSeconds / 60 }
    val streak = remember(sessions) { calculateStreak(sessions) }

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
            FocusHeader()
        }
        item {
            TimerHeroCard(
                timer = timer,
                selectedMinutes = selectedMinutes,
                task = task,
                onStart = { onStart(selectedMinutes, task) },
                onPause = onPause,
                onResume = onResume,
                onStop = onStop
            )
        }
        item {
            PresetPicker(
                selectedMinutes = selectedMinutes,
                enabled = !timer.isRunning && !timer.isPaused,
                onSelected = { selectedMinutes = it }
            )
        }
        item {
            OutlinedTextField(
                value = task,
                onValueChange = { if (it.length <= 20) task = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("这次专注什么") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
        }
        item {
            LiveUpdateCard(
                notificationsEnabled = notificationsEnabled,
                promotionEnabled = promotionEnabled,
                onOpenPromotionSettings = onOpenPromotionSettings
            )
        }
        item {
            TodayMetrics(
                minutes = todayMinutes,
                sessions = todaySessions.size,
                streak = streak
            )
        }
        item {
            SectionTitle(
                title = "最近专注",
                trailing = "${sessions.size} 次记录"
            )
        }
        items(sessions.take(4), key = { it.id }) { session ->
            SessionRow(session = session)
        }
    }
}

@Composable
private fun FocusHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "FOCUSFLOW",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "把注意力放回当下",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = LocalDate.now().format(DateTimeFormatter.ofPattern("M月d日")),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "今天",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TimerHeroCard(
    timer: TimerSnapshot,
    selectedMinutes: Int,
    task: String,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    val active = timer.isRunning || timer.isPaused
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Ink),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Lime.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (timer.isRunning) Lime else Color.White.copy(alpha = 0.45f))
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = when {
                                timer.isRunning -> "正在专注"
                                timer.isPaused -> "已暂停"
                                else -> "准备开始"
                            },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "ANDROID 16 / LIVE",
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                TimerRing(
                    progress = if (active) timer.progress else 0f,
                    modifier = Modifier.matchParentSize()
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (active) timer.displayTime else formatTimer(selectedMinutes * 60),
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = if (active) timer.task else task,
                        color = Color.White.copy(alpha = 0.62f),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        when {
                            timer.isRunning -> onPause()
                            timer.isPaused -> onResume()
                            else -> onStart()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lime,
                        contentColor = Ink
                    )
                ) {
                    Icon(
                        imageVector = when {
                            timer.isRunning -> FocusIcons.Pause
                            timer.isPaused -> FocusIcons.Play
                            else -> FocusIcons.Play
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            timer.isRunning -> "暂停"
                            timer.isPaused -> "继续"
                            else -> "开始专注"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onStop,
                    enabled = active,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                        disabledContentColor = Color.White.copy(alpha = 0.3f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color.White.copy(alpha = if (active) 0.45f else 0.12f)
                    )
                ) {
                    Icon(
                        imageVector = FocusIcons.Stop,
                        contentDescription = "结束专注",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("结束")
                }
            }
        }
    }
}

@Composable
private fun TimerRing(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "timer-progress"
    )
    Canvas(modifier = modifier) {
        val strokeWidth = 10.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f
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
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        if (animatedProgress > 0.01f) {
            val angle = Math.toRadians((-90f + 360f * animatedProgress).toDouble())
            val x = center.x + radius * kotlin.math.cos(angle).toFloat()
            val y = center.y + radius * kotlin.math.sin(angle).toFloat()
            drawCircle(
                color = Lime,
                radius = 6.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun PresetPicker(
    selectedMinutes: Int,
    enabled: Boolean,
    onSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(5, 25, 45).forEach { minutes ->
            FilterChip(
                selected = selectedMinutes == minutes,
                onClick = { if (enabled) onSelected(minutes) },
                enabled = enabled,
                label = {
                    Text(
                        text = if (minutes == 5) "快速 5 分钟" else "$minutes 分钟",
                        fontWeight = if (minutes == selectedMinutes) FontWeight.Bold else FontWeight.Medium
                    )
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = enabled,
                    selected = selectedMinutes == minutes,
                    borderColor = SoftLine,
                    selectedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun LiveUpdateCard(
    notificationsEnabled: Boolean,
    promotionEnabled: Boolean,
    onOpenPromotionSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (promotionEnabled) Mint.copy(alpha = 0.14f) else Blue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Live,
                    contentDescription = null,
                    tint = if (promotionEnabled) Mint else Blue,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (promotionEnabled) "Live Updates 已就绪" else "开启 Android 16 Live Updates",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (promotionEnabled) {
                        "当前专注进度会出现在通知栏和锁屏"
                    } else if (notificationsEnabled) {
                        "允许系统把你的专注计时提升为实时进度"
                    } else {
                        "先允许通知，再开启实时进度展示"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!promotionEnabled) {
                TextButton(onClick = onOpenPromotionSettings) {
                    Text("开启")
                }
            }
        }
    }
}

@Composable
private fun TodayMetrics(minutes: Int, sessions: Int, streak: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Metric(value = "$minutes", label = "今日分钟", color = Blue)
            Metric(value = "$sessions", label = "完成次数", color = Coral)
            Metric(value = "$streak", label = "连续天数", color = Mint)
        }
    }
}

@Composable
private fun Metric(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionTitle(title: String, trailing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SessionRow(session: FocusSession) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (session.completed) Lime.copy(alpha = 0.4f) else SoftLine),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (session.completed) FocusIcons.Check else FocusIcons.Timer,
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.task,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = session.startedAt.toTimeLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = session.minutesLabel(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun calculateStreak(sessions: List<FocusSession>): Int {
    val days = sessions.map { it.startedAt.toLocalDate() }.toSet()
    var cursor = LocalDate.now()
    var streak = 0
    while (days.contains(cursor)) {
        streak++
        cursor = cursor.minusDays(1)
    }
    return streak
}

private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

private fun Long.toTimeLabel(): String =
    Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("M月d日 HH:mm", Locale.CHINA))

package com.example.focusflow.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.model.FocusSession
import com.example.focusflow.ui.components.FocusIcons
import com.example.focusflow.ui.theme.Blue
import com.example.focusflow.ui.theme.Coral
import com.example.focusflow.ui.theme.Ink
import com.example.focusflow.ui.theme.Lime
import com.example.focusflow.ui.theme.Mint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private data class DayBar(
    val date: LocalDate,
    val minutes: Int
)

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    sessions: List<FocusSession>
) {
    val today = LocalDate.now()
    val weekStart = today.minusDays(6)
    val weekly = remember(sessions, today) {
        (0..6).map { offset ->
            val date = weekStart.plusDays(offset.toLong())
            DayBar(
                date = date,
                minutes = sessions
                    .filter { it.startedAt.toDate() == date }
                    .sumOf { it.durationSeconds / 60 }
            )
        }
    }
    val totalMinutes = sessions.sumOf { it.durationSeconds / 60 }
    val completed = sessions.count { it.completed }
    val streak = remember(sessions) { streakOf(sessions) }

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
                    text = "STATISTICS",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "专注统计",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            SummaryCard(
                totalMinutes = totalMinutes,
                completed = completed,
                streak = streak
            )
        }
        item {
            WeeklyChart(weekly = weekly)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "专注明细",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${sessions.take(6).size} 条",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(sessions.take(6).size, key = { sessions[it].id }) { index ->
            StatSessionRow(session = sessions[index], index = index)
        }
    }
}

@Composable
private fun SummaryCard(totalMinutes: Int, completed: Int, streak: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Ink),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$totalMinutes",
                    color = Lime,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "分钟",
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Text(
                text = "累计专注时间",
                color = Color.White.copy(alpha = 0.62f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryPill(
                    value = "$completed",
                    label = "完成次数",
                    color = Lime,
                    modifier = Modifier.weight(1f)
                )
                SummaryPill(
                    value = "$streak",
                    label = "连续天数",
                    color = Color(0xFF83C8FF),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryPill(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.55f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun WeeklyChart(weekly: List<DayBar>) {
    val maxMinutes = (weekly.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        text = "最近 7 天",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "每日专注分钟",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f))
                SurfaceLegend()
            }
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                weekly.forEach { day ->
                    DayColumn(
                        day = day,
                        maxMinutes = maxMinutes,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SurfaceLegend() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Blue)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "专注",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayColumn(day: DayBar, maxMinutes: Int, modifier: Modifier = Modifier) {
    val fraction = (day.minutes.toFloat() / maxMinutes).coerceIn(0.06f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(550),
        label = "day-bar"
    )
    val isToday = day.date == LocalDate.now()
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = if (day.minutes == 0) "" else "${day.minutes}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .width(22.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(animatedFraction)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isToday) Coral else Blue)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA),
            style = MaterialTheme.typography.labelSmall,
            color = if (isToday) Coral else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun StatSessionRow(session: FocusSession, index: Int) {
    val dotColor = when (index % 3) {
        0 -> Blue
        1 -> Coral
        else -> Mint
    }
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(dotColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Chart,
                    contentDescription = null,
                    tint = dotColor,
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
                    text = session.startedAt.asDateLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${session.durationSeconds / 60} 分钟",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (session.completed) "已完成" else "未完成",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (session.completed) Mint else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun streakOf(sessions: List<FocusSession>): Int {
    val days = sessions.map { it.startedAt.toDate() }.toSet()
    var cursor = LocalDate.now()
    var count = 0
    while (days.contains(cursor)) {
        count++
        cursor = cursor.minusDays(1)
    }
    return count
}

private fun Long.toDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

private fun Long.asDateLabel(): String =
    Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("M月d日 HH:mm", Locale.CHINA))

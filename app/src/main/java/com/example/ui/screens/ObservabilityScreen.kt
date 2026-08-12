package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SystemLogEntity
import com.example.engine.DeviceInfoUtils
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.HoneypotPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.StatusErrorCoral
import com.example.ui.theme.StatusTestingAmber
import com.example.viewmodel.NodeFlowViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ObservabilityScreen(
    viewModel: NodeFlowViewModel
) {
    val logs by viewModel.systemLogs.collectAsState()
    val context = LocalContext.current
    val deviceSpec = remember(context) { DeviceInfoUtils.getDeviceSpecInfo(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Title
        Text(
            text = "系统可观测性中心",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8),
            letterSpacing = 2.sp
        )
        Text(
            text = "设备硬件诊断与安全审计",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Device Specs Card Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonCyan.copy(alpha = 0.25f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Android, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("安卓硬件与运行环境", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonCyan.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("硬件就绪", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Hardware items grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeviceSpecTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Smartphone,
                        title = "安卓机型",
                        value = deviceSpec.deviceModel,
                        subtext = deviceSpec.androidVersion,
                        accentColor = NeonCyan
                    )

                    DeviceSpecTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.DeveloperBoard,
                        title = "CPU 架构",
                        value = "${deviceSpec.cpuCores} 核 CPU",
                        subtext = deviceSpec.cpuArchitecture.take(16),
                        accentColor = NeonEmerald
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeviceSpecTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Speed,
                        title = "屏幕刷新率",
                        value = "${deviceSpec.maxRefreshRateHz} Hz 高刷",
                        subtext = deviceSpec.refreshRateModeText,
                        accentColor = NeonCyan
                    )

                    DeviceSpecTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Memory,
                        title = "内存 (RAM)",
                        value = "${deviceSpec.availableMemoryMb} / ${deviceSpec.totalMemoryMb} MB",
                        subtext = "屏幕密度: ${deviceSpec.screenDensityDpi} DPI",
                        accentColor = HoneypotPurple
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Security & Status Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("画面渲染帧率", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("动态自适应", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${deviceSpec.refreshRateModeText} • 触控响应", fontSize = 9.sp, color = NeonCyan)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("日志脱敏状态", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("已脱敏处理", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NeonEmerald)
                    Text("IP及敏感凭据已隐去", fontSize = 9.sp, color = NeonEmerald)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Notifications Integration Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(HoneypotPurple.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = HoneypotPurple, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Telegram / Webhook 机器人", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("自动推送抓取及质检告警通知", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonEmerald.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("已推送开启", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NeonEmerald)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Logs Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "实时系统事件日志 (${logs.size} 条)",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            IconButton(onClick = { viewModel.clearLogs() }) {
                Icon(Icons.Default.Delete, contentDescription = "Clear Logs", tint = StatusErrorCoral)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // System Logs Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp, max = 380.dp)
        ) {
            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无系统日志记录", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
            } else {
                val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(logs, key = { it.id }) { log ->
                        LogItemCard(log = log, timeStr = dateFormat.format(Date(log.timestamp)))
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceSpecTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    subtext: String,
    accentColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, fontSize = 10.sp, color = Color(0xFF94A3B8))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtext, fontSize = 9.sp, color = accentColor)
        }
    }
}

@Composable
fun LogItemCard(log: SystemLogEntity, timeStr: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = timeStr,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        when (log.level) {
                            "ERROR" -> StatusErrorCoral.copy(alpha = 0.2f)
                            "WARN" -> StatusTestingAmber.copy(alpha = 0.2f)
                            else -> NeonCyan.copy(alpha = 0.2f)
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = log.engine,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (log.level) {
                        "ERROR" -> StatusErrorCoral
                        "WARN" -> StatusTestingAmber
                        else -> NeonCyan
                    }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = log.message,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
    }
}


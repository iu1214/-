package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.HoneypotPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.StatusErrorCoral
import com.example.ui.theme.StatusTestingAmber
import com.example.viewmodel.NodeFlowViewModel

@Composable
fun DashboardScreen(
    viewModel: NodeFlowViewModel,
    onNavigateToEngines: () -> Unit
) {
    val activeCount by viewModel.activeCount.collectAsState()
    val testingCount by viewModel.testingQueueCount.collectAsState()
    val deadLetterCount by viewModel.deadLetterCount.collectAsState()
    val isCrawling by viewModel.isCrawling.collectAsState()
    val isTesting by viewModel.isTesting.collectAsState()

    // Pulse animation for active monitor
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "系统核心",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 2.sp
                )
                Text(
                    text = "节点分享 v2.0",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CyberSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald)
                            .alpha(alphaAnim)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Trigger Actions Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.triggerCrawl() },
                modifier = Modifier.weight(1f),
                enabled = !isCrawling,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isCrawling) "抓取中..." else "立即抓取", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Button(
                onClick = { viewModel.triggerQualityControl() },
                modifier = Modifier.weight(1f),
                enabled = !isTesting,
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isTesting) "测速中..." else "测速质检", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Top Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Active Assets
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("活跃节点资产", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    Column {
                        Text(
                            text = "$activeCount",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonEmerald
                        )
                        Text("近期已校验 +12", fontSize = 9.sp, color = NeonEmerald.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // Testing Queue
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("待测质检队列", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    Column {
                        Text(
                            text = "$testingCount",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusTestingAmber
                        )
                        Text("并发线程: 50", fontSize = 9.sp, color = StatusTestingAmber.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Dead Letter Queue
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("死信隔离队列", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    Text(
                        text = "$deadLetterCount",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusErrorCoral
                    )
                }
            }

            // Health Score
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("系统健康度", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    Text(
                        text = "99.8%",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Business Engine Logic Live Monitor
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "业务引擎工作状态",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "实时监控",
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Engine 1: Crawling
                EngineMonitorRow(
                    icon = Icons.Default.CloudDownload,
                    iconBg = Color(0xFF6366F1).copy(alpha = 0.2f),
                    iconTint = Color(0xFF818CF8),
                    title = "订阅抓取与解析引擎",
                    subtitle = "覆盖 TG 频道及 GitHub 爬虫源",
                    isBusy = isCrawling
                ) {
                    LinearProgressIndicator(
                        progress = { if (isCrawling) 0.7f else 1.0f },
                        modifier = Modifier.width(60.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = Color(0xFF6366F1),
                        trackColor = Color.White.copy(alpha = 0.1f),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Engine 2: Quality Control
                EngineMonitorRow(
                    icon = Icons.Default.Speed,
                    iconBg = NeonEmerald.copy(alpha = 0.2f),
                    iconTint = NeonEmerald,
                    title = "自动质检评分引擎",
                    subtitle = "权重：延迟、可用带宽、丢包率",
                    isBusy = isTesting
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(modifier = Modifier.width(3.dp).height(12.dp).background(NeonEmerald.copy(alpha = 0.4f), RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.width(3.dp).height(16.dp).background(NeonEmerald, RoundedCornerShape(2.dp)))
                        Box(modifier = Modifier.width(3.dp).height(8.dp).background(NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(2.dp)))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Engine 3: Distribution
                EngineMonitorRow(
                    icon = Icons.Default.Security,
                    iconBg = StatusErrorCoral.copy(alpha = 0.2f),
                    iconTint = StatusErrorCoral,
                    title = "分发与蜜罐隔离引擎",
                    subtitle = "蜜罐探针自动注入防御中",
                    isBusy = false
                ) {
                    Text("JWT 鉴权开启", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF94A3B8))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Engine 4: Lifecycle Scheduler
                EngineMonitorRow(
                    icon = Icons.Default.Timer,
                    iconBg = HoneypotPurple.copy(alpha = 0.2f),
                    iconTint = HoneypotPurple,
                    title = "生命周期调度器",
                    subtitle = "7天无响应节点清理策略",
                    isBusy = false
                ) {
                    Text("定时器运行中", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = NeonEmerald)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Subscription Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "当前导出订阅",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "共享节点池 API v1.2",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Button(
                    onClick = { viewModel.generateSubscriptionLink() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "导出订阅",
                        color = Color(0xFF4F46E5),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun EngineMonitorRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    isBusy: Boolean,
    action: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(if (isBusy) "Processing..." else subtitle, fontSize = 10.sp, color = Color(0xFF94A3B8))
            }
        }

        action()
    }
}

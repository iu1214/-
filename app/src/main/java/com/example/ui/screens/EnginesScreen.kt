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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.HoneypotPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.StatusErrorCoral
import com.example.ui.theme.StatusTestingAmber
import com.example.viewmodel.NodeFlowViewModel

@Composable
fun EnginesScreen(
    viewModel: NodeFlowViewModel
) {
    val crawlSources by viewModel.crawlSources.collectAsState()
    val maxThreads by viewModel.maxThreads.collectAsState()
    val maxLatencyMs by viewModel.maxLatencyMs.collectAsState()
    val honeypotCount by viewModel.honeypotCount.collectAsState()
    val exportFormat by viewModel.exportFormat.collectAsState()
    val isCrawling by viewModel.isCrawling.collectAsState()
    val isTesting by viewModel.isTesting.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Section Title
        Text(
            text = "核心业务引擎",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8),
            letterSpacing = 2.sp
        )
        Text(
            text = "流水线编排与控制",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ENGINE 1: Crawling & Parsing Engine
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF6366F1).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = Color(0xFF818CF8), modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("1. 订阅抓取与解析引擎", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("多维度 MD5 指纹去重", fontSize = 10.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    IconButton(onClick = { viewModel.showAddSourceDialog.value = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Source", tint = NeonCyan)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sources list
                crawlSources.forEach { source ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(source.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("${source.type} • 轮询周期: ${source.intervalMinutes}分钟", fontSize = 10.sp, color = Color(0xFF94A3B8))
                        }
                        IconButton(
                            onClick = { viewModel.deleteCrawlSource(source.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusErrorCoral.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.triggerCrawl() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isCrawling,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (isCrawling) "正在抓取多源订阅..." else "触发抓取与解析", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ENGINE 2: Quality Control (QC) & Speed Test Engine
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonEmerald.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("2. 自动质检测速引擎", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Semaphore 并发与综合质量评分", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Concurrency Slider
                Text("Xray 测速并发线程: $maxThreads", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
                Slider(
                    value = maxThreads.toFloat(),
                    onValueChange = { viewModel.maxThreads.value = it.toInt() },
                    valueRange = 10f..100f,
                    colors = SliderDefaults.colors(thumbColor = NeonEmerald, activeTrackColor = NeonEmerald)
                )

                // Max Latency Slider
                Text("最大允许延迟阈值: ${maxLatencyMs}ms (超过自动淘汰)", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
                Slider(
                    value = maxLatencyMs.toFloat(),
                    onValueChange = { viewModel.maxLatencyMs.value = it.toInt() },
                    valueRange = 50f..500f,
                    colors = SliderDefaults.colors(thumbColor = NeonEmerald, activeTrackColor = NeonEmerald)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.triggerQualityControl() },
                        modifier = Modifier.weight(1.2f),
                        enabled = !isTesting,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (isTesting) "测速中..." else "并发质检测速", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { viewModel.purgeHighLatencyNodes(maxLatencyMs) },
                        modifier = Modifier.weight(1f),
                        enabled = !isTesting,
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusErrorCoral),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("淘汰 >${maxLatencyMs}ms", fontWeight = FontWeight.Bold, color = StatusErrorCoral, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ENGINE 3: Distribution & Config Engine
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StatusErrorCoral.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = StatusErrorCoral, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("3. 分发与蜜罐混淆引擎", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("动态反爬混淆与配置渲染", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("注入防抓包蜜罐数量: $honeypotCount 个", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
                Slider(
                    value = honeypotCount.toFloat(),
                    onValueChange = { viewModel.honeypotCount.value = it.toInt() },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = StatusErrorCoral, activeTrackColor = StatusErrorCoral)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("订阅格式设置:", fontSize = 12.sp, color = Color(0xFF94A3B8))
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(listOf(
                        "BASE64" to "Base64",
                        "RAW_URI" to "明文",
                        "CLASH_YAML" to "Clash Meta",
                        "SING_BOX" to "Sing-Box",
                        "V2RAY_JSON" to "V2Ray"
                    )) { (fmtKey, label) ->
                        FilterChip(
                            selected = exportFormat == fmtKey,
                            onClick = { viewModel.exportFormat.value = fmtKey },
                            label = { Text(label, fontSize = 10.sp, fontWeight = if (exportFormat == fmtKey) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = Color.White.copy(alpha = 0.05f),
                                labelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.generateSubscriptionLink() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorCoral),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("生成防爬混淆订阅链接", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ENGINE 4: Lifecycle & Scheduling Engine
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(HoneypotPurple.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = HoneypotPurple, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("4. 生命周期调度引擎", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("7天时效清理与死信队列重试", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.trigger7DayCleanup() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = HoneypotPurple),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HoneypotPurple)
                    ) {
                        Text("执行7天清理", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { viewModel.retryDeadLetterNodes() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan)
                    ) {
                        Text("重试死信节点", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

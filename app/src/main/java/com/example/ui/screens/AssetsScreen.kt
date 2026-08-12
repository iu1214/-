package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import com.example.data.NodeEntity
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.HoneypotPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.StatusErrorCoral
import com.example.ui.theme.StatusTestingAmber
import com.example.viewmodel.NodeFlowViewModel

@Composable
fun AssetsScreen(
    viewModel: NodeFlowViewModel
) {
    val filteredNodes by viewModel.filteredNodes.collectAsState()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsState()
    val selectedProtocol by viewModel.selectedProtocol.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterOnlyLowLatency by viewModel.filterOnlyLowLatency.collectAsState()
    val currentSortOption by viewModel.sortOption.collectAsState()

    Scaffold(
        containerColor = CyberBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddNodeDialog.value = true },
                containerColor = NeonCyan,
                contentColor = Color.Black,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Node")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Title
            Text(
                text = "节点资产池",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 2.sp
            )
            Text(
                text = "代理节点库 (${filteredNodes.size} 个)",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text("搜索别名、IP 地址、协议类型或 MD5 指纹...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                    focusedContainerColor = CyberSurface,
                    unfocusedContainerColor = CyberSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Status Filter Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("ALL", "ACTIVE", "PENDING", "TESTING", "REJECTED", "DEAD_LETTER", "HONEYPOT")) { status ->
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = { viewModel.selectedStatusFilter.value = status },
                        label = { Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (status) {
                                "ACTIVE" -> NeonEmerald
                                "HONEYPOT" -> HoneypotPurple
                                "DEAD_LETTER" -> StatusErrorCoral
                                else -> NeonCyan
                            },
                            selectedLabelColor = Color.Black,
                            containerColor = CyberSurface,
                            labelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Protocol Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(listOf("ALL", "VMESS", "VLESS", "SS", "TROJAN", "HYSTERIA2")) { proto ->
                        FilterChip(
                            selected = selectedProtocol == proto,
                            onClick = { viewModel.selectedProtocol.value = proto },
                            label = { Text(proto, fontSize = 9.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.White.copy(alpha = 0.2f),
                                selectedLabelColor = Color.White,
                                containerColor = Color.Transparent,
                                labelColor = Color(0xFF94A3B8)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                FilterChip(
                    selected = filterOnlyLowLatency,
                    onClick = { viewModel.filterOnlyLowLatency.value = !filterOnlyLowLatency },
                    label = { Text("≤200ms", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonEmerald,
                        selectedLabelColor = Color.Black,
                        containerColor = CyberSurface,
                        labelColor = NeonEmerald
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Sorting Selector Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "排序:",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Medium
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val sortOptions = listOf(
                        "LATENCY_ASC" to "⚡ 延迟最低",
                        "SCORE_DESC" to "⭐ 评分最高",
                        "LATENCY_DESC" to "🐢 延迟最高",
                        "DEFAULT" to "🕒 默认"
                    )
                    items(sortOptions) { (key, label) ->
                        FilterChip(
                            selected = currentSortOption == key,
                            onClick = { viewModel.sortOption.value = key },
                            label = { Text(label, fontSize = 9.sp, fontWeight = if (currentSortOption == key) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                selectedLabelColor = NeonCyan,
                                containerColor = Color.Transparent,
                                labelColor = Color(0xFF94A3B8)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nodes List
            if (filteredNodes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No proxy nodes found in this view filter.", color = Color(0xFF94A3B8), fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredNodes, key = { it.id }) { node ->
                        NodeItemCard(
                            node = node,
                            onClick = { viewModel.selectedNode.value = node }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NodeItemCard(
    node: NodeEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Protocol Tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when (node.protocol) {
                                    "VMESS" -> NeonCyan.copy(alpha = 0.2f)
                                    "VLESS" -> NeonEmerald.copy(alpha = 0.2f)
                                    "HYSTERIA2" -> HoneypotPurple.copy(alpha = 0.2f)
                                    else -> Color.White.copy(alpha = 0.1f)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = node.protocol,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (node.protocol) {
                                "VMESS" -> NeonCyan
                                "VLESS" -> NeonEmerald
                                "HYSTERIA2" -> HoneypotPurple
                                else -> Color.White
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = node.alias,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (node.status) {
                                "ACTIVE" -> NeonEmerald.copy(alpha = 0.2f)
                                "HONEYPOT" -> HoneypotPurple.copy(alpha = 0.2f)
                                "DEAD_LETTER" -> StatusErrorCoral.copy(alpha = 0.2f)
                                "TESTING" -> StatusTestingAmber.copy(alpha = 0.2f)
                                else -> Color.White.copy(alpha = 0.08f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = node.status,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (node.status) {
                            "ACTIVE" -> NeonEmerald
                            "HONEYPOT" -> HoneypotPurple
                            "DEAD_LETTER" -> StatusErrorCoral
                            "TESTING" -> StatusTestingAmber
                            else -> Color(0xFF94A3B8)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Address & Port
            Text(
                text = "${node.address}:${node.port}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Latency chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (node.latencyMs in 1..100) NeonEmerald.copy(alpha = 0.15f)
                            else if (node.latencyMs in 101..200) StatusTestingAmber.copy(alpha = 0.15f)
                            else StatusErrorCoral.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (node.latencyMs > 0) "${node.latencyMs} ms" else "No ping",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (node.latencyMs in 1..100) NeonEmerald
                        else if (node.latencyMs in 101..200) StatusTestingAmber
                        else StatusErrorCoral
                    )
                }

                Text(
                    text = "${node.bandwidthMbps} Mbps",
                    fontSize = 11.sp,
                    color = Color.White
                )

                Text(
                    text = "Loss: ${node.packetLossPercent}%",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )

                Text(
                    text = "Score: ${node.score}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )
            }
        }
    }
}

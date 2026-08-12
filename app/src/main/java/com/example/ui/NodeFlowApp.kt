package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AddNodeDialog
import com.example.ui.components.AddSourceDialog
import com.example.ui.components.NodeDetailDialog
import com.example.ui.components.SubscriptionExportModal
import com.example.ui.screens.AssetsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EnginesScreen
import com.example.ui.screens.ObservabilityScreen
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.NeonCyan
import com.example.viewmodel.NodeFlowViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "核心控制", Icons.Default.Dashboard)
    object Engines : Screen("engines", "业务引擎", Icons.Default.AccountTree)
    object Assets : Screen("assets", "节点资产", Icons.Default.Storage)
    object Observability : Screen("observability", "可观测性", Icons.Default.Analytics)
}

@Composable
fun NodeFlowApp(viewModel: NodeFlowViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

    val selectedNode by viewModel.selectedNode.collectAsState()
    val showAddNode by viewModel.showAddNodeDialog.collectAsState()
    val showAddSource by viewModel.showAddSourceDialog.collectAsState()
    val showExportModal by viewModel.showExportModal.collectAsState()
    val generatedSub by viewModel.generatedSubscription.collectAsState()
    val exportFormat by viewModel.exportFormat.collectAsState()
    val honeypotCount by viewModel.honeypotCount.collectAsState()

    val screens = listOf(Screen.Dashboard, Screen.Engines, Screen.Assets, Screen.Observability)

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CyberBackground)) {
        val isWideScreen = maxWidth >= 600.dp

        if (isWideScreen) {
            // Adaptive Layout for Tablet / Foldable / Landscape mode
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = CyberSurface,
                    contentColor = NeonCyan,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    screens.forEach { screen ->
                        val isSelected = currentScreen.route == screen.route
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title,
                                    tint = if (isSelected) NeonCyan else Color(0xFF94A3B8)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) NeonCyan else Color(0xFF94A3B8)
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                indicatorColor = NeonCyan.copy(alpha = 0.15f)
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CyberBackground),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 900.dp)
                    ) {
                        when (currentScreen) {
                            is Screen.Dashboard -> DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToEngines = { currentScreen = Screen.Engines }
                            )
                            is Screen.Engines -> EnginesScreen(viewModel = viewModel)
                            is Screen.Assets -> AssetsScreen(viewModel = viewModel)
                            is Screen.Observability -> ObservabilityScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        } else {
            // Compact Layout for Standard Phones
            Scaffold(
                containerColor = CyberBackground,
                bottomBar = {
                    NavigationBar(
                        containerColor = CyberSurface,
                        tonalElevation = 8.dp
                    ) {
                        screens.forEach { screen ->
                            val isSelected = currentScreen.route == screen.route
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentScreen = screen },
                                icon = {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        tint = if (isSelected) NeonCyan else Color(0xFF94A3B8)
                                    )
                                },
                                label = {
                                    Text(
                                        text = screen.title,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) NeonCyan else Color(0xFF94A3B8)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = NeonCyan.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(CyberBackground)
                ) {
                    when (currentScreen) {
                        is Screen.Dashboard -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToEngines = { currentScreen = Screen.Engines }
                        )
                        is Screen.Engines -> EnginesScreen(viewModel = viewModel)
                        is Screen.Assets -> AssetsScreen(viewModel = viewModel)
                        is Screen.Observability -> ObservabilityScreen(viewModel = viewModel)
                    }
                }
            }
        }

        // Dialog Modals (adaptive max-width centered)
        selectedNode?.let { node ->
            NodeDetailDialog(
                node = node,
                onDismiss = { viewModel.selectedNode.value = null },
                onDelete = { id -> viewModel.deleteNode(id) },
                onUpdateStatus = { n, st -> viewModel.updateNodeStatus(n, st) }
            )
        }

        if (showAddNode) {
            AddNodeDialog(
                onDismiss = { viewModel.showAddNodeDialog.value = false },
                onAdd = { uri, alias -> viewModel.addNewNode(uri, alias) }
            )
        }

        if (showAddSource) {
            AddSourceDialog(
                onDismiss = { viewModel.showAddSourceDialog.value = false },
                onAdd = { name, type, url, interval ->
                    viewModel.addCrawlSource(name, type, url, interval)
                }
            )
        }

        if (showExportModal) {
            SubscriptionExportModal(
                subscriptionContent = generatedSub,
                format = exportFormat,
                honeypotCount = honeypotCount,
                onDismiss = { viewModel.showExportModal.value = false }
            )
        }
    }
}

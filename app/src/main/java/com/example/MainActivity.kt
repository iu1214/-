package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.NodeFlowApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.NodeFlowViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: NodeFlowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Configure Dynamic Adaptive Screen Refresh Rate (60Hz - 120Hz+ Auto-Switching)
        val params = window.attributes
        params.preferredRefreshRate = 0f // 0f enables system dynamic/adaptive refresh rate switching
        window.attributes = params

        setContent {
            MyApplicationTheme {
                NodeFlowApp(viewModel = viewModel)
            }
        }
    }
}

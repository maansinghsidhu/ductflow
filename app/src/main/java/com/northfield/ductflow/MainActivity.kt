package com.northfield.ductflow

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.northfield.ductflow.ui.DuctFlowViewModel
import com.northfield.ductflow.ui.screens.DuctFlowApp

class MainActivity : ComponentActivity() {
    private val viewModel: DuctFlowViewModel by viewModels {
        DuctFlowViewModel.provideFactory((application as DuctFlowApplication).container)
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.handleShortcutAction(intent?.action)
        }

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.refreshEntitlementsOnResume()
            }
            DuctFlowApp(
                viewModel = viewModel,
                widthSizeClass = windowSizeClass.widthSizeClass,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.handleShortcutAction(intent.action)
    }
}

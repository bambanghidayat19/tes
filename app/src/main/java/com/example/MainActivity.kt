package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DesktopScreen
import com.example.ui.DesktopViewModel
import com.example.ui.theme.PadOSDesktopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: DesktopViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Smooth window-level brightness adjustment (works with zero system permissions)
            LaunchedEffect(uiState.simulatedControls.brightness) {
                val attrs = window.attributes
                attrs.screenBrightness = uiState.simulatedControls.brightness.coerceIn(0.15f, 1f)
                window.attributes = attrs
            }

            PadOSDesktopTheme(darkTheme = uiState.darkMode) {
                DesktopScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }
}

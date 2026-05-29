package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.OceanTheme
import com.example.ui.viewmodel.OceanViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: OceanViewModel by viewModels {
        OceanViewModel.Factory(application)
    }

    override fun onCreate(Bundle: Bundle?) {
        super.onCreate(Bundle)
        
        // Support full-bleed layouts
        enableEdgeToEdge()

        setContent {
            OceanTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

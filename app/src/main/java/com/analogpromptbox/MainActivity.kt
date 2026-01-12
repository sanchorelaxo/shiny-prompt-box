package com.analogpromptbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.analogpromptbox.presentation.ui.screens.ControlPanelScreen
import com.analogpromptbox.presentation.ui.theme.AnalogPromptBoxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnalogPromptBoxTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ControlPanelScreen()
                }
            }
        }
    }
}

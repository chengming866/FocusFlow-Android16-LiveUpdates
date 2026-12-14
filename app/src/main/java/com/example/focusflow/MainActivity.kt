package com.example.focusflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.focusflow.data.SessionRepository
import com.example.focusflow.ui.FocusFlowApp
import com.example.focusflow.ui.theme.FocusFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SessionRepository.initialize(applicationContext)
        setContent {
            FocusFlowTheme {
                FocusFlowApp()
            }
        }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.presentation.MainViewModel
import com.example.presentation.MindfulApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Dynamic full-screen edge-to-edge presentation
        enableEdgeToEdge()
        
        // Instantiate the MainViewModel
        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        
        setContent {
            MyApplicationTheme {
                MindfulApp(viewModel = viewModel)
            }
        }
    }
}

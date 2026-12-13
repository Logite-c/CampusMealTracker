package com.example.campusmealtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.campusmealtracker.ui.CampusMealApp
import com.example.campusmealtracker.ui.theme.CampusMealTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusMealTheme {
                CampusMealApp()
            }
        }
    }
}

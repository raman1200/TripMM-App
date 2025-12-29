package com.raman.verma.tripmmapp.presentation.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import com.raman.verma.tripmmapp.presentation.ui.navigation.NavGraph
import com.raman.verma.tripmmapp.presentation.ui.theme.TripMMAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripMMAppTheme {
                HomeApp()
            }
        }
    }

    @Composable
    fun HomeApp() {
        NavGraph()
    }
}
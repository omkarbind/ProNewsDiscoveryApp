package com.pronews.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pronews.app.ui.navigation.ProNewsNavGraph
import com.pronews.app.ui.theme.ProNewsTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-Activity entry point.
 * Hilt injection is enabled via @AndroidEntryPoint.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProNewsTheme {
                ProNewsNavGraph()
            }
        }
    }
}

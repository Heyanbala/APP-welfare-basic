package com.welfare.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.welfare.app.ui.navigation.AppNavHost
import com.welfare.app.ui.theme.WelfareTheme

/**
 * Single-activity app. All screens live inside Compose Navigation under [AppNavHost].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WelfareTheme { AppNavHost() }
        }
    }
}

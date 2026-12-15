package com.lipp.tools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lipp.tools.ui.*
import com.lipp.tools.util.Permissions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LippTheme {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") { HomeScreen(nav) }
                    composable("game") { GameModeScreen(nav) }
                    composable("perf") { PerformanceScreen(nav) }
                    composable("net") { NetworkScreen(nav) }
                    composable("cross") { CrosshairScreen(nav) }
                    composable("games") { GameLibraryScreen(nav) }
                }
            }
        }
        Permissions.requestNotification(this)
    }
}

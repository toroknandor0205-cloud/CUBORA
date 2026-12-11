package com.cubora.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cubora.app.ui.components.CuboraBottomBar
import com.cubora.app.ui.components.CuboraDestination
import com.cubora.app.ui.screens.CompeteScreen
import com.cubora.app.ui.screens.LearnScreen
import com.cubora.app.ui.screens.ProfileScreen
import com.cubora.app.ui.screens.StatisticsScreen
import com.cubora.app.ui.screens.TimerScreen
import com.cubora.app.ui.theme.CuboraBackground

@Composable
fun CuboraNavGraph() {
    val navController = rememberNavController()

    Scaffold(
        containerColor = CuboraBackground,
        bottomBar = { CuboraBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CuboraDestination.Timer.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CuboraDestination.Timer.route) { TimerScreen() }
            composable(CuboraDestination.Statistics.route) { StatisticsScreen() }
            composable(CuboraDestination.Learn.route) { LearnScreen() }
            composable(CuboraDestination.Compete.route) { CompeteScreen() }
            composable(CuboraDestination.Profile.route) { ProfileScreen() }
        }
    }
}

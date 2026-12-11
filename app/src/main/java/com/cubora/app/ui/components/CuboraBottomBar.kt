package com.cubora.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.cubora.app.R
import com.cubora.app.ui.theme.CuboraAccent
import com.cubora.app.ui.theme.CuboraBackground
import com.cubora.app.ui.theme.CuboraCard
import com.cubora.app.ui.theme.CuboraMutedText
import com.cubora.app.ui.theme.CuboraPrimaryText

sealed class CuboraDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    data object Timer : CuboraDestination("timer", R.string.nav_timer, Icons.Default.Timer)
    data object Statistics : CuboraDestination("statistics", R.string.nav_statistics, Icons.Default.BarChart)
    data object Learn : CuboraDestination("learn", R.string.nav_learn, Icons.Default.School)
    data object Compete : CuboraDestination("compete", R.string.nav_compete, Icons.Default.EmojiEvents)
    data object Profile : CuboraDestination("profile", R.string.nav_profile, Icons.Default.Person)
}

val cuboraDestinations = listOf(
    CuboraDestination.Timer,
    CuboraDestination.Statistics,
    CuboraDestination.Learn,
    CuboraDestination.Compete,
    CuboraDestination.Profile
)

@Composable
fun CuboraBottomBar(navController: NavController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar(
        containerColor = CuboraCard,
        contentColor = CuboraPrimaryText
    ) {
        cuboraDestinations.forEach { dest ->
            NavigationBarItem(
                selected = currentRoute == dest.route,
                onClick = {
                    if (currentRoute != dest.route) {
                        navController.navigate(dest.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = stringResource(dest.labelRes)
                    )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CuboraAccent,
                    selectedTextColor = CuboraAccent,
                    unselectedIconColor = CuboraMutedText,
                    unselectedTextColor = CuboraMutedText,
                    indicatorColor = CuboraBackground
                )
            )
        }
    }
}

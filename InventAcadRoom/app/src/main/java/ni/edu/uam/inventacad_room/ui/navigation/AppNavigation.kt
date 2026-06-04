package ni.edu.uam.inventacad_room.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.*
import ni.edu.uam.inventacad_room.ui.dashboard.DashboardScreen
import ni.edu.uam.inventacad_room.ui.equipos.EquiposScreen
import ni.edu.uam.inventacad_room.ui.prestamos.PrestamosScreen

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem(NavRoutes.Dashboard.route, "Dashboard", Icons.Default.Home),
        BottomNavItem(NavRoutes.Equipos.route, "Equipos", Icons.Default.List),
        BottomNavItem(NavRoutes.Prestamos.route, "Préstamos", Icons.Default.Star)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStack by navController.currentBackStackEntryAsState()
                val actual = backStack?.destination?.route
                items.forEach { item ->
                    NavigationBarItem(
                        selected = actual == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Dashboard.route,
            modifier = androidx.compose.ui.Modifier.padding(padding)
        ) {
            composable(NavRoutes.Dashboard.route) { DashboardScreen() }
            composable(NavRoutes.Equipos.route) { EquiposScreen() }
            composable(NavRoutes.Prestamos.route) { PrestamosScreen() }
        }
    }
}
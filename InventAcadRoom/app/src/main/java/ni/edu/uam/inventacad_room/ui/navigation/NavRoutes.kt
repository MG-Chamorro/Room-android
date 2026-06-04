package ni.edu.uam.inventacad_room.ui.navigation

sealed class NavRoutes(val route: String) {
    object Dashboard : NavRoutes("dashboard")
    object Equipos : NavRoutes("equipos")
    object Prestamos : NavRoutes("prestamos")
}
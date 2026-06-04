package ni.edu.uam.inventacad_room

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ni.edu.uam.inventacad_room.ui.navigation.AppNavigation
import ni.edu.uam.inventacad_room.ui.theme.InventAcadRoomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InventAcadRoomTheme {
                AppNavigation()
            }
        }
    }
}
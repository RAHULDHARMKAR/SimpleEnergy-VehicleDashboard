package rahuldharmkar.simpleEnergy
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import android.net.Uri
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import rahuldharmkar.simpleEnergy.presentation.*
import rahuldharmkar.simpleEnergy.presentation.ui.VehicleListScreen
import rahuldharmkar.simpleEnergy.presentation.ui.VehicleDetailsScreen
import rahuldharmkar.simpleEnergy.presentation.ui.DashboardTheme

@HiltAndroidApp class DashboardApp: Application()
@AndroidEntryPoint class MainActivity: ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState); enableEdgeToEdge()
  setContent { DashboardTheme { Dashboard() } }
 }
}
@Composable private fun Dashboard() {
 val nav = rememberNavController()
 NavHost(nav, startDestination = "vehicles") {
  composable("vehicles") {
   val vm: ListViewModel = hiltViewModel(); val state by vm.state.collectAsStateWithLifecycle()
   VehicleListScreen(state, vm::refresh) { id ->
    nav.navigate("vehicle/${Uri.encode(id)}") { launchSingleTop = true }
   }
  }
  composable("vehicle/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
   val vm: DetailViewModel = hiltViewModel(); val state by vm.state.collectAsStateWithLifecycle()
   VehicleDetailsScreen(state, vm::refresh) { nav.popBackStack() }
  }
 }
}

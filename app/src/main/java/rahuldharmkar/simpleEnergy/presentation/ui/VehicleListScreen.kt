package rahuldharmkar.simpleEnergy.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import rahuldharmkar.simpleEnergy.R
import rahuldharmkar.simpleEnergy.domain.Vehicle
import rahuldharmkar.simpleEnergy.presentation.LoadState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    state: LoadState<List<Vehicle>>,
    onRefresh: () -> Unit,
    onVehicleClick: (String) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.vehicles_title)) },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !state.loading) {
                        Text(stringResource(R.string.refresh))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            val vehicles = state.data
            if (vehicles == null && state.loading) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.loading_vehicles))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = if (LocalConfiguration.current.fontScale > 1.3f) 480.dp else 320.dp),
                    modifier = Modifier.widthIn(max = 1200.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.fleet_heading), style = MaterialTheme.typography.headlineMedium)
                            Text(stringResource(R.string.fleet_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (vehicles != null) Text(stringResource(R.string.vehicle_count, vehicles.size), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (state.loading) item(key = "progress", span = { GridItemSpan(maxLineSpan) }) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    state.error?.let { message ->
                        item(key = "error", span = { GridItemSpan(maxLineSpan) }) {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(message.localizedMessage(), color = MaterialTheme.colorScheme.onErrorContainer)
                                    OutlinedButton(onClick = onRefresh, enabled = !state.loading) { Text(stringResource(R.string.retry)) }
                                }
                            }
                        }
                    }
                    if (vehicles != null) {
                        if (vehicles.isEmpty()) item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                            Surface(shape = RoundedCornerShape(20.dp)) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleLarge)
                                    Text(stringResource(R.string.empty_description))
                                }
                            }
                        }
                        items(vehicles, key = { "vehicle:${it.id}" }, contentType = { "vehicle" }) { vehicle ->
                            VehicleCard(vehicle, onVehicleClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleCard(vehicle: Vehicle, onClick: (String) -> Unit) {
    OutlinedCard(
        onClick = { onClick(vehicle.id) }, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ConnectivityBadge(vehicle.online)
                Text(vehicle.name, style = MaterialTheme.typography.titleLarge)
                Text(vehicle.model, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            BatteryLevel(vehicle.battery)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.estimated_range), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.distance_km, vehicle.rangeKm), style = MaterialTheme.typography.headlineSmall)
            }
            Text(stringResource(R.string.view_details), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun ConnectivityBadge(online: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (online) colors.primaryContainer else colors.surfaceVariant,
        contentColor = if (online) colors.onPrimaryContainer else colors.onSurfaceVariant,
        shape = RoundedCornerShape(50),
    ) {
        Text(stringResource(if (online) R.string.online else R.string.offline),
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
internal fun BatteryLevel(percent: Int) {
    val colors = MaterialTheme.colorScheme
    val low = percent <= 25
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.battery_percent, percent), style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = if (low) colors.error else colors.primary, trackColor = colors.surfaceVariant)
        if (low) Text(stringResource(R.string.low_battery), color = colors.error, style = MaterialTheme.typography.labelMedium)
    }
}

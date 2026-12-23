package rahuldharmkar.simpleEnergy.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import rahuldharmkar.simpleEnergy.R
import rahuldharmkar.simpleEnergy.domain.Vehicle
import rahuldharmkar.simpleEnergy.presentation.LoadState
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailsScreen(
    state: LoadState<Vehicle>,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !state.loading) {
                        Text(stringResource(R.string.refresh))
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            val vehicle = state.data
            if (vehicle == null && state.loading) {
                Column(Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.loading_details))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 1100.dp).fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.loading) item(key = "refresh") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    state.error?.let { message ->
                        item(key = "error") { DetailNotice(message.localizedMessage(), onRefresh, !state.loading) }
                    }
                    if (vehicle != null) {
                        item(key = "identity") { VehicleIdentity(vehicle) }
                        if (!vehicle.online) item(key = "offline") {
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text(stringResource(R.string.offline_telemetry), Modifier.fillMaxWidth().padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        item(key = "dashboard") { AdaptiveTelemetry(vehicle) }
                        item(key = "timestamp") { UpdatedAt(vehicle) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptiveTelemetry(vehicle: Vehicle) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val expanded = maxWidth >= 680.dp && LocalConfiguration.current.fontScale <= 1.3f
        if (expanded) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.weight(1f)) { ChargeCard(vehicle.battery) }
                Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RangeCard(vehicle)
                    DrivingMetrics(vehicle)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ChargeCard(vehicle.battery)
                RangeCard(vehicle)
                DrivingMetrics(vehicle)
            }
        }
    }
}

@Composable
private fun RangeCard(vehicle: Vehicle) {
    TelemetryCard(stringResource(R.string.estimated_range), stringResource(R.string.distance_km, vehicle.rangeKm))
}

@Composable
private fun VehicleIdentity(vehicle: Vehicle) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ConnectivityBadge(vehicle.online)
        Text(vehicle.name, style = MaterialTheme.typography.headlineMedium)
        Text(vehicle.model, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ChargeCard(percent: Int) {
    val colors = MaterialTheme.colorScheme
    val chargeColor = if (percent <= 25) colors.error else colors.primary
    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.battery_charge), style = MaterialTheme.typography.titleMedium)
            Box(Modifier.size(152.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxSize(),
                    color = chargeColor, trackColor = colors.surfaceVariant, strokeWidth = 10.dp)
                if (LocalConfiguration.current.fontScale <= 1.3f) {
                    Text(stringResource(R.string.charge_percent, percent), style = MaterialTheme.typography.headlineMedium, color = chargeColor)
                }
            }
            if (LocalConfiguration.current.fontScale > 1.3f) {
                Text(stringResource(R.string.charge_percent, percent), style = MaterialTheme.typography.headlineMedium, color = chargeColor)
            }
            if (percent <= 25) Text(stringResource(R.string.low_battery), color = colors.error)
        }
    }
}

@Composable
private fun DrivingMetrics(vehicle: Vehicle) {
    val speed = stringResource(R.string.speed_kph, vehicle.speedKph)
    val distance = stringResource(R.string.distance_km, vehicle.odometerKm)
    val speedLabel = stringResource(R.string.current_speed)
    val odometerLabel = stringResource(R.string.odometer)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalConfiguration.current.fontScale
        if (maxWidth >= 400.dp && fontScale <= 1.3f) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TelemetryCard(speedLabel, speed, Modifier.weight(1f))
                TelemetryCard(odometerLabel, distance, Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TelemetryCard(speedLabel, speed)
                TelemetryCard(odometerLabel, distance)
            }
        }
    }
}

@Composable
private fun TelemetryCard(label: String, value: String, modifier: Modifier = Modifier) {
    OutlinedCard(modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun UpdatedAt(vehicle: Vehicle) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val zone = ZoneId.systemDefault()
    val formatted = remember(vehicle.updatedAt, locale, zone) {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.LONG)
            .withLocale(locale).withZone(zone).format(vehicle.updatedAt)
    }
    TelemetryCard(stringResource(R.string.last_updated), formatted)
}

@Composable
private fun DetailNotice(message: String, onRetry: () -> Unit, enabled: Boolean) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.errorContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
            OutlinedButton(onClick = onRetry, enabled = enabled) { Text(stringResource(R.string.retry)) }
        }
    }
}

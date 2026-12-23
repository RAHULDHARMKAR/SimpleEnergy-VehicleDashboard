package rahuldharmkar.simpleEnergy.presentation.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF006B54), onPrimary = Color.White,
    primaryContainer = Color(0xFFB8F3DD), onPrimaryContainer = Color(0xFF00382B),
    background = Color(0xFFF5F8F6), surface = Color.White,
    onSurface = Color(0xFF172520), onSurfaceVariant = Color(0xFF465750),
    surfaceVariant = Color(0xFFE2EBE6), outlineVariant = Color(0xFFD1DED7),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF83D8BA), onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF174F40), onPrimaryContainer = Color(0xFFB8F3DD),
    background = Color(0xFF101915), surface = Color(0xFF19241F),
    onSurface = Color(0xFFE1EEE7), onSurfaceVariant = Color(0xFFB7C9BF),
    surfaceVariant = Color(0xFF304139), outlineVariant = Color(0xFF43564C),
)

@Composable
fun DashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}

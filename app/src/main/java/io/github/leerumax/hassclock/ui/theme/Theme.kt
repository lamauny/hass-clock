package io.github.leerumax.hassclock.ui.theme

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import io.github.leerumax.hassclock.data.ClockStore
import androidx.compose.ui.graphics.Color

// Authentic Home Assistant Companion / Lovelace Dark & Light palette
val HaBlue = Color(0xFF03A9F4)
val HaBlueBright = Color(0xFF29B6F6)
val HaBlueTintDark = Color(0xFF122B38)
val HaBlueTintLight = Color(0xFFE1F5FE)
val SunriseAmber = Color(0xFFFFA726)
val SpotifyGreen = Color(0xFF1DB954)
val SleepIndigo = Color(0xFF7986CB)
val HaSuccess = Color(0xFF4CAF50)
val HaError = Color(0xFFEF5350)

private val HaDarkScheme = darkColorScheme(
    primary = HaBlueBright,
    onPrimary = Color(0xFF002438),
    primaryContainer = HaBlueTintDark,
    onPrimaryContainer = Color(0xFF81D4FA),
    secondary = SunriseAmber,
    onSecondary = Color(0xFF2E1A00),
    secondaryContainer = Color(0xFF332612),
    onSecondaryContainer = Color(0xFFFFCC80),
    tertiary = SleepIndigo,
    onTertiary = Color(0xFF111838),
    tertiaryContainer = Color(0xFF1C2038),
    onTertiaryContainer = Color(0xFFC5CAE9),
    background = Color(0xFF111111),
    onBackground = Color(0xFFEAEAEA),
    surface = Color(0xFF111111),
    onSurface = Color(0xFFEAEAEA),
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFF9E9E9E),
    surfaceContainerLowest = Color(0xFF0D0D0D),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = Color(0xFF1C1C1C),
    surfaceContainerHigh = Color(0xFF222222),
    surfaceContainerHighest = Color(0xFF2A2A2A),
    outline = Color(0xFF2E2E2E),
    outlineVariant = Color(0xFF262626),
    error = HaError,
    errorContainer = Color(0xFF3B1515),
    onErrorContainer = Color(0xFFFFCDD2),
)

private val HaLightScheme = lightColorScheme(
    primary = HaBlue,
    onPrimary = Color.White,
    primaryContainer = HaBlueTintLight,
    onPrimaryContainer = Color(0xFF01579B),
    secondary = Color(0xFFFB8C00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF3E0),
    onSecondaryContainer = Color(0xFFE65100),
    tertiary = Color(0xFF5C6BC0),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE8EAF6),
    onTertiaryContainer = Color(0xFF283593),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF212121),
    surface = Color(0xFFFAFAFA),
    onSurface = Color(0xFF212121),
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF616161),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF2F2F2),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    outline = Color(0xFFE0E0E0),
    outlineVariant = Color(0xFFEEEEEE),
    error = Color(0xFFD32F2F),
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFFB71C1C),
)

/** System-wide dark theme exists from Android 10; below, the "dark mode" setting stands in for it. */
val SYSTEM_DARK_THEME_AVAILABLE: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

/** Dark theme of the app: the system one, or on Android 9 and older the "dark mode" setting. */
@Composable
fun rememberAppDarkTheme(): Boolean {
    val system = isSystemInDarkTheme()
    if (SYSTEM_DARK_THEME_AVAILABLE) return system
    val ctx = LocalContext.current
    val state by ClockStore.get(ctx).state.collectAsState()
    return system || state.settings.darkMode
}

/**
 * Status / navigation bar icons for a forced dark theme (Android 9 and older): light icons on the
 * dark app background. Nothing to do from Android 10, where the system theme already drives them.
 */
@Composable
fun DarkSystemBars(activity: ComponentActivity, dark: Boolean) {
    if (SYSTEM_DARK_THEME_AVAILABLE) return
    LaunchedEffect(dark) {
        if (dark) {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            )
        } else {
            activity.enableEdgeToEdge()
        }
    }
}

@Composable
fun HassClockTheme(
    darkTheme: Boolean = rememberAppDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) HaDarkScheme else HaLightScheme,
        content = content,
    )
}

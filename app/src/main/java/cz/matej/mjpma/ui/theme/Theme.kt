package cz.matej.mjpma.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Aplikace má vždy tmavé TULder barvy (bez světlého režimu).
private val TulderColors = darkColorScheme(
    primary = Brand,
    secondary = Accent,
    background = PageBg,
    surface = PageBg,
    surfaceContainer = PageBg,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MJPMA2026Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TulderColors, typography = Typography, content = content)
}

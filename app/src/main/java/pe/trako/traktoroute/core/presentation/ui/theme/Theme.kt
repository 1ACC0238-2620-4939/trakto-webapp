package pe.trako.traktoroute.core.presentation.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = LightTokens.primary,
    secondary = LightTokens.secondary,

    background = LightTokens.background,
    surface = LightTokens.surface,

    onBackground = LightTokens.textPrimary,
    onSurface = LightTokens.textPrimary,
    onSurfaceVariant = LightTokens.textSecondary,

    onPrimary = LightTokens.onPrimary,
    onSecondary = LightTokens.onSecondary,
    onError = LightTokens.onError,

    outline = LightTokens.border,
    error = LightTokens.error
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTokens.primary,
    secondary = DarkTokens.secondary,

    background = DarkTokens.background,
    surface = DarkTokens.surface,

    onBackground = DarkTokens.textPrimary,
    onSurface = DarkTokens.textPrimary,
    onSurfaceVariant = DarkTokens.textSecondary,

    onPrimary = DarkTokens.onPrimary,
    onSecondary = DarkTokens.onSecondary,
    onError = DarkTokens.onError,

    outline = DarkTokens.border,
    error = DarkTokens.error
)

@Composable
fun TraktoRouteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {          // ← nuevo
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
    /*
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
     */
}
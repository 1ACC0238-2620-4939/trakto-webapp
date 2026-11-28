package pe.trako.traktoroute.core.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
)

internal val LightExtendedColors = ExtendedColors(
    success = LightTokens.success, onSuccess = LightTokens.onError,
    warning = LightTokens.warning, onWarning = LightTokens.onError,
)

internal val DarkExtendedColors = ExtendedColors(
    success = DarkTokens.success, onSuccess = DarkTokens.onError,
    warning = DarkTokens.warning, onWarning = DarkTokens.onError,
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

// Permite escribir MaterialTheme.extendedColors.success en cualquier composable
val MaterialTheme.extendedColors: ExtendedColors
    @Composable @ReadOnlyComposable
    get() = LocalExtendedColors.current
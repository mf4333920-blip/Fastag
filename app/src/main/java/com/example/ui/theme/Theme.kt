package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FamAppColorScheme = darkColorScheme(
    primary = EmberOrange,
    onPrimary = PureWhite,
    primaryContainer = DeepBurntOrange,
    onPrimaryContainer = PureWhite,
    secondary = AmberGlow,
    onSecondary = ObsidianBg,
    secondaryContainer = SoftEmberTint,
    onSecondaryContainer = AmberGlow,
    tertiary = AmberGlow,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = GraphiteCard,
    onSurfaceVariant = SilverSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = ElevatedCard,
    outline = CardBorder,
    outlineVariant = DividerSubtle,
    error = StatusError,
    onError = PureWhite,
    errorContainer = StatusErrorTint,
    onErrorContainer = StatusError
)

private val FamAppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun FamAppTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = FamAppColorScheme,
        typography = FamAppTypography,
        shapes = FamAppShapes,
        content = content
    )
}

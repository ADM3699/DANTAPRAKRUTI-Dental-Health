package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
  primary = ForestGreenPrimary,
  onPrimary = PureWhite,
  primaryContainer = PaleSageBackground,
  onPrimaryContainer = ForestGreenPrimary,
  secondary = MutedOlive,
  onSecondary = PureWhite,
  secondaryContainer = SoftBlueGrey,
  onSecondaryContainer = DarkCharcoalText,
  tertiary = BotanicalAccentDark,
  onTertiary = PureWhite,
  background = PureWhite,
  onBackground = DarkCharcoalText,
  surface = PureWhite,
  onSurface = DarkCharcoalText,
  surfaceVariant = PaleSageBackground,
  onSurfaceVariant = DarkCharcoalText,
  outline = NeutralBorder,
  outlineVariant = PaleSageBackground
)

private val DarkColorScheme = LightColorScheme // Research app maintains high-contrast clean clinical white theme

@Composable
fun DantaprakrutiTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = LightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as Activity).window
      window.statusBarColor = PureWhite.toArgb()
      window.navigationBarColor = PureWhite.toArgb()
      val insetsController = WindowCompat.getInsetsController(window, view)
      insetsController.isAppearanceLightStatusBars = true
      insetsController.isAppearanceLightNavigationBars = true
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

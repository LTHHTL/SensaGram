package com.github.umer0586.sensagram.ui.theme
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = Color(0xFF76A7FF),
    onPrimary = Color(0xFF06214A),
    primaryContainer = Color(0xFF1D3D70),
    onPrimaryContainer = Color(0xFFD8E5FF),
    secondary = Color(0xFFB5C7E4),
    onSecondary = Color(0xFF243247),
    secondaryContainer = Color(0xFF35465F),
    onSecondaryContainer = Color(0xFFD7E3F8),
    tertiary = Color(0xFFFFC66D),
    onTertiary = Color(0xFF3F2800),
    tertiaryContainer = Color(0xFF5A410F),
    onTertiaryContainer = Color(0xFFFFE1A8),
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = Color(0xFF101725),
    onBackground = Color(0xFFE9EEF8),
    surface = Color(0xFF101725),
    onSurface = Color(0xFFE9EEF8),
    surfaceVariant = Color(0xFF293548),
    onSurfaceVariant = Color(0xFFB2BED1),
    outline = Color(0xFF8492A8),
    outlineVariant = Color(0xFF3A485D),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE9EEF8),
    inverseOnSurface = Color(0xFF1B2432),
    inversePrimary = Color(0xFF315D9D),
    surfaceDim = Color(0xFF101725),
    surfaceBright = Color(0xFF343F50),
    surfaceContainerLowest = Color(0xFF0B111B),
    surfaceContainerLow = Color(0xFF182232),
    surfaceContainer = Color(0xFF1C2839),
    surfaceContainerHigh = Color(0xFF253246),
    surfaceContainerHighest = Color(0xFF2D3B51),
)

@Composable
fun SensaGramTheme(
    darkTheme: Boolean = true,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // TODO : enable this later
    content: @Composable() () -> Unit
) {
  val colorScheme = when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
          val context = LocalContext.current
          if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      
      darkTheme -> darkScheme
      else -> lightScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content
  )
}


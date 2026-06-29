package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = LuxuryGold,
    secondary = LuxuryDarkGold,
    tertiary = LuxuryCrimson,
    background = LuxuryCharcoal,
    surface = LuxuryDarkGray,
    onPrimary = LuxuryCharcoal,
    onSecondary = LuxuryWhite,
    onBackground = LuxuryIvory,
    onSurface = LuxuryIvory
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LuxuryGold,
    secondary = LuxuryDarkGold,
    tertiary = LuxuryCrimson,
    background = LuxurySand,
    surface = LuxuryIvory,
    onPrimary = LuxuryWhite,
    onSecondary = LuxuryWhite,
    onBackground = LuxuryWarmText,
    onSurface = LuxuryWarmText
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to maintain consistent premium luxury brand identity
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

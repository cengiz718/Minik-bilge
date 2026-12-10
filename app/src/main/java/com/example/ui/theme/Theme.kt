package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = SkyBlue,
  onPrimary = InkOnColor,
  primaryContainer = SkyBlueSoft,
  onPrimaryContainer = SkyBlueDark,
  secondary = DinoEmerald,
  onSecondary = InkOnColor,
  secondaryContainer = DinoEmeraldSoft,
  onSecondaryContainer = DinoEmeraldDark,
  tertiary = SunnyGold,
  onTertiary = InkPrimary,
  tertiaryContainer = SunnyGoldSoft,
  onTertiaryContainer = SunnyGoldDark,
  error = RocketCoral,
  onError = InkOnColor,
  errorContainer = RocketCoralSoft,
  onErrorContainer = RocketCoralDark,
  background = WarmCream,
  onBackground = InkPrimary,
  surface = CardWhite,
  onSurface = InkPrimary,
  surfaceVariant = SkyBlueSoft,
  onSurfaceVariant = InkSecondary,
  outline = SoftBorder,
)

private val DarkColorScheme = darkColorScheme(
  primary = SkyBlue,
  onPrimary = InkOnColor,
  primaryContainer = SkyBlueDark,
  onPrimaryContainer = SkyBlueSoft,
  secondary = DinoEmerald,
  onSecondary = InkOnColor,
  secondaryContainer = DinoEmeraldDark,
  onSecondaryContainer = DinoEmeraldSoft,
  tertiary = SunnyGold,
  onTertiary = InkPrimary,
  tertiaryContainer = SunnyGoldDark,
  onTertiaryContainer = SunnyGoldSoft,
  error = RocketCoral,
  onError = InkOnColor,
  errorContainer = RocketCoralDark,
  onErrorContainer = RocketCoralSoft,
  background = DarkBg,
  onBackground = InkOnColor,
  surface = DarkSurface,
  onSurface = InkOnColor,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = SkyBlueSoft,
  outline = DarkSurfaceElevated,
)

val PlayfulShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(22.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun MinikKasifTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = PlayfulShapes,
    content = content,
  )
}

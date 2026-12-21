package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CalculatorPalette(
  val canvas: Color,
  val displaySurface: Color,
  val keyDigit: Color,
  val keyDigitText: Color,
  val keyFunction: Color,
  val keyFunctionText: Color,
  val keyOperator: Color,
  val keyOperatorText: Color,
  val keyEquals: Color,
  val keyEqualsText: Color,
  val keyClear: Color,
  val keyClearText: Color,
  val subtleBorder: Color,
  val mutedText: Color,
  val errorText: Color,
  val isDark: Boolean,
)

private val LightCalculatorPalette = CalculatorPalette(
  canvas = LightCanvas,
  displaySurface = LightDisplaySurface,
  keyDigit = LightKeyDigit,
  keyDigitText = LightInk,
  keyFunction = LightKeyFunction,
  keyFunctionText = LightInk,
  keyOperator = LightKeyOperator,
  keyOperatorText = LightKeyOperatorText,
  keyEquals = LightKeyEquals,
  keyEqualsText = LightKeyEqualsText,
  keyClear = LightKeyClear,
  keyClearText = LightKeyClearText,
  subtleBorder = LightOutline,
  mutedText = LightInkMuted,
  errorText = LightErrorText,
  isDark = false,
)

private val DarkCalculatorPalette = CalculatorPalette(
  canvas = DarkCanvas,
  displaySurface = DarkDisplaySurface,
  keyDigit = DarkKeyDigit,
  keyDigitText = DarkInk,
  keyFunction = DarkKeyFunction,
  keyFunctionText = DarkInk,
  keyOperator = DarkKeyOperator,
  keyOperatorText = DarkKeyOperatorText,
  keyEquals = DarkKeyEquals,
  keyEqualsText = DarkKeyEqualsText,
  keyClear = DarkKeyClear,
  keyClearText = DarkKeyClearText,
  subtleBorder = DarkOutline,
  mutedText = DarkInkMuted,
  errorText = DarkErrorText,
  isDark = true,
)

val LocalCalculatorPalette = staticCompositionLocalOf { LightCalculatorPalette }

private val DarkColorScheme = darkColorScheme(
  primary = DarkKeyEquals,
  onPrimary = DarkKeyEqualsText,
  primaryContainer = DarkKeyOperator,
  onPrimaryContainer = DarkKeyOperatorText,
  secondary = DarkKeyFunction,
  onSecondary = DarkInk,
  background = DarkCanvas,
  onBackground = DarkInk,
  surface = DarkCanvas,
  onSurface = DarkInk,
  surfaceVariant = DarkDisplaySurface,
  onSurfaceVariant = DarkInkMuted,
  outline = DarkOutline,
  error = DarkErrorText,
)

private val LightColorScheme = lightColorScheme(
  primary = LightKeyEquals,
  onPrimary = LightKeyEqualsText,
  primaryContainer = LightKeyOperator,
  onPrimaryContainer = LightKeyOperatorText,
  secondary = LightKeyFunction,
  onSecondary = LightInk,
  background = LightCanvas,
  onBackground = LightInk,
  surface = LightCanvas,
  onSurface = LightInk,
  surfaceVariant = LightDisplaySurface,
  onSurfaceVariant = LightInkMuted,
  outline = LightOutline,
  error = LightErrorText,
)

private val CalcoShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(22.dp),
  large = RoundedCornerShape(28.dp),
)

@Composable
fun CalcoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val palette = if (darkTheme) DarkCalculatorPalette else LightCalculatorPalette

  CompositionLocalProvider(LocalCalculatorPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = CalcoShapes,
      content = content,
    )
  }
}

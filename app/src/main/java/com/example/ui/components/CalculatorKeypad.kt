package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.OP_ADD
import com.example.calculator.OP_DIV
import com.example.calculator.OP_MUL
import com.example.calculator.OP_SUB
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.OutfitFontFamily

enum class KeyVariant {
  DIGIT,
  FUNCTION,
  OPERATOR,
  CLEAR,
  EQUALS,
}

data class KeypadCallbacks(
  val onDigit: (Char) -> Unit,
  val onDecimal: () -> Unit,
  val onOperator: (Char) -> Unit,
  val onPercent: () -> Unit,
  val onToggleSign: () -> Unit,
  val onBackspace: () -> Unit,
  val onClearAll: () -> Unit,
  val onEquals: () -> Unit,
)

@Composable
fun CalculatorKeypad(
  callbacks: KeypadCallbacks,
  keySpacing: Dp = 12.dp,
  cornerRadius: Dp = 24.dp,
  keyFontSize: TextUnit = 26.sp,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(keySpacing),
  ) {
    // Row 1: AC, Backspace, %, ÷
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
      CalcKeyButton(
        label = "AC",
        variant = KeyVariant.CLEAR,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 0.8f,
        contentDescription = stringResource(R.string.cd_clear_all),
        testTag = "key_clear_all",
        onClick = callbacks.onClearAll,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalcBackspaceButton(
        cornerRadius = cornerRadius,
        onClick = callbacks.onBackspace,
        onLongClick = callbacks.onClearAll,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalcKeyButton(
        label = "%",
        variant = KeyVariant.FUNCTION,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 0.92f,
        contentDescription = stringResource(R.string.cd_percent),
        testTag = "key_percent",
        onClick = callbacks.onPercent,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalcKeyButton(
        label = OP_DIV.toString(),
        variant = KeyVariant.OPERATOR,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 1.15f,
        contentDescription = stringResource(R.string.cd_divide),
        testTag = "key_divide",
        onClick = { callbacks.onOperator(OP_DIV) },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 2: 7, 8, 9, ×
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
      DigitKey('7', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      DigitKey('8', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      DigitKey('9', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      CalcKeyButton(
        label = OP_MUL.toString(),
        variant = KeyVariant.OPERATOR,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 1.15f,
        contentDescription = stringResource(R.string.cd_multiply),
        testTag = "key_multiply",
        onClick = { callbacks.onOperator(OP_MUL) },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 3: 4, 5, 6, −
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
      DigitKey('4', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      DigitKey('5', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      DigitKey('6', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      CalcKeyButton(
        label = OP_SUB.toString(),
        variant = KeyVariant.OPERATOR,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 1.15f,
        contentDescription = stringResource(R.string.cd_subtract),
        testTag = "key_subtract",
        onClick = { callbacks.onOperator(OP_SUB) },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 4: 1, 2, 3, +
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
      DigitKey('1', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      DigitKey('2', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      DigitKey('3', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      CalcKeyButton(
        label = OP_ADD.toString(),
        variant = KeyVariant.OPERATOR,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 1.15f,
        contentDescription = stringResource(R.string.cd_add),
        testTag = "key_add",
        onClick = { callbacks.onOperator(OP_ADD) },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    // Row 5: ±, 0, ., =
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
      CalcKeyButton(
        label = "±",
        variant = KeyVariant.DIGIT,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 0.96f,
        contentDescription = stringResource(R.string.cd_toggle_sign),
        testTag = "key_toggle_sign",
        onClick = callbacks.onToggleSign,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      DigitKey('0', cornerRadius, keyFontSize, callbacks.onDigit, Modifier.weight(1f).fillMaxHeight())
      CalcKeyButton(
        label = ".",
        variant = KeyVariant.DIGIT,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 1.1f,
        contentDescription = stringResource(R.string.cd_decimal),
        testTag = "key_decimal",
        onClick = callbacks.onDecimal,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalcKeyButton(
        label = "=",
        variant = KeyVariant.EQUALS,
        cornerRadius = cornerRadius,
        fontSize = keyFontSize * 1.2f,
        contentDescription = stringResource(R.string.cd_equals),
        testTag = "key_equals",
        hapticOnEquals = true,
        onClick = callbacks.onEquals,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }
  }
}

@Composable
private fun DigitKey(
  digit: Char,
  cornerRadius: Dp,
  fontSize: TextUnit,
  onDigit: (Char) -> Unit,
  modifier: Modifier = Modifier,
) {
  CalcKeyButton(
    label = digit.toString(),
    variant = KeyVariant.DIGIT,
    cornerRadius = cornerRadius,
    fontSize = fontSize,
    contentDescription = digit.toString(),
    testTag = "key_digit_$digit",
    onClick = { onDigit(digit) },
    modifier = modifier,
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalcBackspaceButton(
  cornerRadius: Dp,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.92f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "backspace_scale",
  )
  val shape = RoundedCornerShape(cornerRadius)
  val cd = stringResource(R.string.cd_backspace)

  Surface(
    modifier = modifier
      .heightIn(min = 48.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(shape)
      .combinedClickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        role = Role.Button,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onClick()
        },
        onLongClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
      )
      .semantics { contentDescription = cd }
      .testTag("key_backspace"),
    shape = shape,
    color = palette.keyFunction,
    border = BorderStroke(
      width = if (palette.isDark) 0.5.dp else 1.dp,
      color = palette.subtleBorder.copy(alpha = if (palette.isDark) 0.45f else 0.4f),
    ),
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.Backspace,
        contentDescription = null,
        tint = palette.keyFunctionText,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
private fun CalcKeyButton(
  label: String,
  variant: KeyVariant,
  cornerRadius: Dp,
  fontSize: TextUnit,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
  hapticOnEquals: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.92f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "key_scale_$testTag",
  )

  val (containerColor, contentColor, borderColor) = when (variant) {
    KeyVariant.DIGIT -> Triple(
      palette.keyDigit,
      palette.keyDigitText,
      palette.subtleBorder.copy(alpha = if (palette.isDark) 0.45f else 0.65f),
    )
    KeyVariant.FUNCTION -> Triple(
      palette.keyFunction,
      palette.keyFunctionText,
      palette.subtleBorder.copy(alpha = if (palette.isDark) 0.4f else 0.4f),
    )
    KeyVariant.OPERATOR -> Triple(
      palette.keyOperator,
      palette.keyOperatorText,
      palette.keyOperatorText.copy(alpha = if (palette.isDark) 0.22f else 0.16f),
    )
    KeyVariant.CLEAR -> Triple(
      palette.keyClear,
      palette.keyClearText,
      Color.Transparent,
    )
    KeyVariant.EQUALS -> Triple(
      palette.keyEquals,
      palette.keyEqualsText,
      Color.Transparent,
    )
  }

  val shape = RoundedCornerShape(cornerRadius)
  val fontWeight = when (variant) {
    KeyVariant.DIGIT -> FontWeight.Medium
    KeyVariant.CLEAR, KeyVariant.EQUALS, KeyVariant.OPERATOR -> FontWeight.SemiBold
    KeyVariant.FUNCTION -> FontWeight.Medium
  }

  Surface(
    onClick = {
      haptics.performHapticFeedback(
        if (hapticOnEquals) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
      )
      onClick()
    },
    interactionSource = interactionSource,
    modifier = modifier
      .heightIn(min = 48.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .semantics { this.contentDescription = contentDescription }
      .testTag(testTag),
    shape = shape,
    color = containerColor,
    contentColor = contentColor,
    border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
    shadowElevation = if (variant == KeyVariant.DIGIT && !palette.isDark) 1.dp else 0.dp,
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        fontFamily = OutfitFontFamily,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorError
import com.example.calculator.CalculatorUiState
import com.example.calculator.ThemeMode
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.OutfitFontFamily

@Composable
fun CalculatorTopBar(
  themeMode: ThemeMode,
  hasHistory: Boolean,
  canCopy: Boolean,
  showHistoryButton: Boolean,
  onToggleTheme: () -> Unit,
  onCopy: () -> Unit,
  onOpenHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current
  val themeIcon = when (themeMode) {
    ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
    ThemeMode.LIGHT -> Icons.Outlined.LightMode
    ThemeMode.DARK -> Icons.Outlined.DarkMode
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(start = 8.dp),
    ) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.width(6.dp))
      Box(
        modifier = Modifier
          .size(7.dp)
          .clip(CircleShape)
          .background(palette.keyEquals),
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onCopy,
        enabled = canCopy,
        modifier = Modifier.testTag("copy_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.ContentCopy,
          contentDescription = stringResource(R.string.cd_copy_result),
          tint = if (canCopy) palette.mutedText else palette.mutedText.copy(alpha = 0.35f),
          modifier = Modifier.size(21.dp),
        )
      }

      IconButton(
        onClick = onToggleTheme,
        modifier = Modifier.testTag("theme_toggle_button"),
      ) {
        Icon(
          imageVector = themeIcon,
          contentDescription = stringResource(R.string.cd_toggle_theme),
          tint = palette.mutedText,
          modifier = Modifier.size(22.dp),
        )
      }

      if (showHistoryButton) {
        IconButton(
          onClick = onOpenHistory,
          modifier = Modifier.testTag("history_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = stringResource(R.string.cd_history),
              tint = if (hasHistory) MaterialTheme.colorScheme.onBackground else palette.mutedText,
              modifier = Modifier.size(23.dp),
            )
            if (hasHistory) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .align(Alignment.TopEnd)
                  .offset(x = 2.dp, y = (-2).dp)
                  .clip(CircleShape)
                  .background(palette.keyEquals),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun CalculatorDisplayCard(
  state: CalculatorUiState,
  onTapDisplayToCopy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current
  val scrollState = rememberScrollState()
  val expressionScrollState = rememberScrollState()

  val mainText = when (state.error) {
    CalculatorError.DivideByZero -> stringResource(R.string.error_divide_by_zero)
    CalculatorError.InvalidExpression -> stringResource(R.string.error_invalid_expression)
    CalculatorError.Overflow -> stringResource(R.string.error_overflow)
    null -> state.mainDisplay
  }

  LaunchedEffect(mainText) {
    scrollState.animateScrollTo(scrollState.maxValue)
  }

  LaunchedEffect(state.completedExpression) {
    expressionScrollState.scrollTo(expressionScrollState.maxValue)
  }

  val displayFontSize = when {
    state.error != null -> 28.sp
    mainText.length <= 7 -> 62.sp
    mainText.length <= 10 -> 50.sp
    mainText.length <= 13 -> 40.sp
    mainText.length <= 17 -> 33.sp
    else -> 27.sp
  }

  val displayLineHeight = when {
    state.error != null -> 36.sp
    mainText.length <= 7 -> 68.sp
    mainText.length <= 10 -> 56.sp
    mainText.length <= 13 -> 46.sp
    mainText.length <= 17 -> 40.sp
    else -> 34.sp
  }

  val canCopy = state.error == null && state.expression.isNotEmpty()
  val copyHint = stringResource(R.string.hint_tap_to_copy)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 148.dp),
    shape = RoundedCornerShape(28.dp),
    color = palette.displaySurface,
    border = BorderStroke(1.dp, palette.subtleBorder.copy(alpha = 0.7f)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              palette.displaySurface.copy(alpha = 0.96f),
              palette.displaySurface,
            )
          )
        )
        .clickable(enabled = canCopy, onClick = onTapDisplayToCopy)
        .padding(horizontal = 24.dp, vertical = 20.dp),
      contentAlignment = Alignment.BottomEnd,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom,
      ) {
        // Completed expression breadcrumb after pressing '='
        AnimatedVisibility(
          visible = state.completedExpression.isNotEmpty(),
          enter = fadeIn() + slideInVertically { -it / 2 },
          exit = fadeOut() + slideOutVertically { -it / 2 },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(expressionScrollState),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = state.completedExpression,
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = OutfitFontFamily,
                fontFeatureSettings = "tnum",
              ),
              color = palette.mutedText,
              maxLines = 1,
              softWrap = false,
              modifier = Modifier.testTag("completed_expression_text"),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Main readout
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
          horizontalArrangement = Arrangement.End,
        ) {
          AnimatedContent(
            targetState = Pair(mainText, state.error != null),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "main_display_transition",
          ) { (text, isError) ->
            Text(
              text = text,
              style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = OutfitFontFamily,
                fontSize = displayFontSize,
                lineHeight = displayLineHeight,
                fontWeight = if (state.isResultShown) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = if (isError) 0.sp else (-1.2).sp,
                fontFeatureSettings = "tnum",
              ),
              color = if (isError) palette.errorText else MaterialTheme.colorScheme.onBackground,
              maxLines = 1,
              softWrap = false,
              textAlign = TextAlign.End,
              modifier = Modifier
                .semantics {
                  liveRegion = LiveRegionMode.Polite
                  if (canCopy) contentDescription = "$text. $copyHint"
                }
                .testTag("display_value_text"),
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Live preview slot (constant height avoids layout jump when preview appears)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          this@Column.AnimatedVisibility(
            visible = state.previewResult.isNotEmpty() && !state.isResultShown && state.error == null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut(),
          ) {
            Text(
              text = "= ${state.previewResult}",
              style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = OutfitFontFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.Normal,
                fontFeatureSettings = "tnum",
              ),
              color = palette.mutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("preview_result_text"),
            )
          }
        }
      }
    }
  }
}

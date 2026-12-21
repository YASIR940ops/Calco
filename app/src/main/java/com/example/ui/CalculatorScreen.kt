package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorUiState
import com.example.calculator.CalculatorViewModel
import com.example.ui.components.CalculatorDisplayCard
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.CalculatorTopBar
import com.example.ui.components.HistoryModalSheet
import com.example.ui.components.HistoryPanelContent
import com.example.ui.components.KeypadCallbacks
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
  state: CalculatorUiState,
  viewModel: CalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val copiedTemplate = stringResource(R.string.copied_to_clipboard)

  val callbacks = remember(viewModel) {
    KeypadCallbacks(
      onDigit = viewModel::onDigit,
      onDecimal = viewModel::onDecimal,
      onOperator = viewModel::onOperator,
      onPercent = viewModel::onPercent,
      onToggleSign = viewModel::onToggleSign,
      onBackspace = viewModel::onBackspace,
      onClearAll = viewModel::onClearAll,
      onEquals = viewModel::onEquals,
    )
  }

  val handleCopy: () -> Unit = {
    val text = viewModel.getCopyableText()
    if (!text.isNullOrEmpty()) {
      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      clipboard?.setPrimaryClip(ClipData.newPlainText("Calculator result", text))
      scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(String.format(copiedTemplate, text))
      }
    }
  }

  val canCopy = state.error == null && state.expression.isNotEmpty()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(palette.canvas)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      val isWideLayout = maxWidth >= 720.dp
      val isShortScreen = maxHeight < 620.dp
      val keySpacing = if (isShortScreen) 8.dp else 12.dp
      val cornerRadius = if (isShortScreen) 18.dp else 24.dp
      val keyFontSize = if (isShortScreen) 22.sp else 27.sp

      if (isWideLayout) {
        // Expanded tablet / foldable layout: side-by-side Calculator + History Supporting Pane
        Row(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1080.dp),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier
              .weight(1.25f)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CalculatorTopBar(
              themeMode = state.themeMode,
              hasHistory = state.history.isNotEmpty(),
              canCopy = canCopy,
              showHistoryButton = false,
              onToggleTheme = viewModel::onCycleThemeMode,
              onCopy = handleCopy,
              onOpenHistory = {},
            )

            CalculatorDisplayCard(
              state = state,
              onTapDisplayToCopy = handleCopy,
              modifier = Modifier.weight(0.36f),
            )

            CalculatorKeypad(
              callbacks = callbacks,
              keySpacing = keySpacing,
              cornerRadius = cornerRadius,
              keyFontSize = keyFontSize,
              modifier = Modifier
                .weight(0.64f)
                .padding(bottom = 8.dp),
            )
          }

          Surface(
            modifier = Modifier
              .weight(0.75f)
              .fillMaxHeight()
              .padding(vertical = 8.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, palette.subtleBorder.copy(alpha = 0.6f)),
          ) {
            HistoryPanelContent(
              history = state.history,
              onSelectEntry = viewModel::onHistoryItemSelected,
              onClearHistory = viewModel::onClearHistory,
              showCloseButton = false,
              modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp),
            )
          }
        }
      } else {
        // Compact / Medium handheld layout
        Column(
          modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 500.dp)
            .fillMaxWidth(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          CalculatorTopBar(
            themeMode = state.themeMode,
            hasHistory = state.history.isNotEmpty(),
            canCopy = canCopy,
            showHistoryButton = true,
            onToggleTheme = viewModel::onCycleThemeMode,
            onCopy = handleCopy,
            onOpenHistory = { viewModel.onSetHistorySheetVisible(true) },
          )

          Spacer(modifier = Modifier.height(if (isShortScreen) 6.dp else 10.dp))

          CalculatorDisplayCard(
            state = state,
            onTapDisplayToCopy = handleCopy,
            modifier = Modifier.weight(if (isShortScreen) 0.34f else 0.37f),
          )

          Spacer(modifier = Modifier.height(if (isShortScreen) 10.dp else 16.dp))

          CalculatorKeypad(
            callbacks = callbacks,
            keySpacing = keySpacing,
            cornerRadius = cornerRadius,
            keyFontSize = keyFontSize,
            modifier = Modifier
              .weight(if (isShortScreen) 0.66f else 0.63f)
              .padding(bottom = 8.dp),
          )
        }
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 20.dp),
    )

    if (state.showHistorySheet) {
      HistoryModalSheet(
        history = state.history,
        onSelectEntry = viewModel::onHistoryItemSelected,
        onClearHistory = viewModel::onClearHistory,
        onDismiss = { viewModel.onSetHistorySheetVisible(false) },
      )
    }
  }
}

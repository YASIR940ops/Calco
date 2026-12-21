package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.HistoryEntry
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.OutfitFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryModalSheet(
  history: List<HistoryEntry>,
  onSelectEntry: (HistoryEntry) -> Unit,
  onClearHistory: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
  val palette = LocalCalculatorPalette.current

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.canvas,
    contentColor = MaterialTheme.colorScheme.onBackground,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    HistoryPanelContent(
      history = history,
      onSelectEntry = onSelectEntry,
      onClearHistory = onClearHistory,
      showCloseButton = true,
      onClose = onDismiss,
      modifier = Modifier
        .fillMaxWidth()
        .height(420.dp)
        .padding(bottom = 16.dp),
    )
  }
}

@Composable
fun HistoryPanelContent(
  history: List<HistoryEntry>,
  onSelectEntry: (HistoryEntry) -> Unit,
  onClearHistory: () -> Unit,
  showCloseButton: Boolean,
  onClose: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current

  Column(modifier = modifier) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (history.isNotEmpty()) {
          Surface(
            color = palette.keyOperator,
            shape = CircleShape,
          ) {
            Text(
              text = history.size.toString(),
              style = MaterialTheme.typography.labelSmall,
              color = palette.keyOperatorText,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (history.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
              tint = palette.keyOperatorText,
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
              text = stringResource(R.string.history_clear),
              color = palette.keyOperatorText,
            )
          }
        }
        if (showCloseButton) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("close_history_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = stringResource(R.string.cd_close_sheet),
              tint = palette.mutedText,
            )
          }
        }
      }
    }

    if (history.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(palette.displaySurface),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = null,
              tint = palette.mutedText,
              modifier = Modifier.size(30.dp),
            )
          }
          Text(
            text = stringResource(R.string.history_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
          )
          Text(
            text = stringResource(R.string.history_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.mutedText,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = history, key = { it.id }) { entry ->
          HistoryItemCard(
            entry = entry,
            onClick = { onSelectEntry(entry) },
          )
        }
      }
    }
  }
}

@Composable
private fun HistoryItemCard(
  entry: HistoryEntry,
  onClick: () -> Unit,
) {
  val palette = LocalCalculatorPalette.current
  val reuseLabel = stringResource(R.string.cd_reuse_result)

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = palette.displaySurface,
    border = BorderStroke(1.dp, palette.subtleBorder.copy(alpha = 0.5f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("history_item_${entry.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.End,
    ) {
      Text(
        text = "${entry.formattedExpression} =",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontFamily = OutfitFontFamily,
          fontFeatureSettings = "tnum",
        ),
        color = palette.mutedText,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = entry.formattedResult,
        style = MaterialTheme.typography.headlineMedium.copy(
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontFeatureSettings = "tnum",
        ),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = reuseLabel,
        style = MaterialTheme.typography.labelSmall,
        color = palette.keyOperatorText.copy(alpha = 0.85f),
      )
    }
  }
}

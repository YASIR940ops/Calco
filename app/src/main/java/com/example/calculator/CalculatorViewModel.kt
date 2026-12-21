package com.example.calculator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private var nextHistoryId = 1L

  fun onDigit(digit: Char) {
    if (!digit.isDigit()) return
    _uiState.update { state ->
      val baseExpr = if (state.isResultShown || state.error != null) "" else state.expression
      val currentToken = trailingNumberToken(baseExpr)

      // Guard against excessive digits in a single operand.
      if (currentToken.replace(".", "").replace(OP_SUB.toString(), "").length >= MAX_OPERAND_DIGITS) {
        return@update state
      }

      val nextExpr = when {
        baseExpr.endsWith(')') || baseExpr.endsWith(OP_PCT) -> "$baseExpr$OP_MUL$digit"
        currentToken == "0" -> baseExpr.dropLast(1) + digit
        else -> baseExpr + digit
      }
      recompute(state.copy(expression = nextExpr, isResultShown = false, completedExpression = "", error = null))
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val baseExpr = if (state.isResultShown || state.error != null) "" else state.expression
      val currentToken = trailingNumberToken(baseExpr)
      if (currentToken.contains('.')) return@update state

      val nextExpr = when {
        baseExpr.isEmpty() -> "0."
        baseExpr.last() in ALL_OPERATORS || baseExpr.last() == '(' -> "${baseExpr}0."
        baseExpr.last() == ')' || baseExpr.last() == OP_PCT -> "$baseExpr${OP_MUL}0."
        else -> "$baseExpr."
      }
      recompute(state.copy(expression = nextExpr, isResultShown = false, completedExpression = "", error = null))
    }
  }

  fun onOperator(operator: Char) {
    if (operator !in ALL_OPERATORS) return
    _uiState.update { state ->
      if (state.error != null) return@update state

      val current = state.expression
      if (current.isEmpty()) {
        if (operator == OP_SUB) {
          return@update recompute(state.copy(expression = OP_SUB.toString(), isResultShown = false, completedExpression = ""))
        }
        return@update state
      }

      val nextExpr = when {
        current == OP_SUB.toString() -> {
          if (operator == OP_SUB) current else ""
        }
        current.endsWith("(−") -> {
          if (operator == OP_SUB) current else current.dropLast(2) + operator
        }
        current.last() in ALL_OPERATORS -> {
          current.dropLast(1) + operator
        }
        current.endsWith('.') -> {
          current.dropLast(1) + operator
        }
        current.endsWith('(') -> {
          if (operator == OP_SUB) "$current$OP_SUB" else current
        }
        else -> "$current$operator"
      }

      recompute(
        state.copy(
          expression = nextExpr,
          isResultShown = false,
          completedExpression = "",
          error = null,
        )
      )
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      if (state.error != null) return@update state
      val current = state.expression
      if (current.isEmpty()) return@update state
      val last = current.last()
      if (last in ALL_OPERATORS || last == '(' || last == '.') return@update state
      if (last == OP_PCT) return@update state

      recompute(
        state.copy(
          expression = "$current$OP_PCT",
          isResultShown = false,
          completedExpression = "",
          error = null,
        )
      )
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      if (state.error != null) return@update state
      val current = state.expression
      if (current.isEmpty()) {
        return@update recompute(state.copy(expression = OP_SUB.toString(), isResultShown = false, completedExpression = ""))
      }

      val nextExpr = toggleTrailingOperandSign(current)
      recompute(
        state.copy(
          expression = nextExpr,
          isResultShown = false,
          completedExpression = "",
          error = null,
        )
      )
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      if (state.error != null) {
        return@update CalculatorUiState(
          history = state.history,
          themeMode = state.themeMode,
        )
      }
      if (state.isResultShown) {
        // Pressing backspace on a committed result edits it cleanly from the display value
        val dropped = state.expression.dropLast(1)
        return@update recompute(
          state.copy(
            expression = dropped,
            isResultShown = false,
            completedExpression = "",
          )
        )
      }
      if (state.expression.isEmpty()) return@update state

      val nextExpr = if (state.expression.endsWith("($OP_SUB")) {
        state.expression.dropLast(2)
      } else {
        state.expression.dropLast(1)
      }
      recompute(state.copy(expression = nextExpr, completedExpression = ""))
    }
  }

  fun onClearAll() {
    _uiState.update { state ->
      CalculatorUiState(
        history = state.history,
        themeMode = state.themeMode,
        showHistorySheet = state.showHistorySheet,
      )
    }
  }

  fun onEquals() {
    _uiState.update { state ->
      if (state.expression.isEmpty() || state.error != null) return@update state

      when (val result = CalculatorEngine.evaluate(state.expression)) {
        is EvalResult.Success -> {
          val formattedExpr = CalculatorEngine.formatExpression(state.expression)
          val shouldRecord = state.hasActiveOperator && !state.isResultShown
          val newHistory = if (shouldRecord) {
            val entry = HistoryEntry(
              id = nextHistoryId++,
              formattedExpression = formattedExpr,
              rawResult = result.rawValue,
              formattedResult = result.formattedValue,
            )
            listOf(entry) + state.history.take(MAX_HISTORY_ITEMS - 1)
          } else {
            state.history
          }
          // Convert ASCII '-' from BigDecimal into Unicode minus for consistent expression handling
          val resultAsExpr = result.rawValue.replace('-', OP_SUB)
          state.copy(
            expression = resultAsExpr,
            formattedExpression = result.formattedValue,
            completedExpression = if (shouldRecord) "$formattedExpr =" else state.completedExpression,
            previewResult = "",
            mainDisplay = result.formattedValue,
            isResultShown = true,
            error = null,
            history = newHistory,
          )
        }
        is EvalResult.Failure -> {
          state.copy(
            previewResult = "",
            error = result.error,
          )
        }
        EvalResult.Incomplete -> state
      }
    }
  }

  fun onHistoryItemSelected(entry: HistoryEntry) {
    _uiState.update { state ->
      val expr = entry.rawResult.replace('-', OP_SUB)
      state.copy(
        expression = expr,
        formattedExpression = entry.formattedResult,
        completedExpression = "${entry.formattedExpression} =",
        previewResult = "",
        mainDisplay = entry.formattedResult,
        isResultShown = true,
        error = null,
        showHistorySheet = false,
      )
    }
  }

  fun onClearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  fun onSetHistorySheetVisible(visible: Boolean) {
    _uiState.update { it.copy(showHistorySheet = visible) }
  }

  fun onCycleThemeMode() {
    _uiState.update { state ->
      val next = when (state.themeMode) {
        ThemeMode.SYSTEM -> ThemeMode.DARK
        ThemeMode.DARK -> ThemeMode.LIGHT
        ThemeMode.LIGHT -> ThemeMode.SYSTEM
      }
      state.copy(themeMode = next)
    }
  }

  fun getCopyableText(): String? {
    val state = _uiState.value
    if (state.error != null || state.expression.isEmpty()) return null
    val raw = if (state.isResultShown) {
      state.expression
    } else if (state.previewResult.isNotEmpty()) {
      when (val eval = CalculatorEngine.evaluate(state.expression)) {
        is EvalResult.Success -> eval.rawValue
        else -> state.expression
      }
    } else {
      state.expression
    }
    return CalculatorEngine.toClipboardValue(raw)
  }

  private fun recompute(state: CalculatorUiState): CalculatorUiState {
    if (state.expression.isEmpty()) {
      return state.copy(
        formattedExpression = "",
        mainDisplay = "0",
        previewResult = "",
        error = null,
      )
    }

    val formattedExpr = CalculatorEngine.formatExpression(state.expression)
    val shouldPreview = state.expression.any { it in ALL_OPERATORS || it == OP_PCT }
    val preview = if (shouldPreview) {
      when (val eval = CalculatorEngine.evaluate(state.expression)) {
        is EvalResult.Success -> eval.formattedValue
        is EvalResult.Failure -> {
          // Only surface division by zero live once the user isn't mid-operator
          if (eval.error == CalculatorError.DivideByZero && state.expression.last() !in ALL_OPERATORS) {
            ""
          } else {
            ""
          }
        }
        EvalResult.Incomplete -> ""
      }
    } else {
      ""
    }

    return state.copy(
      formattedExpression = formattedExpr,
      mainDisplay = formattedExpr,
      previewResult = preview,
      error = null,
    )
  }

  private fun trailingNumberToken(expr: String): String {
    var i = expr.length - 1
    while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
      i--
    }
    return expr.substring(i + 1)
  }

  private fun toggleTrailingOperandSign(expr: String): String {
    // Check if the entire expression is wrapped as a simple negative number e.g. "−42"
    val wrappedSingleNeg = expr.startsWith(OP_SUB) && expr.drop(1).all { it.isDigit() || it == '.' }
    if (wrappedSingleNeg) {
      return expr.drop(1)
    }

    // Check if the expression is a simple positive number e.g. "42"
    if (expr.all { it.isDigit() || it == '.' }) {
      return if (expr == "0") expr else "$OP_SUB$expr"
    }

    // Check if it ends with a wrapped negative operand like "(−42)"
    val wrappedNegRegex = Regex("""\(\u2212([0-9.]+)\)$""")
    val wrappedMatch = wrappedNegRegex.find(expr)
    if (wrappedMatch != null) {
      return expr.removeRange(wrappedMatch.range) + wrappedMatch.groupValues[1]
    }

    // Check if it ends with an open negative prefix "(−42"
    val openNegRegex = Regex("""\(\u2212([0-9.]*)$""")
    val openMatch = openNegRegex.find(expr)
    if (openMatch != null) {
      return expr.removeRange(openMatch.range) + openMatch.groupValues[1]
    }

    // Check if it ends with an operator
    if (expr.last() in ALL_OPERATORS) {
      return "$expr($OP_SUB"
    }

    // Wrap the trailing positive number in (−num)
    val trailingNum = trailingNumberToken(expr)
    if (trailingNum.isNotEmpty() && trailingNum != "0") {
      val prefix = expr.dropLast(trailingNum.length)
      return "$prefix($OP_SUB$trailingNum)"
    }

    return expr
  }

  private companion object {
    const val MAX_OPERAND_DIGITS = 15
    const val MAX_HISTORY_ITEMS = 50
  }
}

package com.example.calculator

import androidx.compose.runtime.Immutable

const val OP_ADD = '+'
const val OP_SUB = '\u2212' // Unicode minus sign (−)
const val OP_MUL = '\u00D7' // Multiplication sign (×)
const val OP_DIV = '\u00F7' // Division sign (÷)
const val OP_PCT = '%'

val ALL_OPERATORS = setOf(OP_ADD, OP_SUB, OP_MUL, OP_DIV)

sealed interface CalculatorError {
  data object DivideByZero : CalculatorError
  data object InvalidExpression : CalculatorError
  data object Overflow : CalculatorError
}

sealed interface EvalResult {
  data class Success(val rawValue: String, val formattedValue: String) : EvalResult
  data class Failure(val error: CalculatorError) : EvalResult
  data object Incomplete : EvalResult
}

@Immutable
data class HistoryEntry(
  val id: Long,
  val formattedExpression: String,
  val rawResult: String,
  val formattedResult: String,
)

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

@Immutable
data class CalculatorUiState(
  val expression: String = "",
  val formattedExpression: String = "",
  val completedExpression: String = "",
  val previewResult: String = "",
  val mainDisplay: String = "0",
  val isResultShown: Boolean = false,
  val error: CalculatorError? = null,
  val history: List<HistoryEntry> = emptyList(),
  val showHistorySheet: Boolean = false,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
  val hasActiveOperator: Boolean
    get() = expression.any { it in ALL_OPERATORS || it == OP_PCT }
}

package com.example

import com.example.calculator.CalculatorEngine
import com.example.calculator.CalculatorError
import com.example.calculator.CalculatorViewModel
import com.example.calculator.EvalResult
import com.example.calculator.OP_ADD
import com.example.calculator.OP_DIV
import com.example.calculator.OP_MUL
import com.example.calculator.OP_SUB
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

  @Test
  fun decimalAdditionAvoidsFloatingPointDrift() {
    val result = CalculatorEngine.evaluate("0.1+0.2") as EvalResult.Success
    assertEquals("0.3", result.rawValue)
    assertEquals("0.3", result.formattedValue)
  }

  @Test
  fun respectsOperatorPrecedence() {
    val result = CalculatorEngine.evaluate("12+3${OP_MUL}4${OP_SUB}6${OP_DIV}2") as EvalResult.Success
    assertEquals("21", result.rawValue)
  }

  @Test
  fun handlesEverydayPercentages() {
    assertEquals("0.5", (CalculatorEngine.evaluate("50%") as EvalResult.Success).rawValue)
    assertEquals("220", (CalculatorEngine.evaluate("200+10%") as EvalResult.Success).rawValue)
    assertEquals("180", (CalculatorEngine.evaluate("200${OP_SUB}10%") as EvalResult.Success).rawValue)
    assertEquals("20", (CalculatorEngine.evaluate("200${OP_MUL}10%") as EvalResult.Success).rawValue)
  }

  @Test
  fun handlesDivisionByZero() {
    val result = CalculatorEngine.evaluate("42${OP_DIV}0")
    assertTrue(result is EvalResult.Failure && result.error == CalculatorError.DivideByZero)
  }

  @Test
  fun formatsLargeNumbersWithThousandsSeparators() {
    assertEquals("1,234,567.89", CalculatorEngine.formatExpression("1234567.89"))
    assertEquals("12,500 + 3,400", CalculatorEngine.formatExpression("12500+3400"))
  }

  @Test
  fun viewModelChainsResultAndRecordsHistory() {
    val vm = CalculatorViewModel()
    vm.onDigit('2')
    vm.onDigit('5')
    vm.onOperator(OP_MUL)
    vm.onDigit('4')
    assertEquals("100", vm.uiState.value.previewResult)

    vm.onEquals()
    assertEquals("100", vm.uiState.value.mainDisplay)
    assertEquals(1, vm.uiState.value.history.size)
    assertEquals("25 × 4", vm.uiState.value.history.first().formattedExpression)

    // Chain directly with '+'
    vm.onOperator(OP_ADD)
    vm.onDigit('5')
    vm.onEquals()
    assertEquals("105", vm.uiState.value.mainDisplay)
    assertEquals(2, vm.uiState.value.history.size)
  }

  @Test
  fun viewModelToggleSignWorksOnStandaloneAndSecondOperand() {
    val vm = CalculatorViewModel()
    vm.onDigit('8')
    vm.onToggleSign()
    assertEquals("−8", vm.uiState.value.mainDisplay)
    vm.onToggleSign()
    assertEquals("8", vm.uiState.value.mainDisplay)

    vm.onOperator(OP_ADD)
    vm.onDigit('5')
    vm.onToggleSign()
    vm.onEquals()
    assertEquals("3", vm.uiState.value.mainDisplay)
  }

  @Test
  fun viewModelStartsFreshWhenDigitPressedAfterEquals() {
    val vm = CalculatorViewModel()
    vm.onDigit('9')
    vm.onOperator(OP_ADD)
    vm.onDigit('1')
    vm.onEquals()
    assertEquals("10", vm.uiState.value.mainDisplay)

    vm.onDigit('7')
    assertEquals("7", vm.uiState.value.mainDisplay)
    assertEquals("", vm.uiState.value.completedExpression)
  }

  @Test
  fun clipboardValueUsesAsciiMinusAndNoCommas() {
    val vm = CalculatorViewModel()
    vm.onDigit('1')
    vm.onDigit('0')
    vm.onDigit('0')
    vm.onDigit('0')
    vm.onOperator(OP_SUB)
    vm.onDigit('2')
    vm.onDigit('5')
    vm.onDigit('0')
    vm.onDigit('0')
    vm.onEquals()
    assertEquals("−1,500", vm.uiState.value.mainDisplay)
    assertEquals("-1500", vm.getCopyableText())
  }
}

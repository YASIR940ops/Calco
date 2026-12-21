package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CalculatorEngine {
  private val MATH_CONTEXT = MathContext(16, RoundingMode.HALF_UP)
  private val HUNDRED = BigDecimal("100")
  private val MAX_PLAIN_VALUE = BigDecimal("1E12")
  private val MIN_PLAIN_VALUE = BigDecimal("1E-8")
  private const val MAX_ABS_EXPONENT = 999

  private val sciFormat = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))

  fun evaluate(rawExpression: String): EvalResult {
    val sanitized = rawExpression.trim()
    if (sanitized.isEmpty()) return EvalResult.Incomplete

    // Auto-close unmatched opening parentheses for forgiving live previews.
    val openCount = sanitized.count { it == '(' }
    val closeCount = sanitized.count { it == ')' }
    var expr = sanitized
    while (expr.isNotEmpty() && expr.last() in ALL_OPERATORS) {
      expr = expr.dropLast(1)
    }
    if (expr.isEmpty()) return EvalResult.Incomplete
    if (openCount > closeCount) {
      expr += ")".repeat(openCount - closeCount)
    }

    val tokens = try {
      tokenize(expr)
    } catch (_: IllegalArgumentException) {
      return EvalResult.Failure(CalculatorError.InvalidExpression)
    }

    if (tokens.isEmpty()) return EvalResult.Incomplete

    return try {
      val parser = Parser(tokens)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Failure(CalculatorError.InvalidExpression)
      }
      val normalized = normalize(value)
      if (isOverflow(normalized)) {
        return EvalResult.Failure(CalculatorError.Overflow)
      }
      EvalResult.Success(
        rawValue = toRawPlainString(normalized),
        formattedValue = formatBigDecimal(normalized),
      )
    } catch (_: ArithmeticException) {
      EvalResult.Failure(CalculatorError.DivideByZero)
    } catch (_: NumberFormatException) {
      EvalResult.Failure(CalculatorError.InvalidExpression)
    } catch (_: IllegalArgumentException) {
      EvalResult.Failure(CalculatorError.InvalidExpression)
    }
  }

  /**
   * Formats an in-progress raw expression string for display with thousands separators
   * and airy spacing around binary operators.
   */
  fun formatExpression(raw: String): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder()
    var i = 0
    while (i < raw.length) {
      val ch = raw[i]
      when {
        ch.isDigit() || ch == '.' -> {
          val start = i
          while (i < raw.length && (raw[i].isDigit() || raw[i] == '.')) {
            i++
          }
          sb.append(formatTypingNumber(raw.substring(start, i)))
          continue
        }
        ch == 'E' || ch == 'e' -> {
          sb.append('E')
          if (i + 1 < raw.length && (raw[i + 1] == '+' || raw[i + 1] == '-' || raw[i + 1] == OP_SUB)) {
            sb.append(if (raw[i + 1] == '+') '+' else OP_SUB)
            i++
          }
        }
        ch in ALL_OPERATORS -> {
          val isUnary = i == 0 || raw[i - 1] == '(' || raw[i - 1] in ALL_OPERATORS
          if (isUnary && ch == OP_SUB) {
            sb.append(OP_SUB)
          } else {
            sb.append(' ').append(ch).append(' ')
          }
        }
        else -> sb.append(ch)
      }
      i++
    }
    return sb.toString().trim()
  }

  /**
   * Formats a number token while the user is still typing it (preserves trailing '.' or zeros).
   */
  fun formatTypingNumber(token: String): String {
    if (token.isEmpty()) return ""
    if (token.contains('E', ignoreCase = true)) return token

    val isNegative = token.startsWith(OP_SUB) || token.startsWith('-')
    val unsigned = if (isNegative) token.substring(1) else token
    if (unsigned.isEmpty()) return if (isNegative) OP_SUB.toString() else ""

    val dotIndex = unsigned.indexOf('.')
    val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
    val fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

    val formattedInt = addThousandsSeparators(intPart.ifEmpty { "0" })
    val sign = if (isNegative) OP_SUB.toString() else ""
    return "$sign$formattedInt$fracPart"
  }

  fun formatBigDecimal(value: BigDecimal): String {
    if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
    val absVal = value.abs()
    val useSci = absVal >= MAX_PLAIN_VALUE || absVal < MIN_PLAIN_VALUE
    if (useSci) {
      return sciFormat.format(value)
        .replace("-", OP_SUB.toString())
        .replace("E+", "E")
    }
    val plain = value.stripTrailingZeros().toPlainString()
    val isNeg = plain.startsWith('-')
    val unsigned = if (isNeg) plain.substring(1) else plain
    val dotIndex = unsigned.indexOf('.')
    val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
    val fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""
    val prefix = if (isNeg) OP_SUB.toString() else ""
    return "$prefix${addThousandsSeparators(intPart)}$fracPart"
  }

  /**
   * Converts a raw calculator value (which may use Unicode minus) to a clean ASCII number string
   * suitable for clipboard copy and re-entry.
   */
  fun toClipboardValue(rawValue: String): String {
    return rawValue.replace(OP_SUB, '-')
  }

  private fun toRawPlainString(value: BigDecimal): String {
    if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
    val absVal = value.abs()
    val useSci = absVal >= MAX_PLAIN_VALUE || absVal < MIN_PLAIN_VALUE
    return if (useSci) {
      sciFormat.format(value)
    } else {
      value.stripTrailingZeros().toPlainString()
    }
  }

  private fun normalize(value: BigDecimal): BigDecimal {
    val rounded = value.round(MathContext(12, RoundingMode.HALF_UP))
    return if (rounded.compareTo(BigDecimal.ZERO) == 0) {
      BigDecimal.ZERO
    } else {
      rounded.stripTrailingZeros()
    }
  }

  private fun isOverflow(value: BigDecimal): Boolean {
    if (value.compareTo(BigDecimal.ZERO) == 0) return false
    val magnitude = value.precision() - value.scale() - 1
    return kotlin.math.abs(magnitude) > MAX_ABS_EXPONENT
  }

  private fun addThousandsSeparators(digits: String): String {
    if (digits.length <= 3) return digits
    val sb = StringBuilder(digits.length + digits.length / 3)
    var count = 0
    for (i in digits.length - 1 downTo 0) {
      if (count > 0 && count % 3 == 0) sb.append(',')
      sb.append(digits[i])
      count++
    }
    return sb.reverse().toString()
  }

  private sealed interface Token {
    data class Number(val value: BigDecimal) : Token
    data class Operator(val symbol: Char) : Token
    data object Percent : Token
    data object LeftParen : Token
    data object RightParen : Token
  }

  private fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          var seenDot = false
          while (i < input.length) {
            val c = input[i]
            if (c.isDigit()) {
              i++
            } else if (c == '.' && !seenDot) {
              seenDot = true
              i++
            } else if ((c == 'E' || c == 'e') && i > start) {
              i++
              if (i < input.length && (input[i] == '+' || input[i] == '-' || input[i] == OP_SUB)) {
                i++
              }
            } else {
              break
            }
          }
          val numStr = input.substring(start, i)
            .replace(OP_SUB, '-')
            .let { if (it == ".") "0" else it }
          tokens.add(Token.Number(BigDecimal(numStr, MATH_CONTEXT)))
        }
        ch == OP_ADD || ch == OP_SUB || ch == OP_MUL || ch == OP_DIV -> {
          tokens.add(Token.Operator(ch))
          i++
        }
        ch == OP_PCT -> {
          tokens.add(Token.Percent)
          i++
        }
        ch == '(' -> {
          // Support implicit multiplication like 2(3) -> 2×(3)
          if (tokens.isNotEmpty() && (tokens.last() is Token.Number || tokens.last() is Token.RightParen || tokens.last() is Token.Percent)) {
            tokens.add(Token.Operator(OP_MUL))
          }
          tokens.add(Token.LeftParen)
          i++
        }
        ch == ')' -> {
          tokens.add(Token.RightParen)
          i++
        }
        else -> throw IllegalArgumentException("Unexpected character: $ch")
      }
    }
    return tokens
  }

  private data class TermValue(val value: BigDecimal, val wasPercent: Boolean = false)

  private class Parser(private val tokens: List<Token>) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun consume(): Token = tokens[pos++]

    fun parseExpression(): BigDecimal {
      var left = parseTerm().value
      while (true) {
        val opToken = peek() as? Token.Operator ?: break
        if (opToken.symbol != OP_ADD && opToken.symbol != OP_SUB) break
        consume()
        val right = parseTerm()
        val adjustedRight = if (right.wasPercent) {
          // Match everyday calculator behavior: 200 + 10% == 220, 200 - 10% == 180
          left.multiply(right.value, MATH_CONTEXT)
        } else {
          right.value
        }
        left = if (opToken.symbol == OP_ADD) {
          left.add(adjustedRight, MATH_CONTEXT)
        } else {
          left.subtract(adjustedRight, MATH_CONTEXT)
        }
      }
      return left
    }

    private fun parseTerm(): TermValue {
      var left = parseUnary()
      while (true) {
        val opToken = peek() as? Token.Operator ?: break
        if (opToken.symbol != OP_MUL && opToken.symbol != OP_DIV) break
        consume()
        val right = parseUnary()
        val newValue = if (opToken.symbol == OP_MUL) {
          left.value.multiply(right.value, MATH_CONTEXT)
        } else {
          if (right.value.compareTo(BigDecimal.ZERO) == 0) {
            throw ArithmeticException("Division by zero")
          }
          left.value.divide(right.value, MATH_CONTEXT)
        }
        left = TermValue(newValue, wasPercent = false)
      }
      return left
    }

    private fun parseUnary(): TermValue {
      val token = peek()
      if (token is Token.Operator && token.symbol == OP_SUB) {
        consume()
        val operand = parseUnary()
        return TermValue(operand.value.negate(), wasPercent = operand.wasPercent)
      }
      if (token is Token.Operator && token.symbol == OP_ADD) {
        consume()
        return parseUnary()
      }
      return parsePostfix()
    }

    private fun parsePostfix(): TermValue {
      var value = parsePrimary()
      var wasPct = false
      while (peek() is Token.Percent) {
        consume()
        value = value.divide(HUNDRED, MATH_CONTEXT)
        wasPct = true
      }
      return TermValue(value, wasPercent = wasPct)
    }

    private fun parsePrimary(): BigDecimal {
      return when (val token = peek()) {
        is Token.Number -> {
          consume()
          token.value
        }
        is Token.LeftParen -> {
          consume()
          val value = parseExpression()
          if (peek() !is Token.RightParen) {
            throw IllegalArgumentException("Missing closing parenthesis")
          }
          consume()
          value
        }
        else -> throw IllegalArgumentException("Expected number or parenthesis")
      }
    }
  }
}

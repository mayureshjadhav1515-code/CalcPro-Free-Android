package com.example.domain.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode {
    DEG,
    RAD
}

enum class CalcErrorType {
    DIVISION_BY_ZERO,
    INVALID_EXPRESSION,
    DOMAIN_ERROR
}

sealed interface EvaluationResult {
    data class Success(val value: Double, val formatted: String) : EvaluationResult
    data class Error(val type: CalcErrorType) : EvaluationResult
}

object MathEvaluator {

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Operator(val symbol: Char) : Token
        data class Function(val name: String) : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object Percent : Token
        data object Factorial : Token
        data object Square : Token
        data object Cube : Token
    }

    fun evaluate(rawExpression: String, angleMode: AngleMode = AngleMode.DEG): EvaluationResult {
        val expr = rawExpression.trim()
        if (expr.isEmpty()) {
            return EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        }
        return try {
            val tokens = tokenize(expr)
            if (tokens.isEmpty()) {
                return EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
            }
            val parser = Parser(tokens, angleMode)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                return EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
            }
            if (result.isNaN() || result.isInfinite()) {
                return EvaluationResult.Error(CalcErrorType.DOMAIN_ERROR)
            }
            EvaluationResult.Success(result, formatNumber(result))
        } catch (_: DivisionByZeroException) {
            EvaluationResult.Error(CalcErrorType.DIVISION_BY_ZERO)
        } catch (_: DomainException) {
            EvaluationResult.Error(CalcErrorType.DOMAIN_ERROR)
        } catch (_: SyntaxException) {
            EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        }
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val snapped = if (kotlin.math.abs(value) < 1e-12) 0.0 else value
        if (snapped == 0.0) return "0"

        val absVal = kotlin.math.abs(snapped)
        return if (absVal >= 1e12 || absVal < 1e-9) {
            val bd = BigDecimal(snapped, MathContext(10, RoundingMode.HALF_UP))
            bd.stripTrailingZeros().toString()
        } else {
            val bd = BigDecimal.valueOf(snapped)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            if (plain == "-0") "0" else plain
        }
    }

    private fun tokenize(input: String): List<Token> {
        val normalized = input
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace(" ", "")

        val rawTokens = mutableListOf<Token>()
        var i = 0
        while (i < normalized.length) {
            val ch = normalized[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < normalized.length && (normalized[i].isDigit() || normalized[i] == '.')) {
                        if (normalized[i] == '.') dotCount++
                        i++
                    }
                    if (dotCount > 1) throw SyntaxException()
                    val numStr = normalized.substring(start, i)
                    if (numStr == ".") throw SyntaxException()
                    val num = numStr.toDoubleOrNull() ?: throw SyntaxException()
                    rawTokens.add(Token.Number(num))
                }
                ch == 'π' -> {
                    rawTokens.add(Token.Number(PI))
                    i++
                }
                ch == '²' -> {
                    rawTokens.add(Token.Square)
                    i++
                }
                ch == '³' -> {
                    rawTokens.add(Token.Cube)
                    i++
                }
                ch == '(' -> {
                    rawTokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    rawTokens.add(Token.RightParen)
                    i++
                }
                ch == '%' -> {
                    rawTokens.add(Token.Percent)
                    i++
                }
                ch == '!' -> {
                    rawTokens.add(Token.Factorial)
                    i++
                }
                ch in charArrayOf('+', '-', '*', '/', '^') -> {
                    rawTokens.add(Token.Operator(ch))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < normalized.length && normalized[i].isLetter()) {
                        i++
                    }
                    val word = normalized.substring(start, i).lowercase()
                    when (word) {
                        "pi" -> rawTokens.add(Token.Number(PI))
                        "e" -> rawTokens.add(Token.Number(kotlin.math.E))
                        "sin", "cos", "tan", "asin", "acos", "atan", "sqrt", "cbrt", "log", "ln" -> {
                            rawTokens.add(Token.Function(word))
                        }
                        else -> throw SyntaxException()
                    }
                }
                else -> throw SyntaxException()
            }
        }

        // Insert implicit multiplication where appropriate, e.g. 2(3), (2)(3), 2π, 2sin(30), 50%2
        val result = mutableListOf<Token>()
        for (idx in rawTokens.indices) {
            val current = rawTokens[idx]
            if (idx > 0) {
                val prev = rawTokens[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.RightParen ||
                    prev is Token.Percent ||
                    prev is Token.Factorial ||
                    prev is Token.Square ||
                    prev is Token.Cube
                val currStartsValue = current is Token.Number ||
                    current is Token.LeftParen ||
                    current is Token.Function
                if (prevEndsValue && currStartsValue) {
                    result.add(Token.Operator('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val next = peek()
                if (next is Token.Operator && (next.symbol == '+' || next.symbol == '-')) {
                    consume()
                    val right = parseTerm()
                    left = if (next.symbol == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val next = peek()
                if (next is Token.Operator && (next.symbol == '*' || next.symbol == '/')) {
                    consume()
                    val right = parseUnary()
                    if (next.symbol == '*') {
                        left *= right
                    } else {
                        if (right == 0.0) throw DivisionByZeroException()
                        left /= right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val next = peek()
            if (next is Token.Operator && (next.symbol == '+' || next.symbol == '-')) {
                consume()
                val value = parseUnary()
                return if (next.symbol == '-') -value else value
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val next = peek()
            if (next is Token.Operator && next.symbol == '^') {
                consume()
                // Right-associative: 2^3^2 = 2^(3^2), and supports negative exponents 2^-2
                val exponent = parseUnary()
                val res = base.pow(exponent)
                if (res.isNaN() || res.isInfinite()) throw DomainException()
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    is Token.Factorial -> {
                        consume()
                        value = factorial(value)
                    }
                    is Token.Square -> {
                        consume()
                        value *= value
                    }
                    is Token.Cube -> {
                        consume()
                        value = value * value * value
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw SyntaxException()
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.LeftParen -> {
                    consume()
                    val inside = parseExpression()
                    val close = peek()
                    if (close !is Token.RightParen) throw SyntaxException()
                    consume()
                    inside
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() is Token.LeftParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() !is Token.RightParen) throw SyntaxException()
                        consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> sin(toRadiansIfNeeded(arg))
                "cos" -> cos(toRadiansIfNeeded(arg))
                "tan" -> {
                    val rad = toRadiansIfNeeded(arg)
                    if (kotlin.math.abs(cos(rad)) < 1e-12) throw DomainException()
                    tan(rad)
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    fromRadiansIfNeeded(asin(arg))
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    fromRadiansIfNeeded(acos(arg))
                }
                "atan" -> fromRadiansIfNeeded(atan(arg))
                "sqrt" -> {
                    if (arg < 0.0) throw DomainException()
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "log" -> {
                    if (arg <= 0.0) throw DomainException()
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw DomainException()
                    ln(arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun toRadiansIfNeeded(value: Double): Double {
            return if (angleMode == AngleMode.DEG) value * PI / 180.0 else value
        }

        private fun fromRadiansIfNeeded(radians: Double): Double {
            return if (angleMode == AngleMode.DEG) radians * 180.0 / PI else radians
        }

        private fun factorial(value: Double): Double {
            if (value < 0.0 || value > 170.0) throw DomainException()
            val rounded = kotlin.math.round(value)
            if (kotlin.math.abs(value - rounded) > 1e-9) throw DomainException()
            val n = rounded.toInt()
            var acc = 1.0
            for (k in 2..n) {
                acc *= k
            }
            if (acc.isInfinite()) throw DomainException()
            return acc
        }
    }

    private class SyntaxException : RuntimeException()
    private class DivisionByZeroException : RuntimeException()
    private class DomainException : RuntimeException()
}

package com.example.keyboard

import java.text.DecimalFormat

/**
 * Safe recursive-descent arithmetic expression evaluator for the in-keyboard calculator.
 */
object CalcEvaluator {
    fun evaluate(raw: String): String? {
        val expr = raw
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
            .trim()
        if (expr.isEmpty()) return null
        return try {
            val parser = Parser(expr)
            val result = parser.parseExpression()
            if (parser.pos != expr.length || result.isNaN() || result.isInfinite()) {
                null
            } else {
                DecimalFormat("#.######").format(result)
            }
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val s: String) {
        var pos = 0

        private fun peek(): Char? = s.getOrNull(pos)
        private fun consume(): Char = s[pos++]

        fun parseExpression(): Double {
            var v = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> { consume(); v += parseTerm() }
                    '-' -> { consume(); v -= parseTerm() }
                    else -> return v
                }
            }
        }

        private fun parseTerm(): Double {
            var v = parseFactor()
            while (true) {
                when (peek()) {
                    '*' -> { consume(); v *= parseFactor() }
                    '/' -> {
                        consume()
                        val d = parseFactor()
                        if (d == 0.0) throw ArithmeticException("Division by zero")
                        v /= d
                    }
                    '%' -> {
                        consume()
                        v /= 100.0
                    }
                    else -> return v
                }
            }
        }

        private fun parseFactor(): Double {
            return when (peek()) {
                '+' -> { consume(); parseFactor() }
                '-' -> { consume(); -parseFactor() }
                '(' -> {
                    consume()
                    val v = parseExpression()
                    if (peek() == ')') consume()
                    v
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double {
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) {
                consume()
            }
            if (start == pos) throw IllegalArgumentException("Expected number")
            return s.substring(start, pos).toDouble()
        }
    }
}

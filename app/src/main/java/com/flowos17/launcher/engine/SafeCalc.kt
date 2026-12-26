package com.flowos17.launcher.engine

import kotlin.math.abs

/**
 * Zero-dependency, zero-eval recursive-descent math evaluator for Drawer global search.
 * Example: "25*4" -> "100", "(120+80)/4" -> "50". Completely safe against code injection.
 */
object SafeCalc {
    private val MATH_HINT = Regex("^[0-9.+\\-*/()\\s×÷]+$")

    fun evaluateIfMath(raw: String): String? {
        val expr = raw.trim().replace('×', '*').replace('÷', '/')
        if (expr.length < 3) return null
        if (!MATH_HINT.matches(expr)) return null
        if (!expr.any { it in "+-*/" }) return null
        return try {
            val result = Parser(expr).parse()
            if (!result.isFinite()) return null
            if (abs(result - result.toLong()) < 1e-9) {
                result.toLong().toString()
            } else {
                String.format("%.4f", result).trimEnd('0').trimEnd('.')
            }
        } catch (_: Throwable) {
            null
        }
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val v = parseExpr()
            skipWs()
            if (pos != s.length) throw IllegalArgumentException("Trailing input")
            return v
        }

        private fun skipWs() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        private fun parseExpr(): Double {
            var v = parseTerm()
            while (true) {
                skipWs()
                when {
                    eat('+') -> v += parseTerm()
                    eat('-') -> v -= parseTerm()
                    else -> return v
                }
            }
        }

        private fun parseTerm(): Double {
            var v = parseFactor()
            while (true) {
                skipWs()
                when {
                    eat('*') -> v *= parseFactor()
                    eat('/') -> {
                        val d = parseFactor()
                        if (abs(d) < 1e-12) throw ArithmeticException("div0")
                        v /= d
                    }
                    else -> return v
                }
            }
        }

        private fun parseFactor(): Double {
            skipWs()
            if (eat('+')) return parseFactor()
            if (eat('-')) return -parseFactor()
            if (eat('(')) {
                val v = parseExpr()
                skipWs()
                if (!eat(')')) throw IllegalArgumentException("Missing )")
                return v
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Expected number")
            return s.substring(start, pos).toDouble()
        }

        private fun eat(ch: Char): Boolean {
            if (pos < s.length && s[pos] == ch) {
                pos++
                return true
            }
            return false
        }
    }
}

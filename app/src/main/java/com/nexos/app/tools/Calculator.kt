package com.nexos.app.tools

object Calculator {
    fun evaluate(expression: String): String {
        val clean = expression.replace(" ", "")
        if (clean.isBlank()) return "0"
        if (!clean.matches(Regex("[0-9+\\-*/().]+"))) return "Error"
        return try {
            val parser = Parser(clean)
            val result = parser.parseExpression()
            if (!result.isFinite()) "Error" else {
                val rounded = kotlin.math.round(result * 1_000_000.0) / 1_000_000.0
                rounded.toString()
            }
        } catch (_: Throwable) {
            "Error"
        }
    }

    private class Parser(private val text: String) {
        private var index = 0
        private fun peek(): Char? = text.getOrNull(index)
        private fun take(): Char? = text.getOrNull(index++)

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                value = when (peek()) {
                    '+' -> { take(); value + parseTerm() }
                    '-' -> { take(); value - parseTerm() }
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                value = when (peek()) {
                    '*' -> { take(); value * parseFactor() }
                    '/' -> { take(); value / parseFactor() }
                    else -> return value
                }
            }
        }

        private fun parseFactor(): Double {
            return when (peek()) {
                '+' -> { take(); parseFactor() }
                '-' -> { take(); -parseFactor() }
                '(' -> {
                    take()
                    val value = parseExpression()
                    if (take() != ')') error("Missing )")
                    value
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double {
            val start = index
            while (peek()?.let { it.isDigit() || it == '.' } == true) take()
            if (start == index) error("Number expected")
            return text.substring(start, index).toDouble()
        }
    }
}

package com.example.math

import kotlin.math.*

enum class AngleMode {
    DEG, RAD, GRAD;

    fun toRadians(angle: Double): Double = when (this) {
        DEG -> angle * Math.PI / 180.0
        RAD -> angle
        GRAD -> angle * Math.PI / 200.0
    }

    fun fromRadians(rad: Double): Double = when (this) {
        DEG -> rad * 180.0 / Math.PI
        RAD -> rad
        GRAD -> rad * 200.0 / Math.PI
    }
}

object MathEvaluator {

    val CONSTANTS = mapOf(
        "π" to Math.PI,
        "pi" to Math.PI,
        "e" to Math.E,
        "φ" to 1.618033988749895,
        "phi" to 1.618033988749895,
        "c" to 299792458.0, // speed of light m/s
        "G" to 6.67430e-11 // gravitational constant
    )

    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEG,
        xValue: Double? = null
    ): Result<Double> {
        return try {
            val cleaned = preprocess(expression, xValue)
            if (cleaned.isBlank()) return Result.failure(IllegalArgumentException("Empty expression"))
            val tokens = tokenize(cleaned)
            val parser = Parser(tokens, angleMode)
            val result = parser.parseExpression()
            if (result.isNaN()) {
                Result.failure(ArithmeticException("Undefined / NaN result"))
            } else if (result.isInfinite()) {
                Result.failure(ArithmeticException("Infinity / Division by zero"))
            } else {
                Result.success(result)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun preprocess(expr: String, xValue: Double?): String {
        var s = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("π", "π")
            .replace("E", "e")

        // Replace x with xValue if provided
        if (xValue != null) {
            val xStr = if (xValue < 0) "($xValue)" else xValue.toString()
            // Replace 'x' when it's isolated or part of expression (not inside max, exp, etc.)
            val regex = Regex("(?<![a-zA-Z])x(?![a-zA-Z])")
            s = regex.replace(s, xStr)
        }

        return s
    }

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Identifier(val name: String) : Token()
        data class Operator(val op: Char) : Token()
        object LParen : Token()
        object RParen : Token()
        object Comma : Token()
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.' || expr[i] == 'E' || expr[i] == 'e')) {
                        // handle scientific notation like 1e5
                        if ((expr[i] == 'e' || expr[i] == 'E') && i + 1 < expr.length && (expr[i + 1] == '+' || expr[i + 1] == '-')) {
                            i += 2
                        } else {
                            i++
                        }
                    }
                    val numStr = expr.substring(start, i)
                    val num = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number: $numStr")
                    tokens.add(Token.Number(num))
                }
                c.isLetter() || c == 'π' || c == 'φ' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isLetter() || expr[i] == 'π' || expr[i] == 'φ' || expr[i].isDigit())) {
                        i++
                    }
                    val id = expr.substring(start, i)
                    tokens.add(Token.Identifier(id))
                }
                c == '(' -> {
                    // Check implicit multiplication e.g., 2(3) or (1+2)(3+4)
                    if (tokens.isNotEmpty()) {
                        val last = tokens.last()
                        if (last is Token.Number || last is Token.RParen || (last is Token.Identifier && last.name in CONSTANTS)) {
                            tokens.add(Token.Operator('*'))
                        }
                    }
                    tokens.add(Token.LParen)
                    i++
                }
                c == ')' -> {
                    tokens.add(Token.RParen)
                    i++
                }
                c == ',' -> {
                    tokens.add(Token.Comma)
                    i++
                }
                c in "+-*/^!%" -> {
                    tokens.add(Token.Operator(c))
                    i++
                }
                else -> throw IllegalArgumentException("Unexpected character: $c")
            }
        }

        // Insert implicit multiplication e.g., 2π -> 2*π, 3sin(x) -> 3*sin(x)
        val resultTokens = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val curr = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevIsOperand = prev is Token.Number || prev is Token.RParen || (prev is Token.Identifier && prev.name in CONSTANTS)
                val currIsOperandOrFunc = curr is Token.Number || (curr is Token.Identifier) || curr is Token.LParen
                if (prevIsOperand && currIsOperandOrFunc && curr !is Token.Operator && curr !is Token.RParen && curr !is Token.Comma) {
                    if (curr is Token.Identifier && curr.name in CONSTANTS) {
                        resultTokens.add(Token.Operator('*'))
                    } else if (curr is Token.Identifier && curr.name !in CONSTANTS) { // function like sin
                        resultTokens.add(Token.Operator('*'))
                    } else if (curr is Token.Number || curr is Token.LParen) {
                        resultTokens.add(Token.Operator('*'))
                    }
                }
            }
            resultTokens.add(curr)
        }

        return resultTokens
    }

    private class Parser(private val tokens: List<Token>, private val angleMode: AngleMode) {
        private var pos = 0

        private fun peek(): Token? = if (pos < tokens.size) tokens[pos] else null
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            val result = parseAdditive()
            if (pos < tokens.size) {
                throw IllegalArgumentException("Unexpected token: ${tokens[pos]}")
            }
            return result
        }

        private fun parseAdditive(): Double {
            var left = parseMultiplicative()
            while (true) {
                val token = peek()
                if (token is Token.Operator && (token.op == '+' || token.op == '-')) {
                    consume()
                    val right = parseMultiplicative()
                    left = if (token.op == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseMultiplicative(): Double {
            var left = parsePower()
            while (true) {
                val token = peek()
                if (token is Token.Operator && (token.op == '*' || token.op == '/' || token.op == '%')) {
                    consume()
                    val right = parsePower()
                    left = when (token.op) {
                        '*' -> left * right
                        '/' -> left / right
                        '%' -> left % right
                        else -> left
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parsePower(): Double {
            var left = parseUnary()
            val token = peek()
            if (token is Token.Operator && token.op == '^') {
                consume()
                val right = parsePower() // right associative
                left = left.pow(right)
            }
            return left
        }

        private fun parseUnary(): Double {
            val token = peek()
            if (token is Token.Operator && (token.op == '+' || token.op == '-')) {
                consume()
                val arg = parseUnary()
                val valRes = if (token.op == '-') -arg else arg
                return parsePostfix(valRes)
            }
            val primary = parsePrimary()
            return parsePostfix(primary)
        }

        private fun parsePostfix(initial: Double): Double {
            var valRes = initial
            while (true) {
                val token = peek()
                if (token is Token.Operator && token.op == '!') {
                    consume()
                    valRes = factorial(valRes)
                } else {
                    break
                }
            }
            return valRes
        }

        private fun factorial(n: Double): Double {
            if (n < 0) throw IllegalArgumentException("Factorial of negative number")
            if (n != floor(n)) {
                // Gamma function approximation or error
                return gamma(n + 1)
            }
            val intN = n.toLong()
            if (intN > 170) return Double.POSITIVE_INFINITY
            var res = 1.0
            for (i in 2..intN) res *= i
            return res
        }

        // Lanczos approximation for Gamma function
        private fun gamma(z: Double): Double {
            val p = doubleArrayOf(
                676.5203681218851,
                -1259.1392167224028,
                771.3234287776531,
                -176.61502916214059,
                12.507343278686905,
                -0.13857109526572012,
                9.984369578019571e-6,
                1.5056327351493116e-7
            )
            if (z < 0.5) return Math.PI / (sin(Math.PI * z) * gamma(1.0 - z))
            val z1 = z - 1.0
            var x = 0.99999999999980993
            for (i in p.indices) {
                x += p[i] / (z1 + i + 1)
            }
            val t = z1 + p.size - 0.5
            return sqrt(2 * Math.PI) * t.pow(z1 + 0.5) * exp(-t) * x
        }

        private fun parsePrimary(): Double {
            val token = consume()
            return when (token) {
                is Token.Number -> token.value
                is Token.Identifier -> {
                    val name = token.name.lowercase()
                    if (CONSTANTS.containsKey(name)) {
                        CONSTANTS[name]!!
                    } else {
                        // Function call
                        if (peek() !is Token.LParen) {
                            throw IllegalArgumentException("Expected '(' after function $name")
                        }
                        consume() // '('
                        val args = mutableListOf<Double>()
                        if (peek() !is Token.RParen) {
                            args.add(parseAdditive())
                            while (peek() is Token.Comma) {
                                consume() // ','
                                args.add(parseAdditive())
                            }
                        }
                        if (peek() !is Token.RParen) {
                            throw IllegalArgumentException("Expected ')' after function arguments")
                        }
                        consume() // ')'
                        evalFunction(name, args)
                    }
                }
                is Token.LParen -> {
                    val result = parseAdditive()
                    if (peek() !is Token.RParen) {
                        throw IllegalArgumentException("Missing closing parenthesis")
                    }
                    consume() // ')'
                    result
                }
                else -> throw IllegalArgumentException("Unexpected token in primary: $token")
            }
        }

        private fun evalFunction(name: String, args: List<Double>): Double {
            if (args.isEmpty()) throw IllegalArgumentException("Function $name requires arguments")
            val x = args[0]
            return when (name) {
                "sin" -> sin(angleMode.toRadians(x))
                "cos" -> cos(angleMode.toRadians(x))
                "tan" -> tan(angleMode.toRadians(x))
                "asin" -> angleMode.fromRadians(asin(x))
                "acos" -> angleMode.fromRadians(acos(x))
                "atan" -> angleMode.fromRadians(atan(x))
                "atan2" -> if (args.size >= 2) angleMode.fromRadians(atan2(args[0], args[1])) else throw IllegalArgumentException("atan2 requires 2 args")
                "sinh" -> sinh(x)
                "cosh" -> cosh(x)
                "tanh" -> tanh(x)
                "asinh" -> asinh(x)
                "acosh" -> acosh(x)
                "atanh" -> atanh(x)
                "sec" -> 1.0 / cos(angleMode.toRadians(x))
                "csc" -> 1.0 / sin(angleMode.toRadians(x))
                "cot" -> 1.0 / tan(angleMode.toRadians(x))
                "ln" -> log(x, Math.E)
                "log", "log10" -> log10(x)
                "log2" -> log2(x)
                "sqrt" -> sqrt(x)
                "cbrt" -> cbrt(x)
                "abs" -> abs(x)
                "exp" -> exp(x)
                "floor" -> floor(x)
                "ceil" -> ceil(x)
                "round" -> round(x)
                "rad" -> Math.toRadians(x)
                "deg" -> Math.toDegrees(x)
                "min" -> if (args.size >= 2) min(args[0], args[1]) else x
                "max" -> if (args.size >= 2) max(args[0], args[1]) else x
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }
    }

    fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error: NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        if (abs(value - round(value)) < 1e-12) {
            return String.format("%.0f", value)
        }
        if (abs(value) >= 1e11 || (abs(value) < 1e-6 && value != 0.0)) {
            return String.format("%.8e", value)
                .replace("e+", "E")
                .replace("e-", "E-")
        }
        val formatted = String.format("%.10f", value).trimEnd('0').trimEnd('.')
        return if (formatted == "-0") "0" else formatted
    }
}

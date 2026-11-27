package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*
import kotlin.random.Random

class CalcException(message: String) : Exception(message)

private fun err(msg: String = "Math ERROR"): Nothing = throw CalcException(msg)

private sealed class Tok {
    data class Num(val v: Double) : Tok()
    data class Op(val s: String) : Tok()
    data class Func(val name: String) : Tok()
    data class Post(val s: String) : Tok()
    data class Var(val name: String) : Tok()
    data class Const(val name: String) : Tok()
    object Caret : Tok()
    object LP : Tok()
    object RP : Tok()
    object Arrow : Tok()
}

private val WORDS = listOf(
    "asin", "acos", "atan", "sin", "cos", "tan", "ln", "log", "abs",
    "ANS", "Ran#", "nPr", "nCr", "GCD", "LCM", "mod"
)
private val INFIX = setOf("mod", "nPr", "nCr", "GCD", "LCM")
private const val VAR_NAMES = "ABCDEFXYM"

// Bộ tính toán kiểu Casio: đúng thứ tự ưu tiên, nhân ngầm, biến, ANS, nhiều hàm
class CasioEngine {
    var ans: Double = 0.0
    val vars = mutableMapOf<String, Double>()

    fun evaluate(input: String, s: CalcSettings): Double {
        val toks = tokenize(input)
        if (toks.isEmpty()) return 0.0
        val parser = Parser(toks, s.angle, ans, vars)
        val v = parser.parseAll()
        if (v.isNaN() || v.isInfinite()) err()
        parser.assign?.let { vars[it] = v }
        return v
    }

    private fun tokenize(s: String): List<Tok> {
        val out = mutableListOf<Tok>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c.isWhitespace()) { i++; continue }
            if (c.isDigit() || c == '.') {
                val st = i
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                out.add(Tok.Num(s.substring(st, i).toDoubleOrNull() ?: err("Syntax ERROR")))
                continue
            }
            val word = WORDS.firstOrNull { s.startsWith(it, i) }
            if (word != null) {
                i += word.length
                out.add(
                    when (word) {
                        "ANS" -> Tok.Const("ANS")
                        "Ran#" -> Tok.Func("ran")
                        in INFIX -> Tok.Op(word)
                        else -> Tok.Func(word)
                    }
                )
                continue
            }
            when (c) {
                '(' -> out.add(Tok.LP)
                ')' -> out.add(Tok.RP)
                '+' -> out.add(Tok.Op("+"))
                '-', '−' -> out.add(Tok.Op("-"))
                '*', '×' -> out.add(Tok.Op("*"))
                '/', '÷' -> out.add(Tok.Op("/"))
                '^' -> out.add(Tok.Caret)
                '!', '²', '³', '%' -> out.add(Tok.Post(c.toString()))
                '⁻' -> {
                    if (i + 1 < s.length && s[i + 1] == '¹') i++
                    out.add(Tok.Post("⁻¹"))
                }
                '√' -> out.add(Tok.Func("sqrt"))
                '∛' -> out.add(Tok.Func("cbrt"))
                'π' -> out.add(Tok.Const("π"))
                'e' -> out.add(Tok.Const("e"))
                '→' -> out.add(Tok.Arrow)
                in VAR_NAMES -> out.add(Tok.Var(c.toString()))
                else -> err("Syntax ERROR")
            }
            i++
        }
        return out
    }
}

// Cú pháp: + - < × ÷ mod nPr nCr GCD LCM < dấu âm < lũy thừa (kết hợp phải) < hậu tố
private class Parser(
    private val t: List<Tok>,
    private val angle: AngleUnit,
    private val ans: Double,
    private val vars: Map<String, Double>
) {
    private var p = 0
    var assign: String? = null

    private fun peek(): Tok? = t.getOrNull(p)

    fun parseAll(): Double {
        val v = expr()
        if (peek() == Tok.Arrow) {
            p++
            val target = peek() as? Tok.Var ?: err("Syntax ERROR")
            p++
            assign = target.name
        }
        if (p < t.size) err("Syntax ERROR")
        return v
    }

    private fun expr(): Double {
        var v = term()
        while (true) {
            val k = peek()
            if (k is Tok.Op && (k.s == "+" || k.s == "-")) {
                p++
                val r = term()
                v = if (k.s == "+") v + r else v - r
            } else return v
        }
    }

    private fun term(): Double {
        var v = unary()
        while (true) {
            val k = peek() ?: return v
            v = when {
                k is Tok.Op && k.s == "*" -> { p++; v * unary() }
                k is Tok.Op && k.s == "/" -> {
                    p++
                    val r = unary()
                    if (r == 0.0) err()
                    v / r
                }
                k is Tok.Op && k.s in INFIX -> { p++; infix(k.s, v, unary()) }
                startsPrimary(k) -> v * unary()
                else -> return v
            }
        }
    }

    private fun unary(): Double {
        val k = peek()
        if (k is Tok.Op && k.s == "-") { p++; return -unary() }
        if (k is Tok.Op && k.s == "+") { p++; return unary() }
        return power()
    }

    private fun power(): Double {
        val base = postfix()
        if (peek() == Tok.Caret) {
            p++
            return checkPow(base, unary())
        }
        return base
    }

    private fun postfix(): Double {
        var v = primary()
        while (true) {
            val k = peek() as? Tok.Post ?: return v
            p++
            v = when (k.s) {
                "!" -> {
                    val n = intArg(v)
                    var r = 1.0
                    for (i in 2..n) r *= i
                    r
                }
                "²" -> v * v
                "³" -> v * v * v
                "⁻¹" -> { if (v == 0.0) err(); 1 / v }
                "%" -> v / 100
                else -> err("Syntax ERROR")
            }
        }
    }

    private fun primary(): Double {
        val k = peek() ?: err("Syntax ERROR")
        return when (k) {
            is Tok.Num -> { p++; k.v }
            is Tok.Const -> {
                p++
                when (k.name) {
                    "π" -> PI
                    "e" -> E
                    else -> ans
                }
            }
            is Tok.Var -> { p++; vars[k.name] ?: 0.0 }
            Tok.LP -> { p++; val v = expr(); closeParen(); v }
            is Tok.Func -> {
                p++
                if (k.name == "ran") Random.nextDouble() else applyFunc(k.name, argument())
            }
            else -> err("Syntax ERROR")
        }
    }

    private fun argument(): Double {
        if (peek() == Tok.LP) {
            p++
            val v = expr()
            closeParen()
            return v
        }
        return unary()
    }

    private fun closeParen() {
        val k = peek()
        if (k == Tok.RP) p++
        else if (k != null) err("Syntax ERROR")
        // Thiếu ngoặc đóng ở cuối biểu thức thì tự đóng, giống máy thật
    }

    private fun startsPrimary(k: Tok): Boolean =
        k is Tok.Num || k is Tok.Const || k is Tok.Func || k is Tok.Var || k == Tok.LP

    private fun checkPow(b: Double, e: Double): Double {
        val r = b.pow(e)
        if (r.isNaN() || r.isInfinite()) err()
        return r
    }

    private fun intArg(x: Double): Int {
        if (x != floor(x) || x < 0 || x > 170) err()
        return x.toInt()
    }

    private fun infix(op: String, a: Double, b: Double): Double = when (op) {
        "mod" -> {
            if (b == 0.0) err()
            a - b * floor(a / b)
        }
        "nPr" -> {
            val n = intArg(a)
            val r = intArg(b)
            if (r > n) err()
            var res = 1.0
            for (i in 0 until r) res *= (n - i)
            res
        }
        "nCr" -> {
            val n = intArg(a)
            val r = intArg(b)
            if (r > n) err()
            var res = 1.0
            for (i in 0 until r) res = res * (n - i) / (i + 1)
            round(res)
        }
        "GCD" -> gcdOf(a, b)
        "LCM" -> {
            val g = gcdOf(a, b)
            if (g == 0.0) 0.0 else abs(a * b) / g
        }
        else -> err("Syntax ERROR")
    }

    private fun gcdOf(a: Double, b: Double): Double {
        var x = abs(a).toLong()
        var y = abs(b).toLong()
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return x.toDouble()
    }

    private fun applyFunc(name: String, x: Double): Double {
        fun toRad(v: Double) = when (angle) {
            AngleUnit.DEG -> v * PI / 180
            AngleUnit.GRAD -> v * PI / 200
            AngleUnit.RAD -> v
        }
        fun fromRad(v: Double) = when (angle) {
            AngleUnit.DEG -> v * 180 / PI
            AngleUnit.GRAD -> v * 200 / PI
            AngleUnit.RAD -> v
        }
        fun clean(v: Double) = if (abs(v) < 1e-12) 0.0 else v
        return when (name) {
            "sin" -> clean(sin(toRad(x)))
            "cos" -> clean(cos(toRad(x)))
            "tan" -> {
                val r = toRad(x)
                if (abs(cos(r)) < 1e-12) err()
                clean(tan(r))
            }
            "asin" -> {
                if (abs(x) > 1) err()
                fromRad(asin(x))
            }
            "acos" -> {
                if (abs(x) > 1) err()
                fromRad(acos(x))
            }
            "atan" -> fromRad(atan(x))
            "ln" -> {
                if (x <= 0) err()
                ln(x)
            }
            "log" -> {
                if (x <= 0) err()
                log10(x)
            }
            "sqrt" -> {
                if (x < 0) err()
                sqrt(x)
            }
            "cbrt" -> cbrt(x)
            "abs" -> abs(x)
            else -> err("Syntax ERROR")
        }
    }
}

// Định dạng kết quả theo cài đặt Norm / Fix / Sci
fun formatValue(v: Double, s: CalcSettings): String {
    if (v == 0.0) return "0"
    return when (s.format) {
        DisplayFormat.NORM -> {
            val bd = BigDecimal(v).round(MathContext(10)).stripTrailingZeros()
            val a = bd.abs().toDouble()
            if (a >= 1e10 || a < 1e-9) sciText(bd, null) else bd.toPlainString()
        }
        DisplayFormat.FIX -> BigDecimal(v).setScale(s.digits.coerceIn(0, 9), RoundingMode.HALF_UP).toPlainString()
        DisplayFormat.SCI -> {
            val d = s.digits.coerceIn(1, 9)
            sciText(BigDecimal(v).round(MathContext(d + 1)), d)
        }
    }
}

fun formatResult(v: Double): String = formatValue(v, CalcSettings(format = DisplayFormat.NORM))

private fun sciText(bd: BigDecimal, mantDigits: Int?): String {
    val exp = bd.precision() - bd.scale() - 1
    val moved = bd.movePointLeft(exp)
    val mant = if (mantDigits == null) moved.stripTrailingZeros().toPlainString()
    else moved.setScale(mantDigits, RoundingMode.HALF_UP).toPlainString()
    return "${mant}E${if (exp >= 0) "+" else ""}$exp"
}

package com.example.calculator

// ===== Nguyên tử khối (g/mol) cho các nguyên tố thường gặp =====
val ATOMIC_MASS: Map<String, Double> = mapOf(
    "H" to 1.008, "He" to 4.0026, "Li" to 6.94, "Be" to 9.0122, "B" to 10.81, "C" to 12.011,
    "N" to 14.007, "O" to 15.999, "F" to 18.998, "Ne" to 20.180, "Na" to 22.990, "Mg" to 24.305,
    "Al" to 26.982, "Si" to 28.085, "P" to 30.974, "S" to 32.06, "Cl" to 35.45, "Ar" to 39.948,
    "K" to 39.098, "Ca" to 40.078, "Cr" to 51.996, "Mn" to 54.938, "Fe" to 55.845, "Co" to 58.933,
    "Ni" to 58.693, "Cu" to 63.546, "Zn" to 65.38, "Br" to 79.904, "Ag" to 107.87, "Sn" to 118.71,
    "I" to 126.90, "Ba" to 137.33, "Au" to 196.97, "Hg" to 200.59, "Pb" to 207.2
)

// Phân tích công thức hóa học, hỗ trợ ngoặc: Ca(OH)2
fun parseFormula(f: String): Map<String, Int> {
    if (f.isBlank()) throw CalcException("Nhập công thức")
    var i = 0
    fun num(): Int {
        val st = i
        while (i < f.length && f[i].isDigit()) i++
        return if (i > st) f.substring(st, i).toInt() else 1
    }
    fun group(): MutableMap<String, Int> {
        val c = mutableMapOf<String, Int>()
        while (i < f.length && f[i] != ')') {
            if (f[i] == '(') {
                i++
                val g = group()
                i++
                val n = num()
                for ((e, k) in g) c[e] = (c[e] ?: 0) + k * n
            } else {
                if (!f[i].isUpperCase()) throw CalcException("Công thức không hợp lệ")
                val st = i
                i++
                if (i < f.length && f[i].isLowerCase()) i++
                val e = f.substring(st, i)
                if (!ATOMIC_MASS.containsKey(e)) throw CalcException("Không biết nguyên tố $e")
                val n = num()
                c[e] = (c[e] ?: 0) + n
            }
        }
        return c
    }
    val r = group()
    if (i < f.length) throw CalcException("Công thức không hợp lệ")
    return r
}

fun molarMass(f: String): Double =
    parseFormula(f).entries.sumOf { (e, n) -> ATOMIC_MASS.getValue(e) * n }

// Cân bằng phương trình bằng cách thử hệ số nhỏ dần
fun balanceEquation(eq: String): String {
    val parts = eq.split("=")
    if (parts.size != 2) throw CalcException("Nhập dạng: H2 + O2 = H2O")
    val left = parts[0].split("+").map { it.trim() }.filter { it.isNotEmpty() }
    val right = parts[1].split("+").map { it.trim() }.filter { it.isNotEmpty() }
    if (left.isEmpty() || right.isEmpty()) throw CalcException("Thiếu chất tham gia hoặc sản phẩm")
    val all = left + right
    val sign = IntArray(all.size) { if (it < left.size) 1 else -1 }
    val parsed = all.map { parseFormula(it) }
    val els = parsed.flatMap { it.keys }.toSet()
    val n = all.size
    val coef = IntArray(n) { 1 }

    fun ok(): Boolean = els.all { e ->
        (0 until n).sumOf { i -> sign[i] * coef[i] * (parsed[i][e] ?: 0) } == 0
    }
    fun search(i: Int, maxc: Int): Boolean {
        if (i == n) return ok()
        for (c in 1..maxc) {
            coef[i] = c
            if (search(i + 1, maxc)) return true
        }
        return false
    }
    var found = false
    for (maxc in 1..8) {
        if (search(0, maxc)) { found = true; break }
    }
    if (!found) throw CalcException("Không cân bằng được phương trình này")
    fun show(f: String, c: Int) = (if (c > 1) "$c" else "") + f
    return left.mapIndexed { i, f -> show(f, coef[i]) }.joinToString(" + ") +
        " = " +
        right.mapIndexed { i, f -> show(f, coef[left.size + i]) }.joinToString(" + ")
}

val COMPOUNDS: List<Pair<String, String>> = listOf(
    "Nước" to "H2O", "Muối ăn" to "NaCl", "Cacbon đioxit" to "CO2", "Amoniac" to "NH3",
    "Metan" to "CH4", "Etanol" to "C2H5OH", "Glucozơ" to "C6H12O6", "Axit sunfuric" to "H2SO4",
    "Axit clohidric" to "HCl", "Natri hiđroxit" to "NaOH", "Canxi cacbonat" to "CaCO3",
    "Kali pemanganat" to "KMnO4", "Caffeine" to "C8H10N4O2", "Ozon" to "O3",
    "Axit axetic" to "CH3COOH", "Sắt(III) oxit" to "Fe2O3", "Đồng(II) sunfat" to "CuSO4",
    "Nhôm oxit" to "Al2O3", "Natri cacbonat" to "Na2CO3", "Bạc nitrat" to "AgNO3"
)

// ===== Đổi đơn vị =====
val UNIT_GROUPS: Map<String, Map<String, Double>> = linkedMapOf(
    "Độ dài" to mapOf("m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mm" to 0.001, "mi" to 1609.344, "ft" to 0.3048, "in" to 0.0254, "yd" to 0.9144),
    "Khối lượng" to mapOf("kg" to 1.0, "g" to 0.001, "mg" to 0.000001, "tấn" to 1000.0, "lb" to 0.45359237, "oz" to 0.0283495231),
    "Diện tích" to mapOf("m²" to 1.0, "km²" to 1000000.0, "cm²" to 0.0001, "ha" to 10000.0, "acre" to 4046.8564224, "ft²" to 0.09290304),
    "Thể tích" to mapOf("l" to 1.0, "ml" to 0.001, "m³" to 1000.0, "gal" to 3.785411784, "cup" to 0.2365882365),
    "Tốc độ" to mapOf("m/s" to 1.0, "km/h" to 1.0 / 3.6, "mph" to 0.44704, "knot" to 0.514444),
    "Nhiệt độ" to mapOf("°C" to 1.0, "°F" to 1.0, "K" to 1.0)
)

fun convertUnit(v: Double, from: String, to: String, group: String): Double {
    if (group == "Nhiệt độ") {
        val c = when (from) {
            "°F" -> (v - 32) * 5 / 9
            "K" -> v - 273.15
            else -> v
        }
        return when (to) {
            "°F" -> c * 9 / 5 + 32
            "K" -> c + 273.15
            else -> c
        }
    }
    val u = UNIT_GROUPS.getValue(group)
    return v * u.getValue(from) / u.getValue(to)
}

// ===== Công thức =====
val FORMULAS: Map<String, List<Pair<String, String>>> = mapOf(
    "math" to listOf(
        "Diện tích hình tròn" to "S = π·r²",
        "Chu vi hình tròn" to "C = 2π·r",
        "Thể tích hình cầu" to "V = (4/3)·π·r³",
        "Định lý Pytago" to "a² + b² = c²",
        "Nghiệm phương trình bậc hai" to "x = (−b ± √(b² − 4ac)) / 2a",
        "Công thức Heron" to "S = √(p(p−a)(p−b)(p−c)), p = (a+b+c)/2",
        "Lãi kép" to "A = P(1 + r)ⁿ",
        "Tổng cấp số cộng" to "Sₙ = n(u₁ + uₙ)/2",
        "Đạo hàm của xⁿ" to "(xⁿ)′ = n·xⁿ⁻¹",
        "Tích phân của xⁿ" to "∫xⁿ dx = xⁿ⁺¹/(n+1) + C",
        "Đẳng thức lượng giác" to "sin²x + cos²x = 1"
    ),
    "phys" to listOf(
        "Định luật II Newton" to "F = m·a",
        "Vận tốc" to "v = s / t",
        "Động năng" to "Wđ = ½·m·v²",
        "Thế năng trọng trường" to "Wt = m·g·h",
        "Công suất" to "P = F·v",
        "Định luật Ohm" to "U = I·R",
        "Công suất điện" to "P = U·I",
        "Lực hấp dẫn" to "F = G·m₁·m₂ / r²",
        "Phương trình khí lý tưởng" to "PV = nRT",
        "Hệ thức Einstein" to "E = m·c²"
    )
)

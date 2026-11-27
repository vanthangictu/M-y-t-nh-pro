package com.example.calculator

import androidx.compose.ui.graphics.Color

// kind: 0 số, 1 phép tính, 2 hàm, 3 điều khiển, 4 bằng, 5 xóa, 6 SHIFT/ALPHA
data class CKey(
    val label: String,
    val text: String = label,
    val shiftLabel: String? = null,
    val shiftText: String? = null,
    val alphaLabel: String? = null,
    val alphaText: String? = null,
    val action: String? = null,
    val kind: Int = 0
)

val CASIO_ROWS: List<List<CKey>> = listOf(
    listOf(
        CKey("SHIFT", action = "SHIFT", kind = 6),
        CKey("ALPHA", action = "ALPHA", kind = 6),
        CKey("◀", action = "LEFT", kind = 3),
        CKey("▶", action = "RIGHT", kind = 3),
        CKey("MODE", action = "MODE", kind = 3)
    ),
    listOf(
        CKey("x⁻¹", "⁻¹", shiftLabel = "x!", shiftText = "!", kind = 2),
        CKey("√", "√(", shiftLabel = "∛", shiftText = "∛(", kind = 2),
        CKey("x²", "²", shiftLabel = "x³", shiftText = "³", kind = 2),
        CKey("xʸ", "^", kind = 2),
        CKey("log", "log(", shiftLabel = "10ˣ", shiftText = "10^", kind = 2)
    ),
    listOf(
        CKey("ln", "ln(", shiftLabel = "eˣ", shiftText = "e^", kind = 2),
        CKey("(-)", "(-", alphaLabel = "A", alphaText = "A", kind = 2),
        CKey("(", "(", alphaLabel = "B", alphaText = "B", kind = 2),
        CKey(")", ")", alphaLabel = "C", alphaText = "C", kind = 2),
        CKey("sin", "sin(", shiftLabel = "sin⁻¹", shiftText = "asin(", alphaLabel = "D", alphaText = "D", kind = 2)
    ),
    listOf(
        CKey("cos", "cos(", shiftLabel = "cos⁻¹", shiftText = "acos(", alphaLabel = "E", alphaText = "E", kind = 2),
        CKey("tan", "tan(", shiftLabel = "tan⁻¹", shiftText = "atan(", alphaLabel = "F", alphaText = "F", kind = 2),
        CKey("%", "%", shiftLabel = "mod", shiftText = "mod", alphaLabel = "X", alphaText = "X", kind = 2),
        CKey("|x|", "abs(", shiftLabel = "Ran#", shiftText = "Ran#", alphaLabel = "Y", alphaText = "Y", kind = 2),
        CKey("STO", "→", alphaLabel = "M", alphaText = "M", kind = 2)
    ),
    listOf(
        CKey("7", shiftLabel = "nPr", shiftText = "nPr"),
        CKey("8", shiftLabel = "nCr", shiftText = "nCr"),
        CKey("9"),
        CKey("DEL", action = "DEL", kind = 5),
        CKey("AC", action = "AC", kind = 5)
    ),
    listOf(
        CKey("4", shiftLabel = "GCD", shiftText = "GCD"),
        CKey("5", shiftLabel = "LCM", shiftText = "LCM"),
        CKey("6"),
        CKey("×", "×", kind = 1),
        CKey("÷", "÷", kind = 1)
    ),
    listOf(
        CKey("1"), CKey("2"), CKey("3"),
        CKey("+", "+", kind = 1),
        CKey("−", "−", kind = 1)
    ),
    listOf(
        CKey("0"), CKey("."),
        CKey("Exp", "×10^", shiftLabel = "π", shiftText = "π", kind = 2),
        CKey("Ans", "ANS", shiftLabel = "e", shiftText = "e", kind = 2),
        CKey("=", action = "EQ", kind = 4)
    )
)

// Bàn phím đơn giản
val SIMPLE_ROWS: List<List<String>> = listOf(
    listOf("sin", "cos", "tan", "(", ")"),
    listOf("x²", "xʸ", "√", "log", "ln"),
    listOf("7", "8", "9", "DEL", "AC"),
    listOf("4", "5", "6", "×", "÷"),
    listOf("1", "2", "3", "+", "−"),
    listOf("0", ".", "π", "Ans", "=")
)

val ALL_KEYS: List<CKey> = CASIO_ROWS.flatten() + CKey("π", "π", kind = 2)

val THEME_NAMES: List<Pair<String, String>> = listOf(
    "dark" to "Tối",
    "light" to "Sáng",
    "ocean" to "Xanh biển",
    "violet" to "Tím"
)

data class CasioColors(
    val bg: Color,
    val display: Color,
    val lcdText: Color,
    val text: Color,
    val sub: Color,
    val card: Color,
    val accent: Color,
    val keyNum: Color,
    val keyFn: Color,
    val keyOp: Color,
    val keyDel: Color,
    val keyEq: Color,
    val ctlShift: Color,
    val ctlAlpha: Color,
    val shiftLabel: Color,
    val alphaLabel: Color,
    val error: Color
)

fun casioColors(theme: String): CasioColors = when (theme) {
    "light" -> CasioColors(
        bg = Color(0xFFE9ECF0), display = Color(0xFFCFE3E2), lcdText = Color(0xFF111111),
        text = Color(0xFF1B1F24), sub = Color(0xFF5F6B76), card = Color(0xFFFFFFFF), accent = Color(0xFF9C7BE8),
        keyNum = Color(0xFFFFFFFF), keyFn = Color(0xFFDDE2E8), keyOp = Color(0xFFCDD6E0),
        keyDel = Color(0xFFE8925A), keyEq = Color(0xFFDDE2E8),
        ctlShift = Color(0xFFFFC61A), ctlAlpha = Color(0xFF8E6CF0),
        shiftLabel = Color(0xFFB7791F), alphaLabel = Color(0xFF7C5CD6), error = Color(0xFFC62828)
    )
    "ocean" -> CasioColors(
        bg = Color(0xFF0B1F33), display = Color(0xFFD6F0FF), lcdText = Color(0xFF0B1F33),
        text = Color(0xFFE6F4FF), sub = Color(0xFF8FB3CC), card = Color(0xFF122B42), accent = Color(0xFF4FC3F7),
        keyNum = Color(0xFF163550), keyFn = Color(0xFF1E4666), keyOp = Color(0xFF1A3F5C),
        keyDel = Color(0xFFFF8A65), keyEq = Color(0xFF1E4666),
        ctlShift = Color(0xFF4FC3F7), ctlAlpha = Color(0xFF8E6CF0),
        shiftLabel = Color(0xFF4FC3F7), alphaLabel = Color(0xFF80D8FF), error = Color(0xFFFF8A80)
    )
    "violet" -> CasioColors(
        bg = Color(0xFF1B1426), display = Color(0xFFE9DDFF), lcdText = Color(0xFF1B1426),
        text = Color(0xFFF3EEFF), sub = Color(0xFFB3A4CC), card = Color(0xFF241B33), accent = Color(0xFFB388FF),
        keyNum = Color(0xFF2E2140), keyFn = Color(0xFF3D2D58), keyOp = Color(0xFF372A50),
        keyDel = Color(0xFFFF7A9C), keyEq = Color(0xFF3D2D58),
        ctlShift = Color(0xFFFFC61A), ctlAlpha = Color(0xFF8E6CF0),
        shiftLabel = Color(0xFFFFC61A), alphaLabel = Color(0xFFD1B3FF), error = Color(0xFFFF8A80)
    )
    else -> CasioColors(
        bg = Color(0xFF14171C), display = Color(0xFFCFE3E2), lcdText = Color(0xFF111111),
        text = Color(0xFFE8ECEF), sub = Color(0xFF9AA4AE), card = Color(0xFF1E2328), accent = Color(0xFFB388FF),
        keyNum = Color(0xFF262B32), keyFn = Color(0xFF353B44), keyOp = Color(0xFF2F3A48),
        keyDel = Color(0xFFE8925A), keyEq = Color(0xFF353B44),
        ctlShift = Color(0xFFFFC61A), ctlAlpha = Color(0xFF8E6CF0),
        shiftLabel = Color(0xFFFFC61A), alphaLabel = Color(0xFFA98BFA), error = Color(0xFFFF8A80)
    )
}

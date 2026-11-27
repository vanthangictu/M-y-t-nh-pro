package com.example.calculator

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI

class CasioEngineTest {

    private val deg = CalcSettings(angle = AngleUnit.DEG)
    private val rad = CalcSettings(angle = AngleUnit.RAD)

    private fun ev(s: String, st: CalcSettings = deg) = CasioEngine().evaluate(s, st)

    @Test fun precedence() = assertEquals(14.0, ev("2+3×4"), 1e-9)
    @Test fun parentheses() = assertEquals(20.0, ev("(2+3)×4"), 1e-9)
    @Test fun unaryMinusBindsLooser() = assertEquals(-4.0, ev("-2^2"), 1e-9)
    @Test fun rightAssociativePower() = assertEquals(512.0, ev("2^3^2"), 1e-9)
    @Test fun sinDegrees() = assertEquals(0.5, ev("sin(30)"), 1e-9)
    @Test fun sinRadians() = assertEquals(0.5, ev("sin(π/6)", rad), 1e-9)
    @Test fun tanDegrees() = assertEquals(1.0, ev("tan(45)"), 1e-9)
    @Test fun squareAndCubeRoot() {
        assertEquals(4.0, ev("√(16)"), 1e-9)
        assertEquals(3.0, ev("∛(27)"), 1e-9)
    }
    @Test fun factorial() = assertEquals(120.0, ev("5!"), 1e-9)
    @Test fun reciprocal() = assertEquals(0.25, ev("4⁻¹"), 1e-9)
    @Test fun percent() = assertEquals(0.5, ev("50%"), 1e-9)
    @Test fun logAndLn() {
        assertEquals(3.0, ev("log(1000)"), 1e-9)
        assertEquals(1.0, ev("ln(e)"), 1e-9)
    }
    @Test fun implicitMultiply() = assertEquals(2 * PI, ev("2π"), 1e-9)
    @Test fun permutationAndCombination() {
        assertEquals(60.0, ev("5nPr3"), 1e-9)
        assertEquals(10.0, ev("5nCr2"), 1e-9)
    }
    @Test fun gcdLcmMod() {
        assertEquals(4.0, ev("12GCD8"), 1e-9)
        assertEquals(24.0, ev("12LCM8"), 1e-9)
        assertEquals(2.0, ev("17mod5"), 1e-9)
    }
    @Test fun ansAndVariables() {
        val e = CasioEngine()
        e.ans = 5.0
        assertEquals(7.0, e.evaluate("ANS+2", deg), 1e-9)
        e.evaluate("3+4→A", deg)
        assertEquals(14.0, e.evaluate("A×2", deg), 1e-9)
    }
    @Test fun autoCloseParenthesis() = assertEquals(9.0, ev("(4+5"), 1e-9)
    @Test fun divisionByZero() {
        try {
            ev("1÷0")
            fail("phải báo lỗi")
        } catch (e: CalcException) {
            assertEquals("Math ERROR", e.message)
        }
    }
    @Test fun formatting() {
        assertEquals("0", formatResult(0.0))
        assertEquals("0.3333333333", formatResult(1.0 / 3))
        assertEquals("1.5E+12", formatResult(1.5e12))
        assertEquals("3.14", formatValue(PI, CalcSettings(format = DisplayFormat.FIX, digits = 2)))
    }
}

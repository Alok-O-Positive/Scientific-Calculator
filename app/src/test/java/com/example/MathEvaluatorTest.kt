package com.example

import com.example.math.AngleMode
import com.example.math.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEvaluatorTest {

    @Test
    fun testBasicArithmetic() {
        val res = MathEvaluator.evaluate("2 + 3 * 4")
        assertTrue(res.isSuccess)
        assertEquals(14.0, res.getOrThrow(), 1e-9)
    }

    @Test
    fun testTrigonometryDegrees() {
        val res = MathEvaluator.evaluate("sin(30)", AngleMode.DEG)
        assertTrue(res.isSuccess)
        assertEquals(0.5, res.getOrThrow(), 1e-9)
    }

    @Test
    fun testTrigonometryRadians() {
        val res = MathEvaluator.evaluate("sin(π/6)", AngleMode.RAD)
        assertTrue(res.isSuccess)
        assertEquals(0.5, res.getOrThrow(), 1e-9)
    }

    @Test
    fun testFactorial() {
        val res = MathEvaluator.evaluate("5!")
        assertTrue(res.isSuccess)
        assertEquals(120.0, res.getOrThrow(), 1e-9)
    }

    @Test
    fun testLogAndPower() {
        val res = MathEvaluator.evaluate("2^3 + log(100)")
        assertTrue(res.isSuccess)
        assertEquals(10.0, res.getOrThrow(), 1e-9)
    }

    @Test
    fun testVariableEvaluation() {
        val res = MathEvaluator.evaluate("x^2 - 4", AngleMode.RAD, xValue = 3.0)
        assertTrue(res.isSuccess)
        assertEquals(5.0, res.getOrThrow(), 1e-9)
    }
}

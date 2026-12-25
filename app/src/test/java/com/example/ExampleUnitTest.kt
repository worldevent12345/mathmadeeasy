package com.example

import com.example.engine.MathEngine
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testLinearEquationSolver() {
        val result = MathEngine.solveLinearEquation("2x + 5 = 15")
        assertNotNull("Should solve 2x + 5 = 15", result)
        assertEquals("x = 5", result!!.finalAnswer)
        assertTrue(result.isVerified)
    }

    @Test
    fun testQuadraticEquationSolver() {
        // x² - 5x + 6 = 0 -> roots 2 and 3
        val result = MathEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertTrue("Final answer should contain 3", result.finalAnswer.contains("3"))
        assertTrue("Final answer should contain 2", result.finalAnswer.contains("2"))
        assertTrue(result.isVerified)
    }

    @Test
    fun testRightTrianglePythagoras() {
        val result = MathEngine.solveRightTriangle(6.0, 8.0, null)
        assertTrue("Hypotenuse should be 10", result.finalAnswer.contains("10"))
        assertTrue("Area should be 24", result.finalAnswer.contains("24"))
        assertTrue(result.isVerified)
    }

    @Test
    fun testPercentageCalculation() {
        val result = MathEngine.calculatePercentage(25.0, 800.0)
        assertEquals("200", result.finalAnswer)
        assertTrue(result.isVerified)
    }

    @Test
    fun testFractionsArithmetic() {
        val f1 = MathEngine.Fraction(3, 4)
        val f2 = MathEngine.Fraction(2, 5)
        val sum = f1 + f2
        assertEquals(23, sum.num)
        assertEquals(20, sum.den)
    }

    @Test
    fun testArithmeticEvaluation() {
        val value = MathEngine.evaluateArithmetic("12 + 4 * 5")
        assertNotNull(value)
        assertEquals(32.0, value!!, 1e-6)
    }

    @Test
    fun testParenthesesPrecedenceAndImplicitMultiplication() {
        // Previously (2 + 3 * 4) evaluated left-to-right to 20 instead of 14!
        val nested = MathEngine.evaluateArithmetic("2(2 + 3 × 4) - 8 ÷ 2")
        assertNotNull(nested)
        assertEquals(24.0, nested!!, 1e-6)
    }

    @Test
    fun testScientificFunctionsAndConstants() {
        val sin30 = MathEngine.evaluateArithmetic("sin(30)", useRadians = false)
        assertNotNull(sin30)
        assertEquals(0.5, sin30!!, 1e-6)

        val trigIdentity = MathEngine.evaluateArithmetic("sin(45)^2 + cos(45)^2", useRadians = false)
        assertNotNull(trigIdentity)
        assertEquals(1.0, trigIdentity!!, 1e-6)

        val logAndLn = MathEngine.evaluateArithmetic("log(100) + ln(e^3)")
        assertNotNull(logAndLn)
        assertEquals(5.0, logAndLn!!, 1e-6)

        val factAndPct = MathEngine.evaluateArithmetic("5! × 50%")
        assertNotNull(factAndPct)
        assertEquals(60.0, factAndPct!!, 1e-6)

        val sqrtExpr = MathEngine.evaluateArithmetic("√(144) + 2^3")
        assertNotNull(sqrtExpr)
        assertEquals(20.0, sqrtExpr!!, 1e-6)
    }

    @Test
    fun testDivisionByZeroAndUndefinedErrors() {
        assertNull(MathEngine.evaluateArithmetic("5 ÷ 0"))
        assertNull(MathEngine.evaluateArithmetic("tan(90)", useRadians = false))
        assertNull(MathEngine.evaluateArithmetic("ln(-5)"))
        assertNull(MathEngine.evaluateArithmetic("√(-9)"))
        assertNull(MathEngine.evaluateArithmetic("Error"))
    }

    @Test
    fun testRadicalSimplification() {
        assertEquals(Pair(6L, 2L), MathEngine.simplifyRadical(72L))
        assertEquals(Pair(12L, 1L), MathEngine.simplifyRadical(144L))
        assertEquals(Pair(1L, 17L), MathEngine.simplifyRadical(17L))
    }

    @Test
    fun testMathTricksCoverage() {
        val tricks = com.example.data.MathRepository.mathTricks
        assertEquals(20, tricks.size)
        tricks.forEach { trick ->
            assertTrue("Trick ID must be non-empty", trick.id.isNotBlank())
            assertTrue("Trick title must be non-empty: ${trick.id}", trick.title.isNotBlank())
            assertTrue("Trick category must be non-empty: ${trick.id}", trick.category.isNotBlank())
            assertTrue("Trick description must be non-empty: ${trick.id}", trick.shortDescription.isNotBlank())
            assertTrue("Trick explanation must be non-empty: ${trick.id}", trick.explanation.isNotBlank())
            assertTrue("Trick steps must have at least 2 steps: ${trick.id}", trick.steps.size >= 2)
            assertTrue("Trick examples must have at least 2 examples: ${trick.id}", trick.examples.size >= 2)
            assertTrue("Trick test question must be non-empty: ${trick.id}", trick.testQuestion.isNotBlank())
            assertTrue("Trick test answer must be non-empty: ${trick.id}", trick.testAnswer.isNotBlank())
        }

        val categories = tricks.map { it.category }.toSet()
        assertTrue(categories.contains("Multiplication"))
        assertTrue(categories.contains("Division"))
        assertTrue(categories.contains("Percentages"))
        assertTrue(categories.contains("Squares & Roots"))
        assertTrue(categories.contains("Vedic Math"))
        assertTrue(categories.contains("Fractions"))
        assertTrue(categories.contains("Arithmetic"))
    }
}

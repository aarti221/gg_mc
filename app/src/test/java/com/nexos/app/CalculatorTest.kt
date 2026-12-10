package com.nexos.app

import com.nexos.app.tools.Calculator
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorTest {
    @Test fun arithmeticIsSafeAndCorrect() {
        assertEquals("7.0", Calculator.evaluate("3+4"))
        assertEquals("14.0", Calculator.evaluate("2*(3+4)"))
        assertEquals("Error", Calculator.evaluate("__bad__"))
    }
}

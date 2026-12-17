
package main.expression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FormulaParserTest {

    @Test
    void testAdditionAndMultiplicationPrecedence() {
        Expression expression = FormulaParser.parse("=1+2*4");

        assertEquals(9.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testParentheses() {
        Expression expression = FormulaParser.parse("=(1+2)*4");

        assertEquals(12.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testSubtractionAndDivision() {
        Expression expression = FormulaParser.parse("=20-10/2");

        assertEquals(15.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testNegativeNumbers() {
        Expression expression = FormulaParser.parse("=-5+10");

        assertEquals(5.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testCellReferences() {
        Expression expression = FormulaParser.parse("=A1+B1");

        double result = expression.evaluate(reference -> {
            if (reference.equals("A1")) {
                return 10.0;
            }

            if (reference.equals("B1")) {
                return 20.0;
            }

            throw new IllegalArgumentException(
                    "Unknown cell: " + reference
            );
        });

        assertEquals(30.0, result, 0.0001);
    }

    @Test
    void testInvalidFormula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> FormulaParser.parse("=1+")
        );
    }

    @Test
    void testDivisionByZero() {
        Expression expression = FormulaParser.parse("=10/0");

        assertThrows(
                ArithmeticException.class,
                expression::evaluate
        );
    }
}

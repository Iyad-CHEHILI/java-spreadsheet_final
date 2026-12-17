
package main.expression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ExpressionTest {

    @Test
    void testNumberExpression() {
        Expression expression = new NumberExpression(5);
        assertEquals(5.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testAddition() {
        Expression expression = new BinaryExpression(
                new NumberExpression(5),
                Operation.ADD,
                new NumberExpression(3)
        );
        assertEquals(8.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testSubtraction() {
        Expression expression = new BinaryExpression(
                new NumberExpression(10),
                Operation.SUBTRACT,
                new NumberExpression(4)
        );
        assertEquals(6.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testMultiplication() {
        Expression expression = new BinaryExpression(
                new NumberExpression(5),
                Operation.MULTIPLY,
                new NumberExpression(4)
        );
        assertEquals(20.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testDivision() {
        Expression expression = new BinaryExpression(
                new NumberExpression(20),
                Operation.DIVIDE,
                new NumberExpression(4)
        );
        assertEquals(5.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testOperatorPrecedence() {
        Expression expression = new BinaryExpression(
                new NumberExpression(1),
                Operation.ADD,
                new BinaryExpression(
                        new NumberExpression(2),
                        Operation.MULTIPLY,
                        new NumberExpression(4)
                )
        );
        assertEquals(9.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testParentheses() {
        Expression expression = new BinaryExpression(
                new BinaryExpression(
                        new NumberExpression(1),
                        Operation.ADD,
                        new NumberExpression(2)
                ),
                Operation.MULTIPLY,
                new NumberExpression(4)
        );
        assertEquals(12.0, expression.evaluate(), 0.0001);
    }

    @Test
    void testDivisionByZero() {
        Expression expression = new BinaryExpression(
                new NumberExpression(10),
                Operation.DIVIDE,
                new NumberExpression(0)
        );

        assertThrows(
                ArithmeticException.class,
                expression::evaluate
        );
    }
}

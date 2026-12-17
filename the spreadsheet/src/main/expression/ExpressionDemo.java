
package main.expression;

public class ExpressionDemo {

    public static void main(String[] args) {

        // Expression: 1 + 2 * 4

        Expression expression =
                new BinaryExpression(
                        new NumberExpression(1),
                        Operation.ADD,

                        new BinaryExpression(
                                new NumberExpression(2),
                                Operation.MULTIPLY,
                                new NumberExpression(4)
                        )
                );

        System.out.println("Expression: " + expression);
        System.out.println("Result: " + expression.evaluate());


        // Expression: (1 + 2) * 4

        Expression expression2 =
                new BinaryExpression(
                        new BinaryExpression(
                                new NumberExpression(1),
                                Operation.ADD,
                                new NumberExpression(2)
                        ),
                        Operation.MULTIPLY,
                        new NumberExpression(4)
                );

        System.out.println("Expression: " + expression2);
        System.out.println("Result: " + expression2.evaluate());
    }
}

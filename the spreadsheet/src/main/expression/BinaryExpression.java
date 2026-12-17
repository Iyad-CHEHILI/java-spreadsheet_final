
package main.expression;

import java.util.Objects;

public class BinaryExpression implements Expression {

    private final Expression left;
    private final Expression right;
    private final Operation operation;

    public BinaryExpression(
            Expression left,
            Operation operation,
            Expression right) {

        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
        this.operation = Objects.requireNonNull(operation);
    }

    @Override
    public double evaluate(EvaluationContext context) {
        double leftValue = left.evaluate(context);
        double rightValue = right.evaluate(context);

        return operation.apply(leftValue, rightValue);
    }

    @Override
    public String toString() {
        return "(" + left + " "
                + operation.getSymbol() + " "
                + right + ")";
    }
}

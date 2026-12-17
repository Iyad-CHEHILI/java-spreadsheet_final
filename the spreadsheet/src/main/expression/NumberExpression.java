
package main.expression;

public class NumberExpression implements Expression {

    private final double number;

    public NumberExpression(double number) {
        this.number = number;
    }

    @Override
    public double evaluate(EvaluationContext context) {
        return number;
    }

    @Override
    public String toString() {
        return String.valueOf(number);
    }
}

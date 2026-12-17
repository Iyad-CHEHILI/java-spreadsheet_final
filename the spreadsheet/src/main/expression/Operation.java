
package main.expression;

public enum Operation {

    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("*"),
    DIVIDE("/");

    private final String symbol;

    Operation(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public double apply(double left, double right) {

        switch (this) {

            case ADD:
                return left + right;

            case SUBTRACT:
                return left - right;

            case MULTIPLY:
                return left * right;

            case DIVIDE:
                if (right == 0) {
                    throw new ArithmeticException(
                            "Division by zero"
                    );
                }
                return left / right;

            default:
                throw new IllegalStateException(
                        "Unknown operation"
                );
        }
    }
}

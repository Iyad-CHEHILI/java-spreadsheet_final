
package main.expression;

import java.util.Locale;

public class CellReferenceExpression implements Expression {

    private final String cellAddress;

    public CellReferenceExpression(String cellAddress) {

        if (cellAddress == null ||
                !cellAddress.matches("[a-zA-Z]+[1-9][0-9]*")) {
            throw new IllegalArgumentException(
                    "Invalid cell reference"
            );
        }

        this.cellAddress = cellAddress.toUpperCase(Locale.ROOT);
    }

    @Override
    public double evaluate(EvaluationContext context) {

        if (context == null) {
            throw new IllegalArgumentException(
                    "Evaluation context cannot be null"
            );
        }

        return context.resolveCell(cellAddress);
    }

    @Override
    public String toString() {
        return cellAddress;
    }
}

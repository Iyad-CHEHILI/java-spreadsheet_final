
package main.expression;

public interface Expression {

    double evaluate(EvaluationContext context);

    // Keeps manual expression evaluation working
    default double evaluate() {
        return evaluate(cellAddress -> {
            throw new UnsupportedOperationException(
                    "Cell references require a spreadsheet context"
            );
        });
    }
}

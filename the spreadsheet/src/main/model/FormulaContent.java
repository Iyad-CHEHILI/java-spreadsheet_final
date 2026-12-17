
package main.model;

import main.expression.Expression;
import main.expression.FormulaParser;

public class FormulaContent implements CellContent {

    private final String content;
    private final Expression expression;

    // Automatically parse the formula
    public FormulaContent(String content) {

        if (content == null || !content.startsWith("=")) {
            throw new IllegalArgumentException(
                    "A formula must start with '='"
            );
        }

        this.content = content;
        this.expression = FormulaParser.parse(content);
    }

    // Constructor for an explicitly provided expression tree
    public FormulaContent(String content, Expression expression) {

        if (content == null || !content.startsWith("=")) {
            throw new IllegalArgumentException(
                    "A formula must start with '='"
            );
        }

        if (expression == null) {
            throw new IllegalArgumentException(
                    "Expression cannot be null"
            );
        }

        this.content = content;
        this.expression = expression;
    }

    @Override
    public String getContent() {
        return content;
    }

    public Expression getExpression() {
        return expression;
    }
}

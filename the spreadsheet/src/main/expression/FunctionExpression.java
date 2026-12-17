
package main.expression;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FunctionExpression implements Expression {

    private final String functionName;
    private final List<Expression> arguments;
    private final List<RangeExpression> ranges;

    public FunctionExpression(
            String functionName,
            List<Expression> arguments,
            List<RangeExpression> ranges
    ) {

        if (functionName == null
                || arguments == null
                || ranges == null) {
            throw new IllegalArgumentException(
                    "Function arguments cannot be null"
            );
        }

        this.functionName = functionName.toUpperCase(Locale.ROOT);
        this.arguments = List.copyOf(arguments);
        this.ranges = List.copyOf(ranges);

        if (!List.of("SUM", "AVERAGE", "MIN", "MAX")
                .contains(this.functionName)) {
            throw new IllegalArgumentException(
                    "Unsupported function: " + functionName
            );
        }

        if (this.arguments.isEmpty() && this.ranges.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one argument is required"
            );
        }
    }

    @Override
    public double evaluate(EvaluationContext context) {

        List<Double> values = new ArrayList<>();

        // Evaluate individual expressions
        for (Expression argument : arguments) {
            values.add(argument.evaluate(context));
        }

        // Evaluate ranges
        for (RangeExpression range : ranges) {
            values.addAll(range.evaluate(context));
        }

        if (values.isEmpty()) {
            throw new IllegalArgumentException(
                    functionName + " requires numeric values"
            );
        }

        switch (functionName) {

            case "SUM":
                double sum = 0;

                for (double value : values) {
                    sum += value;
                }

                return sum;

            case "AVERAGE":
                sum = 0;

                for (double value : values) {
                    sum += value;
                }

                return sum / values.size();

            case "MIN":
                double minimum = values.get(0);

                for (double value : values) {
                    minimum = Math.min(minimum, value);
                }

                return minimum;

            case "MAX":
                double maximum = values.get(0);

                for (double value : values) {
                    maximum = Math.max(maximum, value);
                }

                return maximum;

            default:
                throw new IllegalStateException(
                        "Unknown function: " + functionName
                );
        }
    }
}

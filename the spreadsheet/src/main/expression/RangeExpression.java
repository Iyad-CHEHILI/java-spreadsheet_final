
package main.expression;

import java.util.List;

public class RangeExpression {

    private final String startAddress;
    private final String endAddress;

    public RangeExpression(
            String startAddress,
            String endAddress
    ) {

        if (startAddress == null || endAddress == null) {
            throw new IllegalArgumentException(
                    "Range addresses cannot be null"
            );
        }

        if (!startAddress.matches("[a-zA-Z]+[1-9][0-9]*")
                || !endAddress.matches("[a-zA-Z]+[1-9][0-9]*")) {
            throw new IllegalArgumentException(
                    "Invalid cell range"
            );
        }

        this.startAddress = startAddress.toUpperCase();
        this.endAddress = endAddress.toUpperCase();
    }

    public List<Double> evaluate(EvaluationContext context) {

        if (context == null) {
            throw new IllegalArgumentException(
                    "Evaluation context cannot be null"
            );
        }

        return context.resolveRange(
                startAddress,
                endAddress
        );
    }

    @Override
    public String toString() {
        return startAddress + ":" + endAddress;
    }
}

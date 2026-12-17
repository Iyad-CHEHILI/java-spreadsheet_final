
package main.expression;

import java.util.List;

@FunctionalInterface
public interface EvaluationContext {

    // Resolve one cell reference
    double resolveCell(String cellAddress);

    // Resolve a range of cells
    default List<Double> resolveRange(
            String startAddress,
            String endAddress
    ) {
        throw new UnsupportedOperationException(
                "Range evaluation is not implemented yet"
        );
    }
}

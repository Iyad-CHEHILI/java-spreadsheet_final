
package main.model;

import main.expression.EvaluationContext;
import main.expression.Expression;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Spreadsheet {

    private final Map<CellAddress, Cell> cells;

    public Spreadsheet() {
        cells = new HashMap<>();
    }

    // Add or modify a cell's content
    public void setCellContent(
            CellAddress address,
            CellContent content
    ) {

        if (address == null || content == null) {
            throw new IllegalArgumentException(
                    "Address and content cannot be null"
            );
        }

        Cell cell = cells.get(address);

        if (cell == null) {
            cell = new Cell(address, content);
            cells.put(address, cell);
        } else {
            cell.setContent(content);
        }
    }

    // Get the content of a cell
    public CellContent getCellContent(CellAddress address) {

        if (address == null) {
            throw new IllegalArgumentException(
                    "Address cannot be null"
            );
        }

        Cell cell = cells.get(address);

        if (cell == null) {
            return new TextContent("");
        }

        return cell.getContent();
    }

    // Get the calculated value of a cell
    public Object getCellValue(CellAddress address) {

        if (address == null) {
            throw new IllegalArgumentException(
                    "Address cannot be null"
            );
        }

        return getCellValue(address, new HashSet<>());
    }

    // Internal method with circular-reference detection
    private Object getCellValue(
            CellAddress address,
            Set<CellAddress> evaluating
    ) {

        Cell cell = cells.get(address);

        if (cell == null) {
            return "";
        }

        CellContent content = cell.getContent();

        // Numeric cell
        if (content instanceof NumericContent) {
            return Double.parseDouble(content.getContent());
        }

        // Text cell
        if (content instanceof TextContent) {
            return content.getContent();
        }

        // Formula cell
        if (content instanceof FormulaContent) {

            FormulaContent formula = (FormulaContent) content;

            if (formula.getExpression() == null) {
                throw new UnsupportedOperationException(
                        "Formula expression tree is not available"
                );
            }

            // Detect circular references
            if (!evaluating.add(address)) {
                throw new IllegalStateException(
                        "Circular reference detected at " + address
                );
            }

            try {

                Expression expression = formula.getExpression();

                EvaluationContext context =
                        new EvaluationContext() {

                            @Override
                            public double resolveCell(String reference) {
                                return resolveCellReference(
                                        reference,
                                        evaluating
                                );
                            }

                            @Override
                            public List<Double> resolveRange(
                                    String startAddress,
                                    String endAddress
                            ) {
                                return resolveCellRange(
                                        startAddress,
                                        endAddress,
                                        evaluating
                                );
                            }
                        };

                return expression.evaluate(context);

            } finally {
                evaluating.remove(address);
            }
        }

        throw new IllegalStateException(
                "Unknown cell content type"
        );
    }

    // Resolve a single cell reference
    private double resolveCellReference(
            String reference,
            Set<CellAddress> evaluating
    ) {

        CellAddress address = parseCellAddress(reference);

        Object value = getCellValue(address, evaluating);

        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }

        throw new IllegalArgumentException(
                "Cell " + reference +
                        " does not contain a numeric value"
        );
    }

    // Resolve a range of cells
    private List<Double> resolveCellRange(
            String startAddress,
            String endAddress,
            Set<CellAddress> evaluating
    ) {

        CellAddress start = parseCellAddress(startAddress);
        CellAddress end = parseCellAddress(endAddress);

        int startColumn = columnToNumber(start.getColumn());
        int endColumn = columnToNumber(end.getColumn());

        int minColumn = Math.min(startColumn, endColumn);
        int maxColumn = Math.max(startColumn, endColumn);

        int minRow = Math.min(start.getRow(), end.getRow());
        int maxRow = Math.max(start.getRow(), end.getRow());

        List<Double> values = new ArrayList<>();

        // Traverse the range row by row
        for (int row = minRow; row <= maxRow; row++) {

            for (int column = minColumn;
                 column <= maxColumn;
                 column++) {

                CellAddress address = new CellAddress(
                        numberToColumn(column),
                        row
                );

                Object value = getCellValue(
                        address,
                        evaluating
                );

                // Include numeric values only
                if (value instanceof Number) {
                    values.add(
                            ((Number) value).doubleValue()
                    );
                }
            }
        }

        return values;
    }

    // Convert A1, B2, AA10, etc. into CellAddress objects
    private CellAddress parseCellAddress(String reference) {

        if (reference == null) {
            throw new IllegalArgumentException(
                    "Cell reference cannot be null"
            );
        }

        String normalized = reference.toUpperCase(Locale.ROOT);

        int index = 0;

        while (index < normalized.length()
                && normalized.charAt(index) >= 'A'
                && normalized.charAt(index) <= 'Z') {
            index++;
        }

        if (index == 0 || index == normalized.length()) {
            throw new IllegalArgumentException(
                    "Invalid cell reference: " + reference
            );
        }

        String column = normalized.substring(0, index);
        String rowText = normalized.substring(index);

        if (!rowText.matches("[1-9][0-9]*")) {
            throw new IllegalArgumentException(
                    "Invalid cell reference: " + reference
            );
        }

        try {
            int row = Integer.parseInt(rowText);

            return new CellAddress(column, row);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid cell reference: " + reference
            );
        }
    }

    // Convert column letters to a number: A=1, B=2, AA=27
    private int columnToNumber(String column) {

        int result = 0;

        for (int i = 0; i < column.length(); i++) {

            result = result * 26
                    + column.charAt(i) - 'A' + 1;
        }

        return result;
    }

    // Convert a number to column letters: 1=A, 2=B, 27=AA
    private String numberToColumn(int number) {

        StringBuilder column = new StringBuilder();

        while (number > 0) {

            int remainder = (number - 1) % 26;

            column.insert(
                    0,
                    (char) ('A' + remainder)
            );

            number = (number - 1) / 26;
        }

        return column.toString();
    }

    // Get all stored cells (useful for saving and displaying)
    public Map<CellAddress, Cell> getCells() {
        return Map.copyOf(cells);
    }
}

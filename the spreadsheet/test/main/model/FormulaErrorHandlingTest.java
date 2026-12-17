
package main.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FormulaErrorHandlingTest {

    // Helper method to test invalid formulas
    private void assertInvalidFormula(String formula) {

        Spreadsheet spreadsheet = new Spreadsheet();

        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    spreadsheet.setCellContent(
                            new CellAddress("A", 1),
                            new FormulaContent(formula)
                    );

                    spreadsheet.getCellValue(
                            new CellAddress("A", 1)
                    );
                }
        );
    }

    @Test
    void testFormulaWithoutEqualSign() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new FormulaContent("A1+10")
        );
    }

    @Test
    void testIncompleteFormula() {

        assertInvalidFormula("=A1+");
    }

    @Test
    void testInvalidCellReference() {

        assertInvalidFormula("=A0+10");
    }

    @Test
    void testUnsupportedFunction() {

        assertInvalidFormula("=MEDIAN(A1:A5)");
    }

    @Test
    void testMissingClosingParenthesis() {

        assertInvalidFormula("=SUM(A1:A5");
    }

    @Test
    void testEmptyFunctionArguments() {

        assertInvalidFormula("=SUM(A1,,A2)");
    }

    @Test
    void testDivisionByZero() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new FormulaContent("=10/0")
        );

        assertThrows(
                ArithmeticException.class,
                () -> spreadsheet.getCellValue(
                        new CellAddress("A", 1)
                )
        );
    }
}

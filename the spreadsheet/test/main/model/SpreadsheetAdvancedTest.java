
package main.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpreadsheetAdvancedTest {

    // Test a formula that uses another function
    @Test
    void testNestedFunctions() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 2),
                new NumericContent("20")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 3),
                new NumericContent("30")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 4),
                new NumericContent("40")
        );

        spreadsheet.setCellContent(
                new CellAddress("A", 5),
                new NumericContent("50")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent(
                        "=SUM(A1:A3,MAX(A4,A5))"
                )
        );

        assertEquals(
                110.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("B", 1)
                ),
                0.0001
        );
    }

    // Test a formula depending on another formula
    @Test
    void testFormulaDependency() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new NumericContent("10")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1*2")
        );

        spreadsheet.setCellContent(
                new CellAddress("C", 1),
                new FormulaContent("=B1+5")
        );

        assertEquals(
                25.0,
                (Double) spreadsheet.getCellValue(
                        new CellAddress("C", 1)
                ),
                0.0001
        );
    }

    // Test circular reference detection
    @Test
    void testCircularReference() {

        Spreadsheet spreadsheet = new Spreadsheet();

        spreadsheet.setCellContent(
                new CellAddress("A", 1),
                new FormulaContent("=B1+1")
        );

        spreadsheet.setCellContent(
                new CellAddress("B", 1),
                new FormulaContent("=A1+1")
        );

        assertThrows(
                IllegalStateException.class,
                () -> spreadsheet.getCellValue(
                        new CellAddress("A", 1)
                )
        );
    }

    // Test division by zero in a formula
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
